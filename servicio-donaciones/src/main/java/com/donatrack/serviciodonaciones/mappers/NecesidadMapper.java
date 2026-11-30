package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidadItem;
import com.donatrack.serviciodonaciones.domain.donaciones.Categoria;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import org.springframework.stereotype.Component;

@Component
public class NecesidadMapper {

  public NecesidadMaterialDto necesidadToNecesidadDto(NecesidadMaterial necesidad) {
    return necesidadToNecesidadDto(necesidad, null, null);
  }

  public NecesidadMaterialDto necesidadToNecesidadDto(
      NecesidadMaterial necesidad,
      EntidadBeneficiaria entidad,
      RankingNecesidadItem item) {
    return necesidadToNecesidadDto(necesidad, entidad, item, 0);
  }

  public NecesidadMaterialDto necesidadToNecesidadDto(
      NecesidadMaterial necesidad,
      EntidadBeneficiaria entidad,
      RankingNecesidadItem item,
      int cantidadEnCamino) {
    if (necesidad == null) {
      return null;
    }

    String nombre = necesidad.getNombre() != null && !necesidad.getNombre().isBlank()
        ? necesidad.getNombre()
        : (necesidad.getSubcategoria() != null
            ? necesidad.getSubcategoria().getNombre()
            : necesidad.getDescripcion());

    NecesidadMaterialDto.NecesidadMaterialDtoBuilder builder = NecesidadMaterialDto.builder()
        .id(necesidad.getId())
        .nombre(nombre)
        .descripcion(necesidad.getDescripcion())
        .motivo(necesidad.getMotivo())
        .subcategoria(mapSubcategoria(necesidad.getSubcategoria()))
        .cantidadSolicitada(necesidad.getCantidadSolicitada())
        .cantidadRecibida(necesidad.getCantidadRecibida())
        .cantidadRestante(necesidad.getCantidadRestante())
        .cantidadEnCamino(Math.max(0, cantidadEnCamino))
        .porcentajeCobertura(necesidad.getPorcentajeCobertura())
        .esUrgente(necesidad.isEsUrgente())
        .esRecurrente(necesidad.isEsRecurrente())
        .fecha(necesidad.getFecha())
        .periodicidad(necesidad.getPeriodicidad())
        .fechaInicioPeriodo(necesidad.getFechaInicioPeriodo())
        .fechaFinPeriodo(necesidad.getFechaFinPeriodo())
        .fechaProximoPeriodo(necesidad.getFechaProximoPeriodo())
        .fechaLimite(necesidad.getFechaLimite())
        .periodosRenovados(necesidad.getPeriodosRenovados())
        .estaSatisfecha(necesidad.estaSatisfecha())
        .estaCerrada(necesidad.estaCerrada());

    if (entidad != null) {
      builder.entidadBeneficiariaId(entidad.getId())
          .entidadBeneficiariaNombre(entidad.getRazonSocial());
    }

    if (item != null) {
      builder.posicion(item.getPosicion())
          .puntaje(item.getPuntaje())
          .detallePuntaje(item.getDetalle())
          .enConsenso(item.isEnConsenso());
    }

    return builder.build();
  }

  public SubcategoriaDto mapSubcategoria(Subcategoria subcategoria) {
    if (subcategoria == null) {
      return null;
    }
    return new SubcategoriaDto(
        subcategoria.getId(),
        subcategoria.getNombre(),
        mapCategoria(subcategoria.getCategoria()),
        subcategoria.getUnidadMedida());
  }

  public CategoriaDto mapCategoria(Categoria categoria) {
    if (categoria == null) {
      return null;
    }
    return new CategoriaDto(categoria.getId(), categoria.getNombre());
  }
}
