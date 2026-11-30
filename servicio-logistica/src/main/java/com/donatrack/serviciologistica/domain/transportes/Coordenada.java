package com.donatrack.serviciologistica.domain.transportes;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity("coordenadas")
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class Coordenada
{
  @Id
  private ObjectId id;

  private ObjectId camionId;
  private double latitud;
  private double longitud;
  private LocalDateTime timestamp;

  public Coordenada(ObjectId camionId, double latitud, double longitud)
  {
    this.camionId = camionId;
    this.latitud = latitud;
    this.longitud = longitud;
    this.timestamp = LocalDateTime.now();
  }

}
