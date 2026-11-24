package com.donatrack.serviciodonaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.SubcategoriaRefDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(NecesidadesMaterialesController.class)
@AutoConfigureMockMvc(addFilters = false)
class NecesidadesMaterialesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private NecesidadMaterialService necesidadMaterialService;

  @Autowired
  private ObjectMapper objectMapper;

  private Claims createClaims(String rol, Long userId) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    when(claims.get("id", Long.class)).thenReturn(userId);
    return claims;
  }

  private NecesidadMaterialRequestDto requestExtraordinariaValida() {
    return NecesidadMaterialRequestDto.builder()
        .nombre("Camperas de abrigo")
        .descripcion("Camperas para el invierno")
        .subcategoria(new SubcategoriaRefDto(20L, "Ropa de invierno"))
        .cantidadSolicitada(20)
        .esUrgente(true)
        .esRecurrente(false)
        .motivo("Ola de frío en el barrio")
        .build();
  }

  @Test
  @DisplayName("Happy Path: POST registrar necesidad con rol ADMIN retorna 200 OK")
  void registrarNecesidad_ConPayloadValido_RetornaOk() throws Exception {
    Long idEntidad = 1L;
    NecesidadMaterialDto responseDto = NecesidadMaterialDto.builder()
        .id(10L)
        .nombre("Camperas de abrigo")
        .descripcion("Camperas para el invierno")
        .cantidadSolicitada(20)
        .cantidadRecibida(0)
        .esRecurrente(false)
        .esUrgente(true)
        .build();

    when(necesidadMaterialService.registrarNecesidad(
        eq(idEntidad), any(NecesidadMaterialRequestDto.class)))
        .thenReturn(responseDto);

    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
            .requestAttr("jwtClaims", createClaims("ADMIN", 1L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestExtraordinariaValida())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(10L))
        .andExpect(jsonPath("$.descripcion").value("Camperas para el invierno"))
        .andExpect(jsonPath("$.cantidadSolicitada").value(20));
  }

  @Test
  @DisplayName("Failing/Security Path: POST registrar necesidad con rol DONANTE retorna 403")
  void registrarNecesidad_ConRolDonante_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", 1L)
            .requestAttr("jwtClaims", createClaims("DONANTE", 3L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestExtraordinariaValida())))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Failing/Security Path: POST registrar necesidad con rol CHOFER retorna 403")
  void registrarNecesidad_ConRolChofer_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", 1L)
            .requestAttr("jwtClaims", createClaims("CHOFER", 21L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestExtraordinariaValida())))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Happy Path: POST registrar necesidad con rol ENTIDAD_BENEFICIARIA retorna 200 OK")
  void registrarNecesidad_ConRolEntidad_RetornaOk() throws Exception {
    Long idEntidad = 1L;
    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestExtraordinariaValida())))
        .andExpect(status().isOk());

    verify(necesidadMaterialService).validarAccesoEntidad(eq(idEntidad), any());
    verify(necesidadMaterialService).registrarNecesidad(
        eq(idEntidad), any(NecesidadMaterialRequestDto.class));
  }

  @Test
  @DisplayName("Failing/Security Path: Entidad A intentando registrar en Entidad B recibe 403")
  void registrarNecesidad_EntidadAjena_RetornaForbidden() throws Exception {
    doThrow(new UnauthorizedAccessException("Sin permisos para otra organización"))
        .when(necesidadMaterialService)
        .validarAccesoEntidad(eq(2L), any());

    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", 2L)
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestExtraordinariaValida())))
        .andExpect(status().isForbidden());

    verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
  }

  @Test
  @DisplayName("Security Path: POST con body vacío y rol DONANTE retorna 403 antes que 400")
  void registrarNecesidad_BodyInvalidoConRolDonante_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", 1L)
            .requestAttr("jwtClaims", createClaims("DONANTE", 3L))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isForbidden());

    verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
  }

  @Test
  @DisplayName("Security Path: Entidad ajena con body vacío recibe 403 antes que 400")
  void registrarNecesidad_BodyInvalidoEntidadAjena_RetornaForbidden() throws Exception {
    doThrow(new UnauthorizedAccessException("Sin permisos para otra organización"))
        .when(necesidadMaterialService)
        .validarAccesoEntidad(eq(2L), any());

    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", 2L)
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isForbidden());

    verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
  }

  @Test
  @DisplayName("Failing/Security Path: POST registrar necesidad sin claims retorna 403 Forbidden")
  void registrarNecesidad_SinClaims_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", 1L)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestExtraordinariaValida())))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Happy Path: GET necesidades por entidad retorna listado (200 OK)")
  void getNecesidadesPorEntidad_RetornaLista() throws Exception {
    Long idEntidad = 1L;
    NecesidadMaterialDto dto1 = NecesidadMaterialDto.builder()
        .id(10L)
        .descripcion("Leche")
        .cantidadSolicitada(20)
        .build();
    NecesidadMaterialDto dto2 = NecesidadMaterialDto.builder()
        .id(11L)
        .descripcion("Arroz")
        .cantidadSolicitada(30)
        .build();

    when(necesidadMaterialService.getNecesidadesPorEntidad(
        eq(idEntidad), any(NecesidadMaterialQueryDto.class)))
        .thenReturn(List.of(dto1, dto2));

    mockMvc.perform(get("/api/entidades-beneficiarias/{idEntidad}/necesidades", idEntidad))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].descripcion").value("Leche"))
        .andExpect(jsonPath("$[1].descripcion").value("Arroz"));
  }

  @Test
  @DisplayName("Happy Path: GET necesidades con paginación retorna sublista (200 OK)")
  void getNecesidadesPorEntidad_ConPaginacion_RetornaSublista() throws Exception {
    Long idEntidad = 1L;
    NecesidadMaterialDto dto = NecesidadMaterialDto.builder()
        .id(10L)
        .descripcion("Leche")
        .cantidadSolicitada(20)
        .build();

    when(necesidadMaterialService.getNecesidadesPorEntidad(
        eq(idEntidad), any(NecesidadMaterialQueryDto.class)))
        .thenReturn(List.of(dto));

    mockMvc.perform(
            get("/api/entidades-beneficiarias/{idEntidad}/necesidades?page=1&size=1", idEntidad))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].descripcion").value("Leche"));
  }

  @Test
  @DisplayName("Error Flow 2: POST con cantidad negativa retorna 400 y no persiste")
  void registrarNecesidad_ConCantidadNegativa_RetornaBadRequest() throws Exception {
    NecesidadMaterialRequestDto request = NecesidadMaterialRequestDto.builder()
        .nombre("Fideos secos")
        .descripcion("Fideos")
        .subcategoria(new SubcategoriaRefDto(10L, "No perecederos"))
        .cantidadSolicitada(-5)
        .esRecurrente(false)
        .motivo("Reposición")
        .build();

    postearNecesidadComoEntidad(request)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.cantidadSolicitada").value("La cantidad tiene que ser mayor a 0"));

    verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
  }

  @Test
  @DisplayName("Error Flow 2: POST sin descripción/nombre, motivo ni subcategoría retorna 400")
  void registrarNecesidad_ConCamposEnBlanco_RetornaBadRequest() throws Exception {
    NecesidadMaterialRequestDto request = NecesidadMaterialRequestDto.builder()
        .nombre("")
        .descripcion("  ")
        .subcategoria(null)
        .cantidadSolicitada(10)
        .esRecurrente(false)
        .motivo(null)
        .build();

    postearNecesidadComoEntidad(request)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.descripcionONombrePresente").exists())
        .andExpect(jsonPath("$.motivoPresenteSiExtraordinaria").exists())
        .andExpect(jsonPath("$.subcategoria").value("La subcategoría es obligatoria"));

    verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
  }

  @Test
  @DisplayName("Error Flow 2: POST recurrente sin periodicidad o extraordinaria fecha pasada -> 400")
  void registrarNecesidad_ReglasEspecificasPorTipo_RetornaBadRequest() throws Exception {
    NecesidadMaterialRequestDto recurrenteSinPeriodicidad = NecesidadMaterialRequestDto.builder()
        .nombre("Leche")
        .descripcion("Leche entera")
        .subcategoria(new SubcategoriaRefDto(11L, "Frescos"))
        .cantidadSolicitada(20)
        .esRecurrente(true)
        .periodicidad(null)
        .build();

    postearNecesidadComoEntidad(recurrenteSinPeriodicidad)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.periodicidadPresenteSiRecurrente").exists());

    NecesidadMaterialRequestDto fechaPasada = NecesidadMaterialRequestDto.builder()
        .nombre("Abrigo")
        .descripcion("Camperas")
        .subcategoria(new SubcategoriaRefDto(20L, "Ropa"))
        .cantidadSolicitada(15)
        .esRecurrente(false)
        .motivo("Emergencia")
        .fechaLimite(LocalDate.now().minusDays(2))
        .build();

    postearNecesidadComoEntidad(fechaPasada)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.fechaLimiteValida").exists());

    NecesidadMaterialRequestDto recurrenteValida = NecesidadMaterialRequestDto.builder()
        .nombre("Leche semanal")
        .descripcion("Sachets")
        .subcategoria(new SubcategoriaRefDto(11L, "Frescos"))
        .cantidadSolicitada(25)
        .esRecurrente(true)
        .periodicidad(PeriodicidadNecesidad.SEMANAL)
        .build();

    postearNecesidadComoEntidad(recurrenteValida)
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Happy y Failing Paths: PATCH aumentar-cantidad valida payload y rol")
  void aumentarCantidad_ValidaPayloadYPermisos() throws Exception {
    mockMvc.perform(patch("/api/entidades-beneficiarias/1/necesidades/4/aumentar-cantidad")
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(Map.of("cantidadSolicitada", 150))))
        .andExpect(status().isNoContent());

    verify(necesidadMaterialService).aumentarCantidadNecesidad(1L, 4L, 150);

    mockMvc.perform(patch("/api/entidades-beneficiarias/1/necesidades/4/aumentar-cantidad")
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());

    mockMvc.perform(patch("/api/entidades-beneficiarias/1/necesidades/4/aumentar-cantidad")
            .requestAttr("jwtClaims", createClaims("DONANTE", 3L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(Map.of("cantidadSolicitada", 150))))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Error Flow 2 (H-01/H-03): rechaza decimales y nombre > 120 caracteres con 400")
  void necesidadesYAumentarCantidad_RechazanDecimalesYNombreExcedido() throws Exception {
    String jsonDecimal = """
        {
          "nombre": "Necesidad decimal",
          "descripcion": "Desc",
          "subcategoria": { "id": 10, "nombre": "No perecederos" },
          "cantidadSolicitada": 2.5,
          "esRecurrente": false,
          "motivo": "Prueba"
        }
        """;

    mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades", 1L)
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonDecimal))
        .andExpect(status().isBadRequest());

    NecesidadMaterialRequestDto nombreLargo = NecesidadMaterialRequestDto.builder()
        .nombre("N".repeat(130))
        .descripcion("Desc")
        .subcategoria(new SubcategoriaRefDto(10L, "No perecederos"))
        .cantidadSolicitada(5)
        .esRecurrente(false)
        .motivo("Prueba")
        .build();

    postearNecesidadComoEntidad(nombreLargo)
        .andExpect(status().isBadRequest());

    verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());

    mockMvc.perform(patch("/api/entidades-beneficiarias/1/necesidades/4/aumentar-cantidad")
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cantidadSolicitada\": 105.5}"))
        .andExpect(status().isBadRequest());
  }

  private ResultActions postearNecesidadComoEntidad(NecesidadMaterialRequestDto request)
      throws Exception {
    return mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades", 1L)
        .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L))
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)));
  }
}
