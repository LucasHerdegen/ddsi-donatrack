package com.donatrack.servicionotificaciones.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@SuppressFBWarnings(
        value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
        justification = "Las relaciones de la entidad son administradas por JPA/Hibernate."
)
@Entity
@Table(name="notificacion")
public class Notificacion {
  @Getter
  @Setter

  @Column(name="id")
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Getter
  @Setter
  @Column(name="contenido_mensaje", columnDefinition = "TEXT")
  private String mensaje;

  @Getter
  @Column(name="completada",columnDefinition = "BIT")
  private boolean completada;


  @Getter
  @ManyToOne
  @JoinColumn(name = "id_medio")
  private MedioDeContacto medioUtilizado;

  @ManyToOne
  @JoinColumn(name = "id_usuario",referencedColumnName = "id")
  private Usuario usuario;

  @Getter
  @Setter
  @Column(name="fecha_creacion",columnDefinition = "DATETIME")
  private LocalDateTime fechaCreacion;

  @Getter
  @Column(name="titulo_mensaje")
  private String titulo;

  public Notificacion(Notificacion notificacion) {
    this.id = notificacion.getId();
    this.mensaje = notificacion.getMensaje();
    this.completada = notificacion.isCompletada();
    this.usuario = new Usuario(notificacion.getUsuario());
    this.fechaCreacion= LocalDateTime.now();
  }

  public Notificacion(String mensaje, Usuario usuario,MedioDeContacto medioUtilizado, String titulo) {
    this.id = null;
    this.mensaje = mensaje;
    this.completada = false;
    this.usuario = new Usuario(usuario);
    this.fechaCreacion= LocalDateTime.now();
    this.medioUtilizado=medioUtilizado;
    this.titulo=titulo;
  }

  public void completar() {
    this.completada = true;
  }

  public Usuario getUsuario() {
    return new Usuario(this.usuario);
  }
}
