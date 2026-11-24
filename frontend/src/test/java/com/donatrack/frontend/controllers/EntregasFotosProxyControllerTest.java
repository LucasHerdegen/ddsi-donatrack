package com.donatrack.frontend.controllers;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

class EntregasFotosProxyControllerTest {

  private MockMvc mockMvc;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8086");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    EntregasFotosProxyController controller = new EntregasFotosProxyController(builder.build());
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  @DisplayName("Happy Path: proxy devuelve bytes y Content-Type de la foto")
  void obtenerFotoEntrega_Ok() throws Exception {
    byte[] bytes = new byte[] {1, 2, 3};
    mockServer.expect(requestTo("http://localhost:8086/api/entregas/11/fotos/0"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(bytes, MediaType.IMAGE_PNG));

    mockMvc.perform(get("/api/entregas/11/fotos/0"))
        .andExpect(status().isOk())
        .andExpect(header().string("Content-Type", "image/png"))
        .andExpect(content().bytes(bytes));

    mockServer.verify();
  }

  @Test
  @DisplayName("Happy Path: proxy reenvía 302 Location cuando logística redirige a URL CDN")
  void obtenerFotoEntrega_RedireccionCdn_Retorna302() throws Exception {
    String urlCdn = "https://proyecto.supabase.co/storage/v1/object/public/assets/entregas/20/a.png";
    HttpHeaders headers = new HttpHeaders();
    headers.setLocation(URI.create(urlCdn));

    mockServer.expect(requestTo("http://localhost:8086/api/entregas/20/fotos/0"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.FOUND).headers(headers));

    mockMvc.perform(get("/api/entregas/20/fotos/0"))
        .andExpect(status().isFound())
        .andExpect(header().string("Location", urlCdn));

    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: proxy devuelve 404 cuando servicio-logistica responde 404")
  void obtenerFotoEntrega_NotFound() throws Exception {
    mockServer.expect(requestTo("http://localhost:8086/api/entregas/11/fotos/9"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.NOT_FOUND));

    mockMvc.perform(get("/api/entregas/11/fotos/9"))
        .andExpect(status().isNotFound());

    mockServer.verify();
  }

  @Test
  @DisplayName("Resilience Path: proxy devuelve 503 cuando servicio-logistica no esta disponible")
  void obtenerFotoEntrega_ServiceUnavailable() throws Exception {
    mockServer.expect(requestTo("http://localhost:8086/api/entregas/11/fotos/0"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

    mockMvc.perform(get("/api/entregas/11/fotos/0"))
        .andExpect(status().isServiceUnavailable());

    mockServer.verify();
  }
}
