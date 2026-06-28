package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.mision.Mision;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
public class CategoriaMisiones {
  private final String categoria;
  private final List<Mision> misiones;

  public CategoriaMisiones(String categoria, List<Mision> misiones) {
    this.categoria = categoria;
    this.misiones = new ArrayList<>(misiones);
  }

  public List<Mision> getMisiones() {
    return new ArrayList<>(misiones);
  }
}
