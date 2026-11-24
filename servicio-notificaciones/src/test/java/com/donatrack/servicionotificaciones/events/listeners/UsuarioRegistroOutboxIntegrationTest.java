package com.donatrack.servicionotificaciones.events.listeners;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion.EstadoOutbox;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.events.UsuarioRegistradoEvent;
import com.donatrack.servicionotificaciones.repositories.MedioDeContactoJpaRepository;
import com.donatrack.servicionotificaciones.repositories.OutboxNotificacionRepository;
import com.donatrack.servicionotificaciones.repositories.UsuarioJpaRepository;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class UsuarioRegistroOutboxIntegrationTest {

  @Autowired
  private NotificacionListener notificacionListener;

  @Autowired
  private DonanteService donanteService;

  @Autowired
  private EntidadBeneficiariaService entidadBeneficiariaService;

  @Autowired
  private UsuarioJpaRepository usuarioJpaRepository;

  @Autowired
  private MedioDeContactoJpaRepository medioDeContactoJpaRepository;

  @Autowired
  private OutboxNotificacionRepository outboxRepository;

  @Test
  @Transactional
  @DisplayName("Integración: usuario.registrado guarda email y encola en Outbox")
  void usuarioRegistrado_EncolaEnOutbox() {
    Usuario nuevoUsuario = usuarioJpaRepository.save(new Usuario());
    Long idUsuario = nuevoUsuario.getId();
    String emailRegistrado = "nuevo.donante." + idUsuario + "@plataforma.org";

    UsuarioRegistradoEvent eventoRegistro =
        new UsuarioRegistradoEvent(idUsuario, emailRegistrado, "DONANTE");
    notificacionListener.onUsuarioRegistrado(eventoRegistro);

    Usuario usuarioRecuperado = usuarioJpaRepository.findById(idUsuario).orElseThrow();
    MedioDeContacto medioPrincipal =
        usuarioRecuperado.getGestorContactos().obtenerMedioPrincipal();

    assertThat(medioPrincipal).isNotNull();
    assertThat(medioPrincipal.getMedio()).isEqualTo(emailRegistrado);
    assertThat(medioPrincipal.getTipo()).isEqualTo(TipoContacto.EMAIL);
    assertThat(medioPrincipal.isPredeterminado()).isTrue();

    NotificacionAsignacionRequest eventoAsignacion = new NotificacionAsignacionRequest();
    eventoAsignacion.setIdUsuario(idUsuario);
    eventoAsignacion.setDonacionId(77L);
    eventoAsignacion.setDescripcionDonacion("Kits de higiene personal");
    eventoAsignacion.setEntidad("Hogar de Niños Esperanza");

    donanteService.notificarAsignacion(eventoAsignacion);

    List<OutboxNotificacion> outboxList = outboxRepository.findAll();
    OutboxNotificacion outboxGenerado = outboxList.stream()
        .filter(o -> emailRegistrado.equals(o.getDestinatario()))
        .findFirst()
        .orElseThrow(() -> new AssertionError(
            "No se encontró fila en outbox_notificacion para el destinatario " + emailRegistrado));

    assertThat(outboxGenerado.getDestinatario()).isEqualTo(emailRegistrado);
    assertThat(outboxGenerado.getTipoContacto()).isEqualTo(TipoContacto.EMAIL);
    assertThat(outboxGenerado.getEstado()).isEqualTo(EstadoOutbox.PENDIENTE);
    assertThat(outboxGenerado.getMensaje()).contains("Kits de higiene personal");
  }

  @Test
  @Transactional
  @DisplayName("Integración: usuario sin medio_contacto registrado no genera entrada en Outbox")
  void usuarioSinMedioContacto_NoGeneraEntradaEnOutbox() {
    Usuario usuarioSinMedio = usuarioJpaRepository.save(new Usuario());
    Long idUsuario = usuarioSinMedio.getId();

    NotificacionAsignacionRequest eventoAsignacion = new NotificacionAsignacionRequest();
    eventoAsignacion.setIdUsuario(idUsuario);
    eventoAsignacion.setDonacionId(88L);
    eventoAsignacion.setDescripcionDonacion("Ropa de abrigo");
    eventoAsignacion.setEntidad("Comedor Sonrisas");

    int outboxCountAntes = outboxRepository.findAll().size();

    donanteService.notificarAsignacion(eventoAsignacion);

    int outboxCountDespues = outboxRepository.findAll().size();
    assertThat(outboxCountDespues).isEqualTo(outboxCountAntes);
  }

  @Test
  @Transactional
  @DisplayName("Integración: entidad con medio previo encola Outbox sin error de detached entity")
  void entidadExistenteConMedio_NoLanzaDetachedEntity() {
    Usuario entidad = usuarioJpaRepository.save(new Usuario());
    MedioDeContacto medioExistente = new MedioDeContacto(
        "contacto.entidad." + entidad.getId() + "@ong.org", TipoContacto.EMAIL, true);
    medioExistente.setUsuarioCreador(entidad);
    medioDeContactoJpaRepository.save(medioExistente);
    entidad.getMediosUtilizados().add(medioExistente);
    entidad.getGestorContactos().agregarMedioDeContacto(medioExistente);
    usuarioJpaRepository.save(entidad);

    NotificacionAsignacionRequest evento = new NotificacionAsignacionRequest();
    evento.setEntidadUsuarioId(entidad.getId());
    evento.setDonacionId(99L);
    evento.setDescripcionDonacion("Alimentos no perecederos");

    entidadBeneficiariaService.crearAsignacion(evento);

    List<OutboxNotificacion> outbox = outboxRepository.findAll();
    boolean encolado = outbox.stream()
        .anyMatch(o -> ("contacto.entidad." + entidad.getId() + "@ong.org")
            .equals(o.getDestinatario()));
    assertThat(encolado).isTrue();
  }
}
