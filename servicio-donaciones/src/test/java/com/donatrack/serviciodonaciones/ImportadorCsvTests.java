package com.donatrack.serviciodonaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.donatrack.serviciodonaciones.domain.importadorcsv.DonanteInput;
import com.donatrack.serviciodonaciones.domain.importadorcsv.FactoryDonante;
import com.donatrack.serviciodonaciones.domain.importadorcsv.ImportadorCsv;
import java.nio.charset.StandardCharsets;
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

  @Test
  @DisplayName("validarYParsear rechaza nombres que superan 50 caracteres (H-02)")
  void validarYParsear_RechazaNombreMayorA50Caracteres() {
    String csv = "TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono\n"
        + "HUMANA,DNI,49889900," + "A".repeat(60)
        + " Apellido,largo@example.com,+54 11 1111-1111\n";

    IllegalArgumentException ex = assertThrows(
        IllegalArgumentException.class,
        () -> ImportadorCsv.validarYParsear(csv.getBytes(StandardCharsets.UTF_8)));

    assertTrue(ex.getMessage().contains("Fila 2 inválida"));
    assertTrue(ex.getMessage().contains("50 caracteres"));
  }

  @Test
  @DisplayName("validarYParsear rechaza razón social que supera 50 caracteres (H-02)")
  void validarYParsear_RechazaRazonSocialMayorA50Caracteres() {
    String csv = "TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono\n"
        + "JURIDICA,CUIT,30-79999999-1," + "Empresa ".repeat(8)
        + ",empresa@example.com,+54 11 1111-1111\n";

    IllegalArgumentException ex = assertThrows(
        IllegalArgumentException.class,
        () -> ImportadorCsv.validarYParsear(csv.getBytes(StandardCharsets.UTF_8)));

    assertTrue(ex.getMessage().contains("razón social supera el máximo"));
  }

  @Test
  @DisplayName("validarYParsear rechaza email sin dominio válido")
  void validarYParsear_RechazaEmailSinPuntoEnDominio() {
    String csv = "TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono\n"
        + "HUMANA,DNI,49889901,Juan Perez,juan@dominio,+54 11 1111-1111\n";

    IllegalArgumentException ex = assertThrows(
        IllegalArgumentException.class,
        () -> ImportadorCsv.validarYParsear(csv.getBytes(StandardCharsets.UTF_8)));

    assertTrue(ex.getMessage().contains("email es obligatorio y debe ser válido"));
  }

}
