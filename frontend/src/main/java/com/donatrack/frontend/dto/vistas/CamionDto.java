package com.donatrack.frontend.dto.vistas;

public record CamionDto(
        String id,
        Double volumen,
        Double altura,
        Double capacidadDeCarga,
        String patente
) {

}
