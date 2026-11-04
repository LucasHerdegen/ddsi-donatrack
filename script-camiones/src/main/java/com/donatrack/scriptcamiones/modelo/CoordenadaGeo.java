package com.donatrack.scriptcamiones.modelo;

public record CoordenadaGeo(double latitud, double longitud) {

  private static final double RADIO_TIERRA_METROS = 6_371_000.0;

  public CoordenadaGeo {
    if (!Double.isFinite(latitud) || latitud < -90.0 || latitud > 90.0) {
      throw new IllegalArgumentException("Latitud invalida: " + latitud);
    }
    if (!Double.isFinite(longitud) || longitud < -180.0 || longitud > 180.0) {
      throw new IllegalArgumentException("Longitud invalida: " + longitud);
    }
  }

  public double distanciaMetrosA(CoordenadaGeo otra) {
    double dLat = Math.toRadians(otra.latitud - this.latitud);
    double dLon = Math.toRadians(otra.longitud - this.longitud);
    double lat1 = Math.toRadians(this.latitud);
    double lat2 = Math.toRadians(otra.latitud);

    double sinLat = Math.sin(dLat / 2.0);
    double sinLon = Math.sin(dLon / 2.0);
    double h = sinLat * sinLat + Math.cos(lat1) * Math.cos(lat2) * sinLon * sinLon;
    double anguloCentral = 2.0 * Math.atan2(Math.sqrt(h), Math.sqrt(Math.max(0.0, 1.0 - h)));
    return RADIO_TIERRA_METROS * anguloCentral;
  }

  public CoordenadaGeo interpolarHacia(CoordenadaGeo destino, double fraccion) {
    double f = Math.clamp(fraccion, 0.0, 1.0);
    double nuevaLat = this.latitud + (destino.latitud - this.latitud) * f;
    double nuevaLon = this.longitud + (destino.longitud - this.longitud) * f;
    return new CoordenadaGeo(nuevaLat, nuevaLon);
  }
}

