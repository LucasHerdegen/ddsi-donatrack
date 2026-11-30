package com.donatrack.servicioincentivos.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Completitud;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.domain.mision.TipoMision;
import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DonanteMisionesTest {

  private CategoriaDonante colaborador;
  private Insignia insigniaHabil;

  @BeforeEach
  void setUp() {
    colaborador = new CategoriaDonante("Colaborador", 1);
    colaborador.setIdCat(1L);
    insigniaHabil = new Insignia(3L, "Hábil Donador", "Más de 50 bienes", "foto.svg", null);
  }

  private Mision mision(Long id, int cantidad, TipoMision tipo) {
    return new Mision(id, "Mision " + id, "desc", insigniaHabil, cantidad, tipo, null, colaborador);
  }

  private Donacion donacion(Long id, int cantidad) {
    return new Donacion(id, null, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), cantidad);
  }

  private Donacion donacion(Long id, String categoria, LocalDate fecha, int cantidad) {
    return new Donacion(id, null, categoria, EstadoDonacion.EN_DEPOSITO, fecha, cantidad);
  }

  @Test
  void rachaSinInicioDevuelveCeroEnVezDeFallar() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(3L, 3, new Racha()));
    donante.setInicioRacha(null);

    assertEquals(0, new Racha().estadoActual(donante));
  }

  @Test
  void habilDonadorNoSeCumpleEnDepositoYSeCumpleAlEntregar() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(2L, 50, new HabilDonador()));

    assertNull(donante.nuevaDonacion(donacion(100L, 10)));
    assertNull(donante.nuevaDonacion(donacion(101L, 60)));
    assertEquals(0, new HabilDonador().estadoActual(donante));

    Mision cumplida = donante.donacionEntregada(101L, 18L);

    assertNotNull(cumplida);
    assertEquals(2L, cumplida.getId());
    assertEquals(60, new HabilDonador().estadoActual(donante));
  }

  @Test
  void completitudRequiereCategoriasEntregadasDistintas() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(4L, 3, new Completitud()));

    donante.nuevaDonacion(donacion(1L, "Alimentos", LocalDate.now(), 5));
    donante.nuevaDonacion(donacion(2L, "Indumentaria", LocalDate.now(), 5));
    donante.nuevaDonacion(donacion(3L, "Mobiliario", LocalDate.now(), 5));
    assertEquals(0, new Completitud().estadoActual(donante));

    assertNull(donante.donacionEntregada(1L, 17L));
    assertNull(donante.donacionEntregada(2L, 18L));
    Mision cumplida = donante.donacionEntregada(3L, 19L);

    assertNotNull(cumplida);
    assertEquals(3, new Completitud().estadoActual(donante));
  }

  @Test
  void rachaCuentaMesesConsecutivosInclusivamenteYSeReiniciaSiSalteaUnMes() {
    Mision misionRacha = mision(3L, 3, new Racha());
    Donante donante = new Donante(7L, "Valentina", colaborador, misionRacha);

    assertNull(donante.nuevaDonacion(
        donacion(1L, "Alimentos", LocalDate.of(2026, 9, 10), 5)));
    assertEquals(1, new Racha().estadoActual(donante));

    assertNull(donante.nuevaDonacion(
        donacion(2L, "Alimentos", LocalDate.of(2026, 10, 12), 5)));
    assertEquals(2, new Racha().estadoActual(donante));

    Mision cumplida = donante.nuevaDonacion(
        donacion(3L, "Alimentos", LocalDate.of(2026, 11, 5), 5));
    assertNotNull(cumplida);
    assertEquals(3, new Racha().estadoActual(donante));

    Donante intermitente = new Donante(8L, "Diego", colaborador, misionRacha);
    intermitente.nuevaDonacion(donacion(10L, "Alimentos", LocalDate.of(2026, 9, 10), 5));
    assertNull(intermitente.nuevaDonacion(
        donacion(11L, "Alimentos", LocalDate.of(2026, 11, 10), 5)));
    assertEquals(1, new Racha().estadoActual(intermitente));
  }

  @Test
  void donacionesExitosasNoSeCumpleSinEntregas() {
    Donante donante = new Donante(
        7L, "Valentina", colaborador, mision(1L, 1, new DonacionesExitosas()));

    assertNull(donante.nuevaDonacion(donacion(100L, 5)));
    assertNotNull(donante.donacionEntregada(100L, 4L));
  }

  @Test
  void unaDonacionRepetidaSeIgnora() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(2L, 50, new HabilDonador()));

    donante.nuevaDonacion(donacion(100L, 10));
    assertNull(donante.nuevaDonacion(donacion(100L, 60)));
    assertEquals(1, donante.getHistorialDonaciones().size());
  }

  @Test
  void completarMisionNoRachaPreservaInicioRachaYReiniciaSoloCuandoEsRacha() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(2L, 50, new HabilDonador()));
    donante.nuevaDonacion(donacion(100L, 60));
    donante.donacionEntregada(100L, 17L);

    donante.completarMision(mision(2L, 50, new HabilDonador()));

    assertTrue(donante.getDonaciones().isEmpty());
    assertEquals(1, donante.getHistorialDonaciones().size());
    assertEquals(1, donante.getInsigniasObtenidas().size());
    assertNotNull(donante.getInicioRacha());
    assertNotNull(donante.getUltimoMesDonacion());

    donante.completarMision(mision(3L, 3, new Racha()));
    assertNull(donante.getInicioRacha());
    assertNull(donante.getUltimoMesDonacion());
  }

  @Test
  void donacionFallidaCambiaEstadoYNoAfectaDonacionesYaEntregadas() {
    Donante donante = new Donante(6L, "Lucas", colaborador, mision(2L, 50, new HabilDonador()));
    donante.nuevaDonacion(donacion(10L, 25));
    donante.nuevaDonacion(donacion(11L, 60));
    donante.donacionEntregada(11L, 17L);

    assertTrue(donante.donacionFallida(10L));
    assertFalse(donante.donacionFallida(11L));
    assertEquals(EstadoDonacion.FALLIDA, donante.getHistorialDonaciones().getFirst().getEstado());
    assertFalse(donante.getHistorialDonaciones().getFirst().isEnMisionActual());
    assertEquals(EstadoDonacion.ENTREGADA, donante.getHistorialDonaciones().get(1).getEstado());
  }

  @Test
  void laInsigniaOtorgadaEsUnaCopiaNuevaYNoPisaLaDelCatalogo() {
    Insignia otorgada = new Insignia(insigniaHabil, LocalDate.now());

    assertNull(otorgada.getId());
    assertEquals("Hábil Donador", otorgada.getNombre());
    assertEquals(LocalDate.now(), otorgada.getFecha());
  }

  @Test
  void asignarEntidadCompletaLasOrganizacionesDelHistorial() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(2L, 50, new HabilDonador()));
    donante.nuevaDonacion(donacion(100L, 10));

    donante.asignarEntidadBeneficiaria(100L, 4L);

    assertEquals(4L, donante.getHistorialDonaciones().getFirst().getEntidadBeneficiariaId());
  }

  @Test
  void reemplazarItemsDelRankingNoAcumula() {
    Ranking ranking = new Ranking(LocalDate.of(2026, 10, 1),
        List.of(new RankingItem(1, 3L, "Laura", 8, true)));

    ranking.reemplazarItems(List.of(
        new RankingItem(1, 7L, "Valentina", 2, true),
        new RankingItem(2, 3L, "Laura", 1, true)));

    assertEquals(2, ranking.getItems().size());
    assertEquals("Valentina", ranking.getItems().getFirst().getNombre());
  }
}
