package com.donatrack.frontend.dto.vistas;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record NotificacionDto(
    Long id,
    String titulo,
    String mensaje,
    String tiempo,
    boolean leida,
    String tipo // "MISION", "DONACION", "INFO"
) {

  private static final Pattern PATRON_URL_HTTPS = Pattern.compile("https://[^\\s<>\"']+");

  public NotificacionDto(String titulo, String mensaje) {
    this(null, titulo, mensaje, null, false, "INFO");
  }

  public String contenido() {
    return mensaje;
  }

  public String tituloMensaje() {
    return titulo;
  }

  public String urlExterna() {
    if (mensaje == null || mensaje.isBlank()) {
      return null;
    }
    Matcher matcher = PATRON_URL_HTTPS.matcher(mensaje);
    return matcher.find() ? matcher.group() : null;
  }

  public String contenidoSinUrlExterna() {
    if (mensaje == null) {
      return "";
    }
    String url = urlExterna();
    if (url == null) {
      return mensaje;
    }
    String limpio = mensaje.replace(url, "").trim();
    limpio = limpio.replaceAll("Mirá tu publicación en Mastodon:\\s*$", "").trim();
    return limpio.isEmpty() ? mensaje : limpio;
  }

  public String tipoLegible() {
    if (tipo == null || tipo.isBlank()) {
      return "Notificación";
    }
    return switch (tipo.trim().toUpperCase(Locale.ROOT)) {
      case "DONACION" -> "Donación";
      case "MISION" -> "Misión";
      case "INFO" -> "Información";
      default -> "Notificación";
    };
  }
}
