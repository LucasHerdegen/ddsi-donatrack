package com.donatrack.serviciodonaciones.domain.importadorcsv;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import java.util.Locale;

public class FactoryDonante {
  public static Donante crearDonante(DonanteInput inputDonante) {
    String tipo = inputDonante.getTipoPersona() != null
        ? inputDonante.getTipoPersona().trim().toUpperCase(Locale.ROOT)
        : "";
    switch (tipo) {
      case "HUMANA":
        String nombreCompleto = inputDonante.getNombre() != null
            ? inputDonante.getNombre().trim()
            : "";
        String[] partesNombre = nombreCompleto.split(" ", 2);
        String nombre = partesNombre[0];
        String apellido = partesNombre.length > 1 ? partesNombre[1].trim() : "";
        Long documentoHumana = parsearDocumentoObligatorio(inputDonante.getDocumento());
        return Donante.builder()
            .nombre(nombre)
            .apellido(apellido)
            .documento(documentoHumana)
            .tipoDonante(TipoDonante.PERSONA)
            .build();

      case "JURIDICA":
        Long documentoJuridico = parsearDocumentoOpcional(inputDonante.getDocumento());
        return Donante.builder()
            .razonSocial(inputDonante.getNombre() != null ? inputDonante.getNombre().trim() : "")
            .documento(documentoJuridico)
            .tipoDonante(TipoDonante.EMPRESA)
            .build();

      default:
        throw new RuntimeException(
            String.format(
                "No existe el tipo de donante %s",
                inputDonante.getTipoPersona()));
    }
  }

  private static Long parsearDocumentoObligatorio(String documento) {
    if (documento == null || documento.isBlank()) {
      throw new IllegalArgumentException("El documento es obligatorio para persona humana");
    }
    try {
      return Long.parseLong(documento.replace("-", "").trim());
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException("Documento inválido: " + documento, ex);
    }
  }

  private static Long parsearDocumentoOpcional(String documento) {
    if (documento == null || documento.isBlank()) {
      return null;
    }
    try {
      return Long.parseLong(documento.replace("-", "").trim());
    } catch (NumberFormatException ex) {
      return null;
    }
  }
}