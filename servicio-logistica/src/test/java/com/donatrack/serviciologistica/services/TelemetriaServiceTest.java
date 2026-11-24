package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.SeguimientoDto;
import com.donatrack.serviciologistica.dtos.coordenadas.UbicacionCamionDto;
import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TelemetriaServiceTest {

  @Mock
  private CoordenadaRepository coordenadaRepository;

  @Mock
  private CamionRepository camionRepository;

  @Mock
  private EntregasRepository entregasRepository;

  @InjectMocks
  private TelemetriaService telemetriaService;

  @Test
  @DisplayName("getSeguimiento permite donante dueno, entidad asignada, chofer y admin")
  void getSeguimiento_PermiteActoresAutorizados() {
    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    Camion camion = new Camion(camionId, 20.0, 3.0, 2000.0, "AB 123 CD");
    Entrega entrega = new Entrega(
        14L, 5L, List.of(), "Piletones", -34.66, -58.44, 1.0, 0.1, 21L);
    entrega.setEntidadUsuarioId(23L);
    EntregaDiaria diaria = new EntregaDiaria(
        LocalDate.now(), camion, List.of(new Parada(1, entrega, OffsetDateTime.now())),
        OffsetDateTime.now(), OffsetDateTime.now(), 60, 10);

    when(entregasRepository.getEntrega(14L)).thenReturn(entrega);
    when(entregasRepository.getEntregaDiariaByEntregaId(14L)).thenReturn(diaria);
    when(coordenadaRepository.getUltimaCoordenada(camionId))
        .thenReturn(new Coordenada(camionId, -34.60, -58.38));

    SeguimientoDto porDonante = telemetriaService.getSeguimiento(
        14L, new UsuarioAutenticadoJwt(5L, "DONANTE"));
    SeguimientoDto porEntidad = telemetriaService.getSeguimiento(
        14L, new UsuarioAutenticadoJwt(23L, "ENTIDAD_BENEFICIARIA"));
    SeguimientoDto porChofer = telemetriaService.getSeguimiento(
        14L, new UsuarioAutenticadoJwt(21L, "CHOFER"));
    SeguimientoDto porAdmin = telemetriaService.getSeguimiento(
        14L, new UsuarioAutenticadoJwt(1L, "ADMIN"));

    assertThat(porDonante.getPatente()).isEqualTo("AB 123 CD");
    assertThat(porEntidad.getPatente()).isEqualTo("AB 123 CD");
    assertThat(porChofer.getPatente()).isEqualTo("AB 123 CD");
    assertThat(porAdmin.getPatente()).isEqualTo("AB 123 CD");
  }

  @Test
  @DisplayName("getSeguimiento rechaza otro donante u otra entidad con AccesoDenegadoException")
  void getSeguimiento_RechazaTerceros() {
    Entrega entrega = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35, -58.78, 1.0, 0.1, 17L);
    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);

    assertThatThrownBy(() -> telemetriaService.getSeguimiento(
        11L, new UsuarioAutenticadoJwt(4L, "DONANTE")))
        .isInstanceOf(AccesoDenegadoException.class);

    assertThatThrownBy(() -> telemetriaService.getSeguimiento(
        11L, new UsuarioAutenticadoJwt(18L, "ENTIDAD_BENEFICIARIA")))
        .isInstanceOf(AccesoDenegadoException.class);
  }

  @Test
  @DisplayName("getDashboard omite coordenadas huérfanas de camiones inexistentes sin fallar")
  void getDashboard_OmiteCoordenadasHuerfanasYSigueFuncionando() {
    ObjectId camionValidoId = new ObjectId("6520a0000000000000000003");
    ObjectId camionHuerfanoId = new ObjectId("6520a000b43c434600054f6f");
    Camion camionValido = new Camion(camionValidoId, 20.0, 3.0, 2000.0, "IJ 789 KL");

    when(coordenadaRepository.getUltimasCoordenadas()).thenReturn(List.of(
        new Coordenada(camionHuerfanoId, -34.48, -58.65),
        new Coordenada(camionValidoId, -34.35, -58.78)));
    when(camionRepository.getCamionPorId(camionHuerfanoId)).thenReturn(null);
    when(camionRepository.getCamionPorId(camionValidoId)).thenReturn(camionValido);

    List<UbicacionCamionDto> dashboard = telemetriaService.getDashboard();

    assertThat(dashboard).hasSize(1);
    assertThat(dashboard.get(0).getPatente()).isEqualTo("IJ 789 KL");
  }
}
