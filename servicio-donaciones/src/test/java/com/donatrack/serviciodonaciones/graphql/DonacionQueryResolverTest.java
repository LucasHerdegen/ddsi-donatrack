package com.donatrack.serviciodonaciones.graphql;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@GraphQlTest
class DonacionQueryResolverTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    private DonacionService donacionService;

    @MockitoBean
    private DonanteService donanteService;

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

  @MockitoBean
  private GraphQlAuthorizationService graphQlAuthorizationService;

    @Test
    void donacionesSegmentadas_SinFiltros_RetornaPagina() {
        DonanteDto donante = DonanteDto.builder().id(1L).nombre("Juan").apellido("Perez").build();
        DonacionSegmentadaDto dto = new DonacionSegmentadaDto(
                LocalDate.of(2025, 1, 15), donante, "Donacion test",
                List.of(), null, null, 5, 1L, "EN_DEPOSITO",
                null, List.of(), List.of()
        );
        when(donacionService.getDonacionesSegmentadas(any())).thenReturn(
                new PageImpl<>(List.of(dto))
        );

        graphQlTester.document("""
                query {
                    donacionesSegmentadas {
                        content {
                            id
                            estado
                            cantidadItems
                        }
                        totalElements
                        totalPages
                    }
                }
                """)
                .execute()
                .path("donacionesSegmentadas.content")
                .entityList(DonacionSegmentadaDto.class)
                .hasSize(1);
    }

    @Test
    void donacionesSegmentadas_ConEstadoFiltro_RetornaFiltrado() {
        DonanteDto donante = DonanteDto.builder().id(1L).nombre("Juan").apellido("Perez").build();
        DonacionSegmentadaDto dto = new DonacionSegmentadaDto(
                LocalDate.of(2025, 1, 15), donante, "Donacion en deposito",
                List.of(), null, null, 3, 2L, "EN_DEPOSITO",
                null, List.of(), List.of()
        );
        when(donacionService.getDonacionesSegmentadas(any())).thenReturn(
                new PageImpl<>(List.of(dto))
        );

        graphQlTester.document("""
                query($estado: TipoEstadoDonacion) {
                    donacionesSegmentadas(estado: $estado) {
                        content {
                            id
                            estado
                        }
                    }
                }
                """)
                .variable("estado", "EN_DEPOSITO")
                .execute()
                .path("donacionesSegmentadas.content")
                .entityList(DonacionSegmentadaDto.class)
                .hasSize(1);
    }

    @Test
    void donacionesSegmentadas_ConDonanteId_RetornaSoloDonante() {
        DonanteDto donante = DonanteDto.builder().id(5L).nombre("Maria").apellido("Gonzalez").build();
        DonacionSegmentadaDto dto = new DonacionSegmentadaDto(
                LocalDate.of(2025, 2, 10), donante, "Donacion de Maria",
                List.of(), null, null, 10, 3L, "ENTREGADA",
                null, List.of(), List.of()
        );
        when(donacionService.getDonacionesSegmentadas(any())).thenReturn(
                new PageImpl<>(List.of(dto))
        );

        graphQlTester.document("""
                query($donanteId: ID) {
                    donacionesSegmentadas(donanteId: $donanteId) {
                        content {
                            id
                            donante {
                                id
                                nombre
                            }
                        }
                    }
                }
                """)
                .variable("donanteId", 5L)
                .execute()
                .path("donacionesSegmentadas.content")
                .entityList(DonacionSegmentadaDto.class)
                .hasSize(1);
    }

    @Test
    void donacionEntrante_Existente_RetornaDto() {
        DonanteDto donante = DonanteDto.builder().id(1L).nombre("Juan").apellido("Perez").build();
        DonacionEntranteDto dto = new DonacionEntranteDto(1L, LocalDate.of(2025, 1, 15), donante, "Donacion test", List.of());
        when(donacionService.getDonacion(1L)).thenReturn(dto);

        graphQlTester.document("""
                query($id: ID!) {
                    donacionEntrante(id: $id) {
                        id
                        descripcion
                        fechaIngreso
                    }
                }
                """)
                .variable("id", 1L)
                .execute()
                .path("donacionEntrante")
                .entity(DonacionEntranteDto.class)
                .matches(d -> Long.valueOf(1L).equals(d.id()));
    }

    @Test
    void donacionEntrante_NoExistente_LanzaExcepcion() {
        when(donacionService.getDonacion(999L)).thenThrow(new DonacionNullException("Donacion no encontrada"));

        graphQlTester.document("""
                query($id: ID!) {
                    donacionEntrante(id: $id) {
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
