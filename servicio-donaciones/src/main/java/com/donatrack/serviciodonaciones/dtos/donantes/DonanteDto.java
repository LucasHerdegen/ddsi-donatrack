package com.donatrack.serviciodonaciones.dtos.donantes;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DonanteDto
{
  private Long id;
  private String nombre;
  private String apellido;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime fechaNacimiento;

  private Integer documento;
  private String genero;
  private UbicacionDto ubicacion;
  private String razonSocial;
  private String rubro;
  private TipoDonante tipoDonante;
}
