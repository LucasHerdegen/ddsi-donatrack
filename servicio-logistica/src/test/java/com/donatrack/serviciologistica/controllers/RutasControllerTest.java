package com.donatrack.serviciologistica.controllers;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciologistica.services.HMACService;
import com.donatrack.serviciologistica.services.RutaInboxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class RutasControllerTest {

  private MockMvc mockMvc;

  @Mock
  private RutaInboxService rutaInboxService;

  @Mock
  private HMACService hmacService;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void setUp() {
    RutasController controller = new RutasController(
        this.rutaInboxService,
        this.hmacService,
        this.objectMapper
    );
    this.mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  @DisplayName("Happy Path: Webhook valido con firma correcta guarda en Inbox y retorna 200 OK")
  void postRutas_Valido_PersisteEnInboxYRetornaOk() throws Exception {
    String payload = """
        {
          "event_id": "evt-001",
          "event_type": "routing.completed",
          "request_id": "req-999",
          "data": { "routes": [] }
        }
        """;
    String autorizacion = "sha256=1234567890abcdef";

    when(this.hmacService.validar("1234567890abcdef", payload)).thenReturn(true);
    when(this.rutaInboxService.registrarWebhook(
        "req-999", "routing.completed", payload, autorizacion)).thenReturn(true);

    this.mockMvc.perform(post("/api/webhook/rutas")
            .header("X-Signature", autorizacion)
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isOk());

    verify(this.rutaInboxService).registrarWebhook(
        "req-999", "routing.completed", payload, autorizacion);
  }

  @Test
  @DisplayName("Failing Path: Firma HMAC no coincide retorna 401 Unauthorized sin persistir")
  void postRutas_FirmaInvalida_Retorna401() throws Exception {
    String payload = "{\"request_id\":\"req-1\"}";
    String autorizacion = "sha256=invalido";

    when(this.hmacService.validar("invalido", payload)).thenReturn(false);

    this.mockMvc.perform(post("/api/webhook/rutas")
            .header("X-Signature", autorizacion)
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());

    verify(this.rutaInboxService, never()).registrarWebhook(
        anyString(), anyString(), anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: Cabecera X-Signature faltante retorna 401 Unauthorized")
  void postRutas_SinCabeceraFirma_Retorna401() throws Exception {
    String payload = "{\"request_id\":\"req-1\"}";

    this.mockMvc.perform(post("/api/webhook/rutas")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());

    verify(this.rutaInboxService, never()).registrarWebhook(
        anyString(), anyString(), anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: Formato de cabecera sin prefijo sha256= retorna 401")
  void postRutas_FormatoFirmaInvalido_Retorna401() throws Exception {
    String payload = "{\"request_id\":\"req-1\"}";

    this.mockMvc.perform(post("/api/webhook/rutas")
            .header("X-Signature", "md5=123456")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());

    verify(this.rutaInboxService, never()).registrarWebhook(
        anyString(), anyString(), anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: JSON malformado retorna 400 Bad Request")
  void postRutas_JsonMalformado_Retorna400() throws Exception {
    String payload = "{ malformed json }";
    String autorizacion = "sha256=valido";

    when(this.hmacService.validar("valido", payload)).thenReturn(true);

    this.mockMvc.perform(post("/api/webhook/rutas")
            .header("X-Signature", autorizacion)
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isBadRequest());

    verify(this.rutaInboxService, never()).registrarWebhook(
        anyString(), anyString(), anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: Payload sin request_id retorna 400 Bad Request")
  void postRutas_SinRequestId_Retorna400() throws Exception {
    String payload = "{\"event_type\":\"routing.completed\"}";
    String autorizacion = "sha256=valido";

    when(this.hmacService.validar("valido", payload)).thenReturn(true);

    this.mockMvc.perform(post("/api/webhook/rutas")
            .header("X-Signature", autorizacion)
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isBadRequest());

    verify(this.rutaInboxService, never()).registrarWebhook(
        anyString(), anyString(), anyString(), anyString());
  }
}
