package com.donatrack.serviciodonaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.DonacionesAsignadasDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import io.jsonwebtoken.Claims;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EntidadBeneficiariaController.class)
@AutoConfigureMockMvc(addFilters = false)
class EntidadBeneficiariaControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private EntidadBeneficiariaService service;

  @MockitoBean
  private NecesidadMaterialService necesidadMaterialService;

  private Claims createClaims(String rol, Long userId) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    when(claims.get("id", Long.class)).thenReturn(userId);
    return claims;
  }

  @Test
  @DisplayName("Happy Path: GET /donaciones asignadas permite entidad dueña y ADMIN")
  void getDonacionesAsignadas_ConAccesoValido_RetornaOk() throws Exception {
    DonacionesAsignadasDto dto = new DonacionesAsignadasDto(
        11L, "Lácteos", "EN_TRASLADO", LocalDate.now(), 20);
    when(service.getDonacionesAsignadas(17L, null, null)).thenReturn(List.of(dto));

    mockMvc.perform(get("/api/entidades-beneficiarias/17/donaciones")
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 17L)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(11L));

    mockMvc.perform(get("/api/entidades-beneficiarias/17/donaciones")
            .requestAttr("jwtClaims", createClaims("ADMIN", 1L)))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Failing Path: GET /donaciones rechaza DONANTE u otra entidad (IDOR -> 403)")
  void getDonacionesAsignadas_SinPermisos_RetornaForbidden() throws Exception {
    doThrow(new UnauthorizedAccessException("Acceso denegado"))
        .when(necesidadMaterialService)
        .validarAccesoEntidad(eq(17L), any());

    mockMvc.perform(get("/api/entidades-beneficiarias/17/donaciones")
            .requestAttr("jwtClaims", createClaims("DONANTE", 5L)))
        .andExpect(status().isForbidden());

    mockMvc.perform(get("/api/entidades-beneficiarias/17/donaciones")
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA", 18L)))
        .andExpect(status().isForbidden());

    verify(service, never()).getDonacionesAsignadas(any(), any(), any());
  }

  @Test
  @DisplayName("Security Path: POST y PUT con body vacío y rol DONANTE retornan 403 antes que 400")
  void crearYActualizarEntidad_ConRolDonanteYBodyVacio_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/entidades-beneficiarias")
            .requestAttr("jwtClaims", createClaims("DONANTE", 3L))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isForbidden());

    mockMvc.perform(put("/api/entidades-beneficiarias/1")
            .requestAttr("jwtClaims", createClaims("DONANTE", 3L))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isForbidden());

    verify(service, never()).crear(any(), any());
    verify(service, never()).update(any(), any());
  }
}
