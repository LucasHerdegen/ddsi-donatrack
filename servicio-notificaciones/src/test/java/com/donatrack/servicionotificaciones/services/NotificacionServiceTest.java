package com.donatrack.servicionotificaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class NotificacionServiceTest {

  private NotificacionRepository repository;
  private NotificacionServicieImpl service;

  @BeforeEach
  void setUp() {
    repository = Mockito.mock(NotificacionRepository.class);
    service = new NotificacionServicieImpl(repository);
  }

  @Test
  @DisplayName("Happy Path: marcarComoLeida cambia el estado leida a true y persiste la notificacion")
  void marcarComoLeidaExitoso() {
    Notificacion notificacion = new Notificacion();
    notificacion.setId(5L);
    notificacion.setTitulo("Título de prueba");
    notificacion.setMensaje("Contenido de prueba");
    notificacion.setLeida(false);

    when(repository.findById(5L)).thenReturn(Optional.of(notificacion));
    when(repository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

    NotificacionDto resultado = service.marcarComoLeida(5L);

    assertTrue(notificacion.isLeida());
    assertTrue(resultado.leida());
    assertEquals(5L, resultado.id());
    verify(repository).save(notificacion);
  }

  @Test
  @DisplayName("Failing Path: marcarComoLeida lanza ResponseStatusException 404 si no existe la notificacion")
  void marcarComoLeidaNoExiste() {
    when(repository.findById(404L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> service.marcarComoLeida(404L));
    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Happy Path: marcarTodasComoLeidas actualiza solo las notificaciones no leidas del usuario")
  void marcarTodasComoLeidasExitoso() {
    Notificacion noLeida = new Notificacion();
    noLeida.setId(1L);
    noLeida.setLeida(false);

    Notificacion yaLeida = new Notificacion();
    yaLeida.setId(2L);
    yaLeida.setLeida(true);

    when(repository.findByUsuarioId(3L)).thenReturn(List.of(noLeida, yaLeida));

    service.marcarTodasComoLeidas(3L);

    assertTrue(noLeida.isLeida());
    assertTrue(yaLeida.isLeida());
    verify(repository).save(noLeida);
    verify(repository, never()).save(yaLeida);
  }

  @Test
  @DisplayName("Security Path: marcarComoLeida(id, user) valida pertenencia (403 ajeno, 200 dueño)")
  void marcarComoLeidaValidaPertenencia() {
    Usuario laura = new Usuario();
    laura.setId(3L);

    Notificacion notificacion = new Notificacion();
    notificacion.setId(10L);
    notificacion.setUsuario(laura);
    notificacion.setLeida(false);

    when(repository.findById(10L)).thenReturn(Optional.of(notificacion));
    when(repository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

    JwtUserDto sofia = JwtUserDto.builder().id(5L).rol("DONANTE").build();
    ResponseStatusException ex = assertThrows(
        ResponseStatusException.class, () -> service.marcarComoLeida(10L, sofia));
    assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    verify(repository, never()).save(any());

    JwtUserDto duena = JwtUserDto.builder().id(3L).rol("DONANTE").build();
    NotificacionDto ok = service.marcarComoLeida(10L, duena);
    assertTrue(ok.leida());
    verify(repository).save(notificacion);
  }
}
