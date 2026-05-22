package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;

public record NecesidadMaterialDto(Long descripcion, SubcategoriaDto subcategoria, int cantidadRecibida, boolean esRecurrente, boolean esUrgente) {
}
