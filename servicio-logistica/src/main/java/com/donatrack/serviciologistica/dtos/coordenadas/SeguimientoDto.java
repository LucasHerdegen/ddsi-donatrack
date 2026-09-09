package com.donatrack.serviciologistica.dtos.coordenadas;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class SeguimientoDto
{
  private ObjectId entregaId;
  private ObjectId camionId;
  private String patente;
  private Double latitud;
  private Double longitud;
  private LocalDateTime ultimaActualizacion;
}
