package com.donatrack.servicionotificaciones.service.senders.Email;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.exceptions.EnvioPermanenteException;
import com.donatrack.servicionotificaciones.exceptions.EnvioTransitorioException;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import java.io.IOException;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmailSendGridSenderTest {

  @Test
  @DisplayName("Email con caracteres no ASCII lanza EnvioPermanenteException sin llamar a SendGrid")
  void enviar_EmailNoAscii_LanzaErrorPermanenteSinLlamadaHttp() throws IOException {
    SendGrid sendGrid = mock(SendGrid.class);
    EmailSendGridSender sender = new EmailSendGridSender(
        "notificaciones@donatrack.org", false, sendGrid, Set.of());

    assertThrows(
        EnvioPermanenteException.class,
        () -> sender.enviar("benjamíncastro@yahoo.com", "Bienvenido", 10L));

    verify(sendGrid, never()).api(any(Request.class));
  }

  @Test
  @DisplayName("Destinatario fuera de lista blanca se omite sin llamar a SendGrid")
  void enviar_FueraDeListaBlanca_NoLlamaASendGrid() throws IOException {
    SendGrid sendGrid = mock(SendGrid.class);
    EmailSendGridSender sender = new EmailSendGridSender(
        "notificaciones@donatrack.org",
        false,
        sendGrid,
        Set.of("demo@donatrack.org", "@utn.edu.ar"));

    assertDoesNotThrow(() -> sender.enviar("ficticio@yahoo.com", "Hola", 11L));
    verify(sendGrid, never()).api(any(Request.class));
  }

  @Test
  @DisplayName("Respuesta HTTP 202 de SendGrid completa el envío sin error")
  void enviar_Respuesta202_Exitoso() throws IOException {
    SendGrid sendGrid = mock(SendGrid.class);
    Response response = new Response(202, "", null);
    when(sendGrid.api(any(Request.class))).thenReturn(response);

    EmailSendGridSender sender = new EmailSendGridSender(
        "notificaciones@donatrack.org", false, sendGrid, Set.of("real@utn.edu.ar"));

    assertDoesNotThrow(() -> sender.enviar("real@utn.edu.ar", "Hola", 12L));
    verify(sendGrid).api(any(Request.class));
  }

  @Test
  @DisplayName("Respuesta HTTP 503 o 429 lanza EnvioTransitorioException para reintento en Outbox")
  void enviar_ErrorTransitorio_LanzaEnvioTransitorioException() throws IOException {
    SendGrid sendGrid = mock(SendGrid.class);
    when(sendGrid.api(any(Request.class))).thenReturn(new Response(503, "Unavailable", null));

    EmailSendGridSender sender = new EmailSendGridSender(
        "notificaciones@donatrack.org", false, sendGrid, Set.of());

    assertThrows(
        EnvioTransitorioException.class,
        () -> sender.enviar("valido@example.com", "Hola", 13L));
  }

  @Test
  @DisplayName("IOException de red lanza EnvioTransitorioException para reintento en Outbox")
  void enviar_IoException_LanzaEnvioTransitorioException() throws IOException {
    SendGrid sendGrid = mock(SendGrid.class);
    when(sendGrid.api(any(Request.class))).thenThrow(new IOException("Connection reset"));

    EmailSendGridSender sender = new EmailSendGridSender(
        "notificaciones@donatrack.org", false, sendGrid, Set.of());

    assertThrows(
        EnvioTransitorioException.class,
        () -> sender.enviar("valido@example.com", "Hola", 14L));
  }

  @Test
  @DisplayName("Respuesta HTTP 400 lanza EnvioPermanenteException sin reintentos inútiles")
  void enviar_Error400_LanzaEnvioPermanenteException() throws IOException {
    SendGrid sendGrid = mock(SendGrid.class);
    when(sendGrid.api(any(Request.class))).thenReturn(new Response(400, "Bad Request", null));

    EmailSendGridSender sender = new EmailSendGridSender(
        "notificaciones@donatrack.org", false, sendGrid, Set.of());

    assertThrows(
        EnvioPermanenteException.class,
        () -> sender.enviar("valido@example.com", "Hola", 15L));
  }
}
