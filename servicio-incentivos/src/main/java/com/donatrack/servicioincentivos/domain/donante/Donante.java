package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class Donante {
  public int mesesEnRacha;
  private List<Donacion> historialDonaciones;
  private CategoriaDonante categoria;

  public Donante(List<Donacion> historialDonaciones, CategoriaDonante categoria) {
    this.historialDonaciones = (historialDonaciones != null) ? List.copyOf(historialDonaciones) : List.of();
    this.categoria = categoria;
  }
}
