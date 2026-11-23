package com.donatrack.serviciologistica.dtos.entregas;

public record FotoEntregaDto(byte[] contenido, String contentType) {

  public FotoEntregaDto {
    contenido = contenido != null ? contenido.clone() : new byte[0];
    contentType = (contentType != null && !contentType.isBlank())
        ? contentType
        : "application/octet-stream";
  }

  @Override
  public byte[] contenido() {
    return contenido.clone();
  }
}
