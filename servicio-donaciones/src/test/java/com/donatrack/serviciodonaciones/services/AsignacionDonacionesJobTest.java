package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.batch.BatchJobResult;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.SugerenciaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsignacionDonacionesJobTest {

  @Mock
  private AsignadorDonaciones asignador;
  @Mock
  private DonacionRepository donacionRepo;
  @Mock
  private EntidadBeneficiariaRepository entidadRepo;
  @Mock
  private SugerenciaRepository sugerenciaRepo;

  @InjectMocks
  private AsignacionDonacionesJob asignacionJob;

  @Test
  void ejecutar_ConCandidatas_CreaYGuardaSugerencia() {
    // Arrange
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);
    List<DonacionSegmentada> donacionesPendientes = List.of(donacionMock);
    List<EntidadBeneficiaria> entidades = List.of(entidadMock);
    List<EntidadBeneficiaria> candidatas = List.of(entidadMock);

    when(donacionRepo.getDonacionesByEstado("EnDeposito")).thenReturn(donacionesPendientes);
    when(entidadRepo.getAllEntidades()).thenReturn(entidades);
    when(asignador.asignar(donacionMock, entidades)).thenReturn(candidatas);

    // Act
    BatchJobResult result = asignacionJob.ejecutar();

    // Assert
    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());
    assertEquals(0, result.errores());
    verify(sugerenciaRepo, times(1)).save(any());
  }

  @Test
  void ejecutar_SinCandidatas_IncrementaErrores() {
    // Arrange
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);
    List<DonacionSegmentada> donacionesPendientes = List.of(donacionMock);
    List<EntidadBeneficiaria> entidades = List.of(entidadMock);
    List<EntidadBeneficiaria> candidatas = List.of(); // Empty

    when(donacionRepo.getDonacionesByEstado("EnDeposito")).thenReturn(donacionesPendientes);
    when(entidadRepo.getAllEntidades()).thenReturn(entidades);
    when(asignador.asignar(donacionMock, entidades)).thenReturn(candidatas);

    // Act
    BatchJobResult result = asignacionJob.ejecutar();

    // Assert
    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());
    assertEquals(1, result.errores()); // Validation of error sum
    verify(sugerenciaRepo, never()).save(any());
  }
}