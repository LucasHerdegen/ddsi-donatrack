package com.donatrack.frontend.exceptions;

import java.io.Serial;

public class DemasiadasSolicitudesException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 1L;

  private final long segundosEspera;

  public DemasiadasSolicitudesException(String message) {
    this(message, 60L);
  }

  public DemasiadasSolicitudesException(String message, long segundosEspera) {
    super(message);
    this.segundosEspera = segundosEspera;
  }

  public long getSegundosEspera() {
    return this.segundosEspera;
  }

  public static DemasiadasSolicitudesException desdeRespuesta(
      long segundosEspera, String detalleServidor) {
    long segundos = segundosEspera > 0L ? segundosEspera : 60L;
    if (detalleServidor != null && !detalleServidor.isBlank()) {
      return new DemasiadasSolicitudesException(detalleServidor, segundos);
    }
    String tiempoFormateado = formatearTiempo(segundos);
    String mensaje = "Realizaste demasiadas solicitudes en poco tiempo. "
        + "Por favor, esperá " + tiempoFormateado + " antes de volver a intentar.";
    return new DemasiadasSolicitudesException(mensaje, segundos);
  }

  private static String formatearTiempo(long segundos) {
    if (segundos >= 3600L) {
      long horas = segundos / 3600L;
      return horas == 1L ? "1 hora" : horas + " horas";
    }
    if (segundos >= 60L) {
      long minutos = segundos / 60L;
      return minutos == 1L ? "1 minuto" : minutos + " minutos";
    }
    return segundos == 1L ? "1 segundo" : segundos + " segundos";
  }
}
