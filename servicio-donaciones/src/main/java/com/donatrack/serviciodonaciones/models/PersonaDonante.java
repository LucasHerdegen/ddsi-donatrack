package com.donatrack.serviciodonaciones.Donante;
//package com.donatrack.serviciodonaciones.Contacto;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter

public class PersonaDonante implements Donante {
    @Override
    public void notificar() {//TODO}

    private String nombre;
    private String apellido;
    private int edad;
    private int documento;
    private String genero;
    private String direccion;
    private Contacto contacto;
}
