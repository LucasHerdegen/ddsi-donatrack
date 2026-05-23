package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NecesidadMaterialDto(Long id, String descripcion, SubcategoriaDto subcategoria, int cantidadRecibida, boolean esRecurrente, boolean esUrgente) {
}
