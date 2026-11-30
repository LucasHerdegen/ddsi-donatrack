package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.serviciologistica.batch.AsignacionRutasJob;
import com.donatrack.serviciologistica.batch.logging.BatchJobLogger;
import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.mappers.EntregasMapper;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.implem.EntregasServiceImplem;
import com.donatrack.serviciologistica.services.implem.ObjectStorageServiceImplem;
import com.donatrack.serviciologistica.services.implem.PublicadorService;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ObjectStorageServiceTest {

  private static final String SUPABASE_URL = "https://proyecto-ejemplo.supabase.co";
  private static final String SUPABASE_KEY = "sb_secret_test_key";
  private static final String BUCKET = "assets";
  private static final String DATA_URI_JPG = "data:image/jpeg;base64,"
      + Base64.getEncoder().encodeToString(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

  private RestClient.Builder builder;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    builder = RestClient.builder();
    mockServer = MockRestServiceServer.bindTo(builder).build();
  }

  @Test
  @DisplayName("Happy Path: sube foto de entrega a Supabase Storage y retorna URL pública de CDN")
  void almacenarImagen_DataUriEntrega_SubeYDevuelveUrlCdn() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    mockServer.expect(requestTo(startsWith(
            SUPABASE_URL + "/storage/v1/object/assets/entregas/104/")))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + SUPABASE_KEY))
        .andExpect(header("apikey", SUPABASE_KEY))
        .andExpect(header("x-upsert", "true"))
        .andExpect(header("cache-control", "max-age=3600"))
        .andRespond(withSuccess("{\"Key\":\"assets/entregas/104/1.jpg\"}", MediaType.APPLICATION_JSON));

    String url = service.almacenarImagen(DATA_URI_JPG, "entregas/104");

    assertThat(url)
        .startsWith(SUPABASE_URL + "/storage/v1/object/public/assets/entregas/104/")
        .endsWith(".jpg");
    mockServer.verify();
  }

  @Test
  @DisplayName("Resiliencia: ante HTTP 500 de Supabase degrada a Base64 sin romper la entrega")
  void almacenarImagen_ErrorSupabase_DegradaABase64() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    mockServer.expect(requestTo(startsWith(
            SUPABASE_URL + "/storage/v1/object/assets/entregas/104/")))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withServerError());

    String resultado = service.almacenarImagen(DATA_URI_JPG, "entregas/104");

    assertThat(resultado).isEqualTo(DATA_URI_JPG);
    mockServer.verify();
  }

  @Test
  @DisplayName("Integración: EntregasServiceImplem guarda y publica la URL CDN devuelta por ObjectStorage")
  void cargarFotos_ConObjectStorage_PersisteYPublicaUrlCdn() {
    EntregasRepository entregasRepository = mock(EntregasRepository.class);
    EntregasMapper entregasMapper = mock(EntregasMapper.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    PublicadorService publicadorService = mock(PublicadorService.class);
    AsignacionRutasJob asignacionJob = mock(AsignacionRutasJob.class);
    BatchJobLogger batchJobLogger = mock(BatchJobLogger.class);
    ObjectStorageService objectStorageService = mock(ObjectStorageService.class);

    EntregasServiceImplem entregasService = new EntregasServiceImplem(
        entregasRepository,
        entregasMapper,
        eventPublisher,
        publicadorService,
        asignacionJob,
        batchJobLogger,
        objectStorageService);

    Entrega entrega = new Entrega(
        104L,
        3L,
        List.of(new Bien("Alimentos", "", "unidades", 10)),
        "Calle Falsa 123",
        -34.60,
        -58.38,
        5.0,
        0.2,
        17L);
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);

    String urlCdn = SUPABASE_URL + "/storage/v1/object/public/assets/entregas/104/foto-1.jpg";
    when(entregasRepository.getEntrega(104L)).thenReturn(entrega);
    when(objectStorageService.almacenarImagen(DATA_URI_JPG, "entregas/104")).thenReturn(urlCdn);
    when(entregasMapper.entregaToEntregaDto(entrega)).thenReturn(mock(EntregaDto.class));

    entregasService.cargarFotos(104L, new EntregaConfirmadaDto(List.of(DATA_URI_JPG)));

    assertThat(entrega.getFotos()).containsExactly(urlCdn);
    verify(publicadorService).publicarDonacionEntregada(
        eq(104L),
        eq(3L),
        eq(17L),
        anyInt(),
        any(),
        eq(List.of(urlCdn)));
  }

  @Test
  @DisplayName("Failing Path: MIME falsificado o SVG sin magic bytes válidos no se sube a Supabase")
  void almacenarImagen_ContenidoNoImagen_NoSubeASupabase() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    String textoConMimeFalso = "data:image/jpeg;base64,"
        + Base64.getEncoder().encodeToString("texto plano".getBytes(StandardCharsets.UTF_8));
    String svgPayload = "data:image/svg+xml;base64,"
        + Base64.getEncoder().encodeToString("<svg></svg>".getBytes(StandardCharsets.UTF_8));

    assertThat(service.almacenarImagen(textoConMimeFalso, "entregas/104"))
        .isEqualTo(textoConMimeFalso);
    assertThat(service.almacenarImagen(svgPayload, "entregas/104"))
        .isEqualTo(svgPayload);
    mockServer.verify();
  }
}
