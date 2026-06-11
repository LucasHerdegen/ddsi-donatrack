package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.service.senders.Whatsapp.WhatsappSender;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class WhatsappEstrategia implements NotificacionEstrategias {
  @Getter
  @Setter
  private WhatsappSender sender;


  public WhatsappEstrategia(@Qualifier("WhatsappTwilioSender") WhatsappSender sender) {
    this.sender = sender;
  }

  @Override
  public void enviar(String telefono, Mensaje mensaje, Long notificacionId) {
    sender.enviar(telefono, mensaje, notificacionId);
  }

  @Override
  public TipoContacto obtenerRegistro() {
    return TipoContacto.WHATSAPP;
  }

}
