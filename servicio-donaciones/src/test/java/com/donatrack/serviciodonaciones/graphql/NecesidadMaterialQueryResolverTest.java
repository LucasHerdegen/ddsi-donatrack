package com.donatrack.serviciodonaciones.graphql;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@GraphQlTest
@Import(GraphQlExceptionResolver.class)
class NecesidadMaterialQueryResolverTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    private NecesidadMaterialService necesidadMaterialService;

    @MockitoBean
    private DonacionService donacionService;

    @MockitoBean
    private DonanteService donanteService;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private RankingNecesidadesService rankingNecesidadesService;

    @MockitoBean
    private EntidadBeneficiariaService entidadBeneficiariaService;

    @MockitoBean
    private AsignacionDonacionesJob asignacionDonacionesJob;

    @MockitoBean
    private GraphQlAuthorizationService graphQlAuthorizationService;

    @Test
    void necesidadesPorEntidad_RetornaLista() {
        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(1L), any())).thenReturn(List.of());

        graphQlTester.document("""
                query($entidadId: ID!) {
                    necesidadesPorEntidad(entidadId: $entidadId) {
                        id
                        descripcion
                    }
                }
                """)
                .variable("entidadId", 1L)
                .execute()
                .path("necesidadesPorEntidad")
                .entityList(NecesidadMaterialDto.class)
                .hasSize(0);
    }

    @Test
    void necesidadesPorEntidad_ConUrgenteFiltro_RetornaFiltrado() {
        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(1L), any())).thenReturn(List.of());

        graphQlTester.document("""
                query($entidadId: ID!, $esUrgente: Boolean) {
                    necesidadesPorEntidad(entidadId: $entidadId, esUrgente: $esUrgente) {
                        id
                        esUrgente
                    }
                }
                """)
                .variable("entidadId", 1L)
                .variable("esUrgente", true)
                .execute()
                .path("necesidadesPorEntidad")
                .entityList(NecesidadMaterialDto.class)
                .hasSize(0);
    }

    @Test
    void necesidadesPorEntidad_ConSubcategoriaYFecha_RetornaDatosMapeados() {
        CategoriaDto cat = new CategoriaDto(1L, "Alimentos");
        SubcategoriaDto subcat = new SubcategoriaDto(10L, "Arroz", cat);

        NecesidadMaterialDto dto = NecesidadMaterialDto.builder()
                .id(100L)
                .nombre("Arroz para comedor")
                .descripcion("Paquetes de arroz")
                .subcategoria(subcat)
                .cantidadSolicitada(50)
                .cantidadRecibida(10)
                .cantidadEnCamino(15)
                .esRecurrente(false)
                .esUrgente(true)
                .fecha(LocalDate.of(2026, 11, 15))
                .build();

        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(1L), any())).thenReturn(List.of(dto));

        graphQlTester.document("""
                query($entidadId: ID!) {
                    necesidadesPorEntidad(entidadId: $entidadId) {
                        id
                        nombre
                        cantidadEnCamino
                        fechaCreacion
                        subCategoria {
                            id
                            nombre
                            categoria {
                                id
                                nombre
                            }
                        }
                    }
                }
                """)
                .variable("entidadId", 1L)
                .execute()
                .path("necesidadesPorEntidad[0].id").entity(Long.class).isEqualTo(100L)
                .path("necesidadesPorEntidad[0].cantidadEnCamino").entity(Integer.class).isEqualTo(15)
                .path("necesidadesPorEntidad[0].fechaCreacion").entity(String.class).isEqualTo("2026-11-15")
                .path("necesidadesPorEntidad[0].subCategoria.nombre").entity(String.class).isEqualTo("Arroz")
                .path("necesidadesPorEntidad[0].subCategoria.categoria.nombre").entity(String.class).isEqualTo("Alimentos");
    }

    @Test
    void necesidadesPorEntidad_EntidadInexistente_RetornaErrorNotFound() {
        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(999L), any()))
                .thenThrow(new EntidadBeneficiariaNullException(
                        "La entidad beneficiaria no fue encontrada"));

        graphQlTester.document("""
                query($entidadId: ID!) {
                    necesidadesPorEntidad(entidadId: $entidadId) {
                        id
                    }
                }
                """)
                .variable("entidadId", 999L)
                .execute()
                .errors()
                .expect(err -> ErrorType.NOT_FOUND.equals(err.getErrorType())
                        && "La entidad beneficiaria no fue encontrada".equals(err.getMessage()))
                .verify();
    }
}
