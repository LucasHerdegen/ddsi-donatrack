package com.donatrack.serviciodonaciones.graphql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.services.DonacionService;
import graphql.GraphQLContext;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DonacionQueryResolverTest {

  private DonacionService donacionService;
  private DonacionQueryResolver resolver;

  @BeforeEach
  void setUp() {
    donacionService = mock(DonacionService.class);
    GraphQlAuthorizationService authorizationService = new GraphQlAuthorizationService();
    resolver = new DonacionQueryResolver(donacionService, authorizationService);

    DonanteDto laura = new DonanteDto(
        3L, "Laura", "Gómez", null, 36845120L, "FEMENINO", null, null, null, TipoDonante.PERSONA);
    DonacionEntranteDto donacion = new DonacionEntranteDto(
        1L, LocalDate.now(), laura, "Leche", List.of());
    when(donacionService.getDonacion(1L)).thenReturn(donacion);
  }

  private GraphQLContext contextoCon(Long id, String rol) {
    JwtUserDto usuario = JwtUserDto.builder().id(id).rol(rol).build();
    return GraphQLContext.newContext()
        .of(GraphQlAuthorizationService.CLAVE_USUARIO_CONTEXTO, usuario)
        .build();
  }

  @Test
  @DisplayName("ADMIN y donante propietario pueden consultar donacionEntrante")
  void adminYDuenoPuedenConsultar() {
    DonacionEntranteDto adminRes = resolver.donacionEntrante(1L, contextoCon(1L, "ADMIN"));
    DonacionEntranteDto duenoRes = resolver.donacionEntrante(1L, contextoCon(3L, "DONANTE"));

    assertEquals(1L, adminRes.id());
    assertEquals(1L, duenoRes.id());
  }

  @Test
  @DisplayName("Donante ajeno y usuario anónimo reciben UnauthorizedAccessException")
  void donanteAjenoYAnonimoRechazados() {
    GraphQLContext sofiaCtx = contextoCon(5L, "DONANTE");
    GraphQLContext anonCtx = GraphQLContext.newContext().build();

    assertThrows(UnauthorizedAccessException.class,
        () -> resolver.donacionEntrante(1L, sofiaCtx));
    assertThrows(UnauthorizedAccessException.class,
        () -> resolver.donacionEntrante(1L, anonCtx));
  }
}
