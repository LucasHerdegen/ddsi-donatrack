package com.donatrack.servicioautenticacion.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@NoArgsConstructor
@Entity
@Table(name = "usuario")
@Getter
@Setter
public class Usuario implements UserDetails
{
  @Serial
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "username", unique = true, nullable = false)
  private String username;

  @Getter
  @Column(name = "email", unique = true, nullable = false)
  private String email;

  @Column(name = "password", nullable = true)
  private String password;

  @Column(name = "rol", nullable = false)
  @Enumerated(EnumType.STRING)
  private Rol rol;

  @Column(name = "cuenta_bloqueada")
  private Boolean cuentaBloqueada = false;

  @Column(name = "intentos_fallidos")
  private Integer intentosFallidos = 0;

  @Column(name = "fecha_desbloqueo")
  private LocalDateTime fechaDesbloqueo;

  @Getter(lombok.AccessLevel.NONE)
  @Setter(lombok.AccessLevel.NONE)
  @OneToMany(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_usuario")
  private List<RegistroSesion> historialSesiones;

  public Usuario(String username, String email, String password, Rol rol)
  {
    this.username = username;
    this.email = email;
    this.password = password;
    this.rol = rol;
    this.cuentaBloqueada = false;
    this.intentosFallidos = 0;
    this.fechaDesbloqueo = null;
    this.historialSesiones = new ArrayList<>();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities()
  {
    SimpleGrantedAuthority sopermi = new SimpleGrantedAuthority("ROLE_" + this.rol.toString());
    return List.of(sopermi);
  }

  @Override
  public String getPassword()
  {
    return password;
  }

  @Override
  public String getUsername()
  {
    return username;
  }

  @Override
  public boolean isAccountNonLocked()
  {
    return !this.cuentaBloqueada;
  }

}
