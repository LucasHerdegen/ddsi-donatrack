package com.donatrack.servicioincentivos.domain.donacion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class Donacion {
  private Long id;
  @Setter
  private String entidadBeneficiaria;
  private Categoria categoria;
  @Setter
  private EstadoDonacion estado;
  private LocalDate fecha;
  private int cantidadItems;
}
