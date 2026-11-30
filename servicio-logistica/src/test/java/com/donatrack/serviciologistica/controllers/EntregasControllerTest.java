package com.donatrack.serviciologistica.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaFallidaRequestDto;
import com.donatrack.serviciologistica.dtos.entregas.FotoEntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaRutaDto;
import com.donatrack.serviciologistica.dtos.rutas.PuntoDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.handlers.GlobalExceptionHandler;
import com.donatrack.serviciologistica.security.AdminAuthorizationInterceptor;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import com.donatrack.serviciologistica.services.EntregasService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import java.time.LocalDate;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class EntregasControllerTest {

  private MockMvc mockMvc;

  @Mock
  private EntregasService entregasService;

  @InjectMocks
  private EntregasController entregasController;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(entregasController)
        .setControllerAdvice(new GlobalExceptionHandler())
        .addInterceptors(new AdminAuthorizationInterceptor())
        .build();
  }

  private Claims claimsConRol(String rol) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    return claims;
  }

  private Claims claimsConRolYId(String rol, Long id) {
    Claims claims = claimsConRol(rol);
    when(claims.get("id")).thenReturn(id);
    return claims;
  }

  @Test
  void obtenerRutasDiariasHoy_ShouldReturnRutas_WhenExist() throws Exception {
    RutaDiariaDto ruta = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        new PuntoDto(-34.3556, -58.42015),
        List.of(new ParadaRutaDto(1, "Calle Asborno 840", -34.35115, -58.78980))
    );

    when(entregasService.obtenerRutasDiarias(any(LocalDate.class))).thenReturn(List.of(ruta));

    mockMvc.perform(get("/api/entregas/diarias/hoy"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].camionId").value("6520a0000000000000000001"))
        .andExpect(jsonPath("$[0].patente").value("AB 123 CD"))
        .andExpect(jsonPath("$[0].deposito.latitud").value(-34.3556))
        .andExpect(jsonPath("$[0].paradas[0].numero").value(1));
  }

  @Test
  @DisplayName("Happy Path: GET /api/entregas/diarias/panel con rol CHOFER retorna rutas del panel")
  void obtenerRutasChofer_ShouldReturnRutas_WhenChofer() throws Exception {
    RutaChoferDto ruta = new RutaChoferDto(
        "6520b0000000000000000002",
        "6520a0000000000000000002",
        "EF 456 GH",
        LocalDate.now(),
        360,
        80,
        true,
        List.of(new ParadaChoferDto(
            1, 4L, "ENT-004-ESCOBAR", "Calle Asborno 840", -34.35115, -58.78980,
            "PENDIENTE", null, List.of("80 paquetes - Fideos")))
    );
    when(entregasService.obtenerRutasChofer()).thenReturn(List.of(ruta));

    mockMvc.perform(get("/api/entregas/diarias/panel")
            .requestAttr("jwtClaims", claimsConRol("CHOFER")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].entregaDiariaId").value("6520b0000000000000000002"))
        .andExpect(jsonPath("$[0].tieneEntregasPendientes").value(true))
        .andExpect(jsonPath("$[0].paradas[0].entregaId").value(4));
  }

  @Test
  @DisplayName("Failing Path: GET /api/entregas/diarias/panel con rol DONANTE retorna 403")
  void obtenerRutasChofer_ShouldReturnForbidden_WhenDonante() throws Exception {
    mockMvc.perform(get("/api/entregas/diarias/panel")
            .requestAttr("jwtClaims", claimsConRol("DONANTE")))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).obtenerRutasChofer();
  }

  @Test
  void empezarTraslado_ShouldReturnOk_WhenValidChoferRequest() throws Exception {
    ObjectId entregaDiariaId = new ObjectId();

    doNothing().when(entregasService).empezarTraslado(entregaDiariaId);

    mockMvc.perform(post("/api/entregas/diarias/{id}/traslado", entregaDiariaId)
            .requestAttr("jwtClaims", claimsConRol("CHOFER")))
        .andExpect(status().isOk())
        .andExpect(content().string("Los estados de las entregas fueron actualizados con exito"));
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/diarias/{id}/traslado con rol DONANTE retorna 403")
  void empezarTraslado_ShouldReturnForbidden_WhenDonante() throws Exception {
    ObjectId entregaDiariaId = new ObjectId();

    mockMvc.perform(post("/api/entregas/diarias/{id}/traslado", entregaDiariaId)
            .requestAttr("jwtClaims", claimsConRol("DONANTE")))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).empezarTraslado(any());
  }

  @Test
  void cargarFotos_ShouldReturnOk_WhenValidEntidadRequest() throws Exception {
    Long entregaId = 1L;
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("foto1.jpg", "foto2.jpg"));
    EntregaDto responseDto = new EntregaDto();
    UsuarioAutenticadoJwt usuario = new UsuarioAutenticadoJwt(17L, "ENTIDAD_BENEFICIARIA");

    when(entregasService.cargarFotos(eq(entregaId), any(EntregaConfirmadaDto.class), eq(usuario)))
        .thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/fotos", entregaId)
            .requestAttr("jwtClaims", claimsConRolYId("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/fotos de entrega ajena retorna 403")
  void cargarFotos_EntregaAjena_Retorna403() throws Exception {
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("foto1.jpg"));
    when(entregasService.cargarFotos(eq(11L), any(EntregaConfirmadaDto.class), any()))
        .thenThrow(new AccesoDenegadoException("Acceso denegado"));

    mockMvc.perform(post("/api/entregas/{id}/fotos", 11L)
            .requestAttr("jwtClaims", claimsConRolYId("ENTIDAD_BENEFICIARIA", 18L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("Acceso denegado"));
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/fotos con rol CHOFER retorna 403")
  void cargarFotos_ShouldReturnForbidden_WhenChofer() throws Exception {
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("foto1.jpg"));

    mockMvc.perform(post("/api/entregas/{id}/fotos", 1L)
            .requestAttr("jwtClaims", claimsConRol("CHOFER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).cargarFotos(anyLong(), any(), any());
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/fotos rechaza cuerpo vacío o fotos en blanco con 400")
  void cargarFotos_PayloadInvalido_Retorna400() throws Exception {
    for (String body : List.of("{}", "{\"fotos\":[]}", "{\"fotos\":[\"\"]}")) {
      mockMvc.perform(post("/api/entregas/{id}/fotos", 1L)
              .requestAttr("jwtClaims", claimsConRol("ENTIDAD_BENEFICIARIA"))
              .contentType(MediaType.APPLICATION_JSON)
              .content(body))
          .andExpect(status().isBadRequest());
    }

    verify(entregasService, never()).cargarFotos(anyLong(), any(), any());
  }

  @Test
  @DisplayName("Happy Path: GET /api/entregas/{id}/fotos/{index} devuelve binario con Content-Type")
  void obtenerFoto_CuandoExiste_RetornaBytesYContentType() throws Exception {
    byte[] bytes = new byte[] {1, 2, 3, 4};
    when(entregasService.obtenerFoto(11L, 0))
        .thenReturn(new FotoEntregaDto(bytes, "image/png"));

    mockMvc.perform(get("/api/entregas/11/fotos/0"))
        .andExpect(status().isOk())
        .andExpect(header().string("Content-Type", "image/png"))
        .andExpect(content().bytes(bytes));
  }

  @Test
  @DisplayName("Happy Path: GET /api/entregas/{id}/fotos/{index} con URL CDN retorna 302 Location")
  void obtenerFoto_CuandoEsUrlCdn_Retorna302ConLocation() throws Exception {
    String urlCdn = "https://proyecto.supabase.co/storage/v1/object/public/assets/entregas/20/a.png";
    when(entregasService.obtenerFoto(20L, 0))
        .thenReturn(FotoEntregaDto.redireccion(urlCdn));

    mockMvc.perform(get("/api/entregas/20/fotos/0"))
        .andExpect(status().isFound())
        .andExpect(header().string("Location", urlCdn));
  }

  @Test
  @DisplayName("Failing Path: GET /api/entregas/{id}/fotos/{index} inexistente retorna 404")
  void obtenerFoto_CuandoNoExiste_Retorna404() throws Exception {
    when(entregasService.obtenerFoto(11L, 9))
        .thenThrow(new EntregaNullException("Foto no encontrada"));

    mockMvc.perform(get("/api/entregas/11/fotos/9"))
        .andExpect(status().isNotFound());
  }

  @Test
  void registrarFalla_ShouldReturnOk_WhenValidChoferRequest() throws Exception {
    Long entregaId = 1L;
    String motivo = "Se tocó timbre reiteradas veces y no hubo respuesta";
    EntregaFallidaRequestDto requestDto = new EntregaFallidaRequestDto(motivo);
    EntregaDto responseDto = EntregaDto.builder()
        .id(entregaId)
        .estado(TipoEstado.NO_RECIBIDA)
        .motivoFalla(motivo)
        .build();
    UsuarioAutenticadoJwt usuario = new UsuarioAutenticadoJwt(21L, "CHOFER");

    when(entregasService.registrarFalla(entregaId, motivo, usuario)).thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/falla", entregaId)
            .requestAttr("jwtClaims", claimsConRolYId("CHOFER", 21L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.motivoFalla").value(motivo));
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/falla de entrega ajena retorna 403")
  void registrarFalla_EntregaAjena_Retorna403() throws Exception {
    EntregaFallidaRequestDto requestDto = new EntregaFallidaRequestDto("Sede cerrada");
    when(entregasService.registrarFalla(eq(11L), eq("Sede cerrada"), any()))
        .thenThrow(new AccesoDenegadoException("Sin permiso"));

    mockMvc.perform(post("/api/entregas/{id}/falla", 11L)
            .requestAttr("jwtClaims", claimsConRolYId("ENTIDAD_BENEFICIARIA", 18L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("Sin permiso"));
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/falla sin motivo obligatorio retorna 400")
  void registrarFalla_ShouldReturnBadRequest_WhenMotivoIsBlank() throws Exception {
    EntregaFallidaRequestDto requestDto = new EntregaFallidaRequestDto("   ");

    mockMvc.perform(post("/api/entregas/{id}/falla", 1L)
            .requestAttr("jwtClaims", claimsConRol("CHOFER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.motivo").exists());

    verify(entregasService, never()).registrarFalla(anyLong(), anyString());
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/falla con rol DONANTE retorna 403")
  void registrarFalla_ShouldReturnForbidden_WhenDonante() throws Exception {
    EntregaFallidaRequestDto requestDto = new EntregaFallidaRequestDto("Sede cerrada");

    mockMvc.perform(post("/api/entregas/{id}/falla", 1L)
            .requestAttr("jwtClaims", claimsConRol("DONANTE"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).registrarFalla(anyLong(), anyString());
  }

  @Test
  void regresarDeposito_ShouldReturnOk_WhenValidAdminRequest() throws Exception {
    Long entregaId = 1L;
    EntregaDto responseDto = new EntregaDto();

    when(entregasService.regresarDeposito(entregaId)).thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/deposito", entregaId)
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/{id}/deposito con rol CHOFER retorna 403")
  void regresarDeposito_ShouldReturnForbidden_WhenChofer() throws Exception {
    mockMvc.perform(post("/api/entregas/{id}/deposito", 1L)
            .requestAttr("jwtClaims", claimsConRol("CHOFER")))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).regresarDeposito(anyLong());
  }

  @Test
  void obtenerEntregasPorEstado_ShouldReturnOk_WhenValidAdminRequest() throws Exception {
    TipoEstado tipoEstado = TipoEstado.NO_RECIBIDA;
    List<EntregaDto> responseList = List.of(new EntregaDto());

    when(entregasService.obtenerEntregasPorEstado(tipoEstado)).thenReturn(responseList);

    mockMvc.perform(get("/api/entregas")
            .requestAttr("jwtClaims", claimsConRol("ADMIN"))
            .param("tipoEstado", "NO_RECIBIDA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  @DisplayName("Happy Path: POST /api/entregas/planificaciones con rol ADMIN retorna 202 Accepted")
  void planificarRutas_ConRolAdmin_RetornaAccepted() throws Exception {
    doNothing().when(entregasService).planificarRutasAsync();

    mockMvc.perform(post("/api/entregas/planificaciones")
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
        .andExpect(status().isAccepted())
        .andExpect(jsonPath("$.estado").value("ACEPTADA"));

    verify(entregasService).planificarRutasAsync();
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/planificaciones sin claims retorna 403 Forbidden")
  void planificarRutas_SinClaims_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entregas/planificaciones"))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).planificarRutasAsync();
  }

  @Test
  @DisplayName("Failing Path: POST /api/entregas/planificaciones con rol CHOFER retorna 403 Forbidden")
  void planificarRutas_ConRolChofer_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entregas/planificaciones")
            .requestAttr("jwtClaims", claimsConRol("CHOFER")))
        .andExpect(status().isForbidden());

    verify(entregasService, never()).planificarRutasAsync();
  }
}
