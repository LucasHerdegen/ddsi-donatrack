package com.donatrack.serviciodonaciones.domain.importadorcsv;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ImportadorCsv {

  private static final int COLUMNAS_ESPERADAS = 6;

  public static List<DonanteInput> importarCsv(String path) {
    if (path == null || !path.matches(".*\\.csv$")) {
      throw new RuntimeException("El archivo no tiene extensión .csv");
    }
    try {
      byte[] bytes = Files.readAllBytes(Paths.get(path));
      return parsearBytes(bytes, false);
    } catch (IOException err) {
      return new ArrayList<>();
    }
  }

  public static List<DonanteInput> validarYParsear(byte[] contenidoCsv) {
    if (contenidoCsv == null || contenidoCsv.length == 0) {
      throw new IllegalArgumentException("El archivo CSV no puede estar vacío.");
    }
    List<DonanteInput> registros = parsearBytes(contenidoCsv, true);
    if (registros.isEmpty()) {
      throw new IllegalArgumentException(
          "El archivo CSV no contiene registros de donantes para importar.");
    }
    return registros;
  }

  private static List<DonanteInput> parsearBytes(byte[] contenidoCsv, boolean validarDominio) {
    List<DonanteInput> resultado = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(new ByteArrayInputStream(contenidoCsv), StandardCharsets.UTF_8))) {
      String header = reader.readLine();
      if (header == null) {
        if (validarDominio) {
          throw new IllegalArgumentException("El archivo CSV está vacío.");
        }
        return resultado;
      }

      header = limpiarBom(header).trim();
      if (validarDominio) {
        String[] headerCols = header.split(",", -1);
        if (headerCols.length != COLUMNAS_ESPERADAS) {
          throw new IllegalArgumentException(
              "Encabezado CSV inválido: se esperaban " + COLUMNAS_ESPERADAS
                  + " columnas (TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono).");
        }
      }

      String linea;
      int numeroLinea = 1;
      while ((linea = reader.readLine()) != null) {
        numeroLinea++;
        if (linea.trim().isEmpty()) {
          continue;
        }
        String[] columna = linea.split(",", -1);
        if (columna.length < COLUMNAS_ESPERADAS) {
          throw new IllegalArgumentException(
              "Fila " + numeroLinea + " inválida: se esperaban " + COLUMNAS_ESPERADAS
                  + " columnas y se encontraron " + columna.length + ".");
        }
        DonanteInput input = new DonanteInput(
            columna[0].trim(),
            columna[1].trim(),
            columna[2].trim(),
            columna[3].trim(),
            columna[4].trim(),
            columna[5].trim());
        if (validarDominio) {
          validarFila(input, numeroLinea);
        }
        resultado.add(input);
      }
    } catch (IOException err) {
      throw new IllegalArgumentException("No se pudo leer el archivo CSV.", err);
    }
    return resultado;
  }

  private static void validarFila(DonanteInput input, int numeroLinea) {
    if (input.getNombre() == null || input.getNombre().isBlank()) {
      throw new IllegalArgumentException(
          "Fila " + numeroLinea + " inválida: el nombre o razón social es obligatorio.");
    }
    if (input.getEmail() == null || input.getEmail().isBlank() || !input.getEmail().contains("@")) {
      throw new IllegalArgumentException(
          "Fila " + numeroLinea + " inválida: el email es obligatorio y debe ser válido.");
    }
    try {
      FactoryDonante.crearDonante(input);
    } catch (RuntimeException ex) {
      throw new IllegalArgumentException(
          "Fila " + numeroLinea + " inválida: " + ex.getMessage(), ex);
    }
  }

  private static String limpiarBom(String texto) {
    if (texto != null && !texto.isEmpty() && texto.charAt(0) == '\uFEFF') {
      return texto.substring(1);
    }
    return texto;
  }
}
