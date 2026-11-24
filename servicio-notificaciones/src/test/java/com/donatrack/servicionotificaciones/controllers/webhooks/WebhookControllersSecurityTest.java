package com.donatrack.servicionotificaciones.controllers.webhooks;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.dto.webhooks.SendgridEstadoEmailRequest;
import com.donatrack.servicionotificaciones.dto.webhooks.TwilioEstadoMensajeRequest;
import com.donatrack.servicionotificaciones.service.interfaces.SendgridWebhookService;
import com.donatrack.servicionotificaciones.service.interfaces.TwilioWebhookService;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({SengridWebhookController.class, TwilioWebhookController.class})
class WebhookControllersSecurityTest {

  private static final String SENDGRID_SECRET = "test-sendgrid-webhook-secret";
  private static final String TWILIO_SECRET = "test-twilio-webhook-secret";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private SendgridWebhookService sendgridWebhookService;

  @MockitoBean
  private TwilioWebhookService twilioWebhookService;

  private String firmar(String secret, String payload) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
    return "sha256=" + HexFormat.of().formatHex(raw);
  }

  @Test
  @DisplayName("SendGrid webhook sin firma o firma inválida retorna 401")
  void sendgridSinFirmaOInvalidaRetorna401() throws Exception {
    String payload = "{\"idNotificacion\":10,\"event\":\"delivered\"}";

    mockMvc.perform(post("/api/notificaciones/estados/email")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(post("/api/notificaciones/estados/email")
            .header("X-Signature", "sha256=firma_invalida")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());

    verify(sendgridWebhookService, never()).cambiarEstado(any());
  }

  @Test
  @DisplayName("SendGrid webhook con firma HMAC válida retorna 200")
  void sendgridConFirmaValidaRetorna200() throws Exception {
    String payload = "{\"idNotificacion\":10,\"event\":\"delivered\"}";
    String firma = firmar(SENDGRID_SECRET, payload);

    mockMvc.perform(post("/api/notificaciones/estados/email")
            .header("X-Signature", firma)
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isOk());

    verify(sendgridWebhookService).cambiarEstado(any(SendgridEstadoEmailRequest.class));
  }

  @Test
  @DisplayName("Twilio webhook sin firma retorna 401 y con firma válida bindea idNotificacion")
  void twilioFirmaYPathVariable() throws Exception {
    String payload = "{\"estado\":\"sent\"}";

    mockMvc.perform(post("/api/notificaciones/estados/mensajes/42")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());

    verify(twilioWebhookService, never()).cambiarEstado(any(), any());

    String firma = firmar(TWILIO_SECRET, payload);
    mockMvc.perform(post("/api/notificaciones/estados/mensajes/42")
            .header("X-Signature", firma)
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isOk());

    verify(twilioWebhookService)
        .cambiarEstado(eq(42L), any(TwilioEstadoMensajeRequest.class));
  }
}
