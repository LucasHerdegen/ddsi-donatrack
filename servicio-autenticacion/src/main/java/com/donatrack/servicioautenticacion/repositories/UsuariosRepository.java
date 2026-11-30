package com.donatrack.servicioautenticacion.repositories;

import com.donatrack.servicioautenticacion.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuariosRepository extends JpaRepository<Usuario, Long>
{
  Optional<Usuario> findByUsername(String username);
  Optional<Usuario> findByEmail(String email);
  Boolean existsUsuarioByEmail(String email);
  Boolean existsUsuarioByUsername(String username);
}
