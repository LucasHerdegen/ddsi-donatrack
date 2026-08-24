package com.donatrack.serviciodonaciones.domain.importadorcsv;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;

public class FactoryDonante {
  public static Donante crearDonante(DonanteInput inputDonante) {
    switch (inputDonante.getTipoPersona()) {
      case "HUMANA":
        return Donante.builder()
            .nombre(inputDonante.getNombre())
            .documento(Integer.parseInt(inputDonante.getDocumento()))
            .tipoDonante(TipoDonante.PERSONA)
            .build();

      case "JURIDICA":
        return Donante.builder()
            .razonSocial(inputDonante.getNombre())
            .tipoDonante(TipoDonante.EMPRESA)
            .build();

      default:
        throw new RuntimeException(
            String.format(
                "No existe el tipo de donante %s",
                inputDonante.getTipoPersona()
            ));
    }
  }
}