package com.donatrack.serviciologistica.dtos.camiones;


public record RequestCreacionCamion(
        double volumen,
        double capacidadCarga,
        double altura,
        String patente
) {
}
