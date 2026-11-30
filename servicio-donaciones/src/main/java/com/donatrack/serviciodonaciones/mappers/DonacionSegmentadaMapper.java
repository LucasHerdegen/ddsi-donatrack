package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.RegistroEstadoDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DonacionSegmentadaMapper {

  private final BienMapper bienMapper;
  private final EntidadBeneficiariaMapper entidadBeneficiariaMapper;

  public DonacionSegmentadaDto donacionSegmentadaToDonacionSegmentadaDto(
      DonacionSegmentada donacion,
      DonanteDto donanteDto,
      String descripcion) {
    SubcategoriaDto subcategoriaDto = null;
    CategoriaDto categoriaDto = null;
    if (donacion.getSubcategoria() != null) {
      Subcategoria sub = donacion.getSubcategoria();
      if (sub.getCategoria() != null) {
        categoriaDto = new CategoriaDto(
            sub.getCategoria().getId(),
            sub.getCategoria().getNombre());
      }
      subcategoriaDto = new SubcategoriaDto(
          sub.getId(),
          sub.getNombre(),
          categoriaDto,
          sub.getUnidadMedida());
    }

    return new DonacionSegmentadaDto(
        donacion.getFechaIngreso(),
        donanteDto,
        descripcion,
        donacion.getBienes() != null
            ? donacion.getBienes().stream()
                .map(bienMapper::bienToBienDto)
                .collect(Collectors.toList())
            : null,
        subcategoriaDto,
        donacion.getEntidadBeneficiaria() != null
            ? entidadBeneficiariaMapper.entidadToEntidadDto(donacion.getEntidadBeneficiaria())
            : null,
        donacion.cantidad(),
        donacion.getId(),
        donacion.getTipoEstado() != null ? donacion.getTipoEstado().name() : null,
        donacion.getJustificacion(),
        donacion.getHistorialEstados().stream()
            .map(r -> new RegistroEstadoDto(
                r.getNombre() != null ? r.getNombre().name() : null,
                r.getFecha()))
            .toList(),
        donacion.getFotos());
  }
}
