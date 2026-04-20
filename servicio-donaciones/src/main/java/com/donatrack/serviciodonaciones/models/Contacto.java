package com.donatrack.serviciodonaciones.models;

import java.util.ArrayList;
import java.util.List;

public class Contacto {
    private List<MedioDeContacto> contactos;

    public Contacto()
    {
        this.contactos = new ArrayList<MedioDeContacto>();
    }

    public void agregarMedioDeContacto(MedioDeContacto contacto)
    {
        this.contactos.add(contacto);
    }

    public boolean eliminarMedioDeContacto(MedioDeContacto contacto)
    {
        return this.contactos.remove(contacto);
    }

    public MedioDeContacto obtenerMedioPrincipal(MedioDeContacto contacto)
    {
        List<MedioDeContacto> medio_predeterminado = this.contactos.stream().filter(MedioDeContacto::isPredeterminado).toList();

        if (medio_predeterminado.isEmpty()) throw new RuntimeException("No se encontró ningún contacto predeterminado");
        if (medio_predeterminado.size() > 1) throw new RuntimeException("Se encontrarón dos o mas contactos predeterminados");

        return medio_predeterminado.getFirst();
    }
}
