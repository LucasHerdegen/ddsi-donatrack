package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioJpaRepository extends JpaRepository<Usuario, Long> {

}
