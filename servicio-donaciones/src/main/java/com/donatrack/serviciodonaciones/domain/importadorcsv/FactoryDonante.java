package com.donatrack.serviciodonaciones.domain.importadorcsv;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;

public class FactoryDonante {
  public static Donante crearDonante(DonanteInput inputDonante) {
    switch (inputDonante.getTipoPersona()) {
      case "HUMANA":
        String[] partesNombre = inputDonante.getNombre().split(" ", 2);
        String nombre = partesNombre[0];
        String apellido = partesNombre.length > 1 ? partesNombre[1] : "";
        return Donante.builder()
            .nombre(nombre)
            .apellido(apellido)
            .documento(Long.parseLong(inputDonante.getDocumento().replace("-", "")))
            .tipoDonante(TipoDonante.PERSONA)
            .build();

      case "JURIDICA":
        Long documentoJuridico;
        try {
            documentoJuridico = Long.parseLong(inputDonante.getDocumento().replace("-", ""));
        } catch (NumberFormatException e) {
            documentoJuridico = null;
        }
        return Donante.builder()
            .razonSocial(inputDonante.getNombre())
            .documento(documentoJuridico)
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