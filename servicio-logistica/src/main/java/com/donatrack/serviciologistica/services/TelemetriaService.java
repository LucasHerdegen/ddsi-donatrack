package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.SeguimientoDto;
import com.donatrack.serviciologistica.dtos.coordenadas.UbicacionCamionDto;
import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetriaService {
  private final CoordenadaRepository coordenadaRepository;
  private final CamionRepository camionRepository;
  private final EntregasRepository entregasRepository;

  public List<UbicacionCamionDto> getDashboard() {
    return this.coordenadaRepository.getUltimasCoordenadas().stream()
        .map(this::toUbicacionDtoOpcional)
        .filter(Objects::nonNull)
        .toList();
  }

  public SeguimientoDto getSeguimiento(Long entregaId) {
    EntregaDiaria entregaDiaria = entregasRepository.getEntregaDiariaByEntregaId(entregaId);
    if (entregaDiaria == null) {
      throw new EntregaNullException("No existe entrega con id: " + entregaId);
    }
    return construirSeguimientoDto(entregaId, entregaDiaria);
  }

  public SeguimientoDto getSeguimiento(Long entregaId, UsuarioAutenticadoJwt usuario) {
    Entrega entrega = entregasRepository.getEntrega(entregaId);
    EntregaDiaria entregaDiaria = entregasRepository.getEntregaDiariaByEntregaId(entregaId);

    if (entrega == null && entregaDiaria != null) {
      entrega = entregaDiaria.getEntregas().stream()
          .filter(e -> e != null && Objects.equals(entregaId, e.getId()))
          .findFirst()
          .orElse(null);
    }

    if (entrega == null && entregaDiaria == null) {
      throw new EntregaNullException("No existe entrega con id: " + entregaId);
    }

    if (entrega != null) {
      validarPermisoSeguimiento(entrega, usuario);
    }

    if (entregaDiaria == null) {
      throw new EntregaNullException("No existe entrega con id: " + entregaId);
    }
    return construirSeguimientoDto(entregaId, entregaDiaria);
  }

  private void validarPermisoSeguimiento(Entrega entrega, UsuarioAutenticadoJwt usuario) {
    if (usuario == null) {
      throw new AccesoDenegadoException(
          "No tenés permisos para consultar el seguimiento de esta entrega");
    }
    if (usuario.esAdmin() || usuario.esChofer()) {
      return;
    }
    if (usuario.esDonante()
        && usuario.id() != null
        && Objects.equals(usuario.id(), entrega.getDonanteId())) {
      return;
    }
    if (usuario.esEntidad()
        && usuario.id() != null
        && Objects.equals(usuario.id(), entrega.getEntidadUsuarioIdEfectivo())) {
      return;
    }
    throw new AccesoDenegadoException(
        "No tenés permisos para consultar el seguimiento de esta entrega");
  }

  private SeguimientoDto construirSeguimientoDto(Long entregaId, EntregaDiaria entregaDiaria) {
    Camion camion = entregaDiaria.getCamion();
    if (camion == null) {
      throw new CamionNullException("La entrega " + entregaId + " no tiene camión asignado");
    }
    Coordenada coordenada = coordenadaRepository.getUltimaCoordenada(camion.getId());
    Double latitud = coordenada != null ? coordenada.getLatitud() : null;
    Double longitud = coordenada != null ? coordenada.getLongitud() : null;
    return new SeguimientoDto(entregaId, camion.getId(), camion.getPatente(), latitud, longitud,
        coordenada != null ? coordenada.getTimestamp() : null);
  }

  private UbicacionCamionDto toUbicacionDtoOpcional(Coordenada coordenada) {
    Camion camion = camionRepository.getCamionPorId(coordenada.getCamionId());
    if (camion == null) {
      log.warn(
          "Omitiendo coordenada huérfana para camión inexistente: {}",
          coordenada.getCamionId());
      return null;
    }
    return new UbicacionCamionDto(
        coordenada.getCamionId(),
        camion.getPatente(),
        coordenada.getLatitud(),
        coordenada.getLongitud(),
        coordenada.getTimestamp()
    );
  }
}
