package com.donatrack.servicioautenticacion.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "usuario")
public class Usuario
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "username")
  private String username;

  @Column(name = "email")
  private String email;

  @Column(name = "password")
  private String password;

  @Column
  @Enumerated(EnumType.STRING)
  private Rol rol;

  @Column(name = "cuenta_bloqueada")
  private Boolean cuentaBloqueada;

  @Column(name = "intentos_fallidos")
  private Integer intentosFallidos;

  @Column(name = "fecha_desbloqueo")
  private LocalDateTime fechaDesbloqueo;

  @OneToMany(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_usuario")
  private List<RegistroSesion> historialSesiones;
}
