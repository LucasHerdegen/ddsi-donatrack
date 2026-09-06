package com.donatrack.servicionotificaciones.domain;

import java.util.Date;
import java.util.List;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@SuppressFBWarnings(
        value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
        justification = "Las relaciones de la entidad son administradas por JPA/Hibernate."
)
@Entity
@Table(name="usuario")
public class Usuario {
  @Getter
  @Setter

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name="fecha_ultima_donacion")
  private Date fechaUltimaDonancion;

  @Getter
  @Transient
  private GestorContactos gestorContactos;

  @Getter
  @OneToMany(mappedBy="usuario")
  private List<Notificacion> notificacionesRealizadas;

  @Getter
  @OneToMany(mappedBy="usuarioCreador")
  private List<MedioDeContacto> mediosUtilizados;

  public Usuario(Usuario usuario) {
    this.id = usuario.getId();
    this.fechaUltimaDonancion = usuario.getFechaUltimaDonancion();
    this.gestorContactos = usuario.getGestorContactos();
  }

  public Usuario() {
    this.id = null;
    this.fechaUltimaDonancion = null;
    this.gestorContactos = new GestorContactos();
    this.notificacionesRealizadas=null;
    this.mediosUtilizados=null;
  }

  public Date getFechaUltimaDonancion() {
    if (this.fechaUltimaDonancion == null) {
      return null;
    }

    return new Date(this.fechaUltimaDonancion.getTime());
  }

  public void setFechaUltimaDonancion(Date date) {
    this.fechaUltimaDonancion = date == null
            ? null
            : new Date(date.getTime());
  }
}
