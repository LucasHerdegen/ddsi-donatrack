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
    NecesidadMaterialDto.NecesidadMaterialDtoBuilder builder = NecesidadMaterialDto.builder().id(necesidad.getId());

    builder.descripcion(necesidad.getDescripcion())
        .subcategoria(mapSubcategoria(necesidad.getSubcategoria()))
        .esUrgente(necesidad.isEsUrgente())
        .esRecurrente(necesidad.isEsRecurrente());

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
