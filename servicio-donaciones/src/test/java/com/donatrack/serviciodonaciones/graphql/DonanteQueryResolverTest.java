package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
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
import static org.mockito.Mockito.when;

@GraphQlTest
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

    @Test
    void donantes_SinFiltros_RetornaPagina() {
        DonanteDto donante = DonanteDto.builder().id(1L).nombre("Juan").apellido("Perez").build();
        when(donanteService.getDonantes(any())).thenReturn(
                new org.springframework.data.domain.PageImpl<>(List.of(donante))
        );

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
    void donantes_ConNombreFiltro_RetornaFiltrado() {
        DonanteDto donante = DonanteDto.builder().id(2L).nombre("Lucas").apellido("Gomez").build();
        when(donanteService.getDonantes(any())).thenReturn(
                new org.springframework.data.domain.PageImpl<>(List.of(donante))
        );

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
    void donante_Existente_RetornaDto() {
        DonanteDto donante = DonanteDto.builder().id(1L).nombre("Maria").apellido("Lopez").build();
        when(donanteService.getDonante(1L)).thenReturn(donante);

        graphQlTester.document("""
                query($id: ID!) {
                    donante(id: $id) {
                        id
                        nombre
                        apellido
                    }
                }
                """)
                .variable("id", 1L)
                .execute()
                .path("donante")
                .entity(DonanteDto.class)
                .matches(d -> Long.valueOf(1L).equals(d.getId()));
    }

    @Test
    void donante_NoExistente_LanzaExcepcion() {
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
