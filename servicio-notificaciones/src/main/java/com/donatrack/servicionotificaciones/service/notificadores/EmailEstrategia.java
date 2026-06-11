package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.service.senders.Email.EmailSender;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class EmailEstrategia implements NotificacionEstrategias {
  @Getter
  @Setter
  private EmailSender sender;

  public EmailEstrategia(@Qualifier("EmailSendGridSender") EmailSender sender) {
    this.sender = sender;
  }

  @Override
  public void enviar(String email, Mensaje mensaje, Long notificacionId) {
    this.sender.enviar(email, mensaje, notificacionId);
  }

  @Override
  public TipoContacto obtenerRegistro() {
    return TipoContacto.EMAIL;
  }

}
