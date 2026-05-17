package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.dtos.BienDto;
import com.donatrack.serviciodonaciones.dtos.BienPostDto;
import com.donatrack.serviciodonaciones.dtos.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.SubcategoriaDto;
import org.springframework.stereotype.Component;

@Component
public class BienMapper
{
  public Bien bienPostDtoToBien(BienPostDto bien, Subcategoria subcategoria)
  {
    return new Bien(bien.getDescripcion(), bien.getFoto(), bien.getMagnitud(), bien.getCantidad(), subcategoria,
        bien.isPerecedero(), bien.isEsNuevo(), bien.getFechaVencimiento()
    );
  }

  public BienDto bienToBienDto(Bien bien)
  {
    SubcategoriaDto subcategoriaDto = null;
    if (bien.getSubcategoria() != null) {
      subcategoriaDto = new SubcategoriaDto(
          bien.getSubcategoria().getId(),
          bien.getSubcategoria().getNombre(),
          bien.getSubcategoria().getCategoria() != null ? new CategoriaDto(bien.getSubcategoria().getCategoria().getNombre()) : null
      );
    }
    return new BienDto(bien.getDescripcion(), bien.getFoto(), bien.getMagnitud(), bien.getCantidad(),
        subcategoriaDto, bien.isPerecedero(), bien.isEsNuevo(), bien.getFechaVencimiento()
    );
  }
}
