package com.donatrack.servicionotificaciones.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@SuppressFBWarnings(
        value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
        justification = "Las relaciones de la entidad son administradas por JPA/Hibernate."
)
@Entity
@Table(name="medio_contacto")
public class MedioDeContacto {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Setter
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

  public MedioDeContacto(String medio, TipoContacto tipo) {
    this.medio = medio;
    this.tipo = tipo;
    this.predeterminado = false;
    this.notificaionesRealizadas=null;
    this.usuarioCreador=null;
  }

  public MedioDeContacto(String medio, TipoContacto tipo, boolean predeterminado) {
    this.medio = medio;
    this.tipo = tipo;
    this.predeterminado = predeterminado;
    this.notificaionesRealizadas=null;
    this.usuarioCreador=null;
  }

}
