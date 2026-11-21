package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@GraphQlTest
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
        com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto cat =
                new com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto(1L, "Alimentos");
        com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto subcat =
                new com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto(10L, "Arroz", cat);

        NecesidadMaterialDto dto = NecesidadMaterialDto.builder()
                .id(100L)
                .nombre("Arroz para comedor")
                .descripcion("Paquetes de arroz")
                .subcategoria(subcat)
                .cantidadSolicitada(50)
                .cantidadRecibida(10)
                .esRecurrente(false)
                .esUrgente(true)
                .fecha(java.time.LocalDate.of(2026, 11, 15))
                .build();

        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(1L), any())).thenReturn(List.of(dto));

        graphQlTester.document("""
                query($entidadId: ID!) {
                    necesidadesPorEntidad(entidadId: $entidadId) {
                        id
                        nombre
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
                .path("necesidadesPorEntidad[0].fechaCreacion").entity(String.class).isEqualTo("2026-11-15")
                .path("necesidadesPorEntidad[0].subCategoria.nombre").entity(String.class).isEqualTo("Arroz")
                .path("necesidadesPorEntidad[0].subCategoria.categoria.nombre").entity(String.class).isEqualTo("Alimentos");
    }
}
