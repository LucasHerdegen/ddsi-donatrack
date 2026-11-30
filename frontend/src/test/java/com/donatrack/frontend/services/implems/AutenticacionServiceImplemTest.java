package com.donatrack.frontend.services.implems;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

import com.donatrack.frontend.config.LectorDeToken;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CambioPasswordInvalidoException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class AutenticacionServiceImplemTest {

  private MockRestServiceServer mockServer;
  private AutenticacionServiceImplem service;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8086");
    this.mockServer = MockRestServiceServer.bindTo(builder).build();
    this.service = new AutenticacionServiceImplem(
        builder.build(), new LectorDeToken(new ObjectMapper()));
  }

  private String construirJwtSimulado(Long id, String username, String email, String rol) {
    String header = Base64.getUrlEncoder().withoutPadding()
        .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    String payloadJson = String.format(
        "{\"id\":%d,\"username\":\"%s\",\"email\":\"%s\",\"rol\":\"%s\"}",
        id, username, email, rol);
    String payload = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
    return header + "." + payload + ".firma";
  }

  @Test
  @DisplayName("Happy Path: cambiarPassword envia PUT /api/auth/password y retorna sesion renovada")
  void cambiarPasswordExitosoRetornaSesionRenovada() {
    String nuevoJwt = construirJwtSimulado(10L, "donante@mail.com", "donante@mail.com", "DONANTE");
    String responseJson = String.format(
        "{\"token\":\"%s\",\"refreshToken\":\"refresh-2\","
            + "\"tokenType\":\"Bearer\",\"expiresIn\":3600}",
        nuevoJwt);

    this.mockServer.expect(requestTo("http://localhost:8086/api/auth/password"))
        .andExpect(method(HttpMethod.PUT))
        .andExpect(jsonPath("$.passwordActual").value("tempCsv1"))
        .andExpect(jsonPath("$.nuevaPassword").value("NuevaClave2026"))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    SesionUsuario resultado = this.service.cambiarPassword("tempCsv1", "NuevaClave2026");

    assertThat(resultado.id()).isEqualTo(10L);
    assertThat(resultado.username()).isEqualTo("donante@mail.com");
    assertThat(resultado.rol()).isEqualTo("DONANTE");
    assertThat(resultado.token()).isEqualTo(nuevoJwt);
    this.mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con HTTP 400 extrae detail de ProblemDetail")
  void cambiarPasswordCon400ExtraeDetalle() {
    String body = "{\"status\":400,\"detail\":\"La contraseña actual es incorrecta\"}";

    this.mockServer.expect(requestTo("http://localhost:8086/api/auth/password"))
        .andExpect(method(HttpMethod.PUT))
        .andRespond(withBadRequest().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body));

    assertThatThrownBy(() -> this.service.cambiarPassword("erronea", "NuevaClave2026"))
        .isInstanceOf(CambioPasswordInvalidoException.class)
        .hasMessage("La contraseña actual es incorrecta");
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con HTTP 401 lanza CredencialesInvalidasException")
  void cambiarPasswordCon401LanzaCredencialesInvalidas() {
    this.mockServer.expect(requestTo("http://localhost:8086/api/auth/password"))
        .andExpect(method(HttpMethod.PUT))
        .andRespond(withUnauthorizedRequest());

    assertThatThrownBy(() -> this.service.cambiarPassword("tempCsv1", "NuevaClave2026"))
        .isInstanceOf(CredencialesInvalidasException.class)
        .hasMessageContaining("sesión expiró");
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con HTTP 503 lanza BackendNoDisponibleException")
  void cambiarPasswordCon503LanzaBackendNoDisponible() {
    this.mockServer.expect(requestTo("http://localhost:8086/api/auth/password"))
        .andExpect(method(HttpMethod.PUT))
        .andRespond(withServiceUnavailable());

    assertThatThrownBy(() -> this.service.cambiarPassword("tempCsv1", "NuevaClave2026"))
        .isInstanceOf(BackendNoDisponibleException.class);
  }
}
