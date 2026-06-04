package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.EnDeposito;
import com.donatrack.serviciodonaciones.domain.states.EstadoDonacion;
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
  private final LocalDate fechaIngreso;
  @Getter(AccessLevel.NONE)
  private final Donante donante;
  private final String descripcion;

  @Setter
  private Long id;

  private final Subcategoria subcategoria;

  @Getter(AccessLevel.NONE)
  private final List<Bien> bienes;

  @Setter
  private String justificacion;

  @Getter(AccessLevel.NONE)
  private EstadoDonacion estado;

  @Setter
  private EntidadBeneficiaria entidadBeneficiaria;

  @Getter(AccessLevel.NONE)
  private final List<RegistroEstado> historialEstados = new ArrayList<>();

  public List<RegistroEstado> getHistorialEstados()
  {
    return Collections.unmodifiableList(historialEstados);
  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "El donante es una entidad de dominio y su exposición es necesaria."
  )
  public Donante getDonante()
  {
    return donante;
  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Si."
  )
  public EntidadBeneficiaria getEntidadBeneficiaria()
  {
    return entidadBeneficiaria;
  }

  /**
   * Constructor de la clase Donacion.
   * Realiza una copia defensiva de la lista de bienes para evitar
   * la exposición de la representación interna.
   *
   * @param fechaIngreso fecha en que ingresa la donación.
   * @param donante      donante que realiza la donación.
   * @param descripcion  descripción de la donación.
   * @param bienes       lista de bienes incluidos.
   * @param subcategoria subcategoría de los bienes.
   */
  public DonacionSegmentada(LocalDate fechaIngreso, Donante donante, String descripcion,
                            List<Bien> bienes, Subcategoria subcategoria)
  {
    this.fechaIngreso = fechaIngreso;
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
    this.estado = new EnDeposito();
    this.entidadBeneficiaria = null;
    this.historialEstados.add(new RegistroEstado(this.estado.getNombre(), LocalDateTime.now()));
  }

  public DonacionSegmentada(LocalDate fechaIngreso, Donante donante, String descripcion,
                            List<Bien> bienes, Subcategoria subcategoria, Long id)
  {
    this.fechaIngreso = fechaIngreso;
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
    this.estado = new EnDeposito();
    this.id = id;
    this.entidadBeneficiaria = null;
    this.historialEstados.add(new RegistroEstado(this.estado.getNombre(), LocalDateTime.now()));
  }

  /**
   * Devuelve una vista inmodificable de la lista de bienes para evitar
   * la exposición de la representación interna.
   *
   * @return lista de bienes.
   */
  public List<Bien> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }

  /**
   * Calcula la cantidad total de bienes incluidos en la donación.
   *
   * @return la suma de las cantidades de todos los bienes.
   */
  public int cantidad()
  {
    return bienes != null ? bienes.stream().mapToInt(Bien::getCantidad).sum() : 0;
  }

  public void asignar(EntidadBeneficiaria entidadBeneficiaria)
  {
    this.estado.asignar(this, entidadBeneficiaria);
  }

  public void marcarVencida()
  {
    this.estado.marcarVencida(this);
  }

  public void preparar()
  {
    this.estado.preparar(this);
  }

  public void despachar()
  {
    this.estado.despachar(this);
  }

  public void entregar()
  {
    this.estado.entregar(this);
  }

  public void registrarFalla(String justificacion)
  {
    this.estado.registrarFalla(this, justificacion);
  }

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
    this.historialEstados.add(new RegistroEstado(this.estado.getNombre(), LocalDateTime.now()));
  }
}
