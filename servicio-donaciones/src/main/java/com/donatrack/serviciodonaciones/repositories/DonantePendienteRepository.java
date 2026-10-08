package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donantes.DonantePendiente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DonantePendienteRepository extends JpaRepository<DonantePendiente, Long>
{
  Optional<DonantePendiente> findByEmail(String email);
}
