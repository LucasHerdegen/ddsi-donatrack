package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import java.time.LocalDate;

public enum PeriodicidadNecesidad
{
  SEMANAL,
  QUINCENAL,
  MENSUAL;

  public LocalDate calcularSiguienteFecha(LocalDate desde)
  {
    LocalDate base = desde != null ? desde : LocalDate.now();
    return switch (this) {
      case SEMANAL -> base.plusWeeks(1);
      case QUINCENAL -> base.plusWeeks(2);
      case MENSUAL -> base.plusMonths(1);
    };
  }
}
