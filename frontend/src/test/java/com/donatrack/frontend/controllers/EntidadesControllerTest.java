package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.services.EntidadesService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class EntidadesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private EntidadesService entidadesService;

  private List<EntidadBeneficiariaDto> crearEntidadesEjemplo(int cantidad) {
    List<EntidadBeneficiariaDto> lista = new ArrayList<>();
    for (int i = 1; i <= cantidad; i++) {
      lista.add(new EntidadBeneficiariaDto((long) i, "Entidad " + i, null));
    }
    return lista;
  }

  @Test
  @DisplayName("Happy Path: GET /busqueda-entidades pagina 1 con size 6 retorna las primeras 6 entidades y calcula totalPages")
  void verEntidadesPaginacionPrimeraPagina() throws Exception {
    List<EntidadBeneficiariaDto> diezEntidades = crearEntidadesEjemplo(10);
    when(entidadesService.obtenerEntidades("Comedor")).thenReturn(diezEntidades);

    mockMvc.perform(get("/busqueda-entidades")
            .param("razonSocial", "Comedor")
            .param("page", "1")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("currentPage", 1))
        .andExpect(model().attribute("totalPages", 2))
        .andExpect(model().attribute("totalElements", 10))
        .andExpect(model().attribute("size", 6))
        .andExpect(model().attribute("entidades", hasSize(6)));

    verify(entidadesService).obtenerEntidades("Comedor");
  }

  @Test
  @DisplayName("Happy Path: GET /busqueda-entidades pagina 2 retorna las 4 entidades restantes")
  void verEntidadesPaginacionSegundaPagina() throws Exception {
    List<EntidadBeneficiariaDto> diezEntidades = crearEntidadesEjemplo(10);
    when(entidadesService.obtenerEntidades("Comedor")).thenReturn(diezEntidades);

    mockMvc.perform(get("/busqueda-entidades")
            .param("razonSocial", "Comedor")
            .param("page", "2")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("currentPage", 2))
        .andExpect(model().attribute("totalPages", 2))
        .andExpect(model().attribute("entidades", hasSize(4)));

    verify(entidadesService).obtenerEntidades("Comedor");
  }

  @Test
  @DisplayName("Edge Case: parametros negativos de page y size son saneados a valores por defecto")
  void verEntidadesParametrosInvalidosSaneados() throws Exception {
    List<EntidadBeneficiariaDto> tresEntidades = crearEntidadesEjemplo(3);
    when(entidadesService.obtenerEntidades(null)).thenReturn(tresEntidades);

    mockMvc.perform(get("/busqueda-entidades")
            .param("page", "-3")
            .param("size", "-5"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("currentPage", 1))
        .andExpect(model().attribute("size", 6))
        .andExpect(model().attribute("entidades", hasSize(3)));

    verify(entidadesService).obtenerEntidades(null);
  }
}
