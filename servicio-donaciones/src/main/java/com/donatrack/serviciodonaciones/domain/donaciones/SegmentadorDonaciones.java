package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Fabrica donaciones segmentadas a partir de un lote mixto de bienes.
 * Agrupa y divide automáticamente los bienes según subcategoría, estado (nuevo/usado)
 * y fecha de vencimiento.
 */
@Component
public class SegmentadorDonaciones {

  /**
   * Crea una lista de donaciones segmentadas agrupando los bienes por subcategoría,
   * condición (nuevo/usado) y fecha de vencimiento, en estado inicial EN_DEPOSITO.
   *
   * @param bienes      lista de bienes que serán incluidos en las donaciones.
   * @param donante     donante que realiza las donaciones.
   * @param descripcion descripción general del lote donado.
   * @return lista de donaciones segmentadas en orden determinístico.
   */
  public List<DonacionSegmentada> crearDonacionesSegmentadas(
      List<Bien> bienes, Donante donante, String descripcion) {
    if (bienes == null || bienes.isEmpty()) {
      return List.of();
    }

    Map<ClaveSegmentacion, List<Bien>> bienesPorClave = new LinkedHashMap<>();
    for (Bien bien : bienes) {
      ClaveSegmentacion clave = new ClaveSegmentacion(
          claveDeSubcategoria(bien.getSubcategoria()),
          bien.isEsNuevo(),
          bien.getFechaVencimiento());
      bienesPorClave.computeIfAbsent(clave, k -> new ArrayList<>()).add(bien);
    }

    List<DonacionSegmentada> donaciones = new ArrayList<>(bienesPorClave.size());
    for (List<Bien> grupo : bienesPorClave.values()) {
      Subcategoria subcategoria = grupo.get(0).getSubcategoria();
      donaciones.add(new DonacionSegmentada(LocalDate.now(), grupo, subcategoria));
    }

    return donaciones;
  }

  private Object claveDeSubcategoria(Subcategoria subcategoria) {
    if (subcategoria == null) {
      return null;
    }
    if (subcategoria.getId() != null) {
      return subcategoria.getId();
    }
    if (subcategoria.getNombre() != null) {
      return subcategoria.getNombre();
    }
    return subcategoria;
  }

  private record ClaveSegmentacion(
      Object subcategoriaKey,
      boolean esNuevo,
      LocalDate fechaVencimiento) {
  }
}
