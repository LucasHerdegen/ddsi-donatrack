package com.donatrack.serviciodonaciones.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RenovarNecesidadesRecurrentesJobTest {

  @Test
  void ejecutar_RenuevaRecurrentesVencidasYNoTocaUnicasNiVigentes() {
    NecesidadMaterialRepository repo = mock(NecesidadMaterialRepository.class);
    RenovarNecesidadesRecurrentesJob job = new RenovarNecesidadesRecurrentesJob(repo);

    LocalDate hoy = LocalDate.now();

    NecesidadMaterial recurrenteVencida = new NecesidadMaterial();
    recurrenteVencida.setId(1L);
    recurrenteVencida.setEsRecurrente(true);
    recurrenteVencida.setPeriodicidad(PeriodicidadNecesidad.SEMANAL);
    recurrenteVencida.setCantidadSolicitada(100);
    recurrenteVencida.setCantidadRecibida(100);
    recurrenteVencida.setFecha(hoy.minusWeeks(1));
    recurrenteVencida.setFechaProximoPeriodo(hoy);

    NecesidadMaterial recurrenteVigente = new NecesidadMaterial();
    recurrenteVigente.setId(2L);
    recurrenteVigente.setEsRecurrente(true);
    recurrenteVigente.setPeriodicidad(PeriodicidadNecesidad.SEMANAL);
    recurrenteVigente.setCantidadSolicitada(100);
    recurrenteVigente.setCantidadRecibida(40);
    recurrenteVigente.setFecha(hoy);
    recurrenteVigente.setFechaProximoPeriodo(hoy.plusDays(5));

    NecesidadMaterial unicaSatisfecha = new NecesidadMaterial();
    unicaSatisfecha.setId(3L);
    unicaSatisfecha.setEsRecurrente(false);
    unicaSatisfecha.setCantidadSolicitada(30);
    unicaSatisfecha.setCantidadRecibida(30);

    when(repo.findAll()).thenReturn(List.of(recurrenteVencida, recurrenteVigente, unicaSatisfecha));

    BatchJobResult resultado = job.ejecutar();

    assertTrue(resultado.exitoso());
    assertEquals(1, resultado.elementosProcesados());
    assertEquals(0, recurrenteVencida.getCantidadRecibida());
    assertFalse(recurrenteVencida.esSatisfecha());
    assertTrue(recurrenteVencida.getFechaProximoPeriodo().isAfter(hoy));
    assertEquals(40, recurrenteVigente.getCantidadRecibida());
    assertEquals(30, unicaSatisfecha.getCantidadRecibida());
    assertTrue(unicaSatisfecha.esSatisfecha());

    verify(repo).save(recurrenteVencida);
    verify(repo, never()).save(recurrenteVigente);
    verify(repo, never()).save(unicaSatisfecha);
  }
}
