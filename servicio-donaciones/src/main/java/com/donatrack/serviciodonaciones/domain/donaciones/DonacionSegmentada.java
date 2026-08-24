package com.donatrack.serviciodonaciones.domain.donaciones;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.EstadoDonacion;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Representa una donación en el sistema de donaciones.
 * Una donación está compuesta por una fecha de ingreso, un donante que la realiza,
 * una descripción opcional, una lista de bienes donados, y una subcategoría que
 * agrupa a los bienes en una clasificación específica.
 */
@Getter
public class DonacionSegmentada
{
  @Setter
  private Long id;

  private final LocalDate fechaIngreso;

  @Getter(AccessLevel.NONE)
  private EstadoDonacion estado;

  @Getter(AccessLevel.NONE)
  private final List<Bien> bienes;

  private final Subcategoria subcategoria;

  @Setter
  private EntidadBeneficiaria entidadBeneficiaria;

  @Setter
  private String justificacion;

  @Getter(AccessLevel.NONE)
  private final List<RegistroEstado> historialEstados = new ArrayList<>();

  public List<RegistroEstado> getHistorialEstados()
  {
    return Collections.unmodifiableList(historialEstados);
  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Si."
  )
  public EntidadBeneficiaria getEntidadBeneficiaria()
  {
    return entidadBeneficiaria;
  }

  // TODO CHEQUEAR
  public DonacionSegmentada(LocalDate fechaIngreso, List<Bien> bienes, Subcategoria subcategoria)
  {
    this.fechaIngreso = fechaIngreso;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
    this.estado = EstadosDonacion.getEstado(TipoEstadoDonacion.EN_DEPOSITO);
    this.entidadBeneficiaria = null;
    this.historialEstados.add(new RegistroEstado(this.estado.getTipoEstadoDonacion(), LocalDateTime.now()));
  }

  public DonacionSegmentada(LocalDate fechaIngreso, List<Bien> bienes, Subcategoria subcategoria, Long id)
  {
    this.fechaIngreso = fechaIngreso;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
    this.estado = EstadosDonacion.getEstado(TipoEstadoDonacion.EN_DEPOSITO);
    this.id = id;
    this.entidadBeneficiaria = null;
    this.historialEstados.add(new RegistroEstado(this.estado.getTipoEstadoDonacion(), LocalDateTime.now()));
  }

  public List<Bien> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }

  public int cantidad()
  {
    return bienes != null ? bienes.stream().mapToInt(Bien::getCantidad).sum() : 0;
  }

//  public void asignar(EntidadBeneficiaria entidadBeneficiaria)
//  {
//    this.estado.asignar(this, entidadBeneficiaria);
//  }
//
//  public void marcarVencida()
//  {
//    this.estado.marcarVencida(this);
//  }
//
//  public void preparar()
//  {
//    this.estado.preparar(this);
//  }
//
//  public void despachar()
//  {
//    this.estado.despachar(this);
//  }
//
//  public void entregar()
//  {
//    this.estado.entregar(this);
//  }
//
//  public void registrarFalla(String justificacion)
//  {
//    this.estado.registrarFalla(this, justificacion);
//  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Aplicación del patrón State. La exposición de la referencia directa es necesaria para la lógica del patrón."
  )
  public EstadoDonacion getEstado()
  {
    return estado;
  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Aplicación del patrón State. La asignación de la referencia directa es necesaria y controlada."
  )

  public void setEstado(EstadoDonacion estado)
  {
    this.estado = estado;
    this.historialEstados.add(new RegistroEstado(this.estado.getTipoEstadoDonacion(), LocalDateTime.now()));
  }

  public void pasarEstado(TipoEstadoDonacion tipoEstado)
  {
    this.estado.pasarEstado(this, tipoEstado);
  }
}
