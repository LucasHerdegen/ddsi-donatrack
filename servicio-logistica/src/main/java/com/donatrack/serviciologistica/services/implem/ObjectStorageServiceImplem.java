package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.services.ObjectStorageService;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class ObjectStorageServiceImplem implements ObjectStorageService {

  private static final Logger log = LoggerFactory.getLogger(ObjectStorageServiceImplem.class);
  private static final Duration TIMEOUT_CONEXION = Duration.ofSeconds(3);
  private static final Duration TIMEOUT_LECTURA = Duration.ofSeconds(10);
  private static final String BUCKET_POR_DEFECTO = "assets";

  private final RestClient storageRestClient;
  private final String supabaseUrl;
  private final String supabaseKey;
  private final String supabaseBucket;

  @Autowired
  public ObjectStorageServiceImplem(
      @Value("${storage.supabase.url:}") String supabaseUrl,
      @Value("${storage.supabase.key:}") String supabaseKey,
      @Value("${storage.supabase.bucket:assets}") String supabaseBucket) {
    this(crearRestClientConTimeouts(), supabaseUrl, supabaseKey, supabaseBucket);
  }

  public ObjectStorageServiceImplem(
      RestClient storageRestClient,
      String supabaseUrl,
      String supabaseKey,
      String supabaseBucket) {
    this.storageRestClient =
        Objects.requireNonNull(storageRestClient, "storageRestClient").mutate().build();
    this.supabaseUrl = normalizarBaseUrl(supabaseUrl);
    this.supabaseKey = supabaseKey != null ? supabaseKey.trim() : "";
    this.supabaseBucket = (supabaseBucket == null || supabaseBucket.isBlank())
        ? BUCKET_POR_DEFECTO
        : supabaseBucket.trim();
  }

  @Override
  public String almacenarImagen(String imagenBase64OUrl, String carpeta) {
    if (imagenBase64OUrl == null || imagenBase64OUrl.isBlank()) {
      return imagenBase64OUrl;
    }

    String limpia = imagenBase64OUrl.trim();
    if (limpia.startsWith("http://") || limpia.startsWith("https://")) {
      return limpia;
    }

    if (!estaConfigurado()) {
      return imagenBase64OUrl;
    }

    ImagenDecodificada imagen = decodificarImagen(limpia);
    if (imagen == null) {
      log.warn("El contenido recibido no corresponde a una imagen válida (PNG, JPEG, GIF o WEBP). "
          + "Se omite subida a Object Storage.");
      return imagenBase64OUrl;
    }

    String extension = resolverExtension(imagen.contentType());
    String prefijoCarpeta = normalizarCarpeta(carpeta);
    String objectPath = prefijoCarpeta + UUID.randomUUID() + "." + extension;
    String uploadUri = supabaseUrl + "/storage/v1/object/" + supabaseBucket + "/" + objectPath;
    String publicCdnUrl =
        supabaseUrl + "/storage/v1/object/public/" + supabaseBucket + "/" + objectPath;

    try {
      storageRestClient.post()
          .uri(uploadUri)
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + supabaseKey)
          .header("apikey", supabaseKey)
          .header("x-upsert", "true")
          .header("cache-control", "max-age=3600")
          .contentType(MediaType.parseMediaType(imagen.contentType()))
          .body(imagen.bytes())
          .retrieve()
          .toBodilessEntity();

      log.info("Foto de entrega subida a Supabase Object Storage (CDN): {}", publicCdnUrl);
      return publicCdnUrl;
    } catch (RestClientException ex) {
      log.warn(
          "No se pudo subir la foto de entrega a Supabase Storage ({}). Usando fallback Base64.",
          ex.getMessage());
      return imagenBase64OUrl;
    }
  }

  public boolean estaConfigurado() {
    return !supabaseUrl.isBlank() && !supabaseKey.isBlank();
  }

  private static ImagenDecodificada decodificarImagen(String raw) {
    String base64Payload = raw;

    if (raw.startsWith("data:")) {
      int comaIdx = raw.indexOf(',');
      if (comaIdx < 0) {
        return null;
      }
      String header = raw.substring(5, comaIdx);
      int semiIdx = header.indexOf(';');
      String mime = (semiIdx >= 0 ? header.substring(0, semiIdx) : header)
          .trim()
          .toLowerCase(Locale.ROOT);
      if (!mime.startsWith("image/") || "image/svg+xml".equals(mime)) {
        return null;
      }
      base64Payload = raw.substring(comaIdx + 1).trim();
    }

    byte[] bytes;
    try {
      bytes = Base64.getDecoder().decode(base64Payload);
    } catch (IllegalArgumentException ex) {
      return null;
    }

    if (bytes.length == 0) {
      return null;
    }

    String contentType = detectarContentType(bytes);
    if (contentType == null) {
      return null;
    }

    return new ImagenDecodificada(bytes, contentType);
  }

  private static String detectarContentType(byte[] bytes) {
    if (bytes.length >= 4
        && (bytes[0] & 0xFF) == 0x89
        && bytes[1] == 0x50
        && bytes[2] == 0x4E
        && bytes[3] == 0x47) {
      return "image/png";
    }
    if (bytes.length >= 3
        && (bytes[0] & 0xFF) == 0xFF
        && (bytes[1] & 0xFF) == 0xD8
        && (bytes[2] & 0xFF) == 0xFF) {
      return "image/jpeg";
    }
    if (bytes.length >= 4
        && bytes[0] == 'G'
        && bytes[1] == 'I'
        && bytes[2] == 'F'
        && bytes[3] == '8') {
      return "image/gif";
    }
    if (bytes.length >= 12
        && bytes[0] == 'R'
        && bytes[1] == 'I'
        && bytes[2] == 'F'
        && bytes[3] == 'F'
        && bytes[8] == 'W'
        && bytes[9] == 'E'
        && bytes[10] == 'B'
        && bytes[11] == 'P') {
      return "image/webp";
    }
    return null;
  }

  private static String resolverExtension(String mimeType) {
    return switch (mimeType) {
      case "image/png" -> "png";
      case "image/webp" -> "webp";
      case "image/gif" -> "gif";
      default -> "jpg";
    };
  }

  private static RestClient crearRestClientConTimeouts() {
    HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(TIMEOUT_CONEXION)
        .build();
    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
    factory.setReadTimeout(TIMEOUT_LECTURA);
    return RestClient.builder()
        .requestFactory(factory)
        .build();
  }

  private static String normalizarBaseUrl(String rawUrl) {
    if (rawUrl == null || rawUrl.isBlank()) {
      return "";
    }
    String url = rawUrl.trim();
    int indiceStorage = url.indexOf("/storage/v1");
    if (indiceStorage > 0) {
      url = url.substring(0, indiceStorage);
    }
    while (url.endsWith("/")) {
      url = url.substring(0, url.length() - 1);
    }
    return url;
  }

  private static String normalizarCarpeta(String carpeta) {
    if (carpeta == null || carpeta.isBlank()) {
      return "";
    }
    String limpia = carpeta.trim();
    while (limpia.startsWith("/")) {
      limpia = limpia.substring(1);
    }
    while (limpia.endsWith("/")) {
      limpia = limpia.substring(0, limpia.length() - 1);
    }
    return limpia.isEmpty() ? "" : limpia + "/";
  }

  private record ImagenDecodificada(byte[] bytes, String contentType) {}
}
