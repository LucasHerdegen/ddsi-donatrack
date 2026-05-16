package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.dtos.BienDto;
import com.donatrack.serviciodonaciones.dtos.BienPostDto;
import com.donatrack.serviciodonaciones.exceptions.SubcategoriaNullException;
import org.springframework.stereotype.Component;

@Component
public class BienMapper
{
  public Bien bienPostDtoToBien(BienPostDto bien, Subcategoria subcategoria)
  {
    if (subcategoria == null)
      throw new SubcategoriaNullException("The subcategory cannot be null");

    return new Bien(bien.getDescripcion(), bien.getFoto(), bien.getMagnitud(), bien.getCantidad(), subcategoria,
        bien.isPerecedero(), bien.isEsNuevo(), bien.getFechaVencimiento()
    );
  }

  public BienDto bienToBienDto(Bien bien)
  {
    return new BienDto(bien.getDescripcion(), bien.getFoto(), bien.getMagnitud(), bien.getCantidad(),
        bien.getSubcategoria(), bien.isPerecedero(), bien.isEsNuevo(), bien.getFechaVencimiento()
    );
  }
}
