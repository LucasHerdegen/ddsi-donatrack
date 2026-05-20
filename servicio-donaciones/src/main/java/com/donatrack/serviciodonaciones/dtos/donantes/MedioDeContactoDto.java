package com.donatrack.serviciodonaciones.dtos.donantes;

import com.donatrack.serviciodonaciones.domain.contacto.TipoContacto;

public record MedioDeContactoDto(String medio, TipoContacto tipo, boolean predeterminado) {
}
