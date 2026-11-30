package com.donatrack.servicioincentivos.dto;

public record N8nInsigniaPayload(
    Long idUsuario,
    String nombreDonante,
    String nombreInsignia,
    String descripcion,
    String fotoInsignia
) {}
