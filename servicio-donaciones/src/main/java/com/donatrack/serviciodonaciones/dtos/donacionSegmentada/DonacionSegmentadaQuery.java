package com.donatrack.serviciodonaciones.dtos.donacionSegmentada;

import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import lombok.Data;

import java.util.List;

@Data
public class DonacionSegmentadaQuery
{
  private Integer page = 1;
  private Integer size = 10;
  private TipoEstadoDonacion estado;
  private Integer anio;
  private Integer mes;
  private Long donanteId;
  private Long categoriaId;
  private List<Long> subcategoriaIds;
}
