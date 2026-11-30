package com.donatrack.apigateway.security;

/**
 * Resultado inmutable de validar un token JWT en el perímetro de {@code api-gateway}.
 */
public record ResultadoValidacionJwt(
    boolean valido,
    String identificadorUsuario,
    String subject,
    String rol,
    String motivoRechazo) {

  public static ResultadoValidacionJwt valido(
      String identificadorUsuario, String subject, String rol) {
    return new ResultadoValidacionJwt(true, identificadorUsuario, subject, rol, null);
  }

  public static ResultadoValidacionJwt invalido(String motivoRechazo) {
    return new ResultadoValidacionJwt(false, null, null, null, motivoRechazo);
  }
}
