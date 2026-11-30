package com.donatrack.servicioautenticacion.repositories;

import com.donatrack.servicioautenticacion.domain.RegistroSesion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroSesionRepository extends JpaRepository<RegistroSesion, Long>
{
}
