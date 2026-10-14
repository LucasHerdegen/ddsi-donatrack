package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import java.time.LocalDate;
import java.time.YearMonth;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.exceptions.DonacionNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.donatrack.servicioincentivos.domain.mision.Mision;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Entity
@Table(name = "donante")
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
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donante")
  private List<Insignia> insigniasObtenidas;
  @Getter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donante")
  private List<Donacion> historialDonaciones;
  @Column(name = "insignias_visibles")
  private boolean insigniasVisibles;
  @Column(name = "ultimo_mes_donacion")
  private LocalDate ultimoMesDonacion;
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donante")
  private List<Donacion> donaciones;

  public Donante(Long id, String nombre, CategoriaDonante categoria, List<Donacion> donaciones, LocalDate inicioRacha) {
    this.id = id;
    this.nombre = nombre;
    this.categoria = (categoria != null) ? new CategoriaDonante(categoria) : null;
    this.insigniasObtenidas = new ArrayList<>();
    this.insigniasVisibles = true;
    this.historialDonaciones = new ArrayList<>(donaciones);
    this.ultimoMesDonacion = null;
    this.donaciones = new ArrayList<>(donaciones);
    this.inicioRacha = inicioRacha;

  }

  public List<Donacion> getDonaciones() {
    return new ArrayList<>(this.donaciones != null ? this.donaciones : List.of());
  }

  public Mision nuevaDonacion(Donacion donacion) {
    this.historialDonaciones.add(donacion);
    if (this.donaciones != null && !this.donaciones.contains(donacion)) {
      this.donaciones.add(donacion);
    }

    if (donacion.getEstado() == EstadoDonacion.EN_DEPOSITO) {
      if (this.inicioRacha == null) {
        this.inicioRacha = donacion.getFecha();
      }
      this.ultimoMesDonacion = donacion.getFecha();
    }
    return this.categoria.nuevaDonacion(this, donacion);
  }

  public Mision donacionEntregada(Long donacionId, Long entidadBeneficiariaId) {
    Donacion donacion = this.historialDonaciones.stream()
        .filter(d -> Objects.equals(d.getId(), donacionId))
        .findFirst()
        .orElse(null);

    if (donacion == null) {
      return null;
    }
    donacion.setEstado(EstadoDonacion.ENTREGADA);
    donacion.setEntidadBeneficiariaId(entidadBeneficiariaId);

    if (this.donaciones != null) {
      for (Donacion d : this.donaciones) {
        if (Objects.equals(d.getId(), donacionId)) {
          d.setEstado(EstadoDonacion.ENTREGADA);
          d.setEntidadBeneficiariaId(entidadBeneficiariaId);
        }
      }
    }

    return this.categoria.nuevaDonacion(this, donacion);
  }

  public List<Donacion> getHistorialDonaciones() {
    return List.copyOf(historialDonaciones);
  }

  public void completarMision(Mision misionCompletada) {
    this.agregarInsignia(new Insignia(misionCompletada.getInsignia(), LocalDate.now()));
    if (this.donaciones != null) {
      this.donaciones.clear();
    }
    this.inicioRacha = null;
    this.ultimoMesDonacion = null;
  }

  public void setMisionActual(Mision nuevaMision) {
    if (this.categoria != null) {
      this.categoria.setMisionActual(nuevaMision);
    }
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

  public boolean donoMes(LocalDate fechaDonacion) {
    if (ultimoMesDonacion == null)
      return false;
    return YearMonth.from(ultimoMesDonacion).equals(YearMonth.from(fechaDonacion));
  }

  public void setCategoria(CategoriaDonante categoria) {
    this.categoria = (categoria != null) ? new CategoriaDonante(categoria) : null;
  }

  public CategoriaDonante getCategoria() {
    return (this.categoria != null) ? new CategoriaDonante(this.categoria) : null;
  }
}
