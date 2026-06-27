package com.donatrack.servicionotificaciones.repositories.inmemory;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.utils.GeneradorID;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryUsuarioRepository implements UsuarioRepository {
  private final List<Usuario> entidadesBeneficiarias = new ArrayList<>();
  private final List<Usuario> usuarios = new ArrayList<>();
  private final GeneradorID generadorIds = new GeneradorID();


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
  public void delete(Usuario usuario) {
    if (usuario.getId() == null) {
      return;
    }
    this.usuarios.removeIf(d -> d.getId().equals(usuario.getId()));
  }
}
