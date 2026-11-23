package com.donatrack.servicionotificaciones.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.Getter;
import lombok.Setter;

@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "Entidad JPA administrada por Hibernate con campos inmutables o primitivos.")
@Entity
@Table(
    name = "outbox_notificacion",
    indexes = {
        @Index(name = "idx_outbox_estado_proximo", columnList = "estado, proximo_intento"),
        @Index(name = "idx_outbox_notificacion_id", columnList = "notificacion_id")
    }
)
public class OutboxNotificacion {

  private static final ZoneId ZONA_ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

  public enum EstadoOutbox {
    PENDIENTE,
    ENVIADO,
    FALLIDO
  }

  @Getter
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Getter
  @Setter
  @Column(name = "notificacion_id", nullable = false)
  private Long notificacionId;

  @Getter
  @Setter
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_contacto", nullable = false, length = 20)
  private TipoContacto tipoContacto;

  @Getter
  @Setter
  @Column(name = "destinatario", nullable = false)
  private String destinatario;

  @Getter
  @Setter
  @Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
  private String mensaje;

  @Getter
  @Setter
  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 20)
  private EstadoOutbox estado;

  @Getter
  @Setter
  @Column(name = "intentos", nullable = false)
  private int intentos;

  @Getter
  @Setter
  @Column(name = "max_intentos", nullable = false)
  private int maxIntentos;

  @Getter
  @Setter
  @Column(name = "proximo_intento", columnDefinition = "DATETIME")
  private LocalDateTime proximoIntento;

  @Getter
  @Setter
  @Column(name = "error_detalle", columnDefinition = "TEXT")
  private String errorDetalle;

  @Getter
  @Setter
  @Column(name = "fecha_creacion", nullable = false, columnDefinition = "DATETIME")
  private LocalDateTime fechaCreacion;

  @Getter
  @Setter
  @Column(name = "fecha_actualizacion", columnDefinition = "DATETIME")
  private LocalDateTime fechaActualizacion;

  public OutboxNotificacion() {
    this.estado = EstadoOutbox.PENDIENTE;
    this.intentos = 0;
    this.maxIntentos = 5;
    this.proximoIntento = LocalDateTime.now(ZONA_ARGENTINA);
    this.fechaCreacion = LocalDateTime.now(ZONA_ARGENTINA);
  }

  public OutboxNotificacion(
      Long notificacionId,
      TipoContacto tipoContacto,
      String destinatario,
      String mensaje) {
    this();
    this.notificacionId = notificacionId;
    this.tipoContacto = tipoContacto;
    this.destinatario = destinatario;
    this.mensaje = mensaje;
  }
}
