package com.donatrack.servicioincentivos.dto;

public record InsigniaObtenidaEvento(
    Long idUsuario,
    String nombreDonante,
    String nombreInsignia,
    String descripcion,
    String fotoInsignia,
    String urlPublicacion
) {
  public InsigniaObtenidaEvento(
      Long idUsuario,
      String nombreDonante,
      String nombreInsignia,
      String descripcion,
      String fotoInsignia) {
    this(idUsuario, nombreDonante, nombreInsignia, descripcion, fotoInsignia, null);
  }

  public InsigniaObtenidaEvento conUrlPublicacion(String url) {
    return new InsigniaObtenidaEvento(
        idUsuario, nombreDonante, nombreInsignia, descripcion, fotoInsignia, url);
  }
}
