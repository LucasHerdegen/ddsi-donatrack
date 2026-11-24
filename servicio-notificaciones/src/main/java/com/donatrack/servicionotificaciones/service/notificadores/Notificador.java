package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.Usuario;

public interface Notificador {

  Notificacion notificar(String mensaje, Usuario usuario, String titulo);

  default Notificacion notificar(
      String mensaje, Usuario usuario, String titulo, boolean origenMasivo) {
    return notificar(mensaje, usuario, titulo);
  }
}
