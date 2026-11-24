package com.donatrack.apigateway.security;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;

/**
 * Define explícitamente las rutas públicas y webhooks exentos de autenticación JWT en el borde
 * de {@code api-gateway}, manteniendo paridad con los contratos de los microservicios y los flujos
 * públicos de DonaTrack (landing, mapa en vivo, auth público y webhooks).
 */
@Component
public class PoliticaRutasPublicas {

  private static final String PREFIJO_GRPC = "/com.donatrack.logistica.grpc.";
  private static final String PREFIJO_ACTUATOR = "/actuator";
  private static final String PREFIJO_FALLBACK = "/fallback";

  private static final Set<String> RUTAS_AUTH_POST_PUBLICAS = Set.of(
      "/api/auth/login",
      "/api/auth/register",
      "/api/auth/social-login",
      "/api/auth/refresh");

  private static final Pattern RUTA_FOTO_ENTREGA_PUBLICA =
      Pattern.compile("^/api/entregas/\\d+/fotos/\\d+$");

  public boolean esRutaPublica(HttpMethod method, String path) {
    return esRutaPublica(method, path, null);
  }

  public boolean esRutaPublica(
      HttpMethod method, String path, MultiValueMap<String, String> queryParams) {
    if (HttpMethod.OPTIONS.equals(method)) {
      return true;
    }
    if (path == null || path.isBlank()) {
      return false;
    }

    if (coincidePrefijoRuta(path, PREFIJO_ACTUATOR)
        || coincidePrefijoRuta(path, PREFIJO_FALLBACK)
        || path.startsWith(PREFIJO_GRPC)) {
      return true;
    }

    if (HttpMethod.POST.equals(method) && RUTAS_AUTH_POST_PUBLICAS.contains(path)) {
      return true;
    }

    if (coincidePrefijoRuta(path, "/api/webhook/rutas")
        || coincidePrefijoRuta(path, "/api/notificaciones/estados")) {
      return true;
    }

    if (HttpMethod.GET.equals(method)) {
      return coincidePrefijoRuta(path, "/api/categorias")
          || coincidePrefijoRuta(path, "/api/subcategorias")
          || esRutaPublicaSegmentadas(path, queryParams)
          || esRutaPublicaEntidades(path)
          || RUTA_FOTO_ENTREGA_PUBLICA.matcher(path).matches();
    }

    return false;
  }

  private boolean esRutaPublicaSegmentadas(
      String path, MultiValueMap<String, String> queryParams) {
    String normalizado = normalizarSinBarraFinal(path);
    if (!"/api/donaciones/segmentadas".equals(normalizado) || queryParams == null) {
      return false;
    }
    List<String> estados = queryParams.get("estado");
    if (estados == null || estados.size() != 1 || estados.get(0) == null) {
      return false;
    }
    if (!"ENTREGADA".equalsIgnoreCase(estados.get(0).trim())) {
      return false;
    }
    List<String> donantes = queryParams.get("donanteId");
    return donantes == null || donantes.stream().allMatch(v -> v == null || v.isBlank());
  }

  private String normalizarSinBarraFinal(String path) {
    return path.endsWith("/") && path.length() > 1
        ? path.substring(0, path.length() - 1)
        : path;
  }

  private boolean esRutaPublicaEntidades(String path) {
    return coincidePrefijoRuta(path, "/api/entidades-beneficiarias")
        && !coincidePrefijoRuta(path, "/api/entidades-beneficiarias/usuario")
        && !path.endsWith("/donaciones");
  }

  private boolean coincidePrefijoRuta(String path, String prefijo) {
    return path.equals(prefijo) || path.startsWith(prefijo + "/");
  }
}
