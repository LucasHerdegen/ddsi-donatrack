package com.donatrack.servicioincentivos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicioincentivos.config.RabbitMQConfig;
import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.dto.CategoriaCambiadaEvento;
import com.donatrack.servicioincentivos.dto.DonacionAsignadaEvento;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionFallidaEvento;
import com.donatrack.servicioincentivos.dto.InsigniaObtenidaEvento;
import com.donatrack.servicioincentivos.dto.MisionCumplidaEvento;
import com.donatrack.servicioincentivos.exceptions.DonacionNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.InsigniaJpaRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.implem.DonacionServiceImplem;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DonacionServiceTest {

  @Mock
  private DonanteRepository donanteRepository;

  @Mock
  private AmqpTemplate rabbitTemplate;

  @Mock
  private categoriaDonateJpaRepository categoriaRepository;

  @Mock
  private NotificacionInsigniaN8nService notificacionInsigniaN8nService;

  @Mock
  private InsigniaJpaRepository insigniaJpaRepository;

  @InjectMocks
  private DonacionServiceImplem donacionService;

  private CategoriaDonante sostenedor;
  private Mision granAporte;
  private Mision rachaConstante;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(donacionService, "exchange", "eventos");
    ReflectionTestUtils.setField(donacionService, "routingKeyMisionCumplida", "mision.cumplida");
    ReflectionTestUtils.setField(donacionService, "routingKeyInsignia", "insignia.cumplida");
    ReflectionTestUtils.setField(donacionService, "routingKeyCategoria", "cambio.categoria");

    CategoriaDonante colaborador = new CategoriaDonante("Colaborador", 1);
    colaborador.setIdCat(1L);
    sostenedor = new CategoriaDonante("Sostenedor", 2);
    sostenedor.setIdCat(2L);

    Insignia habil = new Insignia(3L, "Hábil Donador", "Más de 50 bienes", "habil.svg", null);
    Insignia frecuente =
        new Insignia(2L, "Donante Frecuente", "3 meses seguidos", "frecuente.svg", null);
    granAporte =
        new Mision(2L, "Gran Aporte", "Dona más de 50", habil, 50, new HabilDonador(), 3L,
            colaborador);
    rachaConstante =
        new Mision(3L, "Racha Constante", "3 meses", frecuente, 3, new Racha(), 4L, sostenedor);
  }

  private Donante valentina() {
    CategoriaDonante colaborador = new CategoriaDonante("Colaborador", 1);
    colaborador.setIdCat(1L);
    return new Donante(7L, "Valentina García", colaborador, granAporte);
  }

  @Test
  void crearGranAporteEnDepositoNoCompletaYEntregarSiOtorgaInsigniaYUrl() {
    Donante donante = valentina();
    when(donanteRepository.getDonante(7L)).thenReturn(donante);
    when(donanteRepository.getMision(3L)).thenReturn(rachaConstante);
    when(categoriaRepository.findById(2L)).thenReturn(Optional.of(sostenedor));
    when(notificacionInsigniaN8nService.publicarInsignia(any(InsigniaObtenidaEvento.class)))
        .thenReturn(Optional.of("https://mastodon.social/@donatrack/123456"));
    doAnswer(invocation -> {
      Donante guardado = invocation.getArgument(0);
      guardado.getInsigniasObtenidas().forEach(
          i -> ReflectionTestUtils.setField(i, "id", 200L));
      return null;
    }).when(donanteRepository).guardar(donante);

    donacionService.procesarEventoDonacion(
        new DonacionEventoRequest(500L, 7L, "Alimentos", 60, LocalDate.now()));

    assertEquals("Colaborador", donante.getCategoria().getNombre());
    assertEquals(0, donante.getInsigniasObtenidas().size());
    verify(notificacionInsigniaN8nService, never())
        .publicarInsignia(any(InsigniaObtenidaEvento.class));

    donacionService.procesarDonacionEntregada(
        500L,
        new DonacionEntregadaRequest(500L, 7L, 17L, "Alimentos", 60, LocalDate.now()));

    assertEquals("Sostenedor", donante.getCategoria().getNombre());
    assertEquals(3L, donante.getMisionActual().getId());
    assertEquals(1, donante.getInsigniasObtenidas().size());
    assertEquals(1, donante.getMisionActual().estadoActual(donante));
    verify(insigniaJpaRepository).actualizarUrlPublicacion(
        200L, "https://mastodon.social/@donatrack/123456");
    verify(rabbitTemplate).convertAndSend(
        eq("eventos"), eq("mision.cumplida"), any(MisionCumplidaEvento.class));
    verify(rabbitTemplate).convertAndSend(eq("eventos"), eq("insignia.cumplida"),
        argThat((Object payload) -> payload instanceof InsigniaObtenidaEvento e
            && e.idUsuario() == 7L
            && "Hábil Donador".equals(e.nombreInsignia())
            && "https://mastodon.social/@donatrack/123456".equals(e.urlPublicacion())));
    verify(rabbitTemplate).convertAndSend(
        eq("eventos"), eq("cambio.categoria"), any(CategoriaCambiadaEvento.class));
    verify(notificacionInsigniaN8nService).publicarInsignia(argThat(evento ->
        evento.idUsuario() == 7L
            && "Valentina García".equals(evento.nombreDonante())
            && "Hábil Donador".equals(evento.nombreInsignia())
            && "Más de 50 bienes".equals(evento.descripcion())));
  }

  @Test
  void resolverIdDeInsigniaTrasMergeDeJpaPersisteUrlPublicacion() {
    Donante donante = valentina();
    donante.agregarInsignia(
        new Insignia(112L, "Primera Donación", "Primera", "star.svg", LocalDate.of(2026, 10, 15)));
    donante.nuevaDonacion(
        new Donacion(505L, 17L, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 60));

    when(donanteRepository.getDonante(7L)).thenReturn(donante);
    when(donanteRepository.getMision(3L)).thenReturn(rachaConstante);
    when(categoriaRepository.findById(2L)).thenReturn(Optional.of(sostenedor));
    when(notificacionInsigniaN8nService.publicarInsignia(any(InsigniaObtenidaEvento.class)))
        .thenReturn(Optional.of("https://mastodon.social/@donatrack/777888"));
    when(donanteRepository.guardar(donante)).thenAnswer(invocation -> {
      // Simula EntityManager.merge: la instancia retornada tiene copia con ID generado,
      // mientras la insignia transitoria original conserva id == null.
      Donante copiaGestionada = new Donante(7L, "Valentina García", sostenedor, rachaConstante);
      copiaGestionada.agregarInsignia(
          new Insignia(112L, "Primera Donación", "Primera", "star.svg", LocalDate.of(2026, 10, 15)));
      copiaGestionada.agregarInsignia(
          new Insignia(301L, "Hábil Donador", "Más de 50 bienes", "habil.svg", LocalDate.now()));
      return copiaGestionada;
    });

    donacionService.procesarDonacionEntregada(
        505L,
        new DonacionEntregadaRequest(505L, 7L, 17L, "Alimentos", 60, LocalDate.now()));

    verify(insigniaJpaRepository).actualizarUrlPublicacion(
        301L, "https://mastodon.social/@donatrack/777888");
  }

  @Test
  void unaDonacionChicaNoCumpleNiNotifica() {
    Donante donante = valentina();
    when(donanteRepository.getDonante(7L)).thenReturn(donante);

    donacionService.procesarEventoDonacion(
        new DonacionEventoRequest(501L, 7L, "Alimentos", 10, LocalDate.now()));

    assertEquals("Colaborador", donante.getCategoria().getNombre());
    assertEquals(2L, donante.getMisionActual().getId());
    verify(rabbitTemplate, never())
        .convertAndSend(any(String.class), any(String.class), any(Object.class));
    verify(notificacionInsigniaN8nService, never())
        .publicarInsignia(any(InsigniaObtenidaEvento.class));
    verify(donanteRepository).guardar(donante);
  }

  @Test
  void laEntregaSinDonanteSeResuelvePorLaDonacion() {
    CategoriaDonante colaborador = new CategoriaDonante("Colaborador", 1);
    colaborador.setIdCat(1L);
    Insignia primera = new Insignia(1L, "Primera Donación", "desc", "star.svg", null);
    Mision primeraAyuda = new Mision(
        1L, "Primera Ayuda", "desc", primera, 1, new DonacionesExitosas(), null, colaborador);
    Donante donante = new Donante(8L, "Diego", colaborador, primeraAyuda);
    donante.nuevaDonacion(
        new Donacion(600L, null, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 5));
    when(donanteRepository.getDonantePorDonacion(600L)).thenReturn(donante);

    donacionService.procesarDonacionEntregada(
        600L, new DonacionEntregadaRequest(600L, null, null, null, 0, null));

    assertEquals(
        EstadoDonacion.ENTREGADA, donante.getHistorialDonaciones().getFirst().getEstado());
    assertNull(donante.getMisionActual());
    verify(rabbitTemplate).convertAndSend(
        eq("eventos"), eq("insignia.cumplida"), any(InsigniaObtenidaEvento.class));
    verify(notificacionInsigniaN8nService).publicarInsignia(
        new InsigniaObtenidaEvento(8L, "Diego", "Primera Donación", "desc", "star.svg"));
    verify(donanteRepository).guardar(donante);
  }

  @Test
  void unaEntregaDeUnaDonacionDesconocidaFallaSinGuardar() {
    when(donanteRepository.getDonantePorDonacion(999L)).thenReturn(null);

    assertThrows(DonacionNotFoundException.class, () ->
        donacionService.procesarDonacionEntregada(
            999L, new DonacionEntregadaRequest(999L, null, null, null, 0, null)));
    verify(donanteRepository, never()).guardar(any());
  }

  @Test
  void donacionFallidaCambiaEstadoYPersiste() {
    Donante donante = valentina();
    donante.nuevaDonacion(
        new Donacion(700L, 18L, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 10));
    when(donanteRepository.getDonantePorDonacion(700L)).thenReturn(donante);

    donacionService.procesarDonacionFallida(new DonacionFallidaEvento(700L, "Cerrado"));

    assertEquals(
        EstadoDonacion.FALLIDA, donante.getHistorialDonaciones().getFirst().getEstado());
    verify(donanteRepository).guardar(donante);
  }

  @Test
  void asignacionDeDonacionSemillaFaltanteLaRegistraYVinculaEntidad() {
    Donante donante = valentina();
    when(donanteRepository.getDonante(7L)).thenReturn(donante);

    donacionService.procesarDonacionAsignada(new DonacionAsignadaEvento(2L, 7L, 18L));

    assertTrue(donante.tieneDonacion(2L));
    assertEquals(18L, donante.getDonaciones().getFirst().getEntidadBeneficiariaId());
    verify(donanteRepository).guardar(donante);
  }

  @Test
  void entregaDeDonacionFaltanteConDonanteIdHaceUpsertYMarcaEntregada() {
    Donante donante = valentina();
    when(donanteRepository.getDonante(7L)).thenReturn(donante);

    donacionService.procesarDonacionEntregada(
        11L,
        new DonacionEntregadaRequest(11L, 7L, 17L, "Alimentos", 20, LocalDate.of(2026, 11, 23)));

    assertTrue(donante.tieneDonacion(11L));
    assertEquals(
        EstadoDonacion.ENTREGADA, donante.getHistorialDonaciones().getFirst().getEstado());
    assertEquals(17L, donante.getHistorialDonaciones().getFirst().getEntidadBeneficiariaId());
    verify(donanteRepository).guardar(donante);
  }

  @Test
  void messageConverterDeserializaPayloadEnriquecidoConFotosYFechaIso() {
    MessageConverter converter = new RabbitMQConfig().jsonMessageConverter();
    String json = """
        {
          "donacionId": 11,
          "donanteId": 3,
          "entidadBeneficiariaId": 17,
          "cantidadItems": 20,
          "fecha": "2026-11-23",
          "fotos": ["/api/entregas/11/fotos/0"]
        }
        """;
    MessageProperties props = new MessageProperties();
    props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
    props.setInferredArgumentType(DonacionEntregadaRequest.class);
    Message message = new Message(json.getBytes(StandardCharsets.UTF_8), props);

    Object resultado = converter.fromMessage(message);

    assertTrue(resultado instanceof DonacionEntregadaRequest);
    DonacionEntregadaRequest req = (DonacionEntregadaRequest) resultado;
    assertEquals(11L, req.donacionId());
    assertEquals(3L, req.donanteId());
    assertEquals(17L, req.entidadBeneficiariaId());
    assertEquals(20, req.cantidadItems());
    assertEquals(LocalDate.of(2026, 11, 23), req.fecha());
  }
}
