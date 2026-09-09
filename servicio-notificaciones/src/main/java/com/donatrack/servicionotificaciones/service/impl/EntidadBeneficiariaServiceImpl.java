package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;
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
    Usuario usuario = this.usuarioRepository.findById(TipoUser.ENTIDAD_BENEFICIARIA, asignacion.getIdUsuario()).orElseThrow(
        () -> new UsuarioNullException("No se encontro al usuario con ID " + asignacion.getIdUsuario()
        )
    );

    String mensaje = "Se te ha asignado la siguiente donacion ";
    String titulo = "Donación asignada";
    this.notificador.notificar(mensaje, usuario,titulo);
  }

  @Override
  public void notificarEntrega(NotificacionEntregaRealizada notificacion)
  {
    Usuario usuario = this.usuarioRepository.findById(TipoUser.ENTIDAD_BENEFICIARIA ,notificacion.getEntidadId()).orElseThrow(
            () -> new UsuarioNullException("No se encontró al usuario con ID " + notificacion.getEntidadId()
            )
    );
    String mensaje = "¡Felicitaciones! Su donación fue entregada con éxit! en la fecha: " + notificacion.getFechaEntrega()
          +" Entregado por el camion "+notificacion.getPatenteCamion();

    String titulo = "Donación entregada";
    this.notificador.notificar(mensaje, usuario,titulo);
  }
  @Override
  public void notificarEntregaFallida(NotificacionEntregaFallida notificacion)
  {
    Usuario usuario = this.usuarioRepository.findById(TipoUser.ENTIDAD_BENEFICIARIA, notificacion.getEntidadId()).orElseThrow(
            () -> new UsuarioNullException("No se encontró al usuario con ID " + notificacion.getEntidadId()
            )
    );
    String mensaje = "Lo sentimos, Su donación no pudo ser  entregada con éxito! en la fecha: " + notificacion.getFechaEntrega()
          +" Entregado por el camion "+notificacion.getPatenteCamion();

    String titulo = "Donación no entregada";
    this.notificador.notificar(mensaje, usuario,titulo);
  }
}
