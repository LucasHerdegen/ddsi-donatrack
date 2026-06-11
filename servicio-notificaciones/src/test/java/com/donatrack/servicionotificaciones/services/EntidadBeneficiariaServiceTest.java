package com.donatrack.servicionotificaciones.services;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.EntidadBeneficiariaServiceImpl;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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

    when(this.usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));

    this.entidadBeneficiariaService.crearAsignacion(asignacionRequest);

    verify(this.usuarioRepository).findById(idUsuario);

    // Corregido para interceptar y validar las propiedades del objeto Mensaje interno
    verify(this.notificador).notificar(argThat(mensaje ->
        "Donacion Asignada".equals(mensaje.getTitulo()) &&
            "Se te ha asignado la siguiente donacion ".equals(mensaje.getContenido())
    ), any(Usuario.class));
  }

  @Test
  @DisplayName("Al pasarle al metodo crearAsignacion() un usuario que no existe debe lanzar UsuarioNullException y no notificar")
  void crearAsignacionUsuarioInexistente() {
    Long idUsuario = 9999L;
    NotificacionAsignacionRequest asignacionRequest = new NotificacionAsignacionRequest();
    asignacionRequest.setIdUsuario(idUsuario);
    asignacionRequest.setEntidad("Fundacion Caritas");

    when(this.usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

    Assertions.assertThrows(UsuarioNullException.class, () -> {
      this.entidadBeneficiariaService.crearAsignacion(asignacionRequest);
    });

    verify(this.usuarioRepository).findById(idUsuario);
    verifyNoInteractions(this.notificador);
  }
}