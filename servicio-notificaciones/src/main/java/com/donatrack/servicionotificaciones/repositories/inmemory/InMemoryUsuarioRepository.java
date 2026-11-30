package com.donatrack.servicionotificaciones.repositories.inmemory;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.utils.GeneradorID;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

//@Repository
public class InMemoryUsuarioRepository implements UsuarioRepository {
  private final List<Usuario> entidadesBeneficiarias = new ArrayList<>();
  private final List<Usuario> usuarios = new ArrayList<>();
  private final GeneradorID generadorIds = new GeneradorID();
  
  @PostConstruct
  public void initData() {
    // Cargar Donante con ID 1
    Usuario donante = new Usuario();
    donante.setId(1L);
    donante.setFechaUltimaDonancion(new Date());
    donante.getGestorContactos().agregarMedioDeContacto(
        new MedioDeContacto("frgarcia@frba.utn.edu.ar", TipoContacto.EMAIL, true)
    );
    this.usuarios.add(donante);

    // Cargar Entidad Beneficiaria con ID 1
    Usuario entidad = new Usuario();
    entidad.setId(1L);
    entidad.setFechaUltimaDonancion(new Date());
    entidad.getGestorContactos().agregarMedioDeContacto(
        new MedioDeContacto("entidad@donatrack.com", TipoContacto.EMAIL, true)
    );
    this.entidadesBeneficiarias.add(entidad);

    // Consumir el ID 1 del generador para evitar colisiones futuras
    this.generadorIds.siguiente();
    System.out.println("[InMemoryUsuarioRepository] Datos iniciales cargados (Donante 1, Entidad 1).");
  }


  @Override
  public List<Usuario> findWithDayGreaterThan(int dias) {
    Instant instanteActual = new Date().toInstant();

    List<Usuario> usuariosFiltro = this.usuarios.stream().filter(
        usuario -> ChronoUnit.DAYS.between(usuario.getFechaUltimaDonancion().toInstant(), instanteActual) > dias)
        .toList();

    return  new ArrayList<>(usuariosFiltro);
  }

  @Override
  public Optional<Usuario> findById(TipoUser tipoUser, Long id) {
    switch (tipoUser) {
      case DONANTE -> {
        return this.usuarios.stream().filter(d -> d.getId().equals(id)).findFirst();
      }
      case ENTIDAD_BENEFICIARIA -> {
        return this.entidadesBeneficiarias.stream().filter(d -> d.getId().equals(id)).findFirst();
      }
      case ADMIN -> {
        return this.usuarios.stream()
            .filter(u -> u.getId().equals(id) && esRolAdmin(u.getRol()))
            .findFirst();
      }
      default -> {
        return Optional.empty();
      }

    }

  }

  @Override
  public Usuario save(Usuario usuario) {
    if (usuario.getId() == null) {
      usuario.setId(this.generadorIds.siguiente());
      this.usuarios.add(usuario);
      return usuario;
    }

    this.delete(usuario);
    this.usuarios.add(usuario);
    return usuario;
  }

  @Override
  public Usuario saveEntidad(Usuario Entidad){
    if (Entidad.getId() == null) {
      Entidad.setId(this.generadorIds.siguiente());
      this.entidadesBeneficiarias.add(Entidad);
      return Entidad;
    }

    this.delete(Entidad);
    this.entidadesBeneficiarias.add(Entidad);
    return Entidad;
  }

  @Override
  public void delete(Usuario usuario) {
    if (usuario.getId() == null) {
      return;
    }
    this.usuarios.removeIf(d -> d.getId().equals(usuario.getId()));
  }

  @Override
  public List<Usuario> findAdministradores() {
    return this.usuarios.stream()
        .filter(u -> esRolAdmin(u.getRol()))
        .toList();
  }

  private boolean esRolAdmin(String rol) {
    return "ADMIN".equalsIgnoreCase(rol) || "ADMINISTRADOR".equalsIgnoreCase(rol);
  }
}
