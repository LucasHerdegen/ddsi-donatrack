package com.donatrack.serviciodonaciones.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NecesidadMaterialTest {

  @Test
  @DisplayName("Extraordinaria se cierra permanentemente cuando cantidadRecibida cubre solicitada")
  void extraordinariaSeCierraAlCompletarse() {
    Subcategoria subcategoria = new Subcategoria("Sillas", null, 30L);
    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setSubcategoria(subcategoria);
    necesidad.setEsRecurrente(false);
    necesidad.setCantidadSolicitada(10);
    necesidad.setCantidadRecibida(4);

    assertFalse(necesidad.estaSatisfecha());
    assertFalse(necesidad.estaCerrada());
    assertEquals(6, necesidad.getCantidadRestante());
    assertEquals(40, necesidad.getPorcentajeCobertura());
    assertTrue(necesidad.estaActivaParaMatchmaking(LocalDate.now()));

    Bien bien = new Bien(1L, "Sillas", null, "unidades", 6, subcategoria, false, true, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), subcategoria, 2L);
    necesidad.asignarDonacion(donacion);

    assertTrue(necesidad.estaSatisfecha());
    assertTrue(necesidad.estaCerrada());
    assertEquals(0, necesidad.getCantidadRestante());
    assertEquals(100, necesidad.getPorcentajeCobertura());
    assertFalse(necesidad.estaActivaParaMatchmaking(LocalDate.now()));

    necesidad.revertirAsignacion(donacion);
    assertEquals(4, necesidad.getCantidadRecibida());
    assertFalse(necesidad.estaCerrada());
  }

  @Test
  @DisplayName("Recurrente no cierra permanentemente y renueva multiples ciclos vencidos")
  void recurrenteRenuevaPeriodosVencidosYReiniciaRecibida() {
    LocalDate inicio = LocalDate.of(2026, 10, 1);
    NecesidadMaterial semanal = new NecesidadMaterial();
    semanal.setSubcategoria(new Subcategoria("Leche", null, 11L));
    semanal.setEsRecurrente(true);
    semanal.setPeriodicidad(PeriodicidadNecesidad.SEMANAL);
    semanal.setFecha(inicio);
    semanal.setFechaInicioPeriodo(inicio);
    semanal.setFechaFinPeriodo(PeriodicidadNecesidad.SEMANAL.calcularFinPeriodo(inicio));
    semanal.setCantidadSolicitada(30);
    semanal.setCantidadRecibida(30);

    assertTrue(semanal.estaSatisfecha());
    assertFalse(semanal.estaCerrada());
    assertFalse(semanal.estaActivaParaMatchmaking(inicio.plusDays(2)));
    assertTrue(semanal.estaActivaParaMatchmaking(inicio.plusDays(15)));

    boolean renovo = semanal.renovarSiCorresponde(inicio.plusDays(15));
    assertTrue(renovo);
    assertEquals(0, semanal.getCantidadRecibida());
    assertEquals(2, semanal.getPeriodosRenovados());
    assertEquals(LocalDate.of(2026, 10, 15), semanal.getFechaInicioPeriodo());
    assertEquals(LocalDate.of(2026, 10, 21), semanal.getFechaFinPeriodo());

    assertEquals(
        LocalDate.of(2026, 10, 15),
        PeriodicidadNecesidad.QUINCENAL.calcularFinPeriodo(inicio));
    assertEquals(
        LocalDate.of(2026, 10, 16),
        PeriodicidadNecesidad.QUINCENAL.calcularSiguienteFecha(inicio));
    assertEquals(
        LocalDate.of(2026, 10, 31),
        PeriodicidadNecesidad.MENSUAL.calcularFinPeriodo(inicio));
  }

  @Test
  @DisplayName("Recurrente sin periodicidad usa SEMANAL por defecto y descuenta en camino")
  void recurrenteSinPeriodicidadUsaSemanalYCalculaDisponible() {
    LocalDate inicio = LocalDate.of(2026, 10, 1);
    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setEsRecurrente(true);
    necesidad.setPeriodicidad(null);
    necesidad.setFecha(inicio);
    necesidad.setFechaInicioPeriodo(inicio);
    necesidad.setFechaFinPeriodo(inicio.plusDays(6));
    necesidad.setCantidadSolicitada(40);
    necesidad.setCantidadRecibida(15);

    assertEquals(25, necesidad.getCantidadRestanteDisponible(0));
    assertEquals(10, necesidad.getCantidadRestanteDisponible(15));
    assertEquals(0, necesidad.getCantidadRestanteDisponible(30));

    boolean renovo = necesidad.renovarSiCorresponde(inicio.plusDays(8));
    assertTrue(renovo);
    assertEquals(PeriodicidadNecesidad.SEMANAL, necesidad.getPeriodicidad());
    assertEquals(0, necesidad.getCantidadRecibida());
    assertEquals(1, necesidad.getPeriodosRenovados());
  }
}
