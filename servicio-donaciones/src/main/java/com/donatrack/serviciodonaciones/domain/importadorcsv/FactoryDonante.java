package com.donatrack.serviciodonaciones.domain.importadorcsv;

import com.donatrack.serviciodonaciones.domain.contacto.MedioDeContacto;
import com.donatrack.serviciodonaciones.domain.contacto.TipoContacto;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Juridico;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;

public class FactoryDonante {
  public static Donante crearDonante(DonanteInput inputDonante) {
    MedioDeContacto telefono = new MedioDeContacto(
        inputDonante.getTelefono(),
        TipoContacto.TELEFONO
    );
    MedioDeContacto email = new MedioDeContacto(
        inputDonante.getEmail(),
        TipoContacto.EMAIL
    );

    switch (inputDonante.getTipoPersona()) {
      case "HUMANA":
        Persona donanteHumano = new Persona(
            inputDonante.getNombre(),
            Integer.parseInt(inputDonante.getDocumento())
        );
        donanteHumano.getContacto().agregarMedioDeContacto(telefono);
        donanteHumano.getContacto().agregarMedioDeContacto(email);
        return donanteHumano;

      case "JURIDICA":
        Juridico donanteJuridico = new Juridico(inputDonante.getNombre());
        donanteJuridico.getContacto().agregarMedioDeContacto(telefono);
        donanteJuridico.getContacto().agregarMedioDeContacto(email);
        return donanteJuridico;

      default:
        throw new RuntimeException(
            String.format(
                "No existe el tipo de donante %s",
                inputDonante.getTipoPersona()
            ));
    }
  }
}
