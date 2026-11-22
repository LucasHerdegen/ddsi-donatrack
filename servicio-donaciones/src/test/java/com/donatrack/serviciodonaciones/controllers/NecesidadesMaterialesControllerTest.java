package com.donatrack.serviciodonaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.SubcategoriaRefDto;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import java.util.List;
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

    private Claims createClaims(String rol) {
        Claims claims = mock(Claims.class);
        when(claims.get("rol", String.class)).thenReturn(rol);
        return claims;
    }

    @Test
    @DisplayName("Happy Path: POST registrar necesidad con rol ADMIN retorna 200 OK")
    void registrarNecesidad_ConPayloadValido_RetornaOk() throws Exception {
        Long idEntidad = 1L;
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Ropa de invierno",
                null,
                new SubcategoriaRefDto(2L, "Ropa"),
                20,
                0,
                true,
                false,
                null
        );

        NecesidadMaterialDto responseDto = NecesidadMaterialDto.builder()
                .id(10L)
                .descripcion("Ropa de invierno")
                .cantidadSolicitada(20)
                .cantidadRecibida(0)
                .esRecurrente(false)
                .esUrgente(true)
                .build();

        when(necesidadMaterialService.registrarNecesidad(eq(idEntidad), any(NecesidadMaterialRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                        .requestAttr("jwtClaims", createClaims("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.descripcion").value("Ropa de invierno"))
                .andExpect(jsonPath("$.cantidadSolicitada").value(20));
    }

    @Test
    @DisplayName("Failing/Security Path: POST registrar necesidad con rol DONANTE retorna 403 Forbidden")
    void registrarNecesidad_ConRolDonante_RetornaForbidden() throws Exception {
        Long idEntidad = 1L;
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Ropa de invierno",
                null,
                new SubcategoriaRefDto(2L, "Ropa"),
                20,
                0,
                true,
                false,
                null
        );

        mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                        .requestAttr("jwtClaims", createClaims("DONANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Failing/Security Path: POST registrar necesidad con rol CHOFER retorna 403 Forbidden")
    void registrarNecesidad_ConRolChofer_RetornaForbidden() throws Exception {
        Long idEntidad = 1L;
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Ropa de invierno",
                null,
                new SubcategoriaRefDto(2L, "Ropa"),
                20,
                0,
                true,
                false,
                null
        );

        mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                        .requestAttr("jwtClaims", createClaims("CHOFER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Happy Path: POST registrar necesidad con rol ENTIDAD_BENEFICIARIA retorna 200 OK")
    void registrarNecesidad_ConRolEntidad_RetornaOk() throws Exception {
        Long idEntidad = 1L;
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Ropa de invierno",
                null,
                new SubcategoriaRefDto(2L, "Ropa"),
                20,
                0,
                true,
                false,
                null
        );

        mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                        .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(necesidadMaterialService).registrarNecesidad(eq(idEntidad), any(NecesidadMaterialRequestDto.class));
    }

    @Test
    @DisplayName("Failing/Security Path: POST registrar necesidad sin claims retorna 403 Forbidden")
    void registrarNecesidad_SinClaims_RetornaForbidden() throws Exception {
        Long idEntidad = 1L;
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Ropa de invierno",
                null,
                new SubcategoriaRefDto(2L, "Ropa"),
                20,
                0,
                true,
                false,
                null
        );

        mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Happy Path: GET necesidades por entidad no requiere rol ADMIN (200 OK)")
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

        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(idEntidad), any(NecesidadMaterialQueryDto.class)))
                .thenReturn(List.of(dto1, dto2));

        mockMvc.perform(get("/api/entidades-beneficiarias/{idEntidad}/necesidades", idEntidad))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].descripcion").value("Leche"))
                .andExpect(jsonPath("$[1].descripcion").value("Arroz"));
    }

    @Test
    @DisplayName("Happy Path: GET necesidades con paginación no requiere rol ADMIN (200 OK)")
    void getNecesidadesPorEntidad_ConPaginacion_RetornaSublista() throws Exception {
        Long idEntidad = 1L;
        NecesidadMaterialDto dto = NecesidadMaterialDto.builder()
                .id(10L)
                .descripcion("Leche")
                .cantidadSolicitada(20)
                .build();

        when(necesidadMaterialService.getNecesidadesPorEntidad(eq(idEntidad), any(NecesidadMaterialQueryDto.class)))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/entidades-beneficiarias/{idEntidad}/necesidades?page=1&size=1", idEntidad))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].descripcion").value("Leche"));
    }

    @Test
    @DisplayName("Failing Path: POST registrar necesidad con cantidad negativa retorna 400 y no se guarda")
    void registrarNecesidad_ConCantidadNegativa_RetornaBadRequest() throws Exception {
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null, "Fideos secos", null, new SubcategoriaRefDto(1L, "Fideos"), -5, 0, false, true, null);

        postearNecesidadComoEntidad(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.cantidadSolicitada").value("La cantidad tiene que ser mayor a 0"));

        verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
    }

    @Test
    @DisplayName("Failing Path: POST registrar necesidad sin descripcion, nombre ni subcategoria retorna 400 con cada campo")
    void registrarNecesidad_ConCamposEnBlanco_RetornaBadRequest() throws Exception {
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null, "  ", "", null, 10, 0, false, false, null);

        postearNecesidadComoEntidad(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.descripcionONombrePresente").exists())
                .andExpect(jsonPath("$.subcategoria").value("La subcategoría es obligatoria"));

        verify(necesidadMaterialService, never()).registrarNecesidad(any(), any());
    }

    private ResultActions postearNecesidadComoEntidad(NecesidadMaterialRequestDto request) throws Exception {
        return mockMvc.perform(post("/api/entidades-beneficiarias/{idEntidad}/necesidades", 1L)
                .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
}
