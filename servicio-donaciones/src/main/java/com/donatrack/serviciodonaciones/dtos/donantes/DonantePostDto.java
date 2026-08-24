package com.donatrack.serviciodonaciones.dtos.donantes;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DonantePostDto
{
  private TipoDonante tipoDonante;

  private String razonSocial;
  private String rubro;

  private String nombre;
  private String apellido;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime fechaNacimiento;

  private Integer documento;
  private String genero;
  private UbicacionDto ubicacion;
}
