package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository {

  List<EntidadBeneficiaria> getAllEntidades();

  EntidadBeneficiaria getEntidad(Long id);

  void confirmarAsignacion(Long id, DonacionSegmentada donacion);

  EntidadBeneficiaria save(EntidadBeneficiaria entidad);

  Optional<EntidadBeneficiaria> findById(Long id);

  void deleteById(Long id);
}
