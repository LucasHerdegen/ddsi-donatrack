package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import java.time.LocalDate;
import java.time.YearMonth;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.AccessLevel;
import lombok.Setter;

@Getter
public class Donante {
  private final Long id;
  private final String nombre;
  @Setter
  private int mesesEnRacha;
  private int misionesCompletadas;
  @Getter(AccessLevel.NONE)
  private final List<Donacion> historialDonaciones;
  private CategoriaDonante categoria;
  @Getter(AccessLevel.NONE)
  private List<Insignia> insigniasObtenidas;
  private boolean insigniasVisibles;


  public Donante(Long id, String nombre, CategoriaDonante categoria) {
    this.id = id;
    this.nombre = nombre;
    this.categoria = categoria;
    this.historialDonaciones = new ArrayList<>();
    this.insigniasObtenidas = new ArrayList<>();
    this.insigniasVisibles = true;
    this.misionesCompletadas = 0;
  }

  public void nuevaDonacion(Donacion donacion) {

    if (!this.donoMes(LocalDate.now()) || this.getMesesEnRacha() == 0){
        this.mesesEnRacha++;
        // si no done este mes(significa que es la primer donacion),  o  tengo la racha 0(porque una mision la dejo asi la sumo)
        // en cambio si ya done este mes sigue de largo ya que no es la primera donacion
    }

    this.historialDonaciones.add(donacion);
    this.categoria.nuevaDonacion(this, donacion);
  }

  public void completarMision() {
    this.misionesCompletadas++;
  }

  public List<Donacion> getHistorialDonaciones() {
    return List.copyOf(historialDonaciones);
  }

  public List<Insignia> getInsigniasObtenidas() {
    return List.copyOf(insigniasObtenidas);
  }

  public void actualizarVisibilidadInsignias(boolean visible) {
    this.insigniasVisibles = visible;
  }

  public void agregarDonacion(Donacion donacion) {
    this.historialDonaciones.add(donacion);
  }

  public boolean donoMes(LocalDate fechaActual) {
    YearMonth mesAnio = YearMonth.from(fechaActual).minusMonths(1);
    return YearMonth.from(historialDonaciones.getFirst().getFecha()).equals(mesAnio);

  }
}
