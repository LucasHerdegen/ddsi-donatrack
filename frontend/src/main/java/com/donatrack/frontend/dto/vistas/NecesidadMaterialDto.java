package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadMaterialDto(
    Long id,
    Long entidadBeneficiariaId,
    String entidadBeneficiariaNombre,
    String nombre,
    String descripcion,
    String motivo,
    int cantidadSolicitada,
    int cantidadRecibida,
    int cantidadRestante,
    int porcentajeCobertura,
    boolean esUrgente,
    boolean esRecurrente,
    String periodicidad,
    @JsonProperty("subCategoria")
    SubcategoriDto subCategoria,
    Integer posicion,
    Double puntaje,
    String detallePuntaje,
    Boolean enConsenso) {

  public NecesidadMaterialDto(
      Long id,
      Long entidadBeneficiariaId,
      String nombre,
      String descripcion,
      int cantidadRecibida,
      boolean esUrgente) {
    this(
        id,
        entidadBeneficiariaId,
        null,
        nombre,
        descripcion,
        null,
        0,
        cantidadRecibida,
        0,
        0,
        esUrgente,
        false,
        null,
        null,
        null,
        null,
        null,
        Boolean.FALSE);
  }

  public NecesidadMaterialDto(
      Long id,
      Long entidadBeneficiariaId,
      String descripcion,
      int cantidadRecibida,
      boolean esUrgente) {
    this(id, entidadBeneficiariaId, null, descripcion, cantidadRecibida, esUrgente);
  }

  public NecesidadMaterialDto(
      Long id,
      String descripcion,
      int cantidadRecibida,
      boolean esUrgente) {
    this(id, null, null, descripcion, cantidadRecibida, esUrgente);
  }

  public String subcategoriaNombre() {
    if (subCategoria != null && subCategoria.nombre() != null
        && !subCategoria.nombre().isBlank()) {
      return subCategoria.nombre();
    }
    return "Sin subcategoría";
  }

  public String unidadMedida() {
    return subCategoria != null ? subCategoria.unidadMedidaSegura() : "unidades";
  }

  public String puntajeFormateado() {
    if (puntaje == null) {
      return "-";
    }
    return String.format(Locale.ROOT, "%.2f", puntaje);
  }

  public int puntajePorcentaje() {
    if (puntaje == null) {
      return 0;
    }
    return (int) Math.min(100L, Math.max(0L, Math.round(puntaje * 100.0)));
  }

  public boolean esConsenso() {
    return Boolean.TRUE.equals(enConsenso);
  }

  public String etiquetaPeriodicidad() {
    if (periodicidad == null || periodicidad.isBlank()) {
      return "Periódica";
    }
    return switch (periodicidad.trim().toUpperCase(Locale.ROOT)) {
      case "SEMANAL" -> "Semanal";
      case "QUINCENAL" -> "Quincenal";
      case "MENSUAL" -> "Mensual";
      default -> periodicidad;
    };
  }
}
