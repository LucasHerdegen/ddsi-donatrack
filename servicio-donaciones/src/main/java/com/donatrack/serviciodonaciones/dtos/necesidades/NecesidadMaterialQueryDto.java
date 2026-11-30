package com.donatrack.serviciodonaciones.dtos.necesidades;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NecesidadMaterialQueryDto {
    private Integer page;
    private Integer size;
    private Long id;
    private String descripcion;
    private Long subcategoriaId;
    private String subcategoriaNombre;
    private Integer cantidadSolicitada;
    private Integer cantidadRecibida;
    private Boolean esUrgente;
    private Boolean esRecurrente;
}
