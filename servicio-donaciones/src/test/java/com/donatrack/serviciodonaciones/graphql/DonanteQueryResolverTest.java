package com.donatrack.serviciodonaciones.graphql;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@GraphQlTest
@Import({GraphQlAuthorizationService.class, GraphQlExceptionResolver.class})
class DonanteQueryResolverTest {

  @Autowired
  private GraphQlTester graphQlTester;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private DonacionService donacionService;

  @MockitoBean
  private CategoriaService categoriaService;

  @MockitoBean
  private NecesidadMaterialService necesidadMaterialService;

  @MockitoBean
  private RankingNecesidadesService rankingNecesidadesService;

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
  void donantes_SinFiltrosAdmin_RetornaPagina() {
    setRequestRol(1L, "ADMIN");
    DonanteDto donante = DonanteDto.builder().id(1L).nombre("Juan").apellido("Perez").build();
    when(donanteService.getDonantes(any())).thenReturn(new PageImpl<>(List.of(donante)));

    graphQlTester.document("""
        query {
            donantes {
                content {
                    id
                    nombre
                    apellido
                }
                totalElements
            }
        }
        """)
        .execute()
        .path("donantes.content")
        .entityList(DonanteDto.class)
        .hasSize(1);
  }

  @Test
  void donantes_ConNombreFiltroAdmin_RetornaFiltrado() {
    setRequestRol(1L, "ADMIN");
    DonanteDto donante = DonanteDto.builder().id(2L).nombre("Lucas").apellido("Gomez").build();
    when(donanteService.getDonantes(any())).thenReturn(new PageImpl<>(List.of(donante)));

    graphQlTester.document("""
        query($nombre: String) {
            donantes(nombre: $nombre) {
                content {
                    id
                    nombre
                }
            }
        }
        """)
        .variable("nombre", "Luc")
        .execute()
        .path("donantes.content")
        .entityList(DonanteDto.class)
        .hasSize(1);
  }

  @Test
  void donantes_ConRolDonante_RetornaForbidden() {
    setRequestRol(5L, "DONANTE");

    graphQlTester.document("""
        query {
            donantes {
                content {
                    id
                }
            }
        }
        """)
        .execute()
        .errors()
        .expect(err -> ErrorType.FORBIDDEN.equals(err.getErrorType()))
        .verify();

    verify(donanteService, never()).getDonantes(any());
  }

  @Test
  void donante_Propietario_RetornaDto() {
    setRequestRol(5L, "DONANTE");
    DonanteDto donante = DonanteDto.builder().id(5L).nombre("Sofía").apellido("López").build();
    when(donanteService.getDonante(5L)).thenReturn(donante);

    graphQlTester.document("""
        query($id: ID!) {
            donante(id: $id) {
                id
                nombre
                apellido
            }
        }
        """)
        .variable("id", 5L)
        .execute()
        .path("donante")
        .entity(DonanteDto.class)
        .matches(d -> Long.valueOf(5L).equals(d.getId()));
  }

  @Test
  void donante_OtroDonante_RetornaForbidden() {
    setRequestRol(5L, "DONANTE");

    graphQlTester.document("""
        query($id: ID!) {
            donante(id: $id) {
                id
            }
        }
        """)
        .variable("id", 3L)
        .execute()
        .errors()
        .expect(err -> ErrorType.FORBIDDEN.equals(err.getErrorType()))
        .verify();

    verify(donanteService, never()).getDonante(3L);
  }

  @Test
  void donante_NoExistenteAdmin_LanzaExcepcion() {
    setRequestRol(1L, "ADMIN");
    when(donanteService.getDonante(999L)).thenThrow(new DonanteNullException("Donante no encontrado"));

    graphQlTester.document("""
        query($id: ID!) {
            donante(id: $id) {
                id
            }
        }
        """)
        .variable("id", 999L)
        .execute()
        .errors()
        .expect(error -> true)
        .verify();
  }
}
