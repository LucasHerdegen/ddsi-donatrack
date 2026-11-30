package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.repositories.OutboxNotificacionRepository;
import com.donatrack.servicionotificaciones.service.senders.Email.EmailSendGridSender;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "Los repositorios son dependencias singleton inyectadas por Spring.")
public class NotificadorImpl implements Notificador {

  private final NotificacionRepository notificacionRepository;
  private final OutboxNotificacionRepository outboxRepository;
  private final boolean simularMasivos;
  private final Set<String> destinatariosReales;

  public NotificadorImpl(
      NotificacionRepository notificacionRepository,
      OutboxNotificacionRepository outboxRepository) {
    this(notificacionRepository, outboxRepository, true, "");
  }

  @Autowired
  public NotificadorImpl(
      NotificacionRepository notificacionRepository,
      OutboxNotificacionRepository outboxRepository,
      @Value("${sendgrid.simular-masivos:true}") boolean simularMasivos,
      @Value("${sendgrid.destinatarios-reales:}") String destinatariosRealesCsv) {
    this.notificacionRepository = notificacionRepository;
    this.outboxRepository = outboxRepository;
    this.simularMasivos = simularMasivos;
    this.destinatariosReales = EmailSendGridSender.parsearDestinatarios(destinatariosRealesCsv);
  }

  @Override
  @Transactional
  public Notificacion notificar(String mensaje, Usuario usuario, String titulo) {
    return notificar(mensaje, usuario, titulo, false);
  }

  @Override
  @Transactional
  public Notificacion notificar(
      String mensaje, Usuario usuario, String titulo, boolean origenMasivo) {
    MedioDeContacto medioPrincipal = usuario != null && usuario.getGestorContactos() != null
        ? usuario.getGestorContactos().obtenerMedioPrincipal()
        : null;

    Notificacion notificacion = this.notificacionRepository.save(
        new Notificacion(mensaje, usuario, medioPrincipal, titulo));

    if (medioPrincipal == null) {
      log.info(
          "Notificación {} guardada en panel para usuario {} sin medio de contacto externo",
          notificacion.getId(),
          usuario != null ? usuario.getId() : null);
      return new Notificacion(notificacion);
    }

    if (origenMasivo && debeSimularDespachoMasivo(medioPrincipal)) {
      log.debug(
          "Notificación masiva {} guardada en panel; despacho externo simulado para {}",
          notificacion.getId(),
          medioPrincipal.getMedio());
      return new Notificacion(notificacion);
    }

    if (this.outboxRepository != null) {
      OutboxNotificacion outbox = new OutboxNotificacion(
          notificacion.getId(),
          medioPrincipal.getTipo(),
          medioPrincipal.getMedio(),
          mensaje);
      this.outboxRepository.save(outbox);
      log.info(
          "Notificación {} encolada en Outbox para despacho a {} ({})",
          notificacion.getId(),
          medioPrincipal.getTipo(),
          medioPrincipal.getMedio());
    }

    return new Notificacion(notificacion);
  }

  private boolean debeSimularDespachoMasivo(MedioDeContacto medioPrincipal) {
    if (!this.simularMasivos) {
      return false;
    }
    if (medioPrincipal.getTipo() != TipoContacto.EMAIL) {
      return false;
    }
    return !EmailSendGridSender.coincideConListaBlanca(
        medioPrincipal.getMedio(), this.destinatariosReales);
  }
}
