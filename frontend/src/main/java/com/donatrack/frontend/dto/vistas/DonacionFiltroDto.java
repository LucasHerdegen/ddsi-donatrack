package com.donatrack.frontend.dto.vistas;

import com.donatrack.frontend.dto.api.donaciones.BienDto;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.RegistroEstadoDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionFiltroDto(
    Long id,
    EstadoDto estado,
    UbicacionCamionDto camion,
    String descripcion,
    LocalDate fechaIngreso,
    int cantidadItems,
    SubcategoriaDto subcategoria,
    EntidadBeneficiariaDto entidadBeneficiaria,
    List<BienDto> bienes,
    List<RegistroEstadoDto> historialEstados,
    List<String> fotos,
    String justificacion
) {
  public DonacionFiltroDto {
    bienes = List.copyOf(bienes == null ? List.of() : bienes);
    historialEstados = List.copyOf(historialEstados == null ? List.of() : historialEstados);
    fotos = List.copyOf(fotos == null ? List.of() : fotos);
  }

  public DonacionFiltroDto(Long id, EstadoDto estado, UbicacionCamionDto camion) {
    this(id, estado, camion, null, null, 0, null, null, List.of(), List.of(), List.of(), null);
  }
}
