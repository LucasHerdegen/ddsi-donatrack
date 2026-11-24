package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "necesidad_material")
public class NecesidadMaterial {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", length = 120)
  private String nombre;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @Column(name = "motivo", columnDefinition = "TEXT")
  private String motivo;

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
  @Column(name = "periodicidad", length = 30)
  private PeriodicidadNecesidad periodicidad;

  @Column(name = "fecha_inicio_periodo")
  private LocalDate fechaInicioPeriodo;

  @Column(name = "fecha_fin_periodo")
  private LocalDate fechaFinPeriodo;

  @Column(name = "fecha_proximo_periodo")
  private LocalDate fechaProximoPeriodo;

  @Column(name = "fecha_limite")
  private LocalDate fechaLimite;

  @Column(name = "periodos_renovados", nullable = false)
  private int periodosRenovados;

  @Column(name = "fecha")
  private LocalDate fecha;

  @Column(name = "es_urgente")
  private boolean esUrgente;

  public boolean estaSatisfecha() {
    return this.cantidadSolicitada > 0 && this.cantidadRecibida >= this.cantidadSolicitada;
  }

  public boolean esSatisfecha() {
    return estaSatisfecha();
  }

  public boolean estaCerrada() {
    return !this.esRecurrente && estaSatisfecha();
  }

  public int getCantidadRestante() {
    return Math.max(0, this.cantidadSolicitada - this.cantidadRecibida);
  }

  public int cantidadRestante() {
    return getCantidadRestante();
  }

  public int getPorcentajeCobertura() {
    if (this.cantidadSolicitada <= 0) {
      return 0;
    }
    return (int) Math.min(
        100L,
        Math.round((this.cantidadRecibida * 100.0) / this.cantidadSolicitada));
  }

  public void inicializarPeriodicidad() {
    if (!this.esRecurrente) {
      this.periodicidad = null;
      this.fechaInicioPeriodo = null;
      this.fechaFinPeriodo = null;
      this.fechaProximoPeriodo = null;
      return;
    }
    if (this.periodicidad == null) {
      this.periodicidad = PeriodicidadNecesidad.SEMANAL;
    }
    LocalDate base = this.fechaInicioPeriodo != null
        ? this.fechaInicioPeriodo
        : (this.fecha != null ? this.fecha : LocalDate.now());
    this.fechaInicioPeriodo = base;
    if (this.fechaFinPeriodo == null) {
      this.fechaFinPeriodo = this.periodicidad.calcularFinPeriodo(base);
    }
    this.fechaProximoPeriodo = this.fechaFinPeriodo.plusDays(1);
  }

  public LocalDate getFechaProximoPeriodo() {
    if (!this.esRecurrente) {
      return null;
    }
    if (this.fechaFinPeriodo != null) {
      return this.fechaFinPeriodo.plusDays(1);
    }
    if (this.fechaProximoPeriodo != null) {
      return this.fechaProximoPeriodo;
    }
    PeriodicidadNecesidad efectiva =
        this.periodicidad != null ? this.periodicidad : PeriodicidadNecesidad.SEMANAL;
    LocalDate base = this.fecha != null ? this.fecha : LocalDate.now();
    return efectiva.calcularSiguienteFecha(base);
  }

  public boolean requiereRenovacion(LocalDate fechaReferencia) {
    if (!this.esRecurrente) {
      return false;
    }
    LocalDate hoy = fechaReferencia != null ? fechaReferencia : LocalDate.now();
    if (this.fechaFinPeriodo != null) {
      return hoy.isAfter(this.fechaFinPeriodo);
    }
    return this.fechaProximoPeriodo != null && !hoy.isBefore(this.fechaProximoPeriodo);
  }

  public boolean renovarSiCorresponde(LocalDate fechaReferencia) {
    if (!this.esRecurrente) {
      return false;
    }
    if (this.periodicidad == null) {
      this.periodicidad = PeriodicidadNecesidad.SEMANAL;
    }
    LocalDate hoy = fechaReferencia != null ? fechaReferencia : LocalDate.now();
    boolean renovada = false;

    if (this.fechaFinPeriodo == null) {
      if (this.fechaProximoPeriodo != null) {
        this.fechaFinPeriodo = this.fechaProximoPeriodo.minusDays(1);
        if (this.fechaInicioPeriodo == null) {
          this.fechaInicioPeriodo = this.fecha != null ? this.fecha : hoy;
        }
      } else {
        LocalDate base = this.fechaInicioPeriodo != null
            ? this.fechaInicioPeriodo
            : (this.fecha != null ? this.fecha : hoy);
        this.fechaInicioPeriodo = base;
        this.fechaFinPeriodo = this.periodicidad.calcularFinPeriodo(base);
      }
    }

    while (hoy.isAfter(this.fechaFinPeriodo)) {
      this.fechaInicioPeriodo = this.fechaFinPeriodo.plusDays(1);
      this.fechaFinPeriodo = this.periodicidad.calcularFinPeriodo(this.fechaInicioPeriodo);
      this.cantidadRecibida = 0;
      this.periodosRenovados++;
      renovada = true;
    }

    this.fechaProximoPeriodo = this.fechaFinPeriodo.plusDays(1);
    return renovada;
  }

  public boolean estaActivaParaMatchmaking(LocalDate fechaReferencia) {
    if (this.subcategoria == null || this.cantidadSolicitada <= 0) {
      return false;
    }
    if (this.esRecurrente) {
      if (requiereRenovacion(fechaReferencia)) {
        return true;
      }
      return !estaSatisfecha();
    }
    return !estaCerrada();
  }

  public int getCantidadRestanteDisponible(int cantidadComprometidaEnCurso) {
    return Math.max(0, getCantidadRestante() - Math.max(0, cantidadComprometidaEnCurso));
  }

  public void registrarEntregaConfirmada(DonacionSegmentada donacionSegmentada) {
    if (donacionSegmentada != null && donacionSegmentada.cantidad() > 0) {
      this.cantidadRecibida += donacionSegmentada.cantidad();
    }
  }

  public void asignarDonacion(DonacionSegmentada donacionSegmentada) {
    registrarEntregaConfirmada(donacionSegmentada);
  }

  public void revertirAsignacion(DonacionSegmentada donacionSegmentada) {
    if (donacionSegmentada != null) {
      this.cantidadRecibida = Math.max(0, this.cantidadRecibida - donacionSegmentada.cantidad());
    }
  }
}
