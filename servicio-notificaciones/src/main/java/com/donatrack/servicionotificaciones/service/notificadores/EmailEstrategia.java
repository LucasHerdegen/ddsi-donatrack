package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.service.senders.Email.EmailSender;
import java.util.Locale;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailEstrategia implements NotificacionEstrategias {

  static final String PROVEEDOR_TWILIO = "twilio";

  @Getter
  @Setter
  private EmailSender sender;

  public EmailEstrategia(EmailSender sender) {
    this.sender = sender;
  }

  @Autowired
  public EmailEstrategia(
      @Qualifier("EmailSendGridSender") EmailSender sendGridSender,
      @Qualifier("EmailTwilioSender") EmailSender twilioSender,
      @Value("${notificaciones.email.proveedor:sendgrid}") String proveedor) {
    this.sender = seleccionar(sendGridSender, twilioSender, proveedor);
  }

  static EmailSender seleccionar(
      EmailSender sendGridSender, EmailSender twilioSender, String proveedor) {
    String normalizado = proveedor == null ? "" : proveedor.trim().toLowerCase(Locale.ROOT);
    boolean usarTwilio = PROVEEDOR_TWILIO.equals(normalizado);
    log.info("Proveedor de email activo: {}", usarTwilio ? "Twilio Email" : "SendGrid");
    return usarTwilio ? twilioSender : sendGridSender;
  }

  @Override
  public void enviar(String email, String mensaje, Long notificacionId) {
    this.sender.enviar(email, mensaje, notificacionId);
  }

  @Override
  public TipoContacto obtenerRegistro() {
    return TipoContacto.EMAIL;
  }
}
