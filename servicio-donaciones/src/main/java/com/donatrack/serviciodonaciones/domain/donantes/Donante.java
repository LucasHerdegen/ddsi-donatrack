package com.donatrack.serviciodonaciones.domain.donantes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Donante
{
  private Long id;
  private String nombre;
  private String apellido;
  private LocalDateTime fechaNacimiento;
  private Long documento;
  private String genero;
  private Ubicacion ubicacion;
  private String razonSocial;
  private String rubro;
  private TipoDonante tipoDonante;
}
