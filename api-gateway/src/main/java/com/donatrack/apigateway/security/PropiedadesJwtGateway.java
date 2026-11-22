package com.donatrack.apigateway.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propiedades de configuración para la validación perimetral de tokens JWT en {@code api-gateway}.
 */
@Component
@ConfigurationProperties(prefix = "gateway.jwt")
public class PropiedadesJwtGateway {

  private boolean habilitado = true;
  private String secret = "";

  public boolean isHabilitado() {
    return this.habilitado;
  }

  public void setHabilitado(boolean habilitado) {
    this.habilitado = habilitado;
  }

  public String getSecret() {
    return this.secret;
  }

  public void setSecret(String secret) {
    this.secret = secret;
  }
}
