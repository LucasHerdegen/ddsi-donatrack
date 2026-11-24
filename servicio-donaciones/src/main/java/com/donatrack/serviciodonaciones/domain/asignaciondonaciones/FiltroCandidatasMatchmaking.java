package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Filtra necesidades candidatas para matchmaking descontando donaciones ya asignadas en curso.
 */
final class FiltroCandidatasMatchmaking {

  private FiltroCandidatasMatchmaking() {
  }

  static Map<Long, Integer> precalcularCompromisosEnCamino(
      DonacionSegmentadaRepository donacionRepository,
      List<EntidadBeneficiaria> entidades,
      Long subcategoriaDonacionId,
      LocalDate hoy) {
    if (donacionRepository == null || entidades == null || subcategoriaDonacionId == null) {
      return Map.of();
    }
    List<Long> idsCandidatas = entidades.stream()
        .filter(Objects::nonNull)
        .filter(e -> e.getNecesidades() != null)
        .flatMap(e -> e.getNecesidades().stream())
        .filter(Objects::nonNull)
        .filter(n -> n.getId() != null && n.estaActivaParaMatchmaking(hoy))
        .filter(n -> n.getSubcategoria() != null
            && Objects.equals(n.getSubcategoria().getId(), subcategoriaDonacionId))
        .map(NecesidadMaterial::getId)
        .distinct()
        .toList();
    return DonacionSegmentadaRepository.mapearCompromisosEnCamino(
        donacionRepository, idsCandidatas);
  }

  static int calcularCantidadObjetivoDisponible(
      NecesidadMaterial necesidad,
      Long subcategoriaDonacionId,
      LocalDate hoy,
      Map<Long, Integer> enCaminoPorNecesidad) {
    if (necesidad == null
        || subcategoriaDonacionId == null
        || !necesidad.estaActivaParaMatchmaking(hoy)
        || necesidad.getSubcategoria() == null
        || !Objects.equals(necesidad.getSubcategoria().getId(), subcategoriaDonacionId)) {
      return 0;
    }
    int enCamino = necesidad.getId() != null && enCaminoPorNecesidad != null
        ? enCaminoPorNecesidad.getOrDefault(necesidad.getId(), 0)
        : 0;
    if (necesidad.isEsRecurrente() && necesidad.requiereRenovacion(hoy)) {
      return Math.max(0, necesidad.getCantidadSolicitada() - Math.max(0, enCamino));
    }
    return necesidad.getCantidadRestanteDisponible(enCamino);
  }
}
