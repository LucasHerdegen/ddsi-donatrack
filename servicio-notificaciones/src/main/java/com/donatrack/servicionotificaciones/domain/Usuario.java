package com.donatrack.servicionotificaciones.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "Las relaciones de la entidad son administradas por JPA/Hibernate."
)
@Entity
@Table(name = "usuario")
public class Usuario {
  @Getter
  @Setter

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha_ultima_donacion")
  private Date fechaUltimaDonancion;

  @Getter
  @Setter
  @Column(name = "rol")
  private String rol;

  @Transient
  private GestorContactos gestorContactos;

  public GestorContactos getGestorContactos() {
    if (this.gestorContactos == null) {
      initGestorContactos();
    }
    return this.gestorContactos;
  }

  @Getter
  @OneToMany(mappedBy = "usuario")
  private List<Notificacion> notificacionesRealizadas;

  @Getter
  @Setter
  @OneToMany(mappedBy = "usuarioCreador", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  private List<MedioDeContacto> mediosUtilizados;

  @PostLoad
  public void initGestorContactos() {
    this.gestorContactos = new GestorContactos();
    if (this.mediosUtilizados != null) {
      for (MedioDeContacto medio : this.mediosUtilizados) {
        this.gestorContactos.agregarMedioDeContacto(medio);
      }
    }
  }

  public Usuario(Usuario usuario) {
    this.id = usuario.getId();
    this.fechaUltimaDonancion = usuario.getFechaUltimaDonancion();
    this.rol = usuario.getRol();
    this.gestorContactos = usuario.getGestorContactos();
  }

  public Usuario() {
    this.id = null;
    this.fechaUltimaDonancion = null;
    this.gestorContactos = new GestorContactos();
    this.notificacionesRealizadas = new ArrayList<>();
    this.mediosUtilizados = new ArrayList<>();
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
