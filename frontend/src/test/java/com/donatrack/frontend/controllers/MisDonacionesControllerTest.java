package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.EstadoDto;
import com.donatrack.frontend.dto.vistas.PaginaDonacionesFiltradasDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.UbicacionCamionDto;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.NotificacionesService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class MisDonacionesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonacionesService donacionesService;

  @MockitoBean
  private NotificacionesService notificacionesService;

  @Test
  @DisplayName("Happy Path: GET /mis-donaciones paginado mantiene filtros, expone solo las donaciones de la pagina al mapa y renderiza controles arriba")
  void verMisDonacionesPaginadasConFiltros() throws Exception {
    SesionUsuario sesion = new SesionUsuario(7L, "laura.gomez", "ROLE_DONANTE", "jwt-token");
    DonacionFiltroDto donacionPagina = new DonacionFiltroDto(
        101L,
        new EstadoDto(2L, "En traslado"),
        new UbicacionCamionDto("AB123CD", -34.6037, -58.3816)
    );
    PaginaDonacionesFiltradasDto paginaDto = new PaginaDonacionesFiltradasDto(
        List.of(donacionPagina),
        2,
        3,
        45L,
        20
    );

    when(donacionesService.obtenerEstados()).thenReturn(List.of(new EstadoDto(2L, "En traslado")));
    when(donacionesService.obtenerCategorias()).thenReturn(List.of(new CategoriaDto(1L, "Alimentos")));
    when(donacionesService.obtenerSubcategorias(1L)).thenReturn(List.of());
    when(donacionesService.obtenerDonacionesFiltradasPaginadas(
        2L,
        1L,
        List.of(10L),
        2,
        20,
        sesion
    )).thenReturn(paginaDto);

    mockMvc.perform(get("/mis-donaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesion)
            .param("estadoId", "2")
            .param("categoriaId", "1")
            .param("subcategoriaIds", "10")
            .param("page", "2")
            .param("size", "20"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("currentPage", 2))
        .andExpect(model().attribute("totalPages", 3))
        .andExpect(model().attribute("totalElements", 45L))
        .andExpect(model().attribute("size", 20))
        .andExpect(model().attribute("donaciones", hasSize(1)))
        .andExpect(model().attribute("urlSize10", "/mis-donaciones?size=10&estadoId=2&categoriaId=1&subcategoriaIds=10&page=2"))
        .andExpect(model().attribute("urlSize20", "/mis-donaciones?size=20&estadoId=2&categoriaId=1&subcategoriaIds=10&page=2"))
        .andExpect(model().attribute("urlSize50", "/mis-donaciones?size=50&estadoId=2&categoriaId=1&subcategoriaIds=10&page=2"))
        .andExpect(content().string(containsString("AB123CD")))
        .andExpect(content().string(containsString("10 por página")))
        .andExpect(content().string(containsString("20 por página")))
        .andExpect(content().string(containsString("50 por página")))
        .andExpect(content().string(not(containsString("page=__2__"))));

    verify(donacionesService).obtenerDonacionesFiltradasPaginadas(2L, 1L, List.of(10L), 2, 20, sesion);
  }

  @Test
  @DisplayName("Edge Case: GET /mis-donaciones con tamano no permitido (15) y pagina negativa sanea a size=10 y page=1")
  void verMisDonacionesSaneaTamanoYPaginaInvalidos() throws Exception {
    SesionUsuario sesion = new SesionUsuario(7L, "laura.gomez", "ROLE_DONANTE", "jwt-token");
    PaginaDonacionesFiltradasDto paginaDto = new PaginaDonacionesFiltradasDto(
        List.of(),
        1,
        1,
        0L,
        10
    );

    when(donacionesService.obtenerEstados()).thenReturn(List.of());
    when(donacionesService.obtenerCategorias()).thenReturn(List.of());
    when(donacionesService.obtenerDonacionesFiltradasPaginadas(
        null,
        null,
        null,
        1,
        10,
        sesion
    )).thenReturn(paginaDto);

    mockMvc.perform(get("/mis-donaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesion)
            .param("page", "-4")
            .param("size", "15"))
        .andExpect(status().isOk())
        .andExpect(model().attribute("currentPage", 1))
        .andExpect(model().attribute("size", 10));

    verify(donacionesService).obtenerDonacionesFiltradasPaginadas(null, null, null, 1, 10, sesion);
  }

  @Test
  @DisplayName("Failing Path: GET /mis-donaciones sin sesion activa redirige a /login")
  void verMisDonacionesSinSesionRedirigeALogin() throws Exception {
    mockMvc.perform(get("/mis-donaciones"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }
}
