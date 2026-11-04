package com.donatrack.servicioincentivos.dto;

public record InsigniaObtenidaEvento(
    Long idUsuario,
    String nombreDonante,
    String nombreInsignia,
    String descripcion,
    String fotoInsignia
) {
}
