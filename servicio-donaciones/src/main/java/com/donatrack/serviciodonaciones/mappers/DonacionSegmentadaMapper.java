package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.RegistroEstadoDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DonacionSegmentadaMapper
{
  private final BienMapper bienMapper;
  private final EntidadBeneficiariaMapper entidadBeneficiariaMapper;

  public DonacionSegmentadaDto donacionSegmentadaToDonacionSegmentadaDto(DonacionSegmentada donacion, DonanteDto donanteDto, String descripcion)
  {
    SubcategoriaDto subcategoriaDto = null;
    CategoriaDto categoriaDto = null;
    if (donacion.getSubcategoria() != null)
    {
      if (donacion.getSubcategoria().getCategoria() != null) {
          categoriaDto = new CategoriaDto(donacion.getSubcategoria().getCategoria().getId(), donacion.getSubcategoria().getCategoria().getNombre());
      }
      subcategoriaDto = new SubcategoriaDto(
          donacion.getSubcategoria().getId(),
          donacion.getSubcategoria().getNombre(),
          categoriaDto
      );
    }

    return new DonacionSegmentadaDto(
        donacion.getFechaIngreso(),
        donanteDto,
        descripcion,
        donacion.getBienes() != null ? donacion.getBienes().stream().map(bienMapper::bienToBienDto).collect(Collectors.toList()) : null,
        subcategoriaDto,
        donacion.getEntidadBeneficiaria() != null ? entidadBeneficiariaMapper.entidadToEntidadDto(donacion.getEntidadBeneficiaria()) : null,
        donacion.cantidad(),
        donacion.getId(),
        donacion.getTipoEstado() != null ? donacion.getTipoEstado().name() : null,
        donacion.getJustificacion(),
        donacion.getHistorialEstados().stream()
            .map(r -> new RegistroEstadoDto(
                r.getNombre() != null ? r.getNombre().name() : null,
                r.getFecha()))
            .toList(),
        donacion.getFotos()
    );
  }
}
