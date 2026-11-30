package com.donatrack.serviciologistica.dtos.entregas;

public record FotoEntregaDto(byte[] contenido, String contentType, String urlExterna) {

  public FotoEntregaDto(byte[] contenido, String contentType) {
    this(contenido, contentType, null);
  }

  public static FotoEntregaDto redireccion(String urlExterna) {
    return new FotoEntregaDto(new byte[0], "application/octet-stream", urlExterna);
  }

  public FotoEntregaDto {
    contenido = contenido != null ? contenido.clone() : new byte[0];
    contentType = (contentType != null && !contentType.isBlank())
        ? contentType
        : "application/octet-stream";
    urlExterna = (urlExterna != null && !urlExterna.isBlank())
        ? urlExterna.trim()
        : null;
  }

  public boolean esUrlExterna() {
    return urlExterna != null;
  }

  @Override
  public byte[] contenido() {
    return contenido.clone();
  }
}
