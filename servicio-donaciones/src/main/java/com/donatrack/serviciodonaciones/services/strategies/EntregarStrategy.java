package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.DonacionEntregadaEvent;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class EntregarStrategy implements TransicionStrategy {

  private final ApplicationEventPublisher eventPublisher;
  private final DonacionEntranteRepository donacionEntranteRepository;
  private final NecesidadMaterialRepository necesidadMaterialRepository;

  public EntregarStrategy(
      ApplicationEventPublisher eventPublisher,
      DonacionEntranteRepository donacionEntranteRepository) {
    this(eventPublisher, donacionEntranteRepository, null);
  }

  @Autowired
  public EntregarStrategy(
      ApplicationEventPublisher eventPublisher,
      DonacionEntranteRepository donacionEntranteRepository,
      NecesidadMaterialRepository necesidadMaterialRepository) {
    this.eventPublisher = eventPublisher;
    this.donacionEntranteRepository = donacionEntranteRepository;
    this.necesidadMaterialRepository = necesidadMaterialRepository;
  }

  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion) {
    if (donacion.getTipoEstado() == TipoEstadoDonacion.ENTREGADA) {
      if (comandoTransicion.getFotos() != null) {
        donacion.agregarFotos(comandoTransicion.getFotos());
      }
      return;
    }

    EstadosDonacion.getEstado(donacion.getTipoEstado())
        .pasarEstado(donacion, TipoEstadoDonacion.ENTREGADA);

    if (comandoTransicion.getFotos() != null) {
      donacion.agregarFotos(comandoTransicion.getFotos());
    }

    acreditarCoberturaNecesidad(donacion);

    var entrante = donacionEntranteRepository
        .findByDonacionSegmentadaId(donacion.getId())
        .orElse(null);

    var donanteId = entrante != null ? entrante.getDonante().getId() : null;

    var evento = new DonacionEntregadaEvent(
        donacion.getId(),
        donanteId,
        donacion.getEntidadBeneficiaria() != null
            ? donacion.getEntidadBeneficiaria().getId()
            : null);

    eventPublisher.publishEvent(evento);
  }

  private void acreditarCoberturaNecesidad(DonacionSegmentada donacion) {
    NecesidadMaterial necesidad = donacion.getNecesidadMaterial();
    if (necesidad == null) {
      return;
    }
    necesidad.renovarSiCorresponde(LocalDate.now());
    necesidad.registrarEntregaConfirmada(donacion);
    if (necesidadMaterialRepository != null) {
      necesidadMaterialRepository.save(necesidad);
    }
  }

  @Override
  public ComandoTransicion getComando() {
    return ComandoTransicion.ENTREGAR;
  }
}
