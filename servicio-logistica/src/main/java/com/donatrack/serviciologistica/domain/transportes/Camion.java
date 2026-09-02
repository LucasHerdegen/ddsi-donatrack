package com.donatrack.serviciologistica.domain.transportes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Camion
{
  private Long id;
  private double volumen;
  private double altura;
  private double capacidadCarga;
  private String patente;


  public Camion(Long id, double volumen, double altura, double capacidadCarga, String patente)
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
