package com.donatrack.serviciologistica.domain.transportes;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;

@Getter
@Setter
@NoArgsConstructor
@Entity("camiones")
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class Camion
{
  @Id
  private ObjectId id;

  private double volumen;
  private double altura;
  private double capacidadCarga;
  private String patente;


  public Camion(ObjectId id, double volumen, double altura, double capacidadCarga, String patente)
  {
    this.id = id;
    this.volumen = volumen;
    this.altura = altura;
    this.capacidadCarga = capacidadCarga;
    this.patente = patente;
  }

  public Camion(double volumen, double altura, double capacidadCarga, String patente) {
    this.volumen = volumen;
    this.altura = altura;
    this.capacidadCarga = capacidadCarga;
    this.patente = patente;
  }
}
