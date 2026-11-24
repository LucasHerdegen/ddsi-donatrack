package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Entity
@Table(name = "donante_incentivo")
public class Donante {
  @Id
  private Long id;
  @Column(name = "nombre", length = 50)
  private String nombre;
  @Setter
  @Column(name = "comienzo_racha")
  private LocalDate inicioRacha;

  @ManyToOne
  @JoinColumn(name = "id_categoria")
  private CategoriaDonante categoria;
  @Getter(AccessLevel.NONE)
  @ManyToOne
  @JoinColumn(name = "id_mision_actual")
  private Mision misionActual;
  @Getter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donante")
  private List<Insignia> insigniasObtenidas = new ArrayList<>();
  @Getter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donante")
  private List<Donacion> historialDonaciones = new ArrayList<>();
  @Column(name = "insignias_visibles")
  private boolean insigniasVisibles;
  @Column(name = "ultimo_mes_donacion")
  private LocalDate ultimoMesDonacion;

  public Donante(Long id, String nombre, CategoriaDonante categoria, Mision misionActual) {
    this.id = id;
    this.nombre = nombre;
    this.categoria = (categoria != null) ? new CategoriaDonante(categoria) : null;
    this.misionActual = (misionActual != null) ? new Mision(misionActual) : null;
    this.insigniasVisibles = true;
  }

  public List<Donacion> getDonaciones() {
    return this.historialDonaciones.stream()
        .filter(Donacion::isEnMisionActual)
        .toList();
  }

  public boolean tieneDonacion(Long donacionId) {
    return this.historialDonaciones.stream().anyMatch(d -> Objects.equals(d.getId(), donacionId));
  }

  public Mision nuevaDonacion(Donacion donacion) {
    if (this.tieneDonacion(donacion.getId())) {
      return null;
    }
    this.historialDonaciones.add(donacion);

    if (donacion.getEstado() == EstadoDonacion.EN_DEPOSITO) {
      actualizarRachaConFecha(donacion.getFecha());
    }
    return this.misionCumplidaCon(donacion);
  }

  public Mision donacionEntregada(Long donacionId, Long entidadBeneficiariaId) {
    Donacion donacion = this.historialDonaciones.stream()
        .filter(d -> Objects.equals(d.getId(), donacionId))
        .findFirst()
        .orElse(null);

    if (donacion == null || donacion.getEstado() == EstadoDonacion.ENTREGADA) {
      return null;
    }
    donacion.setEstado(EstadoDonacion.ENTREGADA);
    donacion.setEnMisionActual(true);
    if (entidadBeneficiariaId != null) {
      donacion.setEntidadBeneficiariaId(entidadBeneficiariaId);
    }
    actualizarRachaConFecha(donacion.getFecha());
    return this.misionCumplidaCon(donacion);
  }

  public boolean donacionFallida(Long donacionId) {
    Donacion donacion = this.historialDonaciones.stream()
        .filter(d -> Objects.equals(d.getId(), donacionId))
        .findFirst()
        .orElse(null);

    if (donacion == null || donacion.getEstado() == EstadoDonacion.ENTREGADA) {
      return false;
    }
    donacion.setEstado(EstadoDonacion.FALLIDA);
    donacion.setEnMisionActual(false);
    return true;
  }

  private void actualizarRachaConFecha(LocalDate fecha) {
    if (fecha == null) {
      return;
    }
    YearMonth mesNuevo = YearMonth.from(fecha);
    if (this.inicioRacha == null || this.ultimoMesDonacion == null) {
      this.inicioRacha = fecha;
      this.ultimoMesDonacion = fecha;
      return;
    }
    YearMonth mesUltimo = YearMonth.from(this.ultimoMesDonacion);
    if (mesNuevo.isAfter(mesUltimo.plusMonths(1))) {
      this.inicioRacha = fecha;
      this.ultimoMesDonacion = fecha;
    } else if (mesNuevo.isAfter(mesUltimo)) {
      this.ultimoMesDonacion = fecha;
    } else if (fecha.isBefore(this.inicioRacha)
        && !YearMonth.from(this.inicioRacha).isAfter(mesNuevo.plusMonths(1))) {
      this.inicioRacha = fecha;
    }
  }

  public void asignarEntidadBeneficiaria(Long donacionId, Long entidadBeneficiariaId) {
    this.historialDonaciones.stream()
        .filter(d -> Objects.equals(d.getId(), donacionId))
        .forEach(d -> d.setEntidadBeneficiariaId(entidadBeneficiariaId));
  }

  public void registrarDonacionAsignadaSiFalta(Donacion donacion) {
    if (donacion == null || donacion.getId() == null) {
      return;
    }
    if (this.tieneDonacion(donacion.getId())) {
      this.asignarEntidadBeneficiaria(donacion.getId(), donacion.getEntidadBeneficiariaId());
      return;
    }
    this.historialDonaciones.add(donacion);
  }

  private Mision misionCumplidaCon(Donacion donacion) {
    if (this.misionActual != null && this.misionActual.estaCompletada(this, donacion)) {
      return new Mision(this.misionActual);
    }
    return null;
  }

  public List<Donacion> getHistorialDonaciones() {
    return List.copyOf(historialDonaciones);
  }

  public Insignia completarMision(Mision misionCompletada) {
    Insignia otorgada = new Insignia(misionCompletada.getInsignia(), LocalDate.now());
    this.agregarInsignia(otorgada);
    this.historialDonaciones.forEach(d -> d.setEnMisionActual(false));
    if (misionCompletada.getTipoMision() instanceof Racha) {
      this.inicioRacha = null;
      this.ultimoMesDonacion = null;
    }
    return otorgada;
  }

  public Mision getMisionActual() {
    return (this.misionActual != null) ? new Mision(this.misionActual) : null;
  }

  public void setMisionActual(Mision nuevaMision) {
    this.misionActual = (nuevaMision != null) ? new Mision(nuevaMision) : null;
  }

  public int cantidadMisionesCompletadasEn(int anio, int mes) {
    return (int) this.insigniasObtenidas.stream()
        .filter(i -> i.getFecha() != null
            && i.getFecha().getYear() == anio
            && i.getFecha().getMonthValue() == mes)
        .count();
  }

  public List<Insignia> getInsigniasObtenidas() {
    return List.copyOf(insigniasObtenidas);
  }

  public void agregarInsignia(Insignia insignia) {
    this.insigniasObtenidas.add(insignia);
  }

  public void actualizarVisibilidadInsignias(boolean visible) {
    this.insigniasVisibles = visible;
  }

  public void actualizarNombre(String nuevoNombre) {
    if (nuevoNombre != null && !nuevoNombre.isBlank()) {
      this.nombre = nuevoNombre.trim();
    }
  }

  public boolean donoMes(LocalDate fechaDonacion) {
    if (ultimoMesDonacion == null) {
      return false;
    }
    return YearMonth.from(ultimoMesDonacion).equals(YearMonth.from(fechaDonacion));
  }

  public void setCategoria(CategoriaDonante categoria) {
    this.categoria = (categoria != null) ? new CategoriaDonante(categoria) : null;
  }

  public CategoriaDonante getCategoria() {
    return (this.categoria != null) ? new CategoriaDonante(this.categoria) : null;
  }
}
