package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import org.springframework.stereotype.Service;

/*
Q: ¿Por que existe DonacionService y DonacionesService?
A: Donacion Services es una clase encargada de la gestión de las donaciones (creación, obtencion, etc)
Donaciones service es una clase que tiene multiples responsabilidades haciendo teniendo una baja cohesión.
Lo recomendable es eliminar romper separar cada responsabilidad que tiene la clase donaciones service en una clase.
Realizar esto va a tener un impacto directo en la mantenibilidad.
                                                                        Saludos, LFC.
 */
@Service
public class DonacionServiceImplem implements DonacionService {



    @Override
    public void crearDonacion(DonacionForm donacionForm) {

    }

    @Override
    public DonacionDto obtenerDonaciones() {
        return null;
    }


}
