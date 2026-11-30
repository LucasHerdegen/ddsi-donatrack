package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;
import com.donatrack.serviciodonaciones.services.DonacionService;
import graphql.GraphQLContext;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class DonacionQueryResolver {

  private final DonacionService donacionService;
  private final GraphQlAuthorizationService authorizationService;

  public DonacionQueryResolver(
      DonacionService donacionService,
      GraphQlAuthorizationService authorizationService) {
    this.donacionService = donacionService;
    this.authorizationService = authorizationService;
  }

  @QueryMapping
  public Page<DonacionSegmentadaDto> donacionesSegmentadas(
      @Argument TipoEstadoDonacion estado,
      @Argument Long donanteId,
      @Argument Integer anio,
      @Argument Integer mes,
      @Argument Long categoriaId,
      @Argument List<Long> subcategoriaIds,
      @Argument Integer page,
      @Argument Integer size
  ) {
    DonacionSegmentadaQuery query = new DonacionSegmentadaQuery();
    query.setPage(page != null ? page : 1);
    query.setSize(size != null ? size : 10);
    query.setDonanteId(donanteId);
    query.setAnio(anio);
    query.setMes(mes);
    query.setCategoriaId(categoriaId);
    query.setSubcategoriaIds(subcategoriaIds);
    query.setEstado(estado);
    return donacionService.getDonacionesSegmentadas(query);
  }

  @QueryMapping
  public DonacionEntranteDto donacionEntrante(
      @Argument Long id,
      GraphQLContext context) {
    DonacionEntranteDto donacion = donacionService.getDonacion(id);
    Long propietarioId = donacion.donante() != null ? donacion.donante().getId() : null;
    authorizationService.requerirPermisoDonante(context, propietarioId);
    return donacion;
  }
}
