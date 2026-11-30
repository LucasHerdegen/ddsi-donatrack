package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionesAsignadasDto(
        Long id,
        String descripcion,
        String estado,
        LocalDate fechaIngreso,
        int cantidadItems,
        String justificacion
) {

  public DonacionesAsignadasDto(
      Long id,
      String descripcion,
      String estado,
      LocalDate fechaIngreso,
      int cantidadItems) {
    this(id, descripcion, estado, fechaIngreso, cantidadItems, null);
  }

  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

  public String fechaIngresoFormateada() {
    return fechaIngreso != null ? fechaIngreso.format(FORMATO_FECHA) : "-";
  }
}
