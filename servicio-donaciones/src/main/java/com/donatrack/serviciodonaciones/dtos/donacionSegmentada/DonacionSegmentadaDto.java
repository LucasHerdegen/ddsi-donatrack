package com.donatrack.serviciodonaciones.dtos.donacionSegmentada;

import com.donatrack.serviciodonaciones.dtos.bienes.BienDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class DonacionSegmentadaDto
{
  private final LocalDate fechaIngreso;
  private final DonanteDto donante;
  private final String descripcion;
  private final Long id;
  private final SubcategoriaDto subcategoria;

  @Getter(AccessLevel.NONE)
  private final List<BienDto> bienes;

  private final String justificacion;
  private final String estado;

  public DonacionSegmentadaDto(LocalDate fechaIngreso, DonanteDto donante, String descripcion,
                            List<BienDto> bienes, SubcategoriaDto subcategoria, Long id, String estado, String justificacion)
  {
    this.fechaIngreso = fechaIngreso;
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = justificacion;
    this.estado = estado;
    this.id = id;
  }

  public List<BienDto> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}
