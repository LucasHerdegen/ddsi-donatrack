package com.donatrack.serviciodonaciones.validations;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;

/**
 * Valida fotografías adjuntas de bienes (URL http/https o imagen Base64/Data URI con firma binaria
 * válida y tamaño acotado a 5 MB).
 */
public final class ValidadorImagenBien {

  public static final long MAX_FOTO_BYTES = 5L * 1024 * 1024;
  public static final String MENSAJE_FOTO_INVALIDA =
      "La fotografía del bien debe ser una imagen válida "
          + "(JPG, PNG, WEBP o GIF, máx. 5 MB) o una URL http(s) válida.";

  private static final Set<String> MIMES_PERMITIDOS = Set.of(
      "image/png",
      "image/jpeg",
      "image/jpg",
      "image/webp",
      "image/gif");

  private ValidadorImagenBien() {
  }

  public static boolean esFotoValidaOpcional(String foto) {
    if (foto == null || foto.isBlank()) {
      return true;
    }
    String limpia = foto.trim();
    if (esUrlHttpValida(limpia)) {
      return true;
    }
    return decodificarImagen(limpia) != null;
  }

  public static boolean esUrlHttpValida(String valor) {
    if (valor == null || valor.isBlank()) {
      return false;
    }
    String limpia = valor.trim();
    String minusculas = limpia.toLowerCase(Locale.ROOT);
    if (!minusculas.startsWith("http://") && !minusculas.startsWith("https://")) {
      return false;
    }
    try {
      URI uri = new URI(limpia);
      String scheme = uri.getScheme();
      String host = uri.getHost();
      return scheme != null
          && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
          && host != null
          && !host.isBlank();
    } catch (URISyntaxException ex) {
      return false;
    }
  }

  public static ImagenDecodificada decodificarImagen(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }

    String limpia = raw.trim();
    String base64Payload = limpia;

    if (limpia.regionMatches(true, 0, "data:", 0, 5)) {
      int comaIdx = limpia.indexOf(',');
      if (comaIdx < 0) {
        return null;
      }
      String header = limpia.substring(5, comaIdx);
      int semiIdx = header.indexOf(';');
      if (semiIdx < 0 || !header.toLowerCase(Locale.ROOT).contains(";base64")) {
        return null;
      }
      String mime = header.substring(0, semiIdx).trim().toLowerCase(Locale.ROOT);
      if (!MIMES_PERMITIDOS.contains(mime)) {
        return null;
      }
      base64Payload = limpia.substring(comaIdx + 1).trim();
    }

    if (base64Payload.isEmpty()) {
      return null;
    }

    // Evita decodificar payloads desmesurados antes de revisar el tamaño binario exacto.
    long maxBase64Chars = ((MAX_FOTO_BYTES + 2) / 3) * 4 + 16;
    if (base64Payload.length() > maxBase64Chars) {
      return null;
    }

    byte[] bytes;
    try {
      bytes = Base64.getDecoder().decode(base64Payload);
    } catch (IllegalArgumentException ex) {
      return null;
    }

    if (bytes.length == 0 || bytes.length > MAX_FOTO_BYTES) {
      return null;
    }

    String contentType = detectarContentType(bytes);
    if (contentType == null) {
      return null;
    }

    return new ImagenDecodificada(bytes, contentType);
  }

  public static String detectarContentType(byte[] bytes) {
    if (bytes == null || bytes.length < 3) {
      return null;
    }
    if (bytes.length >= 4
        && (bytes[0] & 0xFF) == 0x89
        && bytes[1] == 0x50
        && bytes[2] == 0x4E
        && bytes[3] == 0x47) {
      return "image/png";
    }
    if ((bytes[0] & 0xFF) == 0xFF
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

  public static final class ImagenDecodificada {

    private final byte[] bytes;
    private final String contentType;

    public ImagenDecodificada(byte[] bytes, String contentType) {
      this.bytes = bytes != null ? Arrays.copyOf(bytes, bytes.length) : new byte[0];
      this.contentType = contentType;
    }

    public byte[] bytes() {
      return Arrays.copyOf(this.bytes, this.bytes.length);
    }

    public String contentType() {
      return this.contentType;
    }
  }
}
