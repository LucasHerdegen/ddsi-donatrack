package com.donatrack.frontend.config;

import java.util.Locale;
import java.util.Set;

public final class ValidadorImagenUtil {

  public static final long MAX_FOTO_BYTES = 5L * 1024 * 1024;
  public static final long MAX_TOTAL_FOTOS_BYTES = 25L * 1024 * 1024;
  public static final Set<String> TIPOS_IMAGEN_PERMITIDOS = Set.of(
      "image/jpeg", "image/jpg", "image/png", "image/webp", "image/gif");

  private ValidadorImagenUtil() {}

  public static String normalizarMimePermitido(String contentType) {
    if (contentType == null || contentType.isBlank()) {
      return null;
    }
    String normalizado = contentType.trim().toLowerCase(Locale.ROOT);
    if (!TIPOS_IMAGEN_PERMITIDOS.contains(normalizado)) {
      return null;
    }
    return "image/jpg".equals(normalizado) ? "image/jpeg" : normalizado;
  }

  public static String detectarTipoPorFirma(byte[] bytes) {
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
}
