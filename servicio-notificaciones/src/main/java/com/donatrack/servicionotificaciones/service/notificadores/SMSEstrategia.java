package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.service.senders.SMS.SMSSender;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class SMSEstrategia implements NotificacionEstrategias {
  @Getter
  @Setter
  private SMSSender sender;

  public SMSEstrategia(@Qualifier("SMSTwilioSender") SMSSender sender) {
    this.sender = sender;
  }

  @Override
  public void enviar(String telefono, Mensaje mensaje, Long notificacionId) {
    this.sender.enviar(telefono, mensaje, notificacionId);
  }

  @Override
  public TipoContacto obtenerRegistro() {
    return TipoContacto.TELEFONO;
  }
}
