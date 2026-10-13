package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

@Service
public class UsuariosServiceImpl {
  private final UsuarioRepository usuarioRepository;
  private final Notificador notificador;

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Inyeccion de dependencias de Spring")
  public UsuariosServiceImpl(Notificador notificador, UsuarioRepository usuarioRepository) {
    this.notificador = notificador;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public void notificar(NotificationRequest notification){

    Usuario usuario = this.usuarioRepository.findById(notification.tipo(),notification.idUsuario()).orElseThrow(
        () -> new UsuarioNullException("No se encontro al usuario con ID " + notification.idUsuario()
        )
    );
    String mensaje;
    String titulo="";
    if (notification.mensaje() != null) {
      mensaje= notification.mensaje();
    } else{
      mensaje = "nueva notificación esperando";
    }
    this.notificador.notificar(mensaje, usuario,titulo);

  }
}
