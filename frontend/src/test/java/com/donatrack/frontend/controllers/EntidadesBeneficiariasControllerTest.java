package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import com.donatrack.frontend.dto.vistas.DonacionesAsignadasDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.EntidadBeneficiariaIdResolver;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.client.HttpServerErrorException;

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
  @DisplayName("GET/POST editar o eliminar redirige con aviso de edición directa deshabilitada")
  void editarOEliminarNecesidadRedirigeConMensaje() throws Exception {
    mockMvc.perform(get("/entidad/necesidades/55/editar").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"))
        .andExpect(flash().attributeExists("mensajeError"));

    mockMvc.perform(post("/entidad/necesidades/55/editar").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"))
        .andExpect(flash().attributeExists("mensajeError"));

    mockMvc.perform(post("/entidad/necesidades/55/eliminar").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(entidadesService, never()).editarNecesidad(any(), any());
    verify(entidadesService, never()).eliminarNecesidad(any(), any());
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
        .andExpect(content().string(containsString("Satisfecha en este período")))
        .andExpect(content().string(containsString("Parcial — faltan")))
        .andExpect(content().string(containsString("24")))
        .andExpect(content().string(containsString("Cierre definitivo:")))
        .andExpect(content().string(containsString("30 unidades")))
        .andExpect(content().string(containsString("Demanda vigente próximo período")))
        .andExpect(content().string(containsString("Semanal")));
  }

  @Test
  @DisplayName("GET /entidad/necesidades y /nueva con sesión ADMIN redirigen a /forbidden")
  void rutasEntidad_ConSesionAdmin_RedirigenAForbidden() throws Exception {
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "fake-admin-jwt");

    mockMvc.perform(get("/entidad/necesidades")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    mockMvc.perform(get("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));
  }

  @Test
  @DisplayName("GET y POST aumentar-cantidad sobre necesidad cerrada redirigen con error")
  void aumentarCantidad_SobreNecesidadCerrada_RedirigeConError() throws Exception {
    NecesidadDto cerrada = new NecesidadDto(
        2L,
        "Bancos y pupitres",
        "Cerrada",
        20,
        20,
        true,
        LocalDate.now(),
        new SubcategoriDto(31L, "Mesas y Pupitres", "unidades"),
        false);
    when(entidadesService.obtenerNecesidades(10L)).thenReturn(List.of(cerrada));

    mockMvc.perform(get("/entidad/necesidades/2/aumentar-cantidad").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"))
        .andExpect(flash().attributeExists("mensajeError"));

    mockMvc.perform(post("/entidad/necesidades/2/aumentar-cantidad")
            .session(session)
            .param("cantidadSolicitada", "30"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(entidadesService, never()).aumentarCantidadNecesidad(any(), any(), eq(30));
  }

  @Test
  @DisplayName("GET /entidad/necesidades oculta badge Activa en recurrente cubierta y muestra En camino")
  void listarNecesidades_RecurrenteSatisfechaYEnCamino() throws Exception {
    NecesidadDto satisfechaRecurrente = new NecesidadDto(
        5L,
        "Leche semanal",
        "Meriendas",
        null,
        40,
        40,
        0,
        0,
        100,
        false,
        LocalDate.now(),
        new SubcategoriDto(11L, "Frescos y Lácteos", "unidades"),
        true,
        "SEMANAL",
        LocalDate.now(),
        LocalDate.now().plusDays(6),
        LocalDate.now().plusDays(7),
        null,
        0,
        true,
        false);
    NecesidadDto parcialConEnCamino = new NecesidadDto(
        4L,
        "Fideos secos",
        "Almuerzos",
        null,
        60,
        100,
        40,
        30,
        60,
        false,
        LocalDate.now(),
        new SubcategoriDto(10L, "No perecederos", "paquetes"),
        true,
        "SEMANAL",
        LocalDate.now(),
        LocalDate.now().plusDays(6),
        LocalDate.now().plusDays(7),
        null,
        1,
        false,
        false);
    when(entidadesService.obtenerNecesidades(10L))
        .thenReturn(List.of(satisfechaRecurrente));

    mockMvc.perform(get("/entidad/necesidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Satisfecha en este período")))
        .andExpect(content().string(not(containsString(">Activa<"))));

    when(entidadesService.obtenerNecesidades(10L))
        .thenReturn(List.of(satisfechaRecurrente, parcialConEnCamino));

    mockMvc.perform(get("/entidad/necesidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Satisfecha en este período")))
        .andExpect(content().string(containsString("En camino:")))
        .andExpect(content().string(containsString("30 paquetes")));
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
            "necesidad",
            "nombre",
            "descripcion",
            "categoria",
            "cantidadSolicitada",
            "subcategoriaId",
            "motivo"));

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
            .param("cantidadSolicitada", "-5"))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("aumento", "cantidadSolicitada"))
        .andExpect(content().string(containsString("La cantidad debe ser mayor a 0")))
        .andExpect(content().string(not(containsString("La nueva cantidad debe ser mayor"))))
        .andExpect(content().string(containsString("border-rose-500")))
        .andExpect(content().string(containsString("autofocus=\"autofocus\"")));

    verify(entidadesService, never()).aumentarCantidadNecesidad(any(), any(), eq(-5));

    mockMvc.perform(post("/entidad/necesidades/4/aumentar-cantidad")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("cantidadSolicitada", "20"))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("aumento", "cantidadSolicitada"))
        .andExpect(content().string(containsString("La nueva cantidad debe ser mayor a la actual")))
        .andExpect(content().string(containsString("border-rose-500")));

    verify(entidadesService, never()).aumentarCantidadNecesidad(any(), any(), eq(20));

    mockMvc.perform(post("/entidad/necesidades/4/aumentar-cantidad")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("cantidadSolicitada", "45"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/necesidades"));

    verify(entidadesService).aumentarCantidadNecesidad(4L, 17L, 45);
  }

  @Test
  @DisplayName("GET confirmar-recepcion permite EN_TRASLADO y bloquea donación ya ENTREGADA")
  void confirmarRecepcionFormulario_ValidaEstadoEnTraslado() throws Exception {
    DonacionesAsignadasDto enTraslado = new DonacionesAsignadasDto(
        16L, "Camperas infantiles", "EN_TRASLADO", LocalDate.now(), 25);
    DonacionesAsignadasDto entregada = new DonacionesAsignadasDto(
        6L, "Fideos guiseros", "ENTREGADA", LocalDate.now(), 100);
    when(entidadesService.obtenerDonaciones(10L)).thenReturn(List.of(enTraslado, entregada));

    mockMvc.perform(get("/entidad/donaciones/16/confirmar-recepcion").session(session))
        .andExpect(status().isOk())
        .andExpect(model().attribute("vista", "imagenes"));

    mockMvc.perform(get("/entidad/donaciones/6/confirmar-recepcion").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/donacionesAsignadas"))
        .andExpect(flash().attributeExists("mensajeError"));
  }

  @Test
  @DisplayName(
      "POST confirmar-recepcion proyecta Entregada en redirect inmediato y rechaza inválidos")
  void confirmarRecepcionPost_HappyPathYValidacionFoto() throws Exception {
    MockMultipartFile archivoInvalido = new MockMultipartFile(
        "fotos", "bad.txt", "text/plain", "texto".getBytes());
    doThrow(new IllegalArgumentException("Solo se permiten imágenes"))
        .when(entidadesService).confirmacionDeDonacion(eq(16L), any());

    mockMvc.perform(multipart("/entidad/donaciones/16/recepcion")
            .file(archivoInvalido)
            .session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/donaciones/16/confirmar-recepcion"))
        .andExpect(flash().attribute("mensajeError", "Solo se permiten imágenes"));

    reset(entidadesService);
    when(entidadesService.obtenerNotificaciones(10L)).thenReturn(List.of());
    when(entidadesService.obtenerEntidad(10L))
        .thenReturn(new EntidadBeneficiariaDto(10L, "Fundación Sol", null));

    MockMultipartFile pngValido = new MockMultipartFile(
        "fotos",
        "ok.png",
        "image/png",
        new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});

    mockMvc.perform(multipart("/entidad/donaciones/16/recepcion")
            .file(pngValido)
            .session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/donacionesAsignadas"))
        .andExpect(flash().attributeExists("mensajeExito"))
        .andExpect(flash().attribute("donacionRecienConfirmadaId", 16L));

    DonacionesAsignadasDto todaviaEnTraslado = new DonacionesAsignadasDto(
        16L, "Camperas infantiles", "EN_TRASLADO", LocalDate.now(), 25);
    when(entidadesService.obtenerDonaciones(10L)).thenReturn(List.of(todaviaEnTraslado));

    mockMvc.perform(get("/entidad/donacionesAsignadas")
            .session(session)
            .flashAttr("donacionRecienConfirmadaId", 16L))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Entregada")))
        .andExpect(
            content().string(not(containsString("/entidad/donaciones/16/confirmar-recepcion"))));
  }

  @Test
  @DisplayName("POST reclamo valida mensaje obligatorio y delega en reportarInconveniente")
  void enviarReclamo_ValidaYReportaInconveniente() throws Exception {
    mockMvc.perform(post("/entidad/donacionesAsignadas/16/confirmar-recepcion/reclamo")
            .session(session)
            .param("mensaje", "   "))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/donacionesAsignadas/16/confirmar-recepcion/reclamo"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(entidadesService, never()).reportarInconveniente(any(), any());

    mockMvc.perform(post("/entidad/donacionesAsignadas/16/confirmar-recepcion/reclamo")
            .session(session)
            .param("mensaje", "a".repeat(501)))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/donacionesAsignadas/16/confirmar-recepcion/reclamo"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(entidadesService, never()).reportarInconveniente(any(), any());

    mockMvc.perform(post("/entidad/donacionesAsignadas/16/confirmar-recepcion/reclamo")
            .session(session)
            .param("mensaje", "Faltó una caja cerrada"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/entidad/donacionesAsignadas"))
        .andExpect(flash().attributeExists("mensajeExito"))
        .andExpect(flash().attribute("donacionRecienFallidaId", 16L))
        .andExpect(flash().attribute("donacionRecienFallidaMotivo", "Faltó una caja cerrada"));

    verify(entidadesService).reportarInconveniente(16L, "Faltó una caja cerrada");

    DonacionesAsignadasDto donacionFallida = new DonacionesAsignadasDto(
        16L,
        "Camperas infantiles",
        "ENTREGA_FALLIDA",
        LocalDate.now(),
        25,
        "Se tocó timbre reiteradas veces");
    when(entidadesService.obtenerDonaciones(10L)).thenReturn(List.of(donacionFallida));

    mockMvc.perform(get("/entidad/donacionesAsignadas").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Entrega fallida")))
        .andExpect(content().string(containsString("Motivo registrado:")))
        .andExpect(content().string(containsString("Se tocó timbre reiteradas veces")));
  }

  @Test
  @DisplayName("Error Flow 2 (H-02/H-03/H-05): traduce typeMismatch, filtra 500 y evita errores duplicados")
  void necesidadesYAumentarCantidad_ValidacionErroresEnEspanol() throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(17L);
    when(entidadesService.obtenerNotificaciones(17L)).thenReturn(List.of());
    when(entidadesService.obtenerSubcategorias()).thenReturn(List.of(
        new SubcategoriaDto(10L, "No perecederos", 1L, "Alimentos", "paquetes")));
    when(entidadesService.obtenerNecesidades(17L)).thenReturn(List.of(
        new NecesidadDto(
            4L,
            "Fideos secos",
            "Desc",
            10,
            100,
            false,
            LocalDate.now(),
            new SubcategoriDto(10L, "No perecederos", "paquetes"),
            true)));

    mockMvc.perform(post("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("nombre", "N".repeat(130))
            .param("descripcion", "Desc")
            .param("subcategoriaId", "10")
            .param("cantidadSolicitada", "abc")
            .param("tipoNecesidad", "EXTRAORDINARIA")
            .param("motivo", "Motivo")
            .param("fechaLimite", "no-fecha"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("El nombre no puede superar los 120 caracteres")))
        .andExpect(content().string(containsString("Ingresá una cantidad entera mayor a 0.")))
        .andExpect(content().string(containsString("Ingresá una fecha límite válida.")))
        .andExpect(content().string(not(containsString("Failed to convert"))));

    doThrow(
        HttpServerErrorException.create(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error",
            HttpHeaders.EMPTY,
            "{\"status\":500,\"error\":\"Internal Server Error\"}".getBytes(StandardCharsets.UTF_8),
            StandardCharsets.UTF_8))
        .when(entidadesService).crearNecesidad(any(), eq(17L));

    mockMvc.perform(post("/entidad/necesidades/nueva")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("nombre", "Nombre valido")
            .param("descripcion", "Desc valida")
            .param("subcategoriaId", "10")
            .param("cantidadSolicitada", "5")
            .param("tipoNecesidad", "EXTRAORDINARIA")
            .param("motivo", "Motivo"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Ocurrió un error al procesar la solicitud.")))
        .andExpect(content().string(not(containsString("Internal Server Error"))));

    MvcResult negResult = mockMvc.perform(post("/entidad/necesidades/4/aumentar-cantidad")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("cantidadSolicitada", "-5"))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("aumento", "cantidadSolicitada"))
        .andReturn();

    BindingResult br = (BindingResult) negResult.getModelAndView().getModel()
        .get(BindingResult.MODEL_KEY_PREFIX + "aumento");
    assertEquals(1, br.getFieldErrorCount("cantidadSolicitada"));

    mockMvc.perform(post("/entidad/necesidades/4/aumentar-cantidad")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar())
            .param("cantidadSolicitada", "1.5"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Ingresá una cantidad entera mayor a 0.")))
        .andExpect(content().string(not(containsString("Failed to convert"))));
  }

  @Test
  @DisplayName("Degradación (H-01/H-05): /entidad/notificaciones alerta y consulta una sola vez")
  void verNotificacionesConServicioCaidoMuestraAlertaDegradadaYConsultaUnaVez()
      throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(1L);
    when(entidadesService.obtenerEntidad(1L))
        .thenReturn(new EntidadBeneficiariaDto(1L, "Comedor Escobar", null));
    when(entidadesService.obtenerNotificaciones(17L))
        .thenThrow(new BackendNoDisponibleException("servicio-notificaciones caído"));

    mockMvc.perform(get("/entidad/notificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar()))
        .andExpect(status().isOk())
        .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
        .andExpect(model().attribute("servicioNoDisponible", true))
        .andExpect(model().attributeExists("errorServicio"))
        .andExpect(content().string(containsString(
            "El servicio de notificaciones no está disponible temporalmente")))
        .andExpect(content().string(containsString("Reintentar")))
        .andExpect(content().string(not(containsString("No tenés notificaciones pendientes"))));

    verify(entidadesService, times(1)).obtenerNotificaciones(17L);
  }

  @Test
  @DisplayName("Degradación: /entidad/donacionesAsignadas opera 200 OK aunque caiga notificaciones")
  void verDonacionesAsignadasConNotificacionesCaidoMantieneVistaPrincipal() throws Exception {
    when(entidadIdResolver.resolver(17L)).thenReturn(1L);
    when(entidadesService.obtenerEntidad(1L))
        .thenReturn(new EntidadBeneficiariaDto(1L, "Comedor Escobar", null));
    when(entidadesService.obtenerDonaciones(1L)).thenReturn(List.of());
    when(entidadesService.obtenerNotificaciones(17L))
        .thenThrow(new BackendNoDisponibleException("servicio-notificaciones caído"));

    mockMvc.perform(get("/entidad/donacionesAsignadas")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidadEscobar()))
        .andExpect(status().isOk())
        .andExpect(view().name("entidadBeneficiaria/entidadBeneficiaria"))
        .andExpect(content().string(containsString("Donaciones asignadas")));
  }
}
