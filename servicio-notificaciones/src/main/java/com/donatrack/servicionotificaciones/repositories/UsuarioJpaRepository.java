package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioJpaRepository extends JpaRepository<Usuario, Long> {

  @Query("SELECT u FROM Usuario u WHERE UPPER(u.rol) IN ('ADMIN', 'ADMINISTRADOR')")
  List<Usuario> findAdministradores();
}
