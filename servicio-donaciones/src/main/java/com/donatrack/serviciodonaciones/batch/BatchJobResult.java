package com.donatrack.serviciodonaciones.batch;

import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

public record BatchJobResult(
    String nombreJob,
    LocalDateTime inicio,
    LocalDateTime fin,
    int elementosProcesados,
    int errores,
    boolean exitoso,
    String detalle
) {
  public Duration duracion() {
    return Duration.between(inicio, fin);
  }
}
