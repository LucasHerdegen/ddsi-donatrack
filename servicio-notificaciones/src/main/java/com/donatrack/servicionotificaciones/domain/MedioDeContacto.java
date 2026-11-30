package com.donatrack.servicionotificaciones.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "Las relaciones de la entidad son administradas por JPA/Hibernate."
)
@Getter
@Setter
@Entity
@Table(name="medio_contacto")
public class MedioDeContacto {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "id_usuario",referencedColumnName = "id")
  private Usuario usuarioCreador;

  @OneToMany(mappedBy="medioUtilizado")
  private List<Notificacion> notificaionesRealizadas;

  @Column(name="medio")
  private String medio;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo")
  private TipoContacto tipo;

  @Column(name="predeterminado" , columnDefinition="BIT")
  private boolean predeterminado;

  public MedioDeContacto() {
    this.predeterminado = false;
    this.notificaionesRealizadas = new ArrayList<>();
    this.usuarioCreador = null;
  }

  public MedioDeContacto(String medio, TipoContacto tipo) {
    this.medio = medio;
    this.tipo = tipo;
    this.predeterminado = false;
    this.notificaionesRealizadas = new ArrayList<>();
    this.usuarioCreador = null;
  }

  public MedioDeContacto(String medio, TipoContacto tipo, boolean predeterminado) {
    this.medio = medio;
    this.tipo = tipo;
    this.predeterminado = predeterminado;
    this.notificaionesRealizadas = new ArrayList<>();
    this.usuarioCreador = null;
  }

}
