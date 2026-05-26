package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class DonanteServiceImpl implements DonanteService {
  private final UsuarioRepository usuarioRepository;
  private final Notificador notificador;

  public DonanteServiceImpl(UsuarioRepository usuarioRepository, Notificador notificador) {
    this.usuarioRepository = usuarioRepository;
    this.notificador = notificador;
  }

  @Override
  public void notificarDonacion(NotificacionDonacionRequest donacionRequest) {
    Usuario usuario = this.usuarioRepository.findById(donacionRequest.idUsuario()).orElseThrow();

    usuario.setFechaUltimaDonancion(new Date());

    this.usuarioRepository.save(usuario);
  }

  @Override
  public void notificarAsignacion(NotificacionAsignacionRequest asignacionRequest) {
    Usuario usuario = this.usuarioRepository.findById(asignacionRequest.getIdUsuario()).orElseThrow();

    String mensaje = "Una donacion fue asignada a la entidad" + asignacionRequest.getEntidad();

    this.notificador.notificar(mensaje, usuario);
  }

  @Override
  public void notificarMisionCumplida(NotificacionMisionRequest misionRequest) {
    Usuario usuario = this.usuarioRepository.findById(misionRequest.getIdUsuario()).orElseThrow();

    String mensaje = "¡Felicitaciones! Has cumplido la misión " + misionRequest.getMision();

    this.notificador.notificar(mensaje, usuario);
  }

  @Override
  public void notificarCambioCategoria(NotificacionCategoriaRequest categoriaRequest) {
    Usuario usuario = this.usuarioRepository.findById(categoriaRequest.getIdUsuario()).orElseThrow();

    String mensaje = "¡Felicitaciones! Ascendiste a categoría " + categoriaRequest.getCategoria();

    this.notificador.notificar(mensaje, usuario);
  }

  @Override
  public void notificarInactivos() {
    List<Usuario> usuarios = this.usuarioRepository.findWithDayGreaterThan(20);

    String mensaje = "Detectamos que en estos ultimos veinte días no realizaste donaciones!";

    usuarios.forEach(
        usuario -> this.notificador.notificar(mensaje, usuario)
    );
  }
}
