package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import java.time.LocalDate;
import java.time.YearMonth;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import java.util.ArrayList;
import java.util.List;
import com.donatrack.servicioincentivos.domain.mision.Mision;

import lombok.Getter;
import lombok.AccessLevel;
import lombok.Setter;

@Getter
public class Donante {
  private final Long id;
  private final String nombre;
  @Setter
  private int mesesEnRacha;
  private LocalDate inicioRacha ;
  @Getter(AccessLevel.NONE)
  private final List<Mision> misionesCompletadas;
  private CategoriaDonante categoria;
  @Getter(AccessLevel.NONE)
  private List<Insignia> insigniasObtenidas;
  private boolean insigniasVisibles;
  private YearMonth ultimoMesDonacion;
  private final List<Donacion> donaciones;

  public Donante(Long id, String nombre, CategoriaDonante categoria, List<Donacion> donaciones, LocalDate inicioRacha) {
    this.id = id;
    this.nombre = nombre;
    this.categoria = categoria;
    this.insigniasObtenidas = new ArrayList<>();
    this.insigniasVisibles = true;
    this.misionesCompletadas = new ArrayList<>();
    this.ultimoMesDonacion = null;
    this.donaciones = new ArrayList<>(donaciones);
    this.inicioRacha= inicioRacha;

  }

  public List<Donacion> getDonaciones(){
    return new ArrayList<>(this.donaciones);
  }

  public void cambiarCategoria(CategoriaDonante nuevaCategoria) {
    this.categoria = nuevaCategoria;
  }

  public ResultadoDonacion nuevaDonacion(Donacion donacion) {
    if (donacion.getEstado() == EstadoDonacion.EN_DEPOSITO) {
      if (!this.donoMes(donacion.getFecha()) || this.getMesesEnRacha() == 0) {
        this.mesesEnRacha++;
      }
      this.ultimoMesDonacion = YearMonth.from(donacion.getFecha());
    }
    return this.categoria.nuevaDonacion(this, donacion);
  }

  public void completarMision(Mision mision) {
    mision.setFechaFinalizacion(LocalDate.now());
    this.misionesCompletadas.addFirst(mision);
  }

  public int cantidadMisionesCompletadasEn(int anio, int mes) {
    return (int) this.misionesCompletadas.stream()
        .filter(m -> m.getFechaFinalizacion() != null
            && m.getFechaFinalizacion().getYear() == anio
            && m.getFechaFinalizacion().getMonthValue() == mes)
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
    if (ultimoMesDonacion == null) return false;
    return ultimoMesDonacion.equals(YearMonth.from(fechaDonacion));
  }
}
