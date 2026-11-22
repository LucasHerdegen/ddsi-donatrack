package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

public enum TipoAlgoritmoAsignacion {
  COINCIDENCIAS(
      "Coincidencias Top 10 (Consenso)",
      "Necesidades priorizadas simultáneamente por ambos algoritmos"),
  COMPATIBILIDAD_SEMANTICA(
      "Compatibilidad Semántica",
      "Evalúa similitud textual (Levenshtein), ajuste de volumen y tipo de necesidad"),
  PRIORIDAD_SUBATENDIDOS(
      "Prioridad a Entidades Sub-atendidas",
      "Prioriza organizaciones con menor cantidad de donaciones recibidas en el último trimestre");

  private final String nombreVisible;
  private final String descripcion;

  TipoAlgoritmoAsignacion(String nombreVisible, String descripcion) {
    this.nombreVisible = nombreVisible;
    this.descripcion = descripcion;
  }

  public String getNombreVisible() {
    return nombreVisible;
  }

  public String getDescripcion() {
    return descripcion;
  }
}
