package com.donatrack.serviciodonaciones.graphql;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import io.jsonwebtoken.Claims;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@GraphQlTest
@Import({GraphQlAuthorizationService.class, GraphQlExceptionResolver.class})
class RankingQueryResolverTest {

  @Autowired
  private GraphQlTester graphQlTester;

  @MockitoBean
  private RankingNecesidadesService rankingNecesidadesService;

  @MockitoBean
  private DonacionService donacionService;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private CategoriaService categoriaService;

  @MockitoBean
  private NecesidadMaterialService necesidadMaterialService;

  @MockitoBean
  private EntidadBeneficiariaService entidadBeneficiariaService;

  @MockitoBean
  private AsignacionDonacionesJob asignacionDonacionesJob;

  @AfterEach
  void tearDown() {
    RequestContextHolder.resetRequestAttributes();
  }

  private void setRequestRol(Long id, String rol) {
    Claims claims = mock(Claims.class);
    when(claims.get("id")).thenReturn(id);
    when(claims.get("rol", String.class)).thenReturn(rol);
    MockHttpServletRequest req = new MockHttpServletRequest();
    req.setAttribute("jwtClaims", claims);
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));
  }

  @Test
  void rankingsPorDonacion_Admin_RetornaLista() {
    setRequestRol(1L, "ADMIN");
    when(rankingNecesidadesService.getRankingsPorDonacion(eq(1L))).thenReturn(List.of());

    graphQlTester.document("""
        query($donacionId: ID!) {
            rankingsPorDonacion(donacionId: $donacionId) {
                id
            }
        }
        """)
        .variable("donacionId", 1L)
        .execute()
        .path("rankingsPorDonacion")
        .entityList(RankingNecesidadesDto.class)
        .hasSize(0);
  }

  @Test
  void rankingsPorDonacion_DonanteOSinClaims_RetornaForbidden() {
    setRequestRol(5L, "DONANTE");

    graphQlTester.document("""
        query($donacionId: ID!) {
            rankingsPorDonacion(donacionId: $donacionId) {
                id
            }
        }
        """)
        .variable("donacionId", 1L)
        .execute()
        .errors()
        .expect(err -> ErrorType.FORBIDDEN.equals(err.getErrorType()))
        .verify();

    verify(rankingNecesidadesService, never()).getRankingsPorDonacion(1L);
  }
}
