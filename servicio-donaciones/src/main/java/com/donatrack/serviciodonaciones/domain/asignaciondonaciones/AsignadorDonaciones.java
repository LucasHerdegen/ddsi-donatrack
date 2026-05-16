package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AsignadorDonaciones {
  private final List<AlgoritmoAsignacion> algoritmos;

  public AsignadorDonaciones(List<AlgoritmoAsignacion> algoritmos) {
    this.algoritmos = new ArrayList<>(algoritmos);
  }

  public List<EntidadBeneficiaria> asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidadesBeneficiarias
  ) {
    List<EntidadBeneficiaria> resultado = new ArrayList<>(entidadesBeneficiarias);

    for(AlgoritmoAsignacion algoritmo : algoritmos) {
      resultado = asignar(donacion, resultado);
    }

    return resultado;
  }
}
