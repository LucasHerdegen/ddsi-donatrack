package com.donatrack.frontend.dto.api.donaciones;

import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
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

  public boolean esEnDeposito() {
    return estado != null && "EN_DEPOSITO".equalsIgnoreCase(estado.trim());
  }

  public String estadoLegible() {
    if (estado == null || estado.isBlank()) {
      return "Sin estado";
    }
    return switch (estado.trim().toUpperCase(Locale.ROOT)) {
      case "EN_DEPOSITO" -> "En depósito";
      case "ASIGNACION_REALIZADA" -> "Asignación realizada";
      case "LISTA_PARA_ENTREGAR" -> "Lista para entregar";
      case "EN_TRASLADO" -> "En traslado";
      case "ENTREGADA" -> "Entregada";
      case "VENCIDA" -> "Vencida";
      case "ENTREGA_FALLIDA" -> "Entrega fallida";
      default -> estado;
    };
  }

  public String estadoBadgeClases() {
    if (estado == null || estado.isBlank()) {
      return "bg-slate-100 text-slate-700 border border-slate-200";
    }
    return switch (estado.trim().toUpperCase(Locale.ROOT)) {
      case "ENTREGADA" -> "bg-emerald-100 text-emerald-800 border border-emerald-200";
      case "EN_TRASLADO" -> "bg-blue-100 text-blue-800 border border-blue-200";
      case "ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR" ->
          "bg-indigo-100 text-indigo-800 border border-indigo-200";
      case "EN_DEPOSITO" -> "bg-amber-100 text-amber-800 border border-amber-200";
      case "VENCIDA", "ENTREGA_FALLIDA" -> "bg-rose-100 text-rose-800 border border-rose-200";
      default -> "bg-slate-100 text-slate-700 border border-slate-200";
    };
  }
}
