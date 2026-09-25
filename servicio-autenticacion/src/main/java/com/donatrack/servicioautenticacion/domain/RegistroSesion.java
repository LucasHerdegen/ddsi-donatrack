package com.donatrack.servicioautenticacion.domain;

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
}
