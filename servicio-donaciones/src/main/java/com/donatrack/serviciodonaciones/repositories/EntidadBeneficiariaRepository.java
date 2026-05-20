package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaRepository {

  List<EntidadBeneficiaria> getAllEntidades();
}
