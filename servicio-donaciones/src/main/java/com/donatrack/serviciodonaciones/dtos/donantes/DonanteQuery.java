package com.donatrack.serviciodonaciones.dtos.donantes;

import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DonanteQuery {
  @Builder.Default
  private Integer page = 1;

  @Builder.Default
  private Integer size = 10;

  private String busqueda;
  private String nombre;
  private String apellido;
  private TipoDonante tipoDonante;
}
