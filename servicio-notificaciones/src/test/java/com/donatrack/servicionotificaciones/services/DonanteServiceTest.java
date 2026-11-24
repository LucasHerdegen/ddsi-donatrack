package com.donatrack.servicionotificaciones.services;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.DonanteServiceImpl;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DonanteServiceTest
{

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private Notificador notificador;

  @InjectMocks
  private DonanteServiceImpl donanteService;

  @Test
  @DisplayName("Al notificar donacion con usuario existente debe guardar el usuario con la nueva fecha")
  void notificarDonacionExitosa()
  {
    Long idUsuario = 101L;
    NotificacionDonacionRequest request = new NotificacionDonacionRequest(idUsuario);
    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario)).thenReturn(Optional.of(usuario));

    this.donanteService.notificarDonacion(request);

    verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);

    ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
    verify(this.usuarioRepository).save(usuarioCaptor.capture());

    Assertions.assertNotNull(usuarioCaptor.getValue().getFechaUltimaDonancion());
  }

  @Test
  @DisplayName("Al notificar donacion con usuario inexistente debe lanzar UsuarioNullException")
  void notificarDonacionUsuarioInexistente()
  {
    Long idUsuario = 999L;
    NotificacionDonacionRequest request = new NotificacionDonacionRequest(idUsuario);

    when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario)).thenReturn(Optional.empty());

    Assertions.assertThrows(UsuarioNullException.class, () -> {
      this.donanteService.notificarDonacion(request);
    });

    verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
  }

  @Test
  @DisplayName("Al notificar asignacion con usuario existente debe enviar el mensaje correspondiente")
  void notificarAsignacionExitosa()
  {
    Long idUsuario = 202L;
    NotificacionAsignacionRequest request = new NotificacionAsignacionRequest();
    request.setIdUsuario(idUsuario);
    request.setEntidad("Comedor Rayito de Sol");

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario)).thenReturn(Optional.of(usuario));

    this.donanteService.notificarAsignacion(request);

    verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
    verify(this.notificador).notificar(
        "Tu donación fue asignada a Comedor Rayito de Sol. ¡Gracias por tu aporte solidario!",
        usuario,
        "Tu donación ya tiene destino");
  }

  @Test
  @DisplayName("Al notificar mision cumplida con usuario existente debe enviar el mensaje de felicitaciones")
  void notificarMisionCumplidaExitosa()
  {
    Long idUsuario = 303L;
    NotificacionMisionRequest request = new NotificacionMisionRequest();
    request.setIdUsuario(idUsuario);
    request.setMision("Donar 5 abrigos de invierno");

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario)).thenReturn(Optional.of(usuario));

    this.donanteService.notificarMisionCumplida(request);

    verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
    verify(this.notificador).notificar("¡Felicitaciones! Has cumplido la misión Donar 5 abrigos de invierno", usuario,"Mision cumplida");
  }

  @Test
  @DisplayName("Al notificar cambio de categoria con usuario existente debe enviar el mensaje de ascenso")
  void notificarCambioCategoriaExitoso()
  {
    Long idUsuario = 404L;
    NotificacionCategoriaRequest request = new NotificacionCategoriaRequest();
    request.setIdUsuario(idUsuario);
    request.setCategoria("Donante Experto de Alimentos");

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario)).thenReturn(Optional.of(usuario));

    this.donanteService.notificarCambioCategoria(request);

    verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
    verify(this.notificador).notificar("¡Felicitaciones! Ascendiste a categoría Donante Experto de Alimentos", usuario,"Ascenso de categoria");
  }

  @Test
  @DisplayName("Al notificar inactivos debe enviar un mensaje a todos los usuarios que lleven mas de 20 dias sin donar")
  void notificarInactivosExitoso()
  {
    Usuario usuario1 = new Usuario();
    usuario1.setId(501L);
    Usuario usuario2 = new Usuario();
    usuario2.setId(502L);

    List<Usuario> usuariosInactivos = new ArrayList<>();
    usuariosInactivos.add(usuario1);
    usuariosInactivos.add(usuario2);

    when(this.usuarioRepository.findWithDayGreaterThan(20)).thenReturn(usuariosInactivos);

    this.donanteService.notificarInactivos();

    verify(this.usuarioRepository).findWithDayGreaterThan(20);

    String mensajeEsperado = "Detectamos que en estos últimos veinte días no realizaste donaciones!";
    verify(this.notificador, times(1)).notificar(mensajeEsperado, usuario1,"Incentivo a donar");
    verify(this.notificador, times(1)).notificar(mensajeEsperado, usuario2,"Incentivo a donar");
  }

  @Test
  @DisplayName("Al notificar entrega fallida al donante incluye motivo y regreso al deposito")
  void notificarEntregaFallidaExitoso()
  {
    Long idUsuario = 601L;
    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);
    NotificacionEntregaFallida request = new NotificacionEntregaFallida();
    request.setDonanteId(idUsuario);
    request.setPatenteCamion("AB 123 CD");
    request.setMotivo("Sede cerrada");

    when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.of(usuario));

    this.donanteService.notificarEntregaFallida(request);

    ArgumentCaptor<String> mensajeCaptor = ArgumentCaptor.forClass(String.class);
    verify(this.notificador).notificar(
        mensajeCaptor.capture(),
        eq(usuario),
        eq("Problema con la entrega"));
    Assertions.assertTrue(mensajeCaptor.getValue().contains("Motivo: Sede cerrada"));
    Assertions.assertTrue(mensajeCaptor.getValue().contains("regresar al depósito"));
    Assertions.assertTrue(mensajeCaptor.getValue().contains("AB 123 CD"));
  }
}