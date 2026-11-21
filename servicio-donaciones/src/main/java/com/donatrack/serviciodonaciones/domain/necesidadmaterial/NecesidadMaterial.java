package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "necesidad_material")
public class NecesidadMaterial
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(120)")
  private String nombre;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_subcategoria")
  private Subcategoria subcategoria;

  @Column(name = "cantidad_requerida")
  private int cantidadSolicitada;

  @Column(name = "cantidad_recibida")
  private int cantidadRecibida;

  @Column(name = "es_recurrente")
  private boolean esRecurrente;

  @Enumerated(EnumType.STRING)
  @Column(name = "periodicidad", length = 20)
  private PeriodicidadNecesidad periodicidad;

  @Column(name = "fecha_proximo_periodo")
  private LocalDate fechaProximoPeriodo;

  @Column(name = "fecha")
  private LocalDate fecha;

  @Column(name = "es_urgente")
  private boolean esUrgente;

  public boolean esSatisfecha()
  {
    return cantidadSolicitada > 0 && cantidadRecibida >= cantidadSolicitada;
  }

  public int cantidadRestante()
  {
    return Math.max(0, cantidadSolicitada - cantidadRecibida);
  }

  public void inicializarPeriodicidad()
  {
    if (!esRecurrente) {
      this.periodicidad = null;
      this.fechaProximoPeriodo = null;
      return;
    }
    if (this.periodicidad == null) {
      this.periodicidad = PeriodicidadNecesidad.SEMANAL;
    }
    if (this.fechaProximoPeriodo == null) {
      LocalDate base = this.fecha != null ? this.fecha : LocalDate.now();
      this.fechaProximoPeriodo = this.periodicidad.calcularSiguienteFecha(base);
    }
  }

  public boolean renovarSiCorresponde(LocalDate hoy)
  {
    if (!esRecurrente || hoy == null) {
      return false;
    }
    if (this.periodicidad == null) {
      this.periodicidad = PeriodicidadNecesidad.SEMANAL;
    }
    if (this.fechaProximoPeriodo == null) {
      LocalDate base = this.fecha != null ? this.fecha : hoy;
      this.fechaProximoPeriodo = this.periodicidad.calcularSiguienteFecha(base);
    }
    if (hoy.isBefore(this.fechaProximoPeriodo)) {
      return false;
    }
    this.cantidadRecibida = 0;
    while (!this.fechaProximoPeriodo.isAfter(hoy)) {
      this.fechaProximoPeriodo = this.periodicidad.calcularSiguienteFecha(this.fechaProximoPeriodo);
    }
    return true;
  }

  public void asignarDonacion(DonacionSegmentada donacionSegmentada)
  {
    if (donacionSegmentada != null)
    {
      this.cantidadRecibida += donacionSegmentada.cantidad();
    }
  }
}