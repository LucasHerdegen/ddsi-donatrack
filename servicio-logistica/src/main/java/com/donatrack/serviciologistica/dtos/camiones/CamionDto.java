package com.donatrack.serviciologistica.dtos.camiones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;

@RequiredArgsConstructor
@Getter
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class CamionDto {
  private final ObjectId id;
  private final double volumen;
  private final double capacidadCarga;
  private final double altura;
  private final String patente;
}
