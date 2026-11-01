package com.donatrack.servicioincentivos.domain;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.domain.mision.TipoMision;
import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

  @Test
  void rachaSinInicioDevuelveCeroEnVezDeFallar() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(3L, 3, new Racha()));
    donante.setInicioRacha(null);

    assertEquals(0, new Racha().estadoActual(donante));
  }

  @Test
  void habilDonadorSeCumpleConUnaDonacionQueAlcanzaElObjetivo() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(2L, 50, new HabilDonador()));

    assertNull(donante.nuevaDonacion(donacion(100L, 10)));
    Mision cumplida = donante.nuevaDonacion(donacion(101L, 60));

    assertNotNull(cumplida);
    assertEquals(2L, cumplida.getId());
  }

  @Test
  void donacionesExitosasNoSeCumpleSinEntregas() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(1L, 1, new DonacionesExitosas()));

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
  void completarMisionReiniciaElProgresoSinPerderHistorial() {
    Donante donante = new Donante(7L, "Valentina", colaborador, mision(2L, 50, new HabilDonador()));
    donante.nuevaDonacion(donacion(100L, 60));

    donante.completarMision(mision(2L, 50, new HabilDonador()));

    assertTrue(donante.getDonaciones().isEmpty());
    assertEquals(1, donante.getHistorialDonaciones().size());
    assertEquals(1, donante.getInsigniasObtenidas().size());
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
