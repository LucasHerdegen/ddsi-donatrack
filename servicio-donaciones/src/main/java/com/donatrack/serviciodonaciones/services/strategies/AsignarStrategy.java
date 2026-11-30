package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.BienAsignadoPayload;
import com.donatrack.serviciodonaciones.events.DonacionAsignadaEvent;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class AsignarStrategy implements TransicionStrategy {

  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionEntranteRepository donacionEntranteRepository;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion) {
    if (comandoTransicion.getEntidadBeneficiariaId() == null) {
      throw new InvalidTransitionException(
          "The entidadBeneficiariaId is required for assignment");
    }

    EntidadBeneficiaria entidad = this.entidadBeneficiariaRepository
        .findById(comandoTransicion.getEntidadBeneficiariaId())
        .orElse(null);

    if (entidad == null) {
      throw new EntidadBeneficiariaNullException("The EntidadBeneficiaria was not found");
    }

    donacion.setEntidadBeneficiaria(entidad);
    EstadosDonacion.getEstado(donacion.getTipoEstado())
        .pasarEstado(donacion, TipoEstadoDonacion.ASIGNACION_REALIZADA);

    DonacionEntrante entrante = donacionEntranteRepository
        .findByDonacionSegmentadaId(donacion.getId())
        .orElse(null);
    Long donanteId = (entrante != null && entrante.getDonante() != null)
        ? entrante.getDonante().getId()
        : null;

    List<BienAsignadoPayload> bienesPayload = construirBienesPayload(donacion);
    String descripcionDonacion = construirDescripcionDonacion(donacion, entrante);
    String destino = construirDestino(entidad);
    Ubicacion ubicacion = entidad.getUbicacion();
    double latitud = ubicacion != null ? ubicacion.getLatitud() : 0.0;
    double longitud = ubicacion != null ? ubicacion.getLongitud() : 0.0;
    int cantidadTotal = Math.max(1, donacion.cantidad());
    double pesoKg = Math.max(1.0, cantidadTotal * 1.5);
    double volumenM3 = Math.max(0.1, cantidadTotal * 0.05);
    String codigo = "ENT-" + String.format("%03d", donacion.getId());

    DonacionAsignadaEvent evento = new DonacionAsignadaEvent(
        donacion.getId(),
        donanteId,
        entidad.getId(),
        entidad.getUsuarioIdEfectivo(),
        entidad.getRazonSocial(),
        descripcionDonacion,
        destino,
        latitud,
        longitud,
        pesoKg,
        volumenM3,
        codigo,
        bienesPayload);
    eventPublisher.publishEvent(evento);
  }

  @Override
  public ComandoTransicion getComando() {
    return ComandoTransicion.ASIGNAR;
  }

  private List<BienAsignadoPayload> construirBienesPayload(DonacionSegmentada donacion) {
    if (donacion.getBienes() == null) {
      return List.of();
    }
    return donacion.getBienes().stream()
        .filter(Objects::nonNull)
        .map(this::mapearBien)
        .toList();
  }

  private BienAsignadoPayload mapearBien(Bien bien) {
    String descripcion = bien.getDescripcion() != null ? bien.getDescripcion() : "Bien";
    String magnitud = bien.getMagnitud() != null ? bien.getMagnitud() : "unidades";
    return new BienAsignadoPayload(descripcion, magnitud, bien.getCantidad());
  }

  private String construirDescripcionDonacion(
      DonacionSegmentada donacion,
      DonacionEntrante entrante) {
    if (donacion.getSubcategoria() != null) {
      String unidad = donacion.getSubcategoria().getUnidadMedida();
      return donacion.cantidad() + " " + unidad + " de "
          + donacion.getSubcategoria().getNombre();
    }
    if (entrante != null && entrante.getDescripcion() != null
        && !entrante.getDescripcion().isBlank()) {
      return entrante.getDescripcion();
    }
    return "Donación #" + donacion.getId();
  }

  private String construirDestino(EntidadBeneficiaria entidad) {
    Ubicacion ubicacion = entidad.getUbicacion();
    if (ubicacion == null) {
      return entidad.getRazonSocial();
    }
    String direccion = ubicacion.getDireccion();
    String barrio = ubicacion.getBarrio();
    boolean tieneDireccion = direccion != null && !direccion.isBlank();
    boolean tieneBarrio = barrio != null && !barrio.isBlank();
    if (tieneDireccion && tieneBarrio) {
      String direccionLimpia = direccion.trim();
      String barrioLimpio = barrio.trim();
      if (normalizarTexto(direccionLimpia).contains(normalizarTexto(barrioLimpio))) {
        return direccionLimpia;
      }
      return direccionLimpia + ", " + barrioLimpio;
    }
    if (tieneDireccion) {
      return direccion.trim();
    }
    if (tieneBarrio) {
      return barrio.trim();
    }
    return entidad.getRazonSocial();
  }

  private String normalizarTexto(String texto) {
    return Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT);
  }
}
