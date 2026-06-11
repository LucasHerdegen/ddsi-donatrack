package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.stereotype.Service;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final UsuarioRepository usuarioRepository;
  private final Notificador notificador;


  public EntidadBeneficiariaServiceImpl(Notificador notificador, UsuarioRepository usuarioRepository) {
    this.notificador = notificador;
    this.usuarioRepository = usuarioRepository;
  }


  @Override
  public void crearAsignacion(NotificacionAsignacionRequest asignacion) {
    Usuario usuario = this.usuarioRepository.findById(asignacion.getIdUsuario()).orElseThrow(
        () -> new UsuarioNullException("No se encontro al usuario con ID " + asignacion.getIdUsuario()
        )
    );

    Mensaje mensaje = new Mensaje("Donacion Asignada", "Se te ha asignado la siguiente donacion ");

    this.notificador.notificar(mensaje, usuario);
  }
}
