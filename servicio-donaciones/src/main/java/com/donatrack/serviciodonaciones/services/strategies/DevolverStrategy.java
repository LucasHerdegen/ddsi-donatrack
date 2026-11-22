package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import org.springframework.stereotype.Component;

@Component
public class DevolverStrategy implements TransicionStrategy {

  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion) {
    if (donacion.getNecesidadMaterial() != null) {
      donacion.getNecesidadMaterial().revertirAsignacion(donacion);
      donacion.setNecesidadMaterial(null);
    }
    donacion.setJustificacion(null);
    donacion.setEntidadBeneficiaria(null);

    EstadosDonacion.getEstado(donacion.getTipoEstado())
        .pasarEstado(donacion, TipoEstadoDonacion.EN_DEPOSITO);
  }

  @Override
  public ComandoTransicion getComando() {
    return ComandoTransicion.DEVOLVER;
  }
}
