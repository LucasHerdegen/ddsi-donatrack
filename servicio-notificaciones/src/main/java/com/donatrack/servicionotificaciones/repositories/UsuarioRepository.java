package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
  List<Usuario> findWithDayGreaterThan(int dias);
  Optional<Usuario> findById(TipoUser tipoUser, Long id);
  Usuario save(Usuario usuario);
  Usuario saveEntidad(Usuario Entidad);
  void delete(Usuario usuario);

  default List<Usuario> findAdministradores() {
    return List.of();
  }
}
