package com.donatrack.servicioautenticacion.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "registro_sesion")
public class RegistroSesion
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha_ingreso")
  private LocalDateTime fechaIngreso;

  @Column(name = "ip_adress")
  private String ipAdress;

  @Column(name = "user_agent")
  private String userAgent;

  @Column(name = "exitoso")
  private Boolean exitoso;
}
