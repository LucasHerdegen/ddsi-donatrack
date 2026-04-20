package com.donatrack.serviciodonaciones.models;

import lombok.Getter;

@Getter
public class MedioDeContacto {
    private String medio;
    private TipoContacto tipo;
    private boolean predeterminado;

    public MedioDeContacto(String medio, TipoContacto tipo, boolean predeterminado)
    {
        this.medio = medio;
        this.tipo = tipo;
        this.predeterminado = predeterminado;
    }
}
