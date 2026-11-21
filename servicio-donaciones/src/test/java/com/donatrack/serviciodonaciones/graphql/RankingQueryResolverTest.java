package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@GraphQlTest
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

    @Test
    void rankingsPorDonacion_RetornaLista() {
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
}
