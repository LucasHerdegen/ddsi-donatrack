package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BatchJobResultDto(
    String nombreJob,
    @JsonAlias("fechaInicio") LocalDateTime inicio,
    @JsonAlias("fechaFin") LocalDateTime fin,
    int elementosProcesados,
    int errores,
    boolean exitoso,
    @JsonAlias("mensaje") String detalle) {

  public String mensajeEfectivo() {
    return (detalle != null && !detalle.isBlank()) ? detalle : null;
  }
}
