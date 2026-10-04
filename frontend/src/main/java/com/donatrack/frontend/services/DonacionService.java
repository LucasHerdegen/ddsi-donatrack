package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;

public interface DonacionService {
    void crearDonacion(DonacionForm donacionForm);
    DonacionDto obtenerDonaciones();
}
