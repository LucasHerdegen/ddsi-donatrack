package com.donatrack.frontend.dto.api.donaciones;

import java.util.List;
import java.util.Objects;
import java.time.LocalDate;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionSegmentadaDto(
    Long id,
    String descripcion,
    String estado,
    List<String> fotos,
    List<BienDto> bienes,
    EntidadBeneficiariaDto entidadBeneficiaria,
    List<RegistroEstadoDto> historialEstados,
    int cantidadItems,
    LocalDate fechaIngreso,
    SubcategoriaDto subcategoria,
    String justificacion
) {
  public DonacionSegmentadaDto {
    fotos = List.copyOf(fotos == null ? List.of() : fotos);
    bienes = List.copyOf(bienes == null ? List.of() : bienes);
    historialEstados = List.copyOf(historialEstados == null ? List.of() : historialEstados);
  }

  public DonacionSegmentadaDto(
      Long id,
      String descripcion,
      String estado,
      List<String> fotos,
      List<BienDto> bienes,
      EntidadBeneficiariaDto entidadBeneficiaria,
      List<RegistroEstadoDto> historialEstados,
      int cantidadItems,
      LocalDate fechaIngreso,
      SubcategoriaDto subcategoria
  ) {
    this(id, descripcion, estado, fotos, bienes, entidadBeneficiaria, historialEstados, cantidadItems, fechaIngreso, subcategoria, null);
  }

  public LocalDate getFechaVencimientoProxima() {
    return bienes().stream()
        .map(BienDto::fechaVencimiento)
        .filter(Objects::nonNull)
        .min(LocalDate::compareTo)
        .orElse(null);
  }
}
