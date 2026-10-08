package com.donatrack.serviciodonaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.importadorcsv.DonanteInput;
import com.donatrack.serviciodonaciones.domain.importadorcsv.FactoryDonante;
import com.donatrack.serviciodonaciones.domain.importadorcsv.ImportadorCsv;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ImportadorCsvTests {
  private static final String files_path = "src/test/files/%s";

  @Test
  @DisplayName("Al ingresar un archivo con 20.000 entradas debe devolver una lista de donates con 20.000 entradas")
  void pruebaRobustez() {
    String file_path = String.format(files_path, "donantes_import_20000.csv");
    List<DonanteInput> donantes = ImportadorCsv.importarCsv(file_path);

    assertEquals(20000, donantes.size());
  }

  @Test
  @DisplayName("Al ingresar un archivo con entradas de tipos de personas incorrectos debe lanzar un error diciendo que no existe el tipo de persona donante")
  void pruebaTipoPersonaIncorrecto() {
    String file_path = String.format(files_path, "tipo_persona_incorrecto.csv");
    Exception exception = assertThrows(RuntimeException.class, () ->
    {
      List<DonanteInput> donantes = ImportadorCsv.importarCsv(file_path);
      donantes.forEach(FactoryDonante::crearDonante);
    });
    assertEquals("No existe el tipo de donante REPTILIANO", exception.getMessage());
  }

  @Test
  @DisplayName("Al ingresar la ruta de un archivo sin extensión csv debe lanzar un error diciendo que el archivo no tiene extensión .csv")
  void pruebaArchivoInexistente() {
    String file_path = String.format(files_path, "extension_incorrecta.txt");
    Exception exception = assertThrows(RuntimeException.class, () ->
    {
      ImportadorCsv.importarCsv(file_path);
    });
    assertEquals("El archivo no tiene extensión .csv", exception.getMessage());
  }

}
