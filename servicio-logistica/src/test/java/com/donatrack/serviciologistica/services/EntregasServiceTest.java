package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.batch.AsignacionRutasJob;
import com.donatrack.serviciologistica.batch.logging.BatchJobLogger;
import com.donatrack.serviciologistica.config.Deposito;
import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.entregas.estados.Estados;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.entregas.FotoEntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.exceptions.InvalidTransitionException;
import com.donatrack.serviciologistica.mappers.EntregasMapper;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import com.donatrack.serviciologistica.services.ObjectStorageService;
import com.donatrack.serviciologistica.services.implem.EntregasServiceImplem;
import com.donatrack.serviciologistica.services.implem.PublicadorService;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class EntregasServiceTest {

  @Mock
  private EntregasRepository entregasRepository;

  @Mock
  private EntregasMapper entregasMapper;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @Mock
  private PublicadorService publicadorService;

  @Mock
  private AsignacionRutasJob asignacionJob;

  @Mock
  private BatchJobLogger batchJobLogger;

  @InjectMocks
  private EntregasServiceImplem entregasService;

  @Test
  void empezarTraslado_ShouldThrowEntregaNullException_IfEntregaDiariaWasNotFound() {
    ObjectId entregaDiariaId = new ObjectId();
    when(entregasRepository.getEntregaDiaria(entregaDiariaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.empezarTraslado(entregaDiariaId))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("No se encontró la ruta diaria con ID " + entregaDiariaId);
  }

  @Test
  void empezarTraslado_ShouldUpdateStateAndPublishEvents_WhenEntregaDiariaExists() {
    ObjectId entregaDiariaId = new ObjectId();
    EntregaDiaria entregaDiariaMock = mock(EntregaDiaria.class);
    Entrega entregaMock1 = mock(Entrega.class);
    Entrega entregaMock2 = mock(Entrega.class);

    when(entregaMock1.getId()).thenReturn(0L);
    when(entregaMock2.getId()).thenReturn(0L);
    when(entregaDiariaMock.getEntregas()).thenReturn(List.of(entregaMock1, entregaMock2));

    when(entregasRepository.getEntregaDiaria(entregaDiariaId)).thenReturn(entregaDiariaMock);

    entregasService.empezarTraslado(entregaDiariaId);

    verify(entregaMock1, times(1)).pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    verify(entregaMock2, times(1)).pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    verify(eventPublisher, times(2)).publishEvent(any(EntregaIniciadaEvent.class));
    verify(publicadorService, times(2)).publicarDonacionEnTraslado(0L);
  }

  @Test
  @DisplayName("Failing Path: empezarTraslado lanza InvalidTransitionException si ya inició toda la ruta")
  void empezarTraslado_ShouldThrowInvalidTransition_WhenNoPendingDeliveries() {
    ObjectId entregaDiariaId = new ObjectId();
    EntregaDiaria entregaDiariaMock = mock(EntregaDiaria.class);
    Entrega entregaEnTraslado = mock(Entrega.class);

    when(entregaEnTraslado.getTipoEstado()).thenReturn(TipoEstado.EN_TRASLADO);
    when(entregaDiariaMock.getEntregas()).thenReturn(List.of(entregaEnTraslado));
    when(entregasRepository.getEntregaDiaria(entregaDiariaId)).thenReturn(entregaDiariaMock);

    assertThatThrownBy(() -> entregasService.empezarTraslado(entregaDiariaId))
        .isInstanceOf(InvalidTransitionException.class)
        .hasMessageContaining("pendientes");

    verify(entregasRepository, never()).guardarEntrega(any());
  }

  @Test
  void cargarFotos_ShouldThrowEntregaNullException_IfEntregaWasNotFound() {
    Long entregaId = 1L;
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("data:image/png;base64,iVBORw0KGgo="));
    when(entregasRepository.getEntrega(entregaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.cargarFotos(entregaId, dto))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("No se encontró la entrega con ID " + entregaId);
  }

  @Test
  void cargarFotos_ShouldUpdateStateAddFotosAndPublishEvent_WhenEntregaExists() {
    Long entregaId = 1L;
    Entrega entregaMock = mock(Entrega.class);
    List<String> fotos = List.of(
        "data:image/png;base64,iVBORw0KGgo=",
        "data:image/jpeg;base64,/9j/4A==");
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(fotos);

    when(entregasRepository.getEntrega(entregaId)).thenReturn(entregaMock);

    EntregaDto expectedDto = mock(EntregaDto.class);
    when(entregasMapper.entregaToEntregaDto(entregaMock)).thenReturn(expectedDto);

    EntregaDto result = entregasService.cargarFotos(entregaId, dto);

    assertThat(result).isEqualTo(expectedDto);
    verify(entregaMock, times(1)).pasarSiguienteEstado(TipoEstado.ENTREGADA);
    verify(entregaMock, times(1)).agregarFotos(fotos);
    verify(eventPublisher, times(1)).publishEvent(any(EntregaConfirmadaEvent.class));
    verify(publicadorService, times(1)).publicarDonacionEntregada(
        eq(entregaId),
        any(),
        any(),
        anyInt(),
        any(),
        eq(List.of("/api/entregas/1/fotos/0", "/api/entregas/1/fotos/1")));
  }

  @Test
  @DisplayName("Happy Path: cargarFotos publica payload enriquecido con URLs relativas y metadata")
  void cargarFotos_PublicaEventoEnriquecidoConUrlsRelativasYMetadata() {
    Entrega entrega = new Entrega(
        11L,
        3L,
        List.of(new Bien("Quesos", "", "unidades", 20)),
        "Calle Asborno 840",
        -34.35115,
        -58.7898,
        10.0,
        0.5,
        17L);
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("data:image/png;base64,iVBORw=="));
    EntregaDto esperado = new EntregaDto();

    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);
    when(entregasMapper.entregaToEntregaDto(entrega)).thenReturn(esperado);

    entregasService.cargarFotos(11L, dto);

    verify(publicadorService).publicarDonacionEntregada(
        11L,
        3L,
        17L,
        20,
        LocalDate.now(),
        List.of("/api/entregas/11/fotos/0"));
  }

  @Test
  @DisplayName("Happy Path: obtenerFoto decodifica Data URI PNG y Base64 crudo legacy")
  void obtenerFoto_DecodificaDataUriYBase64Legacy() {
    byte[] pngBytes = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A};
    byte[] jpgBytes = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
    Entrega entrega = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35, -58.78, 1.0, 0.1, 17L);
    entrega.agregarFotos(List.of(
        "data:image/png;base64," + Base64.getEncoder().encodeToString(pngBytes),
        Base64.getEncoder().encodeToString(jpgBytes)));

    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);

    FotoEntregaDto fotoPng = entregasService.obtenerFoto(11L, 0);
    FotoEntregaDto fotoJpg = entregasService.obtenerFoto(11L, 1);

    assertThat(fotoPng.contentType()).isEqualTo("image/png");
    assertThat(fotoPng.contenido()).isEqualTo(pngBytes);
    assertThat(fotoJpg.contentType()).isEqualTo("image/jpeg");
    assertThat(fotoJpg.contenido()).isEqualTo(jpgBytes);
  }

  @Test
  @DisplayName("Failing Path: obtenerFoto lanza EntregaNullException si indice no existe")
  void obtenerFoto_IndiceFueraDeRango_LanzaEntregaNullException() {
    Entrega entrega = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35, -58.78, 1.0, 0.1, 17L);
    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);

    assertThatThrownBy(() -> entregasService.obtenerFoto(11L, 0))
        .isInstanceOf(EntregaNullException.class);
  }

  @Test
  @DisplayName("Happy Path: obtenerRutasDiarias usa fallback cuando hoy no tiene rutas y Deposito CABA")
  void obtenerRutasDiarias_SinRutasHoy_UsaFallbackYDepositoCaba() {
    LocalDate hoy = LocalDate.now();
    Camion camion = new Camion(new ObjectId("6520a0000000000000000001"), 20.0, 3.0, 2000.0, "AB 123 CD");
    Entrega entregaActiva = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35115, -58.7898, 40.0, 0.8, 17L);
    entregaActiva.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    EntregaDiaria diaria = new EntregaDiaria(
        hoy.minusDays(2),
        camion,
        List.of(new Parada(1, entregaActiva, OffsetDateTime.now())),
        OffsetDateTime.now(),
        OffsetDateTime.now(),
        120,
        50);

    when(entregasRepository.getEntregasDiarias(hoy)).thenReturn(List.of());
    when(entregasRepository.getEntregasDiarias()).thenReturn(List.of(diaria));

    List<RutaDiariaDto> resultado = entregasService.obtenerRutasDiarias(hoy);

    assertThat(resultado).hasSize(1);
    assertThat(resultado.get(0).deposito().latitud()).isEqualTo(-34.6037);
    assertThat(resultado.get(0).deposito().longitud()).isEqualTo(-58.3845);
  }

  @Test
  void obtenerEntregasPorEstado_ShouldReturnListOfEntregaDto_WhenEntregasExist() {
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
  void obtenerRutasDiarias_ShouldMapAndSortStopsByNumber() {
    LocalDate hoy = LocalDate.of(2026, 11, 3);
    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    Camion camion = new Camion(camionId, 20.0, 3.0, 2000.0, "AB 123 CD");

    Entrega entrega2 = new Entrega(
        5L, 15L, List.of(), "Lujan", -34.57030, -59.10500, 240.0, 4.5, 2L);
    Entrega entrega1 = new Entrega(
        11L, 14L, List.of(), "Escobar", -34.35115, -58.78980, 40.0, 0.8, 1L);

    Parada parada2 = new Parada(2, entrega2, OffsetDateTime.now());
    Parada parada1 = new Parada(1, entrega1, OffsetDateTime.now());

    EntregaDiaria diaria = new EntregaDiaria(
        hoy,
        camion,
        List.of(parada2, parada1),
        OffsetDateTime.now(),
        OffsetDateTime.now(),
        120,
        50
    );

    when(entregasRepository.getEntregasDiarias(hoy)).thenReturn(List.of(diaria));

    List<RutaDiariaDto> resultado = entregasService.obtenerRutasDiarias(hoy);

    assertThat(resultado).hasSize(1);
    RutaDiariaDto ruta = resultado.get(0);
    assertThat(ruta.camionId()).isEqualTo("6520a0000000000000000001");
    assertThat(ruta.patente()).isEqualTo("AB 123 CD");
    assertThat(ruta.deposito().latitud()).isEqualTo(Deposito.LATITUD);
    assertThat(ruta.deposito().longitud()).isEqualTo(Deposito.LONGITUD);
    assertThat(ruta.paradas()).hasSize(2);
    assertThat(ruta.paradas().get(0).numero()).isEqualTo(1);
    assertThat(ruta.paradas().get(0).direccion()).isEqualTo("Escobar");
    assertThat(ruta.paradas().get(1).numero()).isEqualTo(2);
    assertThat(ruta.paradas().get(1).direccion()).isEqualTo("Lujan");
  }

  @Test
  @DisplayName("Happy Path: obtenerRutasDiarias consolida multiples rutas del mismo camion sin duplicarlo")
  void obtenerRutasDiarias_MultiplesRutasMismoCamion_ConsolidaParadasEnUnaSolaRuta() {
    LocalDate hoy = LocalDate.of(2026, 11, 25);
    ObjectId camion1Id = new ObjectId("6520a0000000000000000001");
    ObjectId camion2Id = new ObjectId("6520a0000000000000000002");
    Camion camion1 = new Camion(camion1Id, 20.0, 3.0, 5000.0, "AB 123 CD");
    Camion camion2 = new Camion(camion2Id, 15.0, 2.8, 3500.0, "EF 456 GH");

    Entrega entrega11 = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35115, -58.78980, 30.0, 0.6, 17L);
    Entrega entrega5 = new Entrega(
        5L, 15L, List.of(), "Lujan", -34.57030, -59.10500, 240.0, 4.5, 18L);
    Entrega entrega1 = new Entrega(
        1L, 3L, List.of(), "Rinconcito", -34.57070, -58.53700, 20.0, 0.4, 20L);
    Entrega entrega13 = new Entrega(
        13L, 4L, List.of(), "Lujan 2", -34.57030, -59.10500, 120.0, 2.8, 18L);

    OffsetDateTime inicio1 = OffsetDateTime.now().minusHours(2);
    OffsetDateTime inicio2 = OffsetDateTime.now().minusMinutes(30);

    EntregaDiaria rutaSeedCamion1 = new EntregaDiaria(
        hoy,
        camion1,
        List.of(
            new Parada(1, entrega11, inicio1.plusMinutes(45)),
            new Parada(2, entrega5, inicio1.plusHours(2))),
        inicio1,
        inicio1.plusHours(4),
        240,
        95
    );
    EntregaDiaria rutaPlanificadaCamion1 = new EntregaDiaria(
        hoy,
        camion1,
        List.of(
            new Parada(1, entrega1, inicio2.plusMinutes(30)),
            new Parada(2, entrega11, inicio2.plusMinutes(60))),
        inicio2,
        inicio2.plusHours(2),
        120,
        35
    );
    EntregaDiaria rutaCamion2 = new EntregaDiaria(
        hoy,
        camion2,
        List.of(new Parada(1, entrega13, inicio1.plusHours(1))),
        inicio1,
        inicio1.plusHours(3),
        180,
        60
    );

    when(entregasRepository.getEntregasDiarias(hoy))
        .thenReturn(List.of(rutaPlanificadaCamion1, rutaSeedCamion1, rutaCamion2));

    List<RutaDiariaDto> resultado = entregasService.obtenerRutasDiarias(hoy);

    assertThat(resultado).hasSize(2);
    RutaDiariaDto rutaCamion1 = resultado.get(0);
    assertThat(rutaCamion1.camionId()).isEqualTo("6520a0000000000000000001");
    assertThat(rutaCamion1.patente()).isEqualTo("AB 123 CD");
    assertThat(rutaCamion1.paradas())
        .extracting(p -> p.numero() + ":" + p.direccion())
        .containsExactly("1:Escobar", "2:Lujan", "3:Rinconcito");

    RutaDiariaDto segundaRuta = resultado.get(1);
    assertThat(segundaRuta.camionId()).isEqualTo("6520a0000000000000000002");
    assertThat(segundaRuta.paradas()).hasSize(1);
  }

  @Test
  @DisplayName("Happy Path: obtenerRutasChofer mapea IDs, estados, bienes y flag de pendientes")
  void obtenerRutasChofer_ShouldMapDriverPanelRoutes() {
    ObjectId entregaDiariaId = new ObjectId("6520b0000000000000000002");
    ObjectId camionId = new ObjectId("6520a0000000000000000002");
    Camion camion = new Camion(camionId, 15.0, 2.8, 3500.0, "EF 456 GH");

    Entrega entregaPendiente = new Entrega(
        4L, 14L, List.of(new Bien("Fideos", "", "paquetes", 80)),
        "Escobar", -34.35115, -58.78980, 40.0, 0.8, 1L);
    entregaPendiente.setCodigo("ENT-004");
    entregaPendiente.setEstado(Estados.getEstado(TipoEstado.PENDIENTE));

    EntregaDiaria diaria = new EntregaDiaria(
        LocalDate.now(),
        camion,
        List.of(new Parada(1, entregaPendiente, OffsetDateTime.now())),
        OffsetDateTime.now(),
        OffsetDateTime.now(),
        360,
        80
    );
    diaria.setId(entregaDiariaId);

    when(entregasRepository.getEntregasDiarias(any(LocalDate.class))).thenReturn(List.of(diaria));

    List<RutaChoferDto> rutas = entregasService.obtenerRutasChofer();

    assertThat(rutas).hasSize(1);
    RutaChoferDto ruta = rutas.get(0);
    assertThat(ruta.entregaDiariaId()).isEqualTo("6520b0000000000000000002");
    assertThat(ruta.patente()).isEqualTo("EF 456 GH");
    assertThat(ruta.tieneEntregasPendientes()).isTrue();
    assertThat(ruta.paradas()).hasSize(1);
    assertThat(ruta.paradas().get(0).entregaId()).isEqualTo(4L);
    assertThat(ruta.paradas().get(0).estado()).isEqualTo("PENDIENTE");
    assertThat(ruta.paradas().get(0).bienes()).containsExactly("80 paquetes - Fideos");
  }

  @Test
  void registrarFalla_ShouldThrowIllegalArgument_WhenMotivoIsBlank() {
    assertThatThrownBy(() -> entregasService.registrarFalla(1L, "   "))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("motivo");

    verify(entregasRepository, never()).guardarEntrega(any());
  }

  @Test
  void registrarFalla_ShouldThrowEntregaNullException_IfEntregaWasNotFound() {
    Long entregaId = 1L;
    when(entregasRepository.getEntrega(entregaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.registrarFalla(entregaId, "Sede cerrada"))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("No se encontró la entrega con ID " + entregaId);
  }

  @Test
  void registrarFalla_ShouldUpdateStateMotivoAndPublishEvent_WhenEntregaExists() {
    Long entregaId = 1L;
    String motivo = "Se tocó timbre y nadie respondió";
    Entrega entregaMock = mock(Entrega.class);
    when(entregasRepository.getEntrega(entregaId)).thenReturn(entregaMock);

    EntregaDto expectedDto = mock(EntregaDto.class);
    when(entregasMapper.entregaToEntregaDto(entregaMock)).thenReturn(expectedDto);

    EntregaDto result = entregasService.registrarFalla(entregaId, " " + motivo + " ");

    assertThat(result).isEqualTo(expectedDto);
    verify(entregaMock, times(1)).pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    verify(entregaMock, times(1)).setMotivoFalla(motivo);
    ArgumentCaptor<EntregaFallidaEvent> eventCaptor =
        ArgumentCaptor.forClass(EntregaFallidaEvent.class);
    verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().getEntregaId()).isEqualTo(entregaId);
    assertThat(eventCaptor.getValue().getMotivo()).isEqualTo(motivo);
    verify(publicadorService, times(1)).publicarDonacionFallida(entregaId, motivo);
  }

  @Test
  void regresarDeposito_ShouldThrowEntregaNullException_IfEntregaWasNotFound() {
    Long entregaId = 1L;
    when(entregasRepository.getEntrega(entregaId)).thenReturn(null);

    assertThatThrownBy(() -> entregasService.regresarDeposito(entregaId))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("No se encontró la entrega con ID " + entregaId);
  }

  @Test
  void regresarDeposito_ShouldUpdateState_WhenEntregaExists() {
    Long entregaId = 1L;
    Entrega entregaMock = mock(Entrega.class);
    when(entregasRepository.getEntrega(entregaId)).thenReturn(entregaMock);

    EntregaDto expectedDto = mock(EntregaDto.class);
    when(entregasMapper.entregaToEntregaDto(entregaMock)).thenReturn(expectedDto);

    EntregaDto result = entregasService.regresarDeposito(entregaId);

    assertThat(result).isEqualTo(expectedDto);
    verify(entregaMock, times(1)).pasarSiguienteEstado(TipoEstado.DEVUELTA_DEPOSITO);
    verify(entregaMock, times(1)).setMotivoFalla(null);
    verify(entregasRepository, times(1)).guardarEntrega(entregaMock);
    verify(eventPublisher, never()).publishEvent(any());
    verify(publicadorService, times(1)).publicarDonacionEnDeposito(entregaId);
  }

  @Test
  @DisplayName("Happy Path: crearEntregaConDonacion reactiva entrega DEVUELTA_DEPOSITO")
  void crearEntregaConDonacion_CuandoEstaDevueltaDeposito_ActualizaYReactivaPendiente() {
    Entrega entregaExistente = new Entrega(
        13L,
        4L,
        List.of(new Bien("Pupitres viejos", "", "unidades", 5)),
        "Destino Anterior 123",
        -34.57,
        -59.10,
        10.0,
        0.5,
        18L);
    entregaExistente.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entregaExistente.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    entregaExistente.setMotivoFalla("Cerrado");
    entregaExistente.pasarSiguienteEstado(TipoEstado.DEVUELTA_DEPOSITO);

    DonacionAsignadaRequest reasignacion = new DonacionAsignadaRequest(
        13L,
        4L,
        List.of(new BienDto("Pupitres nuevos", "unidades", 12)),
        "Nuevo Destino 456",
        -34.61,
        -58.42,
        18.0,
        0.9,
        19L,
        19L);

    when(entregasRepository.getEntrega(13L)).thenReturn(entregaExistente);
    entregasService.crearEntregaConDonacion(reasignacion);

    verify(entregasRepository, times(1)).guardarEntrega(entregaExistente);
    assertThat(entregaExistente.getTipoEstado()).isEqualTo(TipoEstado.PENDIENTE);
    assertThat(entregaExistente.getDestino()).isEqualTo("Nuevo Destino 456");
    assertThat(entregaExistente.getEntidadBeneficiariaId()).isEqualTo(19L);
    assertThat(entregaExistente.getEntidadUsuarioId()).isEqualTo(19L);
    assertThat(entregaExistente.getMotivoFalla()).isNull();
    assertThat(entregaExistente.getBienes()).hasSize(1);
    assertThat(entregaExistente.getBienes().getFirst().getDescripcion())
        .isEqualTo("Pupitres nuevos");
  }

  @Test
  @DisplayName("Happy Path: crearEntregaConDonacion crea entrega PENDIENTE e ignora duplicados")
  void crearEntregaConDonacion_CreaPendienteYEsIdempotente() {
    BienDto bien = new BienDto("Sillas ergonómicas", "unidades", 10);
    DonacionAsignadaRequest req = new DonacionAsignadaRequest(
        2L,
        4L,
        List.of(bien),
        "Calle Asborno 840, Escobar",
        -34.35115,
        -58.7898,
        15.0,
        0.5,
        1L,
        17L);

    when(entregasRepository.getEntrega(2L)).thenReturn(null);
    entregasService.crearEntregaConDonacion(req);

    ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
    verify(entregasRepository).guardarEntrega(captor.capture());
    Entrega guardada = captor.getValue();
    assertThat(guardada.getId()).isEqualTo(2L);
    assertThat(guardada.getDonanteId()).isEqualTo(4L);
    assertThat(guardada.getEntidadBeneficiariaId()).isEqualTo(1L);
    assertThat(guardada.getEntidadUsuarioId()).isEqualTo(17L);
    assertThat(guardada.getTipoEstado()).isEqualTo(TipoEstado.PENDIENTE);
    assertThat(guardada.getBienes()).hasSize(1);
    assertThat(guardada.getCodigo()).isEqualTo("ENT-002");

    when(entregasRepository.getEntrega(2L)).thenReturn(guardada);
    entregasService.crearEntregaConDonacion(req);
    verify(entregasRepository, times(1)).guardarEntrega(any());
  }

  @Test
  @DisplayName("crearEntregaConDonacion genera bien por defecto y codigo cuando bienes viene vacio")
  void crearEntregaConDonacion_ConCamposOpcionalesYFallback_CreaBienPorDefectoYCodigo() {
    DonacionAsignadaRequest req = new DonacionAsignadaRequest(
        9L,
        null,
        List.of(),
        null,
        -34.60,
        -58.38,
        0.0,
        0.0,
        18L,
        25L,
        "ENT-009-CUSTOM",
        "Ropa de abrigo",
        "Comedor San Cayetano");

    when(entregasRepository.getEntrega(9L)).thenReturn(null);
    entregasService.crearEntregaConDonacion(req);

    ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
    verify(entregasRepository).guardarEntrega(captor.capture());
    Entrega guardada = captor.getValue();
    assertThat(guardada.getId()).isEqualTo(9L);
    assertThat(guardada.getCodigo()).isEqualTo("ENT-009-CUSTOM");
    assertThat(guardada.getDestino()).isEqualTo("Comedor San Cayetano");
    assertThat(guardada.getPesoKg()).isEqualTo(1.0);
    assertThat(guardada.getVolumenM3()).isEqualTo(0.1);
    assertThat(guardada.getBienes()).hasSize(1);
    assertThat(guardada.getBienes().get(0).getDescripcion()).isEqualTo("Ropa de abrigo");
  }

  @Test
  @DisplayName("Happy Path: planificarRutasAsync ejecuta AsignacionRutasJob")
  void planificarRutasAsync_ShouldExecuteJob() {
    when(asignacionJob.ejecutar()).thenReturn(null);

    entregasService.planificarRutasAsync();

    verify(asignacionJob, timeout(2000).times(1)).ejecutar();
  }

  @Test
  @DisplayName("Failing Path: cargarFotos rechaza entidad no asignada sin mutar estado")
  void cargarFotos_OtraEntidad_LanzaAccesoDenegado() {
    Entrega entrega = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35, -58.78, 1.0, 0.1, 17L);
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);

    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("data:image/png;base64,iVBORw0KGgo="));
    UsuarioAutenticadoJwt otraEntidad = new UsuarioAutenticadoJwt(18L, "ENTIDAD_BENEFICIARIA");

    assertThatThrownBy(() -> entregasService.cargarFotos(11L, dto, otraEntidad))
        .isInstanceOf(AccesoDenegadoException.class);
    verify(entregasRepository, never()).guardarEntrega(any());
  }

  @Test
  @DisplayName("Happy Path: cargarFotos permite entidad por entidadUsuarioId y ADMIN")
  void cargarFotos_EntidadUsuarioIdYAdmin_Permitidos() {
    Entrega entrega = new Entrega(
        14L, 5L, List.of(), "Piletones", -34.66, -58.44, 1.0, 0.1, 21L);
    entrega.setEntidadUsuarioId(23L);
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    when(entregasRepository.getEntrega(14L)).thenReturn(entrega);
    when(entregasMapper.entregaToEntregaDto(entrega)).thenReturn(new EntregaDto());

    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("data:image/png;base64,iVBORw0KGgo="));
    entregasService.cargarFotos(14L, dto, new UsuarioAutenticadoJwt(23L, "ENTIDAD_BENEFICIARIA"));

    verify(entregasRepository).guardarEntrega(entrega);

    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    entregasService.cargarFotos(14L, dto, new UsuarioAutenticadoJwt(1L, "ADMIN"));
    verify(entregasRepository, times(2)).guardarEntrega(entrega);
  }

  @Test
  @DisplayName("Failing Path: cargarFotos rechaza archivos inválidos sin cambiar estado ni persistir")
  void cargarFotos_ContenidoInvalido_LanzaIllegalArgumentSinMutarEstado() {
    Entrega entrega = new Entrega(
        16L, 5L, List.of(), "Escobar", -34.35, -58.78, 1.0, 0.1, 17L);
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    when(entregasRepository.getEntrega(16L)).thenReturn(entrega);
    UsuarioAutenticadoJwt entidad = new UsuarioAutenticadoJwt(17L, "ENTIDAD_BENEFICIARIA");

    List<String> invalidos = List.of(
        "",
        "no-es-una-imagen-ni-base64!!!",
        "data:image/png;base64,ZXN0byBubyBlcyBpbWFnZW4=",
        "data:text/plain;base64,aG9sYQ==",
        Base64.getEncoder().encodeToString(new byte[5 * 1024 * 1024 + 1]));

    for (String payloadInvalido : invalidos) {
      EntregaConfirmadaDto dtoInvalido = new EntregaConfirmadaDto(List.of(payloadInvalido));
      assertThatThrownBy(() -> entregasService.cargarFotos(16L, dtoInvalido, entidad))
          .isInstanceOf(IllegalArgumentException.class);
    }

    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.EN_TRASLADO);
    assertThat(entrega.getFotos()).isEmpty();
    verify(entregasRepository, never()).guardarEntrega(any());
    verify(publicadorService, never())
        .publicarDonacionEntregada(any(), any(), any(), anyInt(), any(), any());
  }

  @Test
  @DisplayName("Ownership en registrarFalla: rechaza otra entidad, permite entidad asignada y chofer")
  void registrarFalla_ValidaOwnership() {
    Entrega entrega = new Entrega(
        11L, 3L, List.of(), "Escobar", -34.35, -58.78, 1.0, 0.1, 17L);
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);
    when(entregasMapper.entregaToEntregaDto(entrega)).thenReturn(new EntregaDto());

    assertThatThrownBy(() -> entregasService.registrarFalla(
        11L, "Cerrado", new UsuarioAutenticadoJwt(18L, "ENTIDAD_BENEFICIARIA")))
        .isInstanceOf(AccesoDenegadoException.class);

    entregasService.registrarFalla(
        11L, "Cerrado", new UsuarioAutenticadoJwt(17L, "ENTIDAD_BENEFICIARIA"));
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    entregasService.registrarFalla(11L, "Cerrado", new UsuarioAutenticadoJwt(21L, "CHOFER"));

    verify(entregasRepository, times(2)).guardarEntrega(entrega);
  }

  @Test
  @DisplayName("Happy y Failing Path: valida foto antes de ObjectStorage y propaga URL CDN")
  void cargarFotos_ConObjectStorage_ValidaAntesYPublicaUrlCdn() {
    ObjectStorageService storage = mock(ObjectStorageService.class);
    EntregasServiceImplem serviceConStorage = new EntregasServiceImplem(
        entregasRepository,
        entregasMapper,
        eventPublisher,
        publicadorService,
        asignacionJob,
        batchJobLogger,
        storage);

    Entrega entrega = new Entrega(
        16L,
        5L,
        List.of(new Bien("Camperas", "", "unidades", 25)),
        "Calle Asborno 840",
        -34.35115,
        -58.7898,
        10.0,
        0.5,
        17L);
    entrega.setEstado(Estados.getEstado(TipoEstado.EN_TRASLADO));
    when(entregasRepository.getEntrega(16L)).thenReturn(entrega);

    EntregaConfirmadaDto invalido = new EntregaConfirmadaDto(List.of("no-es-una-imagen"));
    assertThatThrownBy(() -> serviceConStorage.cargarFotos(
        16L, invalido, new UsuarioAutenticadoJwt(17L, "ENTIDAD_BENEFICIARIA")))
        .isInstanceOf(IllegalArgumentException.class);
    verify(storage, never()).almacenarImagen(any(), any());

    String fotoPng = "data:image/png;base64,iVBORw0KGgo=";
    String cdnUrl = "https://cdn.example.com/storage/v1/object/public/assets/entregas/16/foto.png";
    when(storage.almacenarImagen(fotoPng, "entregas/16")).thenReturn(cdnUrl);
    when(entregasMapper.entregaToEntregaDto(entrega)).thenReturn(new EntregaDto());

    serviceConStorage.cargarFotos(
        16L,
        new EntregaConfirmadaDto(List.of(fotoPng)),
        new UsuarioAutenticadoJwt(17L, "ENTIDAD_BENEFICIARIA"));

    verify(storage).almacenarImagen(fotoPng, "entregas/16");
    verify(publicadorService).publicarDonacionEntregada(
        16L, 5L, 17L, 25, LocalDate.now(), List.of(cdnUrl));
  }

  @Test
  @DisplayName("Happy Path: obtenerFoto retorna redirección externa cuando la foto es URL CDN")
  void obtenerFoto_CuandoEsUrlCdn_RetornaRedireccion() {
    String urlCdn = "https://proyecto.supabase.co/storage/v1/object/public/assets/entregas/20/a.png";
    Entrega entrega = new Entrega(
        20L, 8L, List.of(), "San Martín", -34.57, -58.53, 1.0, 0.1, 20L);
    entrega.agregarFotos(List.of(urlCdn));
    when(entregasRepository.getEntrega(20L)).thenReturn(entrega);

    var foto = entregasService.obtenerFoto(20L, 0);

    assertThat(foto.esUrlExterna()).isTrue();
    assertThat(foto.urlExterna()).isEqualTo(urlCdn);
  }

  @Test
  @DisplayName("Failing Path: obtenerFoto lanza EntregaNullException si la URL externa no tiene host")
  void obtenerFoto_CuandoUrlSinHost_LanzaEntregaNullException() {
    Entrega entrega = new Entrega(
        20L, 8L, List.of(), "San Martín", -34.57, -58.53, 1.0, 0.1, 20L);
    entrega.agregarFotos(List.of("https:///sin-host"));
    when(entregasRepository.getEntrega(20L)).thenReturn(entrega);

    assertThatThrownBy(() -> entregasService.obtenerFoto(20L, 0))
        .isInstanceOf(EntregaNullException.class)
        .hasMessageContaining("URL de foto inválida");
  }

  @Test
  @DisplayName("Replanificación: crearEntregaConDonacion marca parada previa como replanificada")
  void crearEntregaConDonacion_CuandoReactiva_MarcaParadaPreviaReplanificada() {
    Entrega entrega = new Entrega(
        10L, 6L, List.of(), "Viejo", -34.57, -58.53, 35.0, 1.5, 20L);
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    entrega.pasarSiguienteEstado(TipoEstado.DEVUELTA_DEPOSITO);

    Camion camion = new Camion(
        new ObjectId("6520a0000000000000000001"), 20.0, 3.0, 5000.0, "AB 123 CD");
    Parada paradaVieja = new Parada(1, entrega, OffsetDateTime.now().minusDays(1));
    EntregaDiaria rutaVieja = new EntregaDiaria(
        LocalDate.now().minusDays(1),
        camion,
        List.of(paradaVieja),
        OffsetDateTime.now().minusDays(1),
        OffsetDateTime.now().minusDays(1).plusHours(2),
        120,
        30.0);

    when(entregasRepository.getEntrega(10L)).thenReturn(entrega);
    when(entregasRepository.getEntregasDiarias()).thenReturn(List.of(rutaVieja));

    DonacionAsignadaRequest req = new DonacionAsignadaRequest(
        10L,
        6L,
        List.of(new BienDto("Frazadas", "unidades", 25)),
        "Plumerillo 3995",
        -34.66,
        -58.44,
        35.0,
        1.5,
        21L,
        23L);

    entregasService.crearEntregaConDonacion(req);

    assertThat(paradaVieja.isReplanificada()).isTrue();
    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.PENDIENTE);
    verify(entregasRepository).guardarEntregaDiaria(rutaVieja);
    verify(entregasRepository).guardarEntrega(entrega);
  }
}
