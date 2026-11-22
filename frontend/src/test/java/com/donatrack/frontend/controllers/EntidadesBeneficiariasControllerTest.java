package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.EntidadBeneficiariaIdResolver;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
public class EntidadesBeneficiariasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntidadesBeneficiariasService entidadesBeneficiariasService;

    @MockitoBean
    private EntidadBeneficiariaIdResolver entidadBeneficiariaIdResolver;

    @MockitoBean
    private DonacionesService donacionesService;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        SesionUsuario sesion = new SesionUsuario(10L, "entidad_test", "ENTIDAD_BENEFICIARIA", "fake-token");
        session = new MockHttpSession();
        session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

        when(entidadBeneficiariaIdResolver.resolver(10L)).thenReturn(10L);
        when(entidadesBeneficiariasService.obtenerNotificaciones(10L)).thenReturn(List.of());
        when(entidadesBeneficiariasService.obtenerEntidad(10L))
                .thenReturn(new EntidadBeneficiariaDto(10L, "Fundación Sol", null));

        when(donacionesService.obtenerCategorias()).thenReturn(List.of(
                new CategoriaDto(1L, "Alimentos"),
                new CategoriaDto(2L, "Ropa")
        ));
        when(donacionesService.obtenerTodasSubcategorias()).thenReturn(List.of(
                new SubcategoriaDto(101L, "Leche en polvo", new CategoriaDto(1L, "Alimentos")),
                new SubcategoriaDto(102L, "Arroz", new CategoriaDto(1L, "Alimentos")),
                new SubcategoriaDto(201L, "Camperas", new CategoriaDto(2L, "Ropa"))
        ));
    }

    @Test
    @DisplayName("GET /entidad/necesidades/nueva carga categorias y subcategorias para la seleccion encadenada")
    void nuevaNecesidadCargaCategoriasYSubcategorias() throws Exception {
        mockMvc.perform(get("/entidad/necesidades/nueva").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
                .andExpect(model().attribute("vista", "formulario"))
                .andExpect(model().attribute("modo", "crear"))
                .andExpect(model().attributeExists("categorias"))
                .andExpect(model().attributeExists("todasSubcategorias"))
                .andExpect(content().string(containsString("Categoría")))
                .andExpect(content().string(containsString("Alimentos")))
                .andExpect(content().string(containsString("Ropa")));
    }

    @Test
    @DisplayName("POST /entidad/necesidades/nueva con datos validos (categoria y subcategoria coincidente) crea la necesidad")
    void crearNecesidadExitosa() throws Exception {
        mockMvc.perform(post("/entidad/necesidades/nueva").session(session)
                        .param("nombre", "Leche para merendero")
                        .param("descripcion", "Se necesita leche para 50 chicos")
                        .param("categoria", "Alimentos")
                        .param("subcategoria", "Leche en polvo")
                        .param("cantidadSolicitada", "50"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entidad/necesidades"));

        verify(entidadesBeneficiariasService).crearNecesidad(any(NecesidadMaterialRequestDto.class), eq(10L));
    }

    @Test
    @DisplayName("POST /entidad/necesidades/nueva sin categoria rechaza con error de validacion")
    void crearNecesidadSinCategoriaFalla() throws Exception {
        mockMvc.perform(post("/entidad/necesidades/nueva").session(session)
                        .param("nombre", "Leche para merendero")
                        .param("descripcion", "Se necesita leche para 50 chicos")
                        .param("categoria", "")
                        .param("subcategoria", "Leche en polvo")
                        .param("cantidadSolicitada", "50"))
                .andExpect(status().isOk())
                .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
                .andExpect(model().attributeHasFieldErrors("necesidad", "categoria"));
    }

    @Test
    @DisplayName("POST /entidad/necesidades/nueva con subcategoria que no pertenece a la categoria seleccionada rechaza con error")
    void crearNecesidadSubcategoriaIncongruenteFalla() throws Exception {
        mockMvc.perform(post("/entidad/necesidades/nueva").session(session)
                        .param("nombre", "Camperas de invierno")
                        .param("descripcion", "Se necesitan camperas")
                        .param("categoria", "Alimentos")
                        .param("subcategoria", "Camperas")
                        .param("cantidadSolicitada", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
                .andExpect(model().attributeHasFieldErrors("necesidad", "subcategoria"));
    }

    @Test
    @DisplayName("GET /entidad/necesidades/{id}/editar precarga categoria y subcategoria")
    void editarNecesidadPrecargaCategoria() throws Exception {
        CategoriaDto catAlimentos = new CategoriaDto(1L, "Alimentos");
        SubcategoriDto subcategoriDto = new SubcategoriDto(101L, "Leche en polvo", catAlimentos);
        NecesidadDto necesidad = new NecesidadDto(
                55L,
                "Leche para merendero",
                "Descripcion existente",
                0,
                30,
                false,
                LocalDate.now(),
                subcategoriDto,
                true
        );

        when(entidadesBeneficiariasService.obtenerNecesidades(10L)).thenReturn(List.of(necesidad));

        mockMvc.perform(get("/entidad/necesidades/55/editar").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
                .andExpect(model().attribute("vista", "formulario"))
                .andExpect(model().attribute("modo", "editar"))
                .andExpect(model().attributeExists("categorias"))
                .andExpect(model().attributeExists("todasSubcategorias"));
    }

    @Test
    @DisplayName("GET /entidad/necesidades renderiza correctamente badges Satisfecha y Parcial sin errores de Thymeleaf")
    void listarNecesidadesMuestraSatisfechaYParcial() throws Exception {
        CategoriaDto catMuebles = new CategoriaDto(3L, "Muebles");
        SubcategoriDto subSillas = new SubcategoriDto(301L, "Sillas", catMuebles);
        NecesidadDto parcial = new NecesidadDto(
                1L, "Sillas", "30 sillas para comedor", 6, 30, false, LocalDate.now(), subSillas, false
        );
        NecesidadDto satisfecha = new NecesidadDto(
                2L, "Fideos", "100 paquetes de fideos", 100, 100, true, LocalDate.now(), subSillas, true
        );

        when(entidadesBeneficiariasService.obtenerNecesidades(10L)).thenReturn(List.of(parcial, satisfecha));

        mockMvc.perform(get("/entidad/necesidades").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
                .andExpect(content().string(containsString("Satisfecha")))
                .andExpect(content().string(containsString("Parcial — faltan")))
                .andExpect(content().string(containsString("24")))
                .andExpect(content().string(containsString("Demanda vigente próximo período")))
                .andExpect(content().string(containsString("Semanal")));
    }

    @Test
    @DisplayName("GET /entidad/notificaciones y POST marcar como leida / leer-todas funcionan correctamente")
    void notificacionesEntidadMarcarLeidaYLeerTodas() throws Exception {
        com.donatrack.frontend.dto.vistas.NotificacionDto nueva =
                new com.donatrack.frontend.dto.vistas.NotificacionDto(
                        1L, "Entrega en camino", "Tu entrega asignada está en camino", "Hoy", false, "INFO");
        com.donatrack.frontend.dto.vistas.NotificacionDto leida =
                new com.donatrack.frontend.dto.vistas.NotificacionDto(
                        2L, "Entrega confirmada", "La entrega ha sido confirmada", "Ayer", true, "INFO");

        when(entidadesBeneficiariasService.obtenerNotificaciones(10L)).thenReturn(List.of(nueva, leida));

        mockMvc.perform(get("/entidad/notificaciones").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
                .andExpect(content().string(containsString("Entrega en camino")))
                .andExpect(content().string(containsString("Entrega confirmada")))
                .andExpect(content().string(containsString("/entidad/notificaciones/1/leer")))
                .andExpect(content().string(containsString("/entidad/notificaciones/leer-todas")));

        mockMvc.perform(post("/entidad/notificaciones/1/leer").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entidad/notificaciones"));
        verify(entidadesBeneficiariasService).marcarNotificacionComoLeida(1L);

        mockMvc.perform(post("/entidad/notificaciones/leer-todas").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entidad/notificaciones"));
        verify(entidadesBeneficiariasService).marcarTodasNotificacionesComoLeidas(10L);
    }
}
