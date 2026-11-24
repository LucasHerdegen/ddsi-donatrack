package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Locale;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriaDto(
    Long id,
    String nombre,
    CategoriaDto categoria,
    String unidadMedida) {

  private static final Map<String, String> UNIDADES_SINGULAR = Map.ofEntries(
      Map.entry("unidades", "unidad"),
      Map.entry("paquetes", "paquete"),
      Map.entry("cajas", "caja"),
      Map.entry("bultos", "bulto"),
      Map.entry("docenas", "docena"),
      Map.entry("prendas", "prenda"),
      Map.entry("pares", "par"),
      Map.entry("kits", "kit"),
      Map.entry("botellas", "botella"),
      Map.entry("latas", "lata"),
      Map.entry("litros", "litro"),
      Map.entry("kilogramos", "kilogramo"),
      Map.entry("gramos", "gramo"),
      Map.entry("libros", "libro"),
      Map.entry("frazadas", "frazada"));

  public SubcategoriaDto(Long id, String nombre) {
    this(id, nombre, (CategoriaDto) null, "unidades");
  }

  public SubcategoriaDto(Long id, String nombre, CategoriaDto categoria) {
    this(id, nombre, categoria, "unidades");
  }

  public SubcategoriaDto(Long id, String nombre, Long categoriaId) {
    this(
        id,
        nombre,
        categoriaId != null ? new CategoriaDto(categoriaId, null) : null,
        "unidades");
  }

  public SubcategoriaDto(Long id, String nombre, Long categoriaId, String categoriaNombre) {
    this(id, nombre, categoriaId, categoriaNombre, "unidades");
  }

  public SubcategoriaDto(
      Long id,
      String nombre,
      Long categoriaId,
      String categoriaNombre,
      String unidadMedida) {
    this(
        id,
        nombre,
        (categoriaId != null || categoriaNombre != null)
            ? new CategoriaDto(categoriaId, categoriaNombre)
            : null,
        unidadMedida);
  }

  public Long categoriaId() {
    return categoria != null ? categoria.id() : null;
  }

  public String categoriaNombre() {
    return categoria != null ? categoria.nombre() : null;
  }

  public String unidadMedidaSegura() {
    return (unidadMedida != null && !unidadMedida.isBlank()) ? unidadMedida : "unidades";
  }

  public String unidadMedidaPara(int cantidad) {
    String base = unidadMedidaSegura().trim();
    if (cantidad != 1) {
      return base;
    }
    String singular = UNIDADES_SINGULAR.get(base.toLowerCase(Locale.ROOT));
    if (singular == null) {
      return base;
    }
    if (Character.isUpperCase(base.charAt(0))) {
      return Character.toUpperCase(singular.charAt(0)) + singular.substring(1);
    }
    return singular;
  }
}
