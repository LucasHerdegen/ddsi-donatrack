package com.donatrack.servicioautenticacion.domain;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@NoArgsConstructor
@Entity
@Table(name = "registro_sesion")
public class RegistroSesion implements Serializable
{
  @Serial
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha_ingreso", nullable = false)
  private LocalDateTime fechaIngreso;

  @Column(name = "ip_adress")
  private String ipAddress;

  @Column(name = "user_agent")
  private String userAgent;

  @Column(name = "exitoso", nullable = false)
  private Boolean exitoso;

  @SuppressFBWarnings("EI_EXPOSE_REP2")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_usuario", nullable = false)
  private Usuario usuario;

  public RegistroSesion(String ipAddress, String userAgent, Boolean exitoso, Usuario usuario)
  {
    this.fechaIngreso = LocalDateTime.now();
    this.ipAddress = ipAddress;
    this.userAgent = userAgent;
    this.exitoso = exitoso;
    this.usuario = usuario;
  }
}
