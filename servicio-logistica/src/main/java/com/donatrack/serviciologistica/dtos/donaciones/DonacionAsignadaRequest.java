package com.donatrack.serviciologistica.dtos.donaciones;

import com.donatrack.serviciologistica.dtos.bienes.BienDto;

import java.util.List;

@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public record DonacionAsignadaRequest(
        Long donacionId,
        Long donanteId,
        List<BienDto> bienes,
        String destino,
        double latitud,
        double longitud,
        double pesoKg,
        double volumenM3,
        Long entidadBeneficiriaId

) {
}
