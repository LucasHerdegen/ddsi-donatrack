package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaEnTraslado;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class DonanteServiceImpl implements DonanteService {

  private final UsuarioRepository usuarioRepository;
  private final Notificador notificador;

  public DonanteServiceImpl(UsuarioRepository usuarioRepository, Notificador notificador) {
    this.usuarioRepository = usuarioRepository;
    this.notificador = notificador;
  }

  @Override
  public void notificarDonacion(NotificacionDonacionRequest donacionRequest) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, donacionRequest.idUsuario())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + donacionRequest.idUsuario()));

    usuario.setFechaUltimaDonancion(new Date());

    this.usuarioRepository.save(usuario);
  }

  @Override
  public void notificarAsignacion(NotificacionAsignacionRequest asignacionRequest) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, asignacionRequest.getIdUsuario())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + asignacionRequest.getIdUsuario()));

    String referenciaDonacion = asignacionRequest.getDonacionId() != null
        ? " #" + asignacionRequest.getDonacionId()
        : "";
    String detalle = asignacionRequest.getDescripcionDonacion() != null
        && !asignacionRequest.getDescripcionDonacion().isBlank()
        ? " (" + asignacionRequest.getDescripcionDonacion() + ")"
        : "";
    String nombreEntidad = asignacionRequest.getEntidad() != null
        && !asignacionRequest.getEntidad().isBlank()
        ? asignacionRequest.getEntidad()
        : "una entidad beneficiaria";

    String mensaje = "Tu donación" + referenciaDonacion + detalle
        + " fue asignada a " + nombreEntidad + ". ¡Gracias por tu aporte solidario!";
    String titulo = "Tu donación ya tiene destino";

    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarMisionCumplida(NotificacionMisionRequest misionRequest) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, misionRequest.getIdUsuario())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + misionRequest.getIdUsuario()));

    String mensaje = "¡Felicitaciones! Has cumplido la misión " + misionRequest.getMision();
    String titulo = "Mision cumplida";
    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarCambioCategoria(NotificacionCategoriaRequest categoriaRequest) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, categoriaRequest.getIdUsuario())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + categoriaRequest.getIdUsuario()));
    String mensaje = "¡Felicitaciones! Ascendiste a categoría " + categoriaRequest.getCategoria();
    String titulo = "Ascenso de categoria";
    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarInactivos() {
    List<Usuario> usuarios = this.usuarioRepository.findWithDayGreaterThan(20);

    String mensaje = "Detectamos que en estos últimos veinte días no realizaste donaciones!";
    String titulo = "Incentivo a donar";
    usuarios.forEach(usuario -> this.notificador.notificar(mensaje, usuario, titulo));
  }

  @Override
  public void notificarEntrega(NotificacionEntregaRealizada notificacion) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, notificacion.getDonanteId())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + notificacion.getDonanteId()));
    String mensaje = "¡Felicitaciones! Su donación fue entregada con éxito! en la fecha: "
        + notificacion.getFechaEntrega()
        + " Entregado por el camion " + notificacion.getPatenteCamion();
    String titulo = "Donación entregada";
    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarEntregaFallida(NotificacionEntregaFallida notificacion) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, notificacion.getDonanteId())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + notificacion.getDonanteId()));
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
    String mensaje = "No se pudo completar la entrega de tu donación"
        + detalleFecha
        + detalleCamion
        + "."
        + detalleMotivo
        + " Quedó señalada para regresar al depósito y ser replanificada.";
    String titulo = "Problema con la entrega";
    this.notificador.notificar(mensaje, usuario, titulo);
  }

  @Override
  public void notificarEnTraslado(NotificacionEntregaEnTraslado notificacion) {
    Usuario usuario = this.usuarioRepository
        .findById(TipoUser.DONANTE, notificacion.getUsuarioId())
        .orElseThrow(() -> new UsuarioNullException(
            "No se encontró al usuario con ID " + notificacion.getUsuarioId()));
    String mensaje = "Tu entrega esta en camino, y sera entregada  "
        + notificacion.getFechaEntrega()
        + " y sera Entregado por el camion " + notificacion.getPatenteCamion();
    String titulo = "Donación en traslado";
    this.notificador.notificar(mensaje, usuario, titulo);
  }
}
