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
  @Getter(AccessLevel.NONE)
  private final List<Mision> misionesCompletadas;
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
    this.misionesCompletadas = new ArrayList<>();
  }

  public void cambiarCategoria(CategoriaDonante nuevaCategoria) {
    this.categoria = nuevaCategoria;
  }

  public ResultadoDonacion nuevaDonacion(Donacion donacion) {

    if (!this.donoMes(LocalDate.now()) || this.getMesesEnRacha() == 0){
        this.mesesEnRacha++;
        // si no done este mes(significa que es la primer donacion),  o  tengo la racha 0(porque una mision la dejo asi la sumo)
        // en cambio si ya done este mes sigue de largo ya que no es la primera donacion
    }

    this.historialDonaciones.addFirst(donacion);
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

  public List<Donacion> getHistorialDonaciones() {
    return List.copyOf(historialDonaciones);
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

  public ResultadoDonacion donacionEntregada(Long donacionId, Long entidadBeneficiariaId) {

    Donacion donacion = historialDonaciones.stream()
        .filter(d -> d.getId().equals(donacionId))
        .findFirst()
        .orElse(null);


    if (donacion == null) {
      return new ResultadoDonacion(null, null);
    }

    // Actualizamos el estado de la donación
    donacion.setEntidadBeneficiariaId(entidadBeneficiariaId);
    donacion.setEstado(EstadoDonacion.ENTREGADA);

    return this.categoria.nuevaDonacion(this, donacion);
  }

  public boolean donoMes(LocalDate fechaDonacion) {
    if (historialDonaciones.isEmpty()) {
      return false;
    }
    YearMonth mesAnio = YearMonth.from(fechaDonacion);
    return YearMonth.from(historialDonaciones.getFirst().getFecha()).equals(mesAnio);
  }
}
