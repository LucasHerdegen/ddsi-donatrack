package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.RegistroEstadoDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DonacionSegmentadaMapper
{
  private final DonanteMapper donanteMapper;
  private final BienMapper bienMapper;
  private final EntidadBeneficiariaMapper entidadBeneficiariaMapper;

  public DonacionSegmentadaDto donacionSegmentadaToDonacionSegmentadaDto(DonacionSegmentada donacion)
  {
    SubcategoriaDto subcategoriaDto = null;
    CategoriaDto categoriaDto = null;
    if (donacion.getSubcategoria() != null)
    {
      if (donacion.getSubcategoria().getCategoria() != null) {
          categoriaDto = new CategoriaDto(donacion.getSubcategoria().getCategoria().getNombre());
      }
      subcategoriaDto = new SubcategoriaDto(
          donacion.getSubcategoria().getId(),
          donacion.getSubcategoria().getNombre(),
          categoriaDto
      );
    }

    return new DonacionSegmentadaDto(
        donacion.getFechaIngreso(),
        donanteMapper.donanteToDonanteDto(donacion.getDonante()),
        donacion.getDescripcion(),
        donacion.getBienes() != null ? donacion.getBienes().stream().map(bienMapper::bienToBienDto).collect(Collectors.toList()) : null,
        subcategoriaDto,
        donacion.getEntidadBeneficiaria() != null ? entidadBeneficiariaMapper.entidadToEntidadDto(donacion.getEntidadBeneficiaria()) : null,
        donacion.cantidad(),
        donacion.getId(),
        donacion.getEstado() != null ? donacion.getEstado().getClass().getSimpleName() : null,
        donacion.getJustificacion(),
        donacion.getHistorialEstados().stream()
            .map(r -> new RegistroEstadoDto(r.getNombre(), r.getFecha()))
            .toList()
    );
  }
}
