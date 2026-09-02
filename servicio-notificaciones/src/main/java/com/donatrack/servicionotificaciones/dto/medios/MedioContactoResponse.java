package com.donatrack.servicionotificaciones.dto.medios;

import com.donatrack.servicionotificaciones.domain.TipoContacto;

public record MedioContactoResponse(
    String medio,
    TipoContacto tipo,
    boolean predeterminado
) {
}
