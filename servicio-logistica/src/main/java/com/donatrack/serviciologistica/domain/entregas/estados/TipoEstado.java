package com.donatrack.serviciologistica.domain.entregas.estados;

public enum TipoEstado {
  PENDIENTE("Lista para entregar"),
  EN_TRASLADO("En traslado"),
  ENTREGADA("Entregada"),
  NO_RECIBIDA("Entrega fallida"),
  DEVUELTA_DEPOSITO("Devuelta al depósito");

  private final String etiqueta;

  TipoEstado(String etiqueta) {
    this.etiqueta = etiqueta;
  }

  public String etiquetaLegible() {
    return this.etiqueta;
  }
}
