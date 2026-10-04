package com.donatrack.frontend.dto.vistas;

public record EntidadBeneficiariaVistaDto(
    Long id,
    String razonSocial,
    String descripcion,
    String rubro,
    String fotoUrl
) {}
