package com.donatrack.servicionotificaciones.services;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.EntidadBeneficiariaServiceImpl;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EntidadBeneficiariaServiceTest {

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private Notificador notificador;

  @InjectMocks
  private EntidadBeneficiariaServiceImpl entidadBeneficiariaService;

  @Test
  @DisplayName("Al pasarle al metodo crearAsignacion() un usuario existente debe enviar la notificacion correctamente")
  void crearAsignacionExitosa() {
    Long idUsuario = 4402L;
    NotificacionAsignacionRequest asignacionRequest = new NotificacionAsignacionRequest();
    asignacionRequest.setIdUsuario(idUsuario);
    asignacionRequest.setEntidad("Fundacion Caritas");

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    when(this.usuarioRepository.findById(Mockito.any(TipoUser.class), Mockito.eq(idUsuario))).thenReturn(Optional.of(usuario));

    this.entidadBeneficiariaService.crearAsignacion(asignacionRequest);

    verify(this.usuarioRepository).findById(Mockito.any(TipoUser.class), Mockito.eq(idUsuario));
    verify(this.notificador).notificar(
        "Se asignó a tu organización la donación para cubrir una de tus necesidades materiales.",
        usuario,
        "Nueva donación asignada");
  }

  @Test
  @DisplayName("Al pasarle al metodo crearAsignacion() un usuario que no existe debe lanzar UsuarioNullException y no notificar")
  void crearAsignacionUsuarioInexistente() {
    Long idUsuario = 9999L;
    NotificacionAsignacionRequest asignacionRequest = new NotificacionAsignacionRequest();
    asignacionRequest.setIdUsuario(idUsuario);
    asignacionRequest.setEntidad("Fundacion Caritas");

    when(this.usuarioRepository.findById(Mockito.any(TipoUser.class), Mockito.eq(idUsuario))).thenReturn(Optional.empty());

    Assertions.assertThrows(UsuarioNullException.class, () -> {
      this.entidadBeneficiariaService.crearAsignacion(asignacionRequest);
    });

    verify(this.usuarioRepository).findById(Mockito.any(TipoUser.class), Mockito.eq(idUsuario));
    verifyNoInteractions(this.notificador);
  }

  @Test
  @DisplayName("Al notificar entrega fallida a entidad incluye motivo y aviso de replanificacion")
  void notificarEntregaFallidaEntidadExitosa() {
    Long idUsuario = 4403L;
    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);
    NotificacionEntregaFallida request = new NotificacionEntregaFallida();
    request.setEntidadId(idUsuario);
    request.setPatenteCamion("EF 456 GH");
    request.setMotivo("Nadie respondió el timbre");

    when(this.usuarioRepository.findById(TipoUser.ENTIDAD_BENEFICIARIA, idUsuario))
        .thenReturn(Optional.of(usuario));

    this.entidadBeneficiariaService.notificarEntregaFallida(request);

    ArgumentCaptor<String> mensajeCaptor = ArgumentCaptor.forClass(String.class);
    verify(this.notificador).notificar(
        mensajeCaptor.capture(),
        Mockito.eq(usuario),
        Mockito.eq("Problema con la entrega"));
    Assertions.assertTrue(
        mensajeCaptor.getValue().contains("Motivo: Nadie respondió el timbre"));
    Assertions.assertTrue(mensajeCaptor.getValue().contains("replanificación"));
  }

}