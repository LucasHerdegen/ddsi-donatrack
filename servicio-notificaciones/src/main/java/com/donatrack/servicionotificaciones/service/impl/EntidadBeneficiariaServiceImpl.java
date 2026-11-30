package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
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

  public EntidadBeneficiariaServiceImpl(
      Notificador notificador,
      UsuarioRepository usuarioRepository) {
    this.notificador = notificador;
    this.usuarioRepository = usuarioRepository;
  }

  @Override
  public void crearAsignacion(NotificacionAsignacionRequest asignacion) {
    Long usuarioId = asignacion.getEntidadUsuarioId() != null
        ? asignacion.getEntidadUsuarioId()
        : asignacion.getIdUsuario();

    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.ENTIDAD_BENEFICIARIA, usuarioId)
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontro al usuario con ID " + usuarioId));

    String referenciaDonacion = asignacion.getDonacionId() != null
        ? " #" + asignacion.getDonacionId()
        : "";
    String detalle = asignacion.getDescripcionDonacion() != null
        && !asignacion.getDescripcionDonacion().isBlank()
        ? " (" + asignacion.getDescripcionDonacion() + ")"
        : "";
    String mensaje = "Se asignó a tu organización la donación" + referenciaDonacion
        + detalle + " para cubrir una de tus necesidades materiales.";
    String titulo = "Nueva donación asignada";
    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarEntrega(NotificacionEntregaRealizada notificacion) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.ENTIDAD_BENEFICIARIA, notificacion.getEntidadId())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + notificacion.getEntidadId()));
    String mensaje = "¡Felicitaciones! Su donación fue entregada con éxito! en la fecha: "
        + notificacion.getFechaEntrega()
        + " Entregado por el camion " + notificacion.getPatenteCamion();

    String titulo = "Donación entregada";
    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarEntregaFallida(NotificacionEntregaFallida notificacion) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.ENTIDAD_BENEFICIARIA, notificacion.getEntidadId())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + notificacion.getEntidadId()));
    String detalleFecha = notificacion.getFechaEntrega() != null
        ? " el " + notificacion.getFechaEntrega()
        : "";
    String detalleCamion = notificacion.getPatenteCamion() != null
        && !notificacion.getPatenteCamion().isBlank()
        ? " (camión " + notificacion.getPatenteCamion().trim() + ")"
        : "";
    String detalleMotivo = notificacion.getMotivo() != null
        && !notificacion.getMotivo().isBlank()
        ? " Motivo: " + notificacion.getMotivo().trim() + "."
        : "";
    String mensaje = "No se pudo completar la entrega programada para tu entidad"
        + detalleFecha
        + detalleCamion
        + "."
        + detalleMotivo
        + " Regresará al depósito para coordinar su replanificación.";

    String titulo = "Problema con la entrega";
    this.notificador.notificar(mensaje, usuario, titulo);
  }
}
