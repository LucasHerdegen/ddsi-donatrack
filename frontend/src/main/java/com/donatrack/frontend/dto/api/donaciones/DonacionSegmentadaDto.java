package com.donatrack.frontend.dto.api.donaciones;

import java.util.List;

public record DonacionSegmentadaDto(
    Long id,
    String descripcion,
    String estado,
    List<String> fotos,
    List<BienDto> bienes,
    EntidadBeneficiariaDto entidadBeneficiaria,
    List<RegistroEstadoDto> historialEstados
) {
  public DonacionSegmentadaDto {
    fotos = List.copyOf(fotos == null ? List.of() : fotos);
    bienes = List.copyOf(bienes == null ? List.of() : bienes);
    historialEstados = List.copyOf(historialEstados == null ? List.of() : historialEstados);
  }
}
