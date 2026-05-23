package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.contacto.GestorContactos;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Repository
public class EntidadBeneficiariaRepositoryImplem implements EntidadBeneficiariaRepository {

  private static final List<EntidadBeneficiaria> entidades = new ArrayList<EntidadBeneficiaria>(
      Arrays.asList(
          new EntidadBeneficiaria("ONG", "Avenida Siempre viva 123", new GestorContactos()),
          new EntidadBeneficiaria("BLU", "aca a la vuelta", new GestorContactos()),
          new EntidadBeneficiaria("RED", "medrano 951", new GestorContactos())
      )
  );

  @Override
  public List<EntidadBeneficiaria> getAllEntidades() {
    return Collections.unmodifiableList(entidades);
  }

  @Override
  public EntidadBeneficiaria getEntidad(Long id)
  {
    return entidades.get(Math.toIntExact(id));
  }

  @Override
  public void confirmarAsignacion(Long id, DonacionSegmentada donacion)
  {
    this.getEntidad(id).getNecesidades().getFirst().asignarDonacion(donacion);
  }
}
