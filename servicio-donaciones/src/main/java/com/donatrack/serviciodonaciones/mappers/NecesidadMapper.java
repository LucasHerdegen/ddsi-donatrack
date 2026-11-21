package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Categoria;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import org.springframework.stereotype.Component;

@Component
public class NecesidadMapper {

  public NecesidadMaterialDto necesidadToNecesidadDto(NecesidadMaterial necesidad)
  {
    if (necesidad == null) return null;

    NecesidadMaterialDto.NecesidadMaterialDtoBuilder builder = NecesidadMaterialDto.builder().id(necesidad.getId());

    String desc = necesidad.getDescripcion();
    String nombre = necesidad.getNombre();
    if (nombre == null || nombre.isBlank()) {
      nombre = desc;
    }
    String periodicidad = null;
    java.time.LocalDate fechaProximoPeriodo = necesidad.getFechaProximoPeriodo();
    if (necesidad.isEsRecurrente()) {
      var per = necesidad.getPeriodicidad() != null
          ? necesidad.getPeriodicidad()
          : com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad.SEMANAL;
      periodicidad = per.name();
      if (fechaProximoPeriodo == null) {
        fechaProximoPeriodo = per.calcularSiguienteFecha(necesidad.getFecha());
      }
    }

    builder.descripcion(desc)
        .nombre(nombre)
        .subcategoria(mapSubcategoria(necesidad.getSubcategoria()))
        .cantidadSolicitada(necesidad.getCantidadSolicitada())
        .cantidadRecibida(necesidad.getCantidadRecibida())
        .esUrgente(necesidad.isEsUrgente())
        .esRecurrente(necesidad.isEsRecurrente())
        .fecha(necesidad.getFecha())
        .periodicidad(periodicidad)
        .fechaProximoPeriodo(fechaProximoPeriodo);

    return builder.build();
  }

  public SubcategoriaDto mapSubcategoria(Subcategoria subcategoria)
  {
    if (subcategoria == null) return null;
    return new SubcategoriaDto(subcategoria.getId(), subcategoria.getNombre(), mapCategoria(subcategoria.getCategoria()));
  }

  public CategoriaDto mapCategoria(Categoria categoria)
  {
    if (categoria == null) return null;
    return new CategoriaDto(categoria.getId(), categoria.getNombre());
  }
}
