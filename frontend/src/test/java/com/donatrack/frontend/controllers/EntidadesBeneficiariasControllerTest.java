package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.EntidadBeneficiariaIdResolver;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EntidadesBeneficiariasControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private EntidadesBeneficiariasService entidadesService;

  @MockitoBean
  private EntidadBeneficiariaIdResolver entidadIdResolver;

  @MockitoBean
  private DonacionesService donacionesService;

  private MockHttpSession session;

  @BeforeEach
  void setUp() {
    SesionUsuario sesion = new SesionUsuario(
        10L, "entidad_test", "ENTIDAD_BENEFICIARIA", "fake-token");
    session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    when(entidadIdResolver.resolver(10L)).thenReturn(10L);
    when(entidadesService.obtenerNotificaciones(10L)).thenReturn(List.of());
    when(entidadesService.obtenerEntidad(10L))
        .thenReturn(new EntidadBeneficiariaDto(10L, "Fundación Sol", null));

    when(donacionesService.obtenerCategorias()).thenReturn(List.of(
        new CategoriaDto(1L, "Alimentos"),
        new CategoriaDto(2L, "Ropa")));
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(List.of(
        new SubcategoriaDto(101L, "Leche en polvo", new CategoriaDto(1L, "Alimentos")),
        new SubcategoriaDto(102L, "Arroz", new CategoriaDto(1L, "Alimentos")),
        new SubcategoriaDto(201L, "Camperas", new CategoriaDto(2L, "Ropa"))));
  }

  private SesionUsuario sesionEntidadEscobar() {
    return new SesionUsuario(17L, "comedor.escobar", "ENTIDAD_BENEFICIARIA", "fake-jwt");
  }

  @Test
  @DisplayName("GET /entidad/necesidades/nueva carga categorías y subcategorías encadenadas")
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
  @DisplayName("POST /entidad/necesidades/nueva con categoría y subcategoría válidas crea necesidad")
  void crearNecesidadExitosa() throws Exception {
    mockMvc.perform(post("/entidad/necesidades/nueva").session(session)
            .param("nombre", "Leche para merendero")
            .param("descripcion", "Se necesita leche para 50 chicos")
            .param("categoria", "Alimentos")
            .param("subcategoria", "Leche en polvo")
            .param("motivo", "Abastecimiento mensual del merendero")
            .param("cantidadSolicitada", "50"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"));

    verify(entidadesService)
        .crearNecesidad(any(NecesidadMaterialRequestDto.class), eq(10L));
  }

  @Test
  @DisplayName("POST /entidad/necesidades/nueva sin categoría rechaza con error de validación")
  void crearNecesidadSinCategoriaFalla() throws Exception {
    mockMvc.perform(post("/entidad/necesidades/nueva").session(session)
            .param("nombre", "Leche para merendero")
            .param("descripcion", "Se necesita leche para 50 chicos")
            .param("categoria", "")
            .param("subcategoria", "Leche en polvo")
            .param("motivo", "Abastecimiento del merendero")
            .param("cantidadSolicitada", "50"))
        .andExpect(status().isOk())
        .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
        .andExpect(model().attributeHasFieldErrors("necesidad", "categoria"));
  }

  @Test
  @DisplayName("POST /entidad/necesidades/nueva con subcategoría de otra categoría rechaza")
  void crearNecesidadSubcategoriaIncongruenteFalla() throws Exception {
    mockMvc.perform(post("/entidad/necesidades/nueva").session(session)
            .param("nombre", "Camperas de invierno")
            .param("descripcion", "Se necesitan camperas")
            .param("categoria", "Alimentos")
            .param("subcategoria", "Camperas")
            .param("motivo", "Campaña invierno")
            .param("cantidadSolicitada", "10"))
        .andExpect(status().isOk())
        .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
        .andExpect(model().attributeHasFieldErrors("necesidad", "subcategoria"));
  }

  @Test
  @DisplayName("GET /entidad/necesidades/{id}/editar precarga categoría y subcategoría")
  void editarNecesidadPrecargaCategoria() throws Exception {
    CategoriaDto catAlimentos = new CategoriaDto(1L, "Alimentos");
    SubcategoriDto subcategoriDto = new SubcategoriDto(101L, "Leche en polvo", catAlimentos);
    NecesidadDto necesidad = new NecesidadDto(
        55L,
        "Leche para merendero",
        "Descripción existente",
        0,
        30,
        false,
        LocalDate.now(),
        subcategoriDto,
        true);

    when(entidadesService.obtenerNecesidades(10L)).thenReturn(List.of(necesidad));

    mockMvc.perform(get("/entidad/necesidades/55/editar").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
        .andExpect(model().attribute("vista", "formulario"))
        .andExpect(model().attribute("modo", "editar"))
        .andExpect(model().attributeExists("categorias"))
        .andExpect(model().attributeExists("todasSubcategorias"));
  }

  @Test
  @DisplayName("GET /entidad/necesidades renderiza badges Satisfecha, Parcial y Demanda próximo período")
  void listarNecesidadesMuestraSatisfechaYParcial() throws Exception {
    CategoriaDto catMuebles = new CategoriaDto(3L, "Muebles");
    SubcategoriDto subSillas = new SubcategoriDto(301L, "Sillas", catMuebles);
    NecesidadDto parcial = new NecesidadDto(
        1L, "Sillas", "30 sillas para comedor", 6, 30, false, LocalDate.now(), subSillas, false);
    NecesidadDto satisfecha = new NecesidadDto(
        2L, "Fideos", "100 paquetes de fideos", 100, 100, true, LocalDate.now(), subSillas, true);

    when(entidadesService.obtenerNecesidades(10L)).thenReturn(List.of(parcial, satisfecha));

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
  @DisplayName("GET /entidad/notificaciones y POST marcar leída / leer-todas funcionan")
  void notificacionesEntidadMarcarLeidaYLeerTodas() throws Exception {
    NotificacionDto nueva = new NotificacionDto(
        1L, "Entrega en camino", "Tu entrega asignada está en camino", "Hoy", false, "INFO");
    NotificacionDto leida = new NotificacionDto(
        2L, "Entrega confirmada", "La entrega ha sido confirmada", "Ayer", true, "INFO");

    when(entidadesService.obtenerNotificaciones(10L)).thenReturn(List.of(nueva, leida));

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
    verify(entidadesService).marcarNotificacionComoLeida(1L);

    mockMvc.perform(post("/entidad/notificaciones/leer-todas").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/notificaciones"));
    verify(entidadesService).marcarTodasNotificacionesComoLeidas(10L);
  }

  @Test
  @DisplayName("GET /entidad/notificaciones consulta por idUsuario de sesión (17) y no por entidad legacy")
  void verNotificaciones_UsaIdUsuarioDeSesion() throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(1L);
    when(entidadesService.obtenerNotificaciones(17L)).thenReturn(List.of(
        new NotificacionDto(
            50L,
            "Nueva donación asignada",
            "Se asignó a tu organización la donación #2.",
            "Hoy",
            false,
            "DONACION")));

    mockMvc.perform(get("/entidad/notificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar()))
        .andExpect(status().isOk())
        .andExpect(model().attribute("idEntidad", 1L))
        .andExpect(content().string(containsString("Nueva donación asignada")))
        .andExpect(content().string(containsString("Marcar como leída")));

    verify(entidadesService, atLeastOnce()).obtenerNotificaciones(17L);
    verify(entidadesService, never()).obtenerNotificaciones(1L);
  }

  @Test
  @DisplayName("GET /entidad/necesidades y GET nueva renderizan subcategorías y unidades de medida")
  void verNecesidadesYFormularioNueva_RenderizanSubcategoriasYUnidades() throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(17L);
    when(entidadesService.obtenerNotificaciones(17L)).thenReturn(List.of());
    when(entidadesService.obtenerNecesidades(17L)).thenReturn(List.of(
        new NecesidadDto(
            4L,
            "Fideos secos",
            "Fideos secos para el comedor",
            null,
            60,
            100,
            40,
            60,
            false,
            LocalDate.now().minusDays(2),
            new SubcategoriDto(10L, "No perecederos", "paquetes"),
            true,
            "SEMANAL",
            LocalDate.now().minusDays(2),
            LocalDate.now().plusDays(4),
            null,
            1,
            false,
            false)));
    when(entidadesService.obtenerSubcategorias()).thenReturn(List.of(
        new SubcategoriaDto(30L, "Sillas y Bancos", 3L, "Mobiliario", "unidades"),
        new SubcategoriaDto(10L, "No perecederos", 1L, "Alimentos", "paquetes")));

    mockMvc.perform(get("/entidad/necesidades")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Recurrente · Semanal")))
        .andExpect(content().string(containsString("paquetes")));

    mockMvc.perform(get("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Sillas y Bancos (unidades)")))
        .andExpect(content().string(containsString("data-unidad=\"paquetes\"")));
  }

  @Test
  @DisplayName("POST /entidad/necesidades/nueva valida extraordinarias/recurrentes y rechaza -5")
  void crearNecesidad_ValidaHappyPathsYErrorFlow2() throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(17L);
    when(entidadesService.obtenerNotificaciones(17L)).thenReturn(List.of());
    when(entidadesService.obtenerSubcategorias()).thenReturn(List.of(
        new SubcategoriaDto(30L, "Sillas y Bancos", 3L, "Mobiliario", "unidades"),
        new SubcategoriaDto(11L, "Frescos y Lácteos", 1L, "Alimentos", "unidades")));

    mockMvc.perform(post("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("nombre", "")
            .param("descripcion", "")
            .param("cantidadSolicitada", "-5")
            .param("tipoNecesidad", "EXTRAORDINARIA")
            .param("motivo", ""))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors(
            "necesidad", "nombre", "descripcion", "cantidadSolicitada", "subcategoriaId", "motivo"));

    verify(entidadesService, never()).crearNecesidad(any(), any());

    mockMvc.perform(post("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("nombre", "Sillas aula sur")
            .param("descripcion", "Sillas reforzadas")
            .param("subcategoriaId", "30")
            .param("cantidadSolicitada", "10")
            .param("tipoNecesidad", "EXTRAORDINARIA")
            .param("motivo", "Ampliación de taller")
            .param("esUrgente", "true"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"))
        .andExpect(flash().attributeExists("mensajeExito"));

    ArgumentCaptor<NecesidadMaterialRequestDto> reqCaptor =
        ArgumentCaptor.forClass(NecesidadMaterialRequestDto.class);
    verify(entidadesService).crearNecesidad(reqCaptor.capture(), eq(17L));
    NecesidadMaterialRequestDto enviada = reqCaptor.getValue();
    assertEquals(30L, enviada.getSubcategoria().getId());
    assertEquals("Ampliación de taller", enviada.getMotivo());
    assertFalse(enviada.isEsRecurrente());
    assertTrue(enviada.isEsUrgente());

    mockMvc.perform(post("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("nombre", "Leche semanal")
            .param("descripcion", "Sachets de leche")
            .param("subcategoriaId", "11")
            .param("cantidadSolicitada", "30")
            .param("tipoNecesidad", "RECURRENTE")
            .param("periodicidad", "SEMANAL"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"));
  }

  @Test
  @DisplayName("POST aumentar-cantidad valida incremento estricto y actualiza cantidad")
  void aumentarCantidad_ValidaIncremento() throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(17L);
    when(entidadesService.obtenerNotificaciones(17L)).thenReturn(List.of());
    when(entidadesService.obtenerNecesidades(17L)).thenReturn(List.of(
        new NecesidadDto(
            4L,
            "Fideos secos",
            "Desc",
            10,
            20,
            false,
            LocalDate.now(),
            new SubcategoriDto(10L, "No perecederos", "paquetes"),
            true)));

    mockMvc.perform(post("/entidad/necesidades/4/aumentar-cantidad")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("cantidadSolicitada", "20"))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("aumento", "cantidadSolicitada"));

    verify(entidadesService, never()).aumentarCantidadNecesidad(any(), any(), eq(20));

    mockMvc.perform(post("/entidad/necesidades/4/aumentar-cantidad")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("cantidadSolicitada", "45"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"));

    verify(entidadesService).aumentarCantidadNecesidad(4L, 17L, 45);
  }
}
