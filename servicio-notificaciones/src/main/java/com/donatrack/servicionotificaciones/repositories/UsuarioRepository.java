package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
  List<Usuario> findWithDayGreaterThan(int dias);
  Optional<Usuario> findById(Long id);
  Usuario save(Usuario usuario);
  void delete(Usuario usuario);

}
