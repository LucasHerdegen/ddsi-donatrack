package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.services.DonanteService;
import graphql.GraphQLContext;
import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class DonanteQueryResolver {

  private final DonanteService donanteService;
  private final GraphQlAuthorizationService authorizationService;

  public DonanteQueryResolver(
      DonanteService donanteService,
      GraphQlAuthorizationService authorizationService) {
    this.donanteService = donanteService;
    this.authorizationService = authorizationService;
  }

  @QueryMapping
  public Page<DonanteDto> donantes(
      @Argument String busqueda,
      @Argument String nombre,
      @Argument String apellido,
      @Argument TipoDonante tipoDonante,
      @Argument Integer page,
      @Argument Integer size,
      GraphQLContext context) {
    authorizationService.requerirAdmin(context);
    DonanteQuery query = DonanteQuery.builder()
        .page(page != null ? page : 1)
        .size(size != null ? size : 10)
        .busqueda(busqueda)
        .nombre(nombre)
        .apellido(apellido)
        .tipoDonante(tipoDonante)
        .build();
    return donanteService.getDonantes(query);
  }

  @QueryMapping
  public DonanteDto donante(@Argument Long id, GraphQLContext context) {
    authorizationService.requerirPermisoDonante(context, id);
    return donanteService.getDonante(id);
  }
}
