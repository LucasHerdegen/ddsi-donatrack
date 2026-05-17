package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.AccessLevel;

@Getter
public class Donante {
  private Long id;
  public int mesesEnRacha;
  @Getter(AccessLevel.NONE)
  private List<Donacion> historialDonaciones;
  private CategoriaDonante categoria;
  @Getter(AccessLevel.NONE)
  private List<Insignia> insigniasObtenidas;

  public Donante(Long id, CategoriaDonante categoria) {
    this.id = id;
    this.categoria = categoria;
    this.historialDonaciones = new ArrayList<>();
    this.insigniasObtenidas = new ArrayList<>();
  }

  public List<Donacion> getHistorialDonaciones() {
    return List.copyOf(historialDonaciones);
  }

  public List<Insignia> getInsigniasObtenidas() {
    return List.copyOf(insigniasObtenidas);
  }
}
