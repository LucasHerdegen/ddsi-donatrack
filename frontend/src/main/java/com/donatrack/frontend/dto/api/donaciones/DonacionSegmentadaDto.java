package com.donatrack.frontend.dto.api.donaciones;

import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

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
    this(
        id,
        descripcion,
        estado,
        fotos,
        bienes,
        entidadBeneficiaria,
        historialEstados,
        cantidadItems,
        fechaIngreso,
        subcategoria,
        null);
  }

  public LocalDate getFechaVencimientoProxima() {
    return bienes().stream()
        .map(BienDto::fechaVencimiento)
        .filter(Objects::nonNull)
        .min(LocalDate::compareTo)
        .orElse(null);
  }

  public String getCondicionBienes() {
    if (bienes() == null || bienes().isEmpty()) {
      return null;
    }
    boolean hayNuevos = bienes().stream().anyMatch(b -> Boolean.TRUE.equals(b.esNuevo()));
    boolean hayUsados = bienes().stream().anyMatch(b -> !Boolean.TRUE.equals(b.esNuevo()));
    if (hayNuevos && !hayUsados) {
      return "Nuevo";
    }
    if (hayUsados && !hayNuevos) {
      return "Usado";
    }
    return "Mixto";
  }

  public String getPrimeraFoto() {
    return fotos().stream()
        .filter(f -> f != null && !f.isBlank())
        .findFirst()
        .orElseGet(() -> bienes().stream()
            .map(BienDto::foto)
            .filter(f -> f != null && !f.isBlank())
            .findFirst()
            .orElse(null));
  }
}
