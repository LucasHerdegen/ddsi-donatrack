package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
public class DonacionSegmentada {
  private final LocalDate fechaIngreso;
  private final Donante donante;
  private final String descripcion;
  @Getter(AccessLevel.NONE)
  private final List<Bien> bienes;
  private final Subcategoria subcategoria;
  @Setter
  private String justificacion;
  private int estado; // TODO: EL ENCARGADO CAMBIAR A INTERFAZ ESTADO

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
                            List<Bien> bienes, Subcategoria subcategoria) {
    this.fechaIngreso = fechaIngreso;
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
  }

  /**
   * Devuelve una vista inmodificable de la lista de bienes para evitar
   * la exposición de la representación interna.
   *
   * @return lista de bienes.
   */
  public List<Bien> getBienes() {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }

  /**
   * Calcula la cantidad total de bienes incluidos en la donación.
   *
   * @return la suma de las cantidades de todos los bienes.
   */
  public int cantidad() {
    return bienes != null ? bienes.stream().mapToInt(Bien::getCantidad).sum() : 0;
  }

  public void pasarSiguienteEstado() {
    //TODO
  }
}
