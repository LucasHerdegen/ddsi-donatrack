package com.donatrack.servicioincentivos.domain.donacion;

import com.donatrack.servicioincentivos.domain.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Donacion {
  private Long id;
  private EntidadBeneficiaria entidadBeneficiaria;
  private Categoria categoria;
  private EstadoDonacion estado;
}
