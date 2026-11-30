package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donantes.DonantePendiente;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonantePendienteRepository extends JpaRepository<DonantePendiente, Long> {
  Optional<DonantePendiente> findByEmail(String email);

  Optional<DonantePendiente> findFirstByEmailOrderByIdDesc(String email);

  List<DonantePendiente> findAllByEmailIn(Collection<String> emails);

  void deleteAllByEmail(String email);
}
