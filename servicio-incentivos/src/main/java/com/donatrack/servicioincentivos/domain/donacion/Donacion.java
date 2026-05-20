package com.donatrack.servicioincentivos.domain.donacion;

import com.donatrack.servicioincentivos.domain.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class Donacion {
  private Long id;
  private EntidadBeneficiaria string;
  private Categoria categoria;
  private EstadoDonacion estado;
  private LocalDate fecha;
  private int cantidadItems;
}
