package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonanteRepository extends JpaRepository<Donante, Long>
{
}
