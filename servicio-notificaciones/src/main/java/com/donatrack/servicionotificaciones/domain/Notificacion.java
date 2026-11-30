package com.donatrack.servicionotificaciones.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.Getter;
import lombok.Setter;

@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "Las relaciones de la entidad son administradas por JPA/Hibernate.")
@Entity
@Table(name = "notificacion")
public class Notificacion {

  private static final ZoneId ZONA_ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

  @Getter
  @Setter
  @Column(name = "id")
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Getter
  @Setter
  @Column(name = "contenido_mensaje", columnDefinition = "TEXT")
  private String mensaje;

  @Getter
  @Setter
  @Column(name = "completada", columnDefinition = "BIT")
  private boolean completada;

  @Getter
  @Setter
  @ManyToOne
  @JoinColumn(name = "id_medio")
  private MedioDeContacto medioUtilizado;

  @ManyToOne
  @JoinColumn(name = "id_usuario", referencedColumnName = "id")
  private Usuario usuario;

  @Getter
  @Setter
  @Column(name = "fecha_creacion", columnDefinition = "DATETIME")
  private LocalDateTime fechaCreacion;

  @Getter
  @Setter
  @Column(name = "titulo_mensaje")
  private String titulo;

  @Getter
  @Setter
  @Column(name = "leida", columnDefinition = "BIT")
  private boolean leida;

  public Notificacion() {
    this.fechaCreacion = LocalDateTime.now(ZONA_ARGENTINA);
    this.leida = false;
  }

  public Notificacion(Notificacion notificacion) {
    this.id = notificacion.getId();
    this.mensaje = notificacion.getMensaje();
    this.titulo = notificacion.getTitulo();
    this.medioUtilizado = notificacion.getMedioUtilizado();
    this.completada = notificacion.isCompletada();
    this.leida = notificacion.isLeida();
    this.usuario = notificacion.getUsuario() != null
        ? new Usuario(notificacion.getUsuario())
        : null;
    this.fechaCreacion = notificacion.getFechaCreacion() != null
        ? notificacion.getFechaCreacion()
        : LocalDateTime.now(ZONA_ARGENTINA);
  }

  public Notificacion(
      String mensaje,
      Usuario usuario,
      MedioDeContacto medioUtilizado,
      String titulo) {
    this.id = null;
    this.mensaje = mensaje;
    this.completada = false;
    this.leida = false;
    this.usuario = usuario != null ? new Usuario(usuario) : null;
    this.fechaCreacion = LocalDateTime.now(ZONA_ARGENTINA);
    this.medioUtilizado = medioUtilizado;
    this.titulo = titulo;
  }

  public void completar() {
    this.completada = true;
  }

  public void marcarComoLeida() {
    this.leida = true;
  }

  public Usuario getUsuario() {
    return this.usuario != null ? new Usuario(this.usuario) : null;
  }

  public void setUsuario(Usuario usuario) {
    this.usuario = usuario != null ? new Usuario(usuario) : null;
  }
}
