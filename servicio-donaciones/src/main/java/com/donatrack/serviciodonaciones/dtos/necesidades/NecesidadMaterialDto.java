package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import lombok.Builder;
import org.springframework.graphql.data.method.annotation.SchemaMapping;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NecesidadMaterialDto(
    Long id,
    String nombre,
    String descripcion,
    String motivo,
    @JsonProperty("subCategoria") SubcategoriaDto subcategoria,
    int cantidadSolicitada,
    int cantidadRecibida,
    int cantidadRestante,
    int cantidadEnCamino,
    int porcentajeCobertura,
    boolean esRecurrente,
    boolean esUrgente,
    @JsonProperty("fechaCreacion") LocalDate fecha,
    PeriodicidadNecesidad periodicidad,
    LocalDate fechaInicioPeriodo,
    LocalDate fechaFinPeriodo,
    LocalDate fechaProximoPeriodo,
    LocalDate fechaLimite,
    int periodosRenovados,
    boolean estaSatisfecha,
    boolean estaCerrada,
    Long entidadBeneficiariaId,
    String entidadBeneficiariaNombre,
    Integer posicion,
    Double puntaje,
    String detallePuntaje,
    Boolean enConsenso) {

  public NecesidadMaterialDto(
      Long id,
      String nombre,
      String descripcion,
      SubcategoriaDto subcategoria,
      int cantidadSolicitada,
      int cantidadRecibida,
      boolean esRecurrente,
      boolean esUrgente,
      LocalDate fecha) {
    this(
        id,
        nombre,
        descripcion,
        null,
        subcategoria,
        cantidadSolicitada,
        cantidadRecibida,
        Math.max(0, cantidadSolicitada - cantidadRecibida),
        0,
        cantidadSolicitada > 0
            ? (int) Math.min(100L, Math.round((cantidadRecibida * 100.0) / cantidadSolicitada))
            : 0,
        esRecurrente,
        esUrgente,
        fecha,
        null,
        null,
        null,
        null,
        null,
        0,
        cantidadSolicitada > 0 && cantidadRecibida >= cantidadSolicitada,
        !esRecurrente && cantidadSolicitada > 0 && cantidadRecibida >= cantidadSolicitada,
        null,
        null,
        null,
        null,
        null,
        null);
  }

  public NecesidadMaterialDto conCantidadEnCamino(int nuevoEnCamino) {
    return new NecesidadMaterialDto(
        id,
        nombre,
        descripcion,
        motivo,
        subcategoria,
        cantidadSolicitada,
        cantidadRecibida,
        cantidadRestante,
        Math.max(0, nuevoEnCamino),
        porcentajeCobertura,
        esRecurrente,
        esUrgente,
        fecha,
        periodicidad,
        fechaInicioPeriodo,
        fechaFinPeriodo,
        fechaProximoPeriodo,
        fechaLimite,
        periodosRenovados,
        estaSatisfecha,
        estaCerrada,
        entidadBeneficiariaId,
        entidadBeneficiariaNombre,
        posicion,
        puntaje,
        detallePuntaje,
        enConsenso);
  }

  @SchemaMapping(typeName = "NecesidadMaterial", field = "subCategoria")
  public SubcategoriaDto getSubCategoria() {
    return subcategoria;
  }

  @SchemaMapping(typeName = "NecesidadMaterial", field = "fechaCreacion")
  public LocalDate getFechaCreacion() {
    return fecha;
  }
}
