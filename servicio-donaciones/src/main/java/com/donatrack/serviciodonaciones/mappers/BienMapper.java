package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.dtos.bienes.BienDto;
import com.donatrack.serviciodonaciones.dtos.bienes.BienPostDto;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import org.springframework.stereotype.Component;

@Component
public class BienMapper {

  public Bien bienPostDtoToBien(BienPostDto bien, Subcategoria subcategoria) {
    return new Bien(
        null,
        bien.getDescripcion(),
        bien.getFoto(),
        bien.getMagnitud(),
        bien.getCantidad(),
        subcategoria,
        bien.isPerecedero(),
        bien.isEsNuevo(),
        bien.getFechaVencimiento());
  }

  public BienDto bienToBienDto(Bien bien) {
    SubcategoriaDto subcategoriaDto = null;
    if (bien.getSubcategoria() != null) {
      Subcategoria sub = bien.getSubcategoria();
      CategoriaDto categoriaDto = sub.getCategoria() != null
          ? new CategoriaDto(sub.getCategoria().getId(), sub.getCategoria().getNombre())
          : null;
      subcategoriaDto = new SubcategoriaDto(
          sub.getId(),
          sub.getNombre(),
          categoriaDto,
          sub.getUnidadMedida());
    }
    return new BienDto(
        bien.getDescripcion(),
        bien.getFoto(),
        bien.getMagnitud(),
        bien.getCantidad(),
        subcategoriaDto,
        bien.isPerecedero(),
        bien.isEsNuevo(),
        bien.getFechaVencimiento());
  }
}
