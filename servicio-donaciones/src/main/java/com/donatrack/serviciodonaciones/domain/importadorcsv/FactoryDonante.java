package com.donatrack.serviciodonaciones.domain.importadorcsv;

import com.donatrack.serviciodonaciones.domain.contacto.MedioDeContacto;
import com.donatrack.serviciodonaciones.domain.contacto.TipoContacto;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.DonanteJuridico;
import com.donatrack.serviciodonaciones.domain.donantes.PersonaDonante;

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
        PersonaDonante donanteHumano = new PersonaDonante(
            inputDonante.getNombre(),
            Integer.parseInt(inputDonante.getDocumento())
        );
        donanteHumano.getContacto().agregarMedioDeContacto(telefono);
        donanteHumano.getContacto().agregarMedioDeContacto(email);
        return donanteHumano;

      case "JURIDICA":
        DonanteJuridico donanteJuridico = new DonanteJuridico(inputDonante.getNombre());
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
