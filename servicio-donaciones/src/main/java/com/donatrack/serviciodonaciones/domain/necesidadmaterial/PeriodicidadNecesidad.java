package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import java.time.LocalDate;
import java.util.Locale;

public enum PeriodicidadNecesidad {
  SEMANAL("Semanal"),
  QUINCENAL("Quincenal"),
  MENSUAL("Mensual");

  private final String etiqueta;

  PeriodicidadNecesidad(String etiqueta) {
    this.etiqueta = etiqueta;
  }

  public String getEtiqueta() {
    return etiqueta;
  }

  public LocalDate calcularFinPeriodo(LocalDate inicio) {
    if (inicio == null) {
      throw new IllegalArgumentException("La fecha de inicio de período es obligatoria");
    }
    return switch (this) {
      case SEMANAL -> inicio.plusDays(6);
      case QUINCENAL -> inicio.plusDays(14);
      default -> inicio.plusMonths(1).minusDays(1);
    };
  }

  public LocalDate calcularSiguienteFecha(LocalDate desde) {
    LocalDate base = desde != null ? desde : LocalDate.now();
    return switch (this) {
      case SEMANAL -> base.plusWeeks(1);
      case QUINCENAL -> base.plusWeeks(2);
      default -> base.plusMonths(1);
    };
  }

  public static PeriodicidadNecesidad desdeTexto(String valor) {
    if (valor == null || valor.isBlank()) {
      throw new IllegalArgumentException("La periodicidad es obligatoria");
    }
    String normalizado = valor.trim().toUpperCase(Locale.ROOT);
    for (PeriodicidadNecesidad periodicidad : values()) {
      if (periodicidad.name().equals(normalizado)
          || periodicidad.etiqueta.equalsIgnoreCase(valor.trim())) {
        return periodicidad;
      }
    }
    throw new IllegalArgumentException(
        "Periodicidad inválida: '" + valor
            + "'. Valores permitidos: SEMANAL, QUINCENAL, MENSUAL");
  }
}
