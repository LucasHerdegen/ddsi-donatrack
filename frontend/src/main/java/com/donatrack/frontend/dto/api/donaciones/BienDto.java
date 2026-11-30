package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BienDto(
    String descripcion,
    String foto,
    LocalDate fechaVencimiento,
    Integer cantidad,
    String magnitud,
    Boolean perecedero,
    Boolean esNuevo
) {
  private static final Map<String, String> MAGNITUDES_SINGULAR = Map.ofEntries(
      Map.entry("unidades", "unidad"),
      Map.entry("paquetes", "paquete"),
      Map.entry("cajas", "caja"),
      Map.entry("bultos", "bulto"),
      Map.entry("docenas", "docena"),
      Map.entry("prendas", "prenda"),
      Map.entry("pares", "par"),
      Map.entry("kits", "kit"),
      Map.entry("kilogramos (kg)", "kilogramo (Kg)"),
      Map.entry("gramos (g)", "gramo (g)"),
      Map.entry("toneladas (t)", "tonelada (t)"),
      Map.entry("litros (l)", "litro (L)"),
      Map.entry("mililitros (ml)", "mililitro (ml)"),
      Map.entry("metros cúbicos (m³)", "metro cúbico (m³)"),
      Map.entry("centímetros cúbicos (cm³)", "centímetro cúbico (cm³)"));

  public BienDto(String descripcion, String foto, LocalDate fechaVencimiento) {
    this(descripcion, foto, fechaVencimiento, null, null, null, null);
  }

  public String cantidadFormateada() {
    if (cantidad == null) {
      return "";
    }
    if (magnitud == null || magnitud.isBlank()) {
      return cantidad + (cantidad == 1 ? " unidad" : " u.");
    }
    String limpia = magnitud.trim();
    if (cantidad != 1) {
      return cantidad + " " + limpia;
    }
    String singular = MAGNITUDES_SINGULAR.get(limpia.toLowerCase(Locale.ROOT));
    if (singular == null) {
      return cantidad + " " + limpia;
    }
    if (Character.isUpperCase(limpia.charAt(0))) {
      singular = Character.toUpperCase(singular.charAt(0)) + singular.substring(1);
    }
    return cantidad + " " + singular;
  }
}
