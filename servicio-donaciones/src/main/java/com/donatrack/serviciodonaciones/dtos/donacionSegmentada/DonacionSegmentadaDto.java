package com.donatrack.serviciodonaciones.dtos.donacionSegmentada;

import com.donatrack.serviciodonaciones.dtos.bienes.BienDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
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
  private final EntidadBeneficiariaDto entidadBeneficiaria;
  private final int cantidadItems;

  @Getter(AccessLevel.NONE)
  private final List<BienDto> bienes;

  private final String justificacion;
  private final String estado;
  @Getter(AccessLevel.NONE)
  private final List<RegistroEstadoDto> historialEstados;

  @Getter(AccessLevel.NONE)
  private final List<String> fotos;

  public DonacionSegmentadaDto(LocalDate fechaIngreso, DonanteDto donante, String descripcion,
                               List<BienDto> bienes, SubcategoriaDto subcategoria,
                               EntidadBeneficiariaDto entidadBeneficiaria, int cantidadItems, Long id, String estado,
                               String justificacion,
                               List<RegistroEstadoDto> historialEstados, List<String> fotos)
  {
    this.fechaIngreso = fechaIngreso;
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.entidadBeneficiaria = entidadBeneficiaria;
    this.cantidadItems = cantidadItems;
    this.justificacion = justificacion;
    this.estado = estado;
    this.id = id;
    this.historialEstados = historialEstados != null ? new ArrayList<>(historialEstados) : new ArrayList<>();
    this.fotos = fotos != null ? new ArrayList<>(fotos) : new ArrayList<>();
  }

  public List<BienDto> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }

  public List<RegistroEstadoDto> getHistorialEstados()
  {
    return Collections.unmodifiableList(historialEstados);
  }

  public List<String> getFotos()
  {
    return Collections.unmodifiableList(fotos);
  }
}
