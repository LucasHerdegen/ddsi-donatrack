package com.donatrack.serviciodonaciones.domain.importadorcsv;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ImportadorCsv {
  public static List<Donante> importarCsv(String path) {
    if (!path.matches(".*\\.csv$")) {
      throw new RuntimeException("El archivo no tiene extensión .csv");
    }
    try (Stream<String> filas = Files.lines(Paths.get(path))) {

      return filas.skip(1)
          .map(fila -> fila.split(","))
          .map(columna -> new DonanteInput(
              columna[0], columna[1], columna[2], columna[3], columna[4], columna[5]
          ))
          .map(FactoryDonante::crearDonante)
          .toList();

    } catch (IOException err) {
      err.printStackTrace();
    }
    return new ArrayList<>();
  }
}
