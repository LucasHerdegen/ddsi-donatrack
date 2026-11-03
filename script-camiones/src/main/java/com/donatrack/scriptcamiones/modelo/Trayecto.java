package com.donatrack.scriptcamiones.modelo;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class Trayecto {

  private final List<CoordenadaGeo> vertices;
  private final double[] distanciasAcumuladas;
  private final List<Double> distanciasParadas;

  public Trayecto(List<CoordenadaGeo> vertices, List<Double> distanciasParadas) {
    Objects.requireNonNull(vertices, "vertices");
    Objects.requireNonNull(distanciasParadas, "distanciasParadas");
    if (vertices.size() < 2) {
      throw new IllegalArgumentException("El trayecto requiere al menos 2 vertices");
    }

    this.vertices = List.copyOf(vertices);
    this.distanciasAcumuladas = new double[this.vertices.size()];
    double acumulada = 0.0;
    this.distanciasAcumuladas[0] = 0.0;
    for (int i = 1; i < this.vertices.size(); i++) {
      acumulada += this.vertices.get(i - 1).distanciaMetrosA(this.vertices.get(i));
      this.distanciasAcumuladas[i] = acumulada;
    }

    double total = acumulada;
    double anterior = 0.0;
    for (Double d : distanciasParadas) {
      if (d == null || !Double.isFinite(d) || d < anterior || d > total + 1e-6) {
        throw new IllegalArgumentException("Distancia de parada fuera de orden o rango: " + d);
      }
      anterior = d;
    }
    this.distanciasParadas = List.copyOf(
        distanciasParadas.stream()
            .map(d -> Math.min(d, total))
            .toList()
    );
  }

  public List<CoordenadaGeo> vertices() {
    return vertices;
  }

  public List<Double> distanciasParadas() {
    return List.copyOf(distanciasParadas);
  }

  public double distanciaTotalMetros() {
    return distanciasAcumuladas[distanciasAcumuladas.length - 1];
  }

  public CoordenadaGeo posicionEn(double distanciaMetros) {
    if (distanciaMetros <= 0.0) {
      return vertices.get(0);
    }
    double total = distanciaTotalMetros();
    if (distanciaMetros >= total) {
      return vertices.get(vertices.size() - 1);
    }

    int idx = Arrays.binarySearch(distanciasAcumuladas, distanciaMetros);
    if (idx >= 0) {
      return vertices.get(idx);
    }

    int insercion = -idx - 1;
    int inicioTramo = Math.max(0, insercion - 1);
    int finTramo = Math.min(vertices.size() - 1, insercion);

    double dInicio = distanciasAcumuladas[inicioTramo];
    double dFin = distanciasAcumuladas[finTramo];
    double largoTramo = dFin - dInicio;
    if (largoTramo <= 0.0) {
      return vertices.get(inicioTramo);
    }

    double fraccion = (distanciaMetros - dInicio) / largoTramo;
    return vertices.get(inicioTramo).interpolarHacia(vertices.get(finTramo), fraccion);
  }
}

