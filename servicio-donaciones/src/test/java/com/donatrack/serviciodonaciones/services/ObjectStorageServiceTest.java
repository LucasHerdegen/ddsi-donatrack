package com.donatrack.serviciodonaciones.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.serviciodonaciones.services.implem.ObjectStorageServiceImplem;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ObjectStorageServiceTest {

  private static final String SUPABASE_URL = "https://proyecto-ejemplo.supabase.co";
  private static final String SUPABASE_KEY = "sb_secret_test_key";
  private static final String BUCKET = "assets";
  private static final String DATA_URI_PNG = "data:image/png;base64,"
      + Base64.getEncoder().encodeToString(new byte[] {(byte) 137, 80, 78, 71});

  private RestClient.Builder builder;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    builder = RestClient.builder();
    mockServer = MockRestServiceServer.bindTo(builder).build();
  }

  @Test
  @DisplayName("Happy Path: sube Data URI PNG a Supabase Storage y retorna URL pública de CDN")
  void almacenarImagen_DataUriValido_SubeYDevuelveUrlCdn() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    mockServer.expect(requestTo(startsWith(
            SUPABASE_URL + "/storage/v1/object/assets/donaciones/")))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + SUPABASE_KEY))
        .andExpect(header("apikey", SUPABASE_KEY))
        .andExpect(header("x-upsert", "true"))
        .andExpect(header("cache-control", "max-age=3600"))
        .andRespond(withSuccess("{\"Key\":\"assets/donaciones/1.png\"}", MediaType.APPLICATION_JSON));

    String url = service.almacenarImagen(DATA_URI_PNG, "donaciones");

    assertThat(url)
        .startsWith(SUPABASE_URL + "/storage/v1/object/public/assets/donaciones/")
        .endsWith(".png");
    mockServer.verify();
  }

  @Test
  @DisplayName("Happy Path: si la imagen ya es una URL http(s) no vuelve a subirla")
  void almacenarImagen_UrlExistente_RetornaSinSubir() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    String urlExistente = "https://cdn.ejemplo.org/foto.jpg";
    String resultado = service.almacenarImagen(urlExistente, "donaciones");

    assertThat(resultado).isEqualTo(urlExistente);
    mockServer.verify();
  }

  @Test
  @DisplayName("Fallback: sin credenciales configuradas conserva el Data URI Base64")
  void almacenarImagen_SinCredenciales_ConservaBase64() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        "",
        "",
        BUCKET);

    String resultado = service.almacenarImagen(DATA_URI_PNG, "donaciones");

    assertThat(resultado).isEqualTo(DATA_URI_PNG);
  }

  @Test
  @DisplayName("Resiliencia: ante HTTP 500 de Supabase degrada a Base64 sin lanzar excepción")
  void almacenarImagen_ErrorSupabase_DegradaABase64() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    mockServer.expect(requestTo(startsWith(
            SUPABASE_URL + "/storage/v1/object/assets/donaciones/")))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withServerError());

    String resultado = service.almacenarImagen(DATA_URI_PNG, "donaciones");

    assertThat(resultado).isEqualTo(DATA_URI_PNG);
    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path (H-02): MIME falsificado, SVG o texto no-imagen lanzan IllegalArgumentException")
  void almacenarImagen_ContenidoNoImagen_RechazaConIllegalArgumentException() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        SUPABASE_URL,
        SUPABASE_KEY,
        BUCKET);

    String textoConMimeFalso = "data:image/jpeg;base64,"
        + Base64.getEncoder().encodeToString("no es un jpg".getBytes(StandardCharsets.UTF_8));
    String svgPayload = "data:image/svg+xml;base64,"
        + Base64.getEncoder().encodeToString("<svg></svg>".getBytes(StandardCharsets.UTF_8));
    String textoPlano = "data:text/plain;base64,"
        + Base64.getEncoder().encodeToString("hola".getBytes(StandardCharsets.UTF_8));

    assertThatThrownBy(() -> service.almacenarImagen(textoConMimeFalso, "donaciones"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("imagen válida");
    assertThatThrownBy(() -> service.almacenarImagen(svgPayload, "donaciones"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("imagen válida");
    assertThatThrownBy(() -> service.almacenarImagen(textoPlano, "donaciones"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("imagen válida");
    assertThatThrownBy(() -> service.almacenarImagen("javascript:alert(1)", "donaciones"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("imagen válida");
    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path (H-02): sin credenciales configuradas igual rechaza payload no-imagen")
  void almacenarImagen_SinCredencialesYContenidoInvalido_Rechaza() {
    ObjectStorageServiceImplem service = new ObjectStorageServiceImplem(
        builder.build(),
        "",
        "",
        BUCKET);

    String svgPayload = "data:image/svg+xml;base64,"
        + Base64.getEncoder().encodeToString("<svg></svg>".getBytes(StandardCharsets.UTF_8));

    assertThatThrownBy(() -> service.almacenarImagen(svgPayload, "donaciones"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("imagen válida");
  }
}
