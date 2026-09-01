package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.mappers.EntregasMapper;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.implem.EntregasServiceImplem;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntregasServiceTest
{

  @Mock
  private EntregasRepository entregasRepository;

  @Mock
  private EntregasMapper entregasMapper;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @InjectMocks
  private EntregasServiceImplem entregasService;

  @Test
  void empezarTraslado_ShouldThrowEntregaNullException_IfEntregaDiariaWasNotFound()
  {
    ObjectId entregaDiariaId = new ObjectId();
    when(entregasRepository.getEntregaDiaria(entregaDiariaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.empezarTraslado(entregaDiariaId))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("The EntregaDiaria with ID " + entregaDiariaId + " was not found");
  }

  @Test
  void empezarTraslado_ShouldUpdateStateAndPublishEvents_WhenEntregaDiariaExists()
  {
    ObjectId entregaDiariaId = new ObjectId();
    EntregaDiaria entregaDiariaMock = mock(EntregaDiaria.class);
    Entrega entregaMock1 = mock(Entrega.class);
    Entrega entregaMock2 = mock(Entrega.class);

    when(entregaMock1.getId()).thenReturn(new ObjectId());
    when(entregaMock2.getId()).thenReturn(new ObjectId());
    when(entregaDiariaMock.getEntregas()).thenReturn(List.of(entregaMock1, entregaMock2));

    when(entregasRepository.getEntregaDiaria(entregaDiariaId)).thenReturn(entregaDiariaMock);

    entregasService.empezarTraslado(entregaDiariaId);

    verify(entregaMock1, times(1)).pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    verify(entregaMock2, times(1)).pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    verify(eventPublisher, times(2)).publishEvent(any(EntregaIniciadaEvent.class));
  }

  @Test
  void cargarFotos_ShouldThrowEntregaNullException_IfEntregaWasNotFound()
  {
    ObjectId entregaId = new ObjectId();
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("foto1.jpg"));
    when(entregasRepository.getEntrega(entregaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.cargarFotos(entregaId, dto))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("The Entrega with ID " + entregaId + " was not found");
  }

  @Test
  void cargarFotos_ShouldUpdateStateAddFotosAndPublishEvent_WhenEntregaExists()
  {
    ObjectId entregaId = new ObjectId();
    Entrega entregaMock = mock(Entrega.class);
    List<String> fotos = List.of("foto1.jpg", "foto2.jpg");
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(fotos);

    when(entregasRepository.getEntrega(entregaId)).thenReturn(entregaMock);

    EntregaDto expectedDto = mock(EntregaDto.class);
    when(entregasMapper.entregaToEntregaDto(entregaMock)).thenReturn(expectedDto);

    EntregaDto result = entregasService.cargarFotos(entregaId, dto);

    assertThat(result).isEqualTo(expectedDto);
    verify(entregaMock, times(1)).pasarSiguienteEstado(TipoEstado.ENTREGADA);
    verify(entregaMock, times(1)).agregarFotos(fotos);
    verify(eventPublisher, times(1)).publishEvent(any(EntregaConfirmadaEvent.class));
  }

  @Test
  void obtenerEntregasPorEstado_ShouldReturnListOfEntregaDto_WhenEntregasExist()
  {
    TipoEstado tipoEstado = TipoEstado.NO_RECIBIDA;
    Entrega entregaMock1 = mock(Entrega.class);
    Entrega entregaMock2 = mock(Entrega.class);
    List<Entrega> entregas = List.of(entregaMock1, entregaMock2);

    EntregaDto dtoMock1 = mock(EntregaDto.class);
    EntregaDto dtoMock2 = mock(EntregaDto.class);

    when(entregasRepository.getEntregas(any())).thenReturn(entregas);
    when(entregasMapper.entregaToEntregaDto(entregaMock1)).thenReturn(dtoMock1);
    when(entregasMapper.entregaToEntregaDto(entregaMock2)).thenReturn(dtoMock2);

    List<EntregaDto> result = entregasService.obtenerEntregasPorEstado(tipoEstado);

    assertThat(result).hasSize(2);
    assertThat(result).containsExactly(dtoMock1, dtoMock2);
    verify(entregasRepository, times(1)).getEntregas(any());
  }

  @Test
  void registrarFalla_ShouldThrowEntregaNullException_IfEntregaWasNotFound()
  {
    ObjectId entregaId = new ObjectId();
    when(entregasRepository.getEntrega(entregaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.registrarFalla(entregaId))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("The Entrega with ID " + entregaId + " was not found");
  }

  @Test
  void registrarFalla_ShouldUpdateStateAndPublishEvent_WhenEntregaExists()
  {
    ObjectId entregaId = new ObjectId();
    Entrega entregaMock = mock(Entrega.class);
    when(entregasRepository.getEntrega(entregaId)).thenReturn(entregaMock);

    EntregaDto expectedDto = mock(EntregaDto.class);
    when(entregasMapper.entregaToEntregaDto(entregaMock)).thenReturn(expectedDto);

    EntregaDto result = entregasService.registrarFalla(entregaId);

    assertThat(result).isEqualTo(expectedDto);
    verify(entregaMock, times(1)).pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    verify(eventPublisher, times(1)).publishEvent(any(EntregaFallidaEvent.class));
  }

  @Test
  void regresarDeposito_ShouldThrowEntregaNullException_IfEntregaWasNotFound()
  {
    ObjectId entregaId = new ObjectId();
    when(entregasRepository.getEntrega(entregaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.regresarDeposito(entregaId))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("The Entrega with ID " + entregaId + " was not found");
  }

  @Test
  void regresarDeposito_ShouldUpdateState_WhenEntregaExists()
  {
    ObjectId entregaId = new ObjectId();
    Entrega entregaMock = mock(Entrega.class);
    when(entregasRepository.getEntrega(entregaId)).thenReturn(entregaMock);

    EntregaDto expectedDto = mock(EntregaDto.class);
    when(entregasMapper.entregaToEntregaDto(entregaMock)).thenReturn(expectedDto);

    EntregaDto result = entregasService.regresarDeposito(entregaId);

    assertThat(result).isEqualTo(expectedDto);
    verify(entregaMock, times(1)).pasarSiguienteEstado(TipoEstado.PENDIENTE);
    verify(eventPublisher, never()).publishEvent(any());
  }
}
