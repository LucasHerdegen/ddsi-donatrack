package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Clase encargada de fabricar donaciones segmentadas a partir de una lista de bienes,
 * un donante y una descripción opcional. Las donaciones creadas estarán organizadas
 * por subcategoría de los bienes donados.
 * Este enfoque permite agrupar los bienes similares bajo una misma donación,
 * haciendo uso de la subcategoría como criterio de clasificación.
 */
@Component
public class FactoryDonacion
{
  /**
   * Crea una lista de donaciones segmentadas a partir de una lista de bienes,
   * un donante y una descripción. Las donaciones se agrupan
   * por subcategoría de los bienes.
   *
   * @param bienes      lista de bienes que serán incluidos en las donaciones,
   *                    organizados por su subcategoría.
   * @param donante     donante que realiza las donaciones.
   * @param descripcion descripción opcional que describe las donaciones.
   * @return una lista de donaciones segmentadas.
   */
  public List<DonacionSegmentada> crearDonacionesSegmentadas(
      List<Bien> bienes, Donante donante, String descripcion)
  {
    Map<Subcategoria, List<Bien>> bienesPorSubcategoria = bienes.stream()
        .collect(Collectors.groupingBy(Bien::getSubcategoria));

    var donaciones = new ArrayList<DonacionSegmentada>();

    bienesPorSubcategoria.forEach(((subcat, bnes) -> {
      donaciones.add(new DonacionSegmentada(LocalDate.now(), donante, descripcion, bnes, subcat));
    }));

    return donaciones;
  }
}
