package com.donatrack.apigateway.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ratelimit")
public class PropiedadesRateLimit {

  private boolean habilitado = true;
  private long generalLimitePorMinuto = 100L;
  private long generalVentanaSegundos = 60L;
  private long generalCooldownSegundos = 600L;
  private long authMaxIntentosFallidos = 10L;
  private long authCooldownNivel1Segundos = 60L;
  private long authCooldownNivel2Segundos = 600L;
  private long authCooldownNivel3Segundos = 3600L;
  private long authTtlEstadoSegundos = 86400L;

  public boolean isHabilitado() {
    return this.habilitado;
  }

  public void setHabilitado(boolean habilitado) {
    this.habilitado = habilitado;
  }

  public long getGeneralLimitePorMinuto() {
    return this.generalLimitePorMinuto;
  }

  public void setGeneralLimitePorMinuto(long generalLimitePorMinuto) {
    this.generalLimitePorMinuto = generalLimitePorMinuto;
  }

  public long getGeneralVentanaSegundos() {
    return this.generalVentanaSegundos;
  }

  public void setGeneralVentanaSegundos(long generalVentanaSegundos) {
    this.generalVentanaSegundos = generalVentanaSegundos;
  }

  public long getGeneralCooldownSegundos() {
    return this.generalCooldownSegundos;
  }

  public void setGeneralCooldownSegundos(long generalCooldownSegundos) {
    this.generalCooldownSegundos = generalCooldownSegundos;
  }

  public long getAuthMaxIntentosFallidos() {
    return this.authMaxIntentosFallidos;
  }

  public void setAuthMaxIntentosFallidos(long authMaxIntentosFallidos) {
    this.authMaxIntentosFallidos = authMaxIntentosFallidos;
  }

  public long getAuthCooldownNivel1Segundos() {
    return this.authCooldownNivel1Segundos;
  }

  public void setAuthCooldownNivel1Segundos(long authCooldownNivel1Segundos) {
    this.authCooldownNivel1Segundos = authCooldownNivel1Segundos;
  }

  public long getAuthCooldownNivel2Segundos() {
    return this.authCooldownNivel2Segundos;
  }

  public void setAuthCooldownNivel2Segundos(long authCooldownNivel2Segundos) {
    this.authCooldownNivel2Segundos = authCooldownNivel2Segundos;
  }

  public long getAuthCooldownNivel3Segundos() {
    return this.authCooldownNivel3Segundos;
  }

  public void setAuthCooldownNivel3Segundos(long authCooldownNivel3Segundos) {
    this.authCooldownNivel3Segundos = authCooldownNivel3Segundos;
  }

  public long getAuthTtlEstadoSegundos() {
    return this.authTtlEstadoSegundos;
  }

  public void setAuthTtlEstadoSegundos(long authTtlEstadoSegundos) {
    this.authTtlEstadoSegundos = authTtlEstadoSegundos;
  }
}
