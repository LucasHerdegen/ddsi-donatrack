package com.donatrack.servicionotificaciones.dto.medios;

import com.donatrack.servicionotificaciones.domain.TipoContacto;

public record MedioContactoRequest(
    Long idUsuario,
    String medio,
    TipoContacto tipo,
    boolean predeterminado
) {

}
