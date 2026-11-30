package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadDto(
    Long id,
    String nombre,
    String descripcion,
    String motivo,
    int cantidadRecibida,
    int cantidadSolicitada,
    int cantidadRestante,
    int cantidadEnCamino,
    int porcentajeCobertura,
    boolean esUrgente,
    @JsonProperty("fechaCreacion")
    LocalDate fechaCreacion,
    @JsonProperty("subCategoria")
    SubcategoriDto subCategoria,
    boolean esRecurrente,
    String periodicidad,
    LocalDate fechaInicioPeriodo,
    LocalDate fechaFinPeriodo,
    LocalDate fechaProximoPeriodo,
    LocalDate fechaLimite,
    int periodosRenovados,
    boolean estaSatisfecha,
    boolean estaCerrada) {

  public NecesidadDto(
      Long id,
      String nombre,
      String descripcion,
      int cantidadRecibida,
      int cantidadSolicitada,
      boolean esUrgente,
      LocalDate fechaCreacion,
      SubcategoriDto subCategoria,
      boolean esRecurrente) {
    this(
        id,
        nombre,
        descripcion,
        null,
        cantidadRecibida,
        cantidadSolicitada,
        Math.max(0, cantidadSolicitada - cantidadRecibida),
        0,
        cantidadSolicitada > 0
            ? (int) Math.min(100L, Math.round((cantidadRecibida * 100.0) / cantidadSolicitada))
            : 0,
        esUrgente,
        fechaCreacion,
        subCategoria,
        esRecurrente,
        null,
        null,
        null,
        null,
        null,
        0,
        cantidadSolicitada > 0 && cantidadRecibida >= cantidadSolicitada,
        !esRecurrente && cantidadSolicitada > 0 && cantidadRecibida >= cantidadSolicitada);
  }

  public NecesidadDto(
      Long id,
      String nombre,
      String descripcion,
      String motivo,
      int cantidadRecibida,
      int cantidadSolicitada,
      int cantidadRestante,
      int porcentajeCobertura,
      boolean esUrgente,
      LocalDate fechaCreacion,
      SubcategoriDto subCategoria,
      boolean esRecurrente,
      String periodicidad,
      LocalDate fechaInicioPeriodo,
      LocalDate fechaFinPeriodo,
      LocalDate fechaLimite,
      int periodosRenovados,
      boolean estaSatisfecha,
      boolean estaCerrada) {
    this(
        id,
        nombre,
        descripcion,
        motivo,
        cantidadRecibida,
        cantidadSolicitada,
        cantidadRestante,
        0,
        porcentajeCobertura,
        esUrgente,
        fechaCreacion,
        subCategoria,
        esRecurrente,
        periodicidad,
        fechaInicioPeriodo,
        fechaFinPeriodo,
        fechaFinPeriodo != null ? fechaFinPeriodo.plusDays(1) : null,
        fechaLimite,
        periodosRenovados,
        estaSatisfecha,
        estaCerrada);
  }

  public String subcategoriaNombreSeguro() {
    if (subCategoria != null && subCategoria.nombre() != null
        && !subCategoria.nombre().isBlank()) {
      return subCategoria.nombre();
    }
    return "Sin subcategoría";
  }

  public String unidadMedidaSegura() {
    if (subCategoria != null) {
      return subCategoria.unidadMedidaSegura();
    }
    return "unidades";
  }

  public int porcentajeSeguro() {
    if (porcentajeCobertura > 0) {
      return Math.min(100, porcentajeCobertura);
    }
    if (cantidadSolicitada <= 0) {
      return 0;
    }
    return (int) Math.min(100L, Math.round((cantidadRecibida * 100.0) / cantidadSolicitada));
  }

  public int cantidadRestanteSegura() {
    return Math.max(0, cantidadSolicitada - cantidadRecibida);
  }

  public String etiquetaPeriodicidad() {
    if (periodicidad == null || periodicidad.isBlank()) {
      return "Semanal";
    }
    return switch (periodicidad.trim().toUpperCase(Locale.ROOT)) {
      case "SEMANAL" -> "Semanal";
      case "QUINCENAL" -> "Quincenal";
      case "MENSUAL" -> "Mensual";
      default -> periodicidad;
    };
  }

  public String periodicidadLegible() {
    if (!esRecurrente) {
      return null;
    }
    return etiquetaPeriodicidad();
  }

  public LocalDate proximaRenovacion() {
    return fechaFinPeriodo != null ? fechaFinPeriodo.plusDays(1) : fechaProximoPeriodo;
  }

  public LocalDate proximoPeriodoEfectivo() {
    if (!esRecurrente) {
      return null;
    }
    if (fechaProximoPeriodo != null) {
      return fechaProximoPeriodo;
    }
    if (fechaFinPeriodo != null) {
      return fechaFinPeriodo.plusDays(1);
    }
    LocalDate base = fechaCreacion != null ? fechaCreacion : LocalDate.now();
    String p = periodicidad != null ? periodicidad.toUpperCase(Locale.ROOT) : "SEMANAL";
    return switch (p) {
      case "QUINCENAL" -> base.plusDays(15);
      case "MENSUAL" -> base.plusMonths(1);
      default -> base.plusWeeks(1);
    };
  }
}
