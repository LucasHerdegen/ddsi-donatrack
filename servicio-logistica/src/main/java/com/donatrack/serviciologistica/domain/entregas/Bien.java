package com.donatrack.serviciologistica.domain.entregas;

import dev.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(useDiscriminator = false)
public class Bien
{
  private String descripcion;
  private String foto;
  private String magnitud;
  private int cantidad;
}
