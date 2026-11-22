package com.donatrack.serviciodonaciones.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.Categoria;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.SegmentadorDonaciones;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SegmentadorDonacionesTest {

  private final SegmentadorDonaciones segmentador = new SegmentadorDonaciones();

  @Test
  @DisplayName("Happy Path: divide lote mixto por subcategoría, estado nuevo/usado y vencimiento")
  void crearDonacionesSegmentadas_DividePorSubcategoriaEstadoYVencimiento() {
    Categoria mobiliario = new Categoria();
    Categoria alimentos = new Categoria();

    Subcategoria sillas = new Subcategoria("Sillas y Bancos", mobiliario, 30L);
    Subcategoria mesas = new Subcategoria("Mesas y Pupitres", mobiliario, 31L);
    Subcategoria noPerecederos = new Subcategoria("No perecederos", alimentos, 10L);

    LocalDate vencLoteA = LocalDate.now().plusMonths(6);
    LocalDate vencLoteB = LocalDate.now().plusMonths(12);

    List<Bien> bienes = List.of(
        new Bien(null, "Sillas madera usadas", "data:image/png;base64,AAA", "Unidades",
            6, sillas, false, false, null),
        new Bien(null, "Sillas plegables nuevas", null, "Unidades",
            2, sillas, false, true, null),
        new Bien(null, "Mesa escolar nueva", null, "Unidades",
            1, mesas, false, true, null),
        new Bien(null, "Fideos secos", null, "Paquetes",
            100, noPerecederos, false, true, null),
        new Bien(null, "Latas conserva lote A", null, "Unidades",
            50, noPerecederos, false, true, vencLoteA),
        new Bien(null, "Latas conserva lote B", null, "Unidades",
            30, noPerecederos, false, true, vencLoteB)
    );

    List<DonacionSegmentada> resultado = segmentador.crearDonacionesSegmentadas(
        bienes, Donante.builder().id(3L).build(), "Lote mixto");

    assertThat(resultado).hasSize(6);
    assertThat(resultado).allSatisfy(d ->
        assertThat(d.getTipoEstado()).isEqualTo(TipoEstadoDonacion.EN_DEPOSITO));
    assertThat(resultado)
        .extracting(DonacionSegmentada::cantidad)
        .containsExactly(6, 2, 1, 100, 50, 30);
    assertThat(resultado.get(0).getBienes().get(0).getFoto())
        .isEqualTo("data:image/png;base64,AAA");
  }

  @Test
  @DisplayName("Happy Path: agrupa bienes con igual subcategoría, estado y fecha de vencimiento")
  void crearDonacionesSegmentadas_AgrupaBienesHomogeneos() {
    Categoria mobiliario = new Categoria();
    Subcategoria sillasA = new Subcategoria("Sillas y Bancos", mobiliario, 30L);
    Subcategoria sillasB = new Subcategoria("Sillas y Bancos", mobiliario, 30L);
    LocalDate fechaComun = LocalDate.now().plusMonths(3);

    List<Bien> bienes = List.of(
        new Bien(null, "Sillas aula 1", null, "Unidades", 4, sillasA, false, false, fechaComun),
        new Bien(null, "Bancos aula 2", null, "Unidades", 6, sillasB, false, false, fechaComun)
    );

    List<DonacionSegmentada> resultado = segmentador.crearDonacionesSegmentadas(
        bienes, Donante.builder().id(3L).build(), "Mobiliario usado");

    assertThat(resultado).hasSize(1);
    assertThat(resultado.get(0).cantidad()).isEqualTo(10);
    assertThat(resultado.get(0).getBienes()).hasSize(2);
    assertThat(resultado.get(0).getTipoEstado()).isEqualTo(TipoEstadoDonacion.EN_DEPOSITO);
  }

  @Test
  @DisplayName("Edge Case: lista nula o vacía retorna lista vacía")
  void crearDonacionesSegmentadas_ListaVaciaONula_RetornaVacio() {
    Donante donante = Donante.builder().id(3L).build();
    assertThat(segmentador.crearDonacionesSegmentadas(List.of(), donante, "Vacía")).isEmpty();
    assertThat(segmentador.crearDonacionesSegmentadas(null, donante, "Nula")).isEmpty();
  }
}
