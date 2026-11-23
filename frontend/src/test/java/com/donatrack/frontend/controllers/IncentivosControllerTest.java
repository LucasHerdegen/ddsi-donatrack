package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.IncentivosService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class IncentivosControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private IncentivosService incentivosService;

  @Test
  @DisplayName("Happy Path: GET /mis-incentivos muestra categorias con descripcion, destaca la actual y renderiza misiones e insignias")
  void verIncentivosConDatosCompletos() throws Exception {
    SesionUsuario sesion = new SesionUsuario(1L, "donante1", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    List<CategoriaDonanteDto> categorias = List.of(
        new CategoriaDonanteDto("Colaborador", "Para aquellos que inician su compromiso y realizan donaciones de forma constante.", true),
        new CategoriaDonanteDto("Transformador", "Para donantes con un impacto extraordinario y trayectoria constante en la comunidad.", false)
    );
    List<MisionDto> misiones = List.of(
        new MisionDto("Primera Donación", "Realiza tu primera donación a una entidad", 1, 1, true)
    );
    List<InsigniaDto> insignias = List.of(
        new InsigniaDto("Gran Corazón", "/img/insignias/corazon.png", true)
    );

    when(incentivosService.obtenerCategorias(any())).thenReturn(categorias);
    when(incentivosService.obtenerMisiones(any())).thenReturn(misiones);
    when(incentivosService.obtenerInsignias(any())).thenReturn(insignias);

    mockMvc.perform(get("/mis-incentivos").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(content().string(containsString("Colaborador")))
        .andExpect(content().string(containsString("Para aquellos que inician su compromiso")))
        .andExpect(content().string(containsString("Categoría Actual")))
        .andExpect(content().string(containsString("Transformador")))
        .andExpect(content().string(containsString("No alcanzada")))
        .andExpect(content().string(containsString("Primera Donación")))
        .andExpect(content().string(containsString("Gran Corazón")));
  }

  @Test
  @DisplayName("Happy Path / Empty States: GET /mis-incentivos sin misiones ni insignias muestra mensajes vacios explicativos")
  void verIncentivosSinMisionesNiInsigniasMuestraEmptyStates() throws Exception {
    SesionUsuario sesion = new SesionUsuario(1L, "donante1", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    when(incentivosService.obtenerCategorias(any())).thenReturn(List.of());
    when(incentivosService.obtenerMisiones(any())).thenReturn(List.of());
    when(incentivosService.obtenerInsignias(any())).thenReturn(List.of());

    mockMvc.perform(get("/mis-incentivos").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(content().string(containsString("Cuando tengas misiones para completar aparecerán acá.")))
        .andExpect(content().string(containsString("Cuando consigas insignias las vas a ver acá.")));
  }

  @Test
  @DisplayName("Edge Case: GET /mis-incentivos sin sesion redirige a /login")
  void verIncentivosSinSesionRedirigeALogin() throws Exception {
    mockMvc.perform(get("/mis-incentivos"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }
}
