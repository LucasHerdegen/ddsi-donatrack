package com.donatrack.serviciodonaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciodonaciones.dtos.bienes.BienPostDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(DonacionesController.class)
class DonacionesControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonacionService donacionService;

  @Autowired
  private ObjectMapper objectMapper;

  private Claims claimsConRol(String rol) {
    return claimsConIdYRol(1L, rol);
  }

  private Claims claimsConIdYRol(Long id, String rol) {
    return Jwts.claims().add("id", id).add("rol", rol).build();
  }

  @Test
  void registrarDonacion_ShouldReturnCreated_WhenValidDto() throws Exception {
    BienPostDto bienPost = new BienPostDto(
        "Arroz", "url", "kg", 10, "Alimentos", true, true, LocalDate.now().plusMonths(1));
    DonacionEntrantePostDto postDto = new DonacionEntrantePostDto(
        1L, "Donacion de prueba", List.of(bienPost));

    DonanteDto donanteDto = DonanteDto.builder()
        .id(1L)
        .nombre("Juan")
        .apellido("Perez")
        .documento(12345678L)
        .build();

    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        1L, LocalDate.now(), donanteDto, "Donacion de prueba", List.of());

    when(donacionService.createDonacion(any(DonacionEntrantePostDto.class)))
        .thenReturn(responseDto);

    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", claimsConRol("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(postDto)))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.descripcion").value("Donacion de prueba"));
  }

  @Test
  @DisplayName("Failing Path: POST /api/donaciones con rol CHOFER retorna 403 Forbidden")
  void registrarDonacion_ShouldReturnForbidden_WhenChofer() throws Exception {
    BienPostDto bienPost = new BienPostDto(
        "Arroz", "url", "kg", 10, "Alimentos", false, true, null);
    DonacionEntrantePostDto postDto = new DonacionEntrantePostDto(
        1L, "Donacion de prueba", List.of(bienPost));

    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", claimsConRol("CHOFER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(postDto)))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  void registrarDonacion_ShouldReturnBadRequest_WhenDonanteIdIsNull() throws Exception {
    BienPostDto bienPost = new BienPostDto(
        "Arroz", "url", "kg", 10, "Alimentos", true, true, LocalDate.now().plusMonths(1));
    DonacionEntrantePostDto postDto = new DonacionEntrantePostDto(
        null, "Donacion de prueba", List.of(bienPost));

    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", claimsConRol("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(postDto)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void registrarDonacion_ShouldReturnBadRequest_WhenBienEstaVencido() throws Exception {
    BienPostDto bienVencido = new BienPostDto(
        "Leche", "url", "litros", 10, "Alimentos", true, true, LocalDate.now().minusDays(1));

    postearDonacionCon(bienVencido)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$['bienes[0].fechaVencimiento']")
            .value("La fecha de vencimiento no puede ser anterior a hoy"));

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  void registrarDonacion_ShouldReturnBadRequest_WhenPerecederoSinFecha() throws Exception {
    BienPostDto bienSinFecha = new BienPostDto(
        "Leche", "url", "litros", 10, "Alimentos", true, true, null);

    postearDonacionCon(bienSinFecha)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$['bienes[0].fechaVencimientoPresenteSiPerecedero']").exists());

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  void registrarDonacion_ShouldReturnBadRequest_WhenBienIncompleto() throws Exception {
    BienPostDto bienIncompleto = new BienPostDto(" ", "url", "", 0, "", false, true, null);

    postearDonacionCon(bienIncompleto)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$['bienes[0].descripcion']").exists())
        .andExpect(jsonPath("$['bienes[0].magnitud']").exists())
        .andExpect(jsonPath("$['bienes[0].cantidad']").exists())
        .andExpect(jsonPath("$['bienes[0].subcategoria']").exists());

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  void registrarDonacion_ShouldReturnCreated_WhenBienVenceHoy() throws Exception {
    BienPostDto bienQueVenceHoy = new BienPostDto(
        "Leche", "url", "litros", 10, "Alimentos", true, true, LocalDate.now());
    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        2L, LocalDate.now(), DonanteDto.builder().id(1L).build(), "Donacion de prueba", List.of());
    when(donacionService.createDonacion(any(DonacionEntrantePostDto.class)))
        .thenReturn(responseDto);

    postearDonacionCon(bienQueVenceHoy)
        .andExpect(status().isCreated());
  }

  private ResultActions postearDonacionCon(BienPostDto bien) throws Exception {
    DonacionEntrantePostDto postDto = new DonacionEntrantePostDto(
        1L, "Donacion de prueba", List.of(bien));

    return mockMvc.perform(post("/api/donaciones")
        .requestAttr("jwtClaims", claimsConRol("ADMIN"))
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(postDto)));
  }

  @Test
  @DisplayName("Happy Path: GET /api/donaciones/{id} retorna 200 para ADMIN")
  void getDonacion_ShouldReturnOk_WhenAdmin() throws Exception {
    Long donacionId = 1L;
    DonanteDto donanteDto = DonanteDto.builder().id(4L).build();
    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        donacionId, LocalDate.now(), donanteDto, "Donacion de prueba", List.of());

    when(donacionService.getDonacion(donacionId)).thenReturn(responseDto);

    mockMvc.perform(get("/api/donaciones/{id}", donacionId)
            .requestAttr("jwtClaims", claimsConIdYRol(1L, "ADMIN")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donacionId))
        .andExpect(jsonPath("$.descripcion").value("Donacion de prueba"));
  }

  @Test
  @DisplayName("Happy Path: GET /api/donaciones/{id} retorna 200 para DONANTE dueño")
  void getDonacion_ShouldReturnOk_WhenDonanteEsDueno() throws Exception {
    Long donacionId = 1L;
    DonanteDto donanteDto = DonanteDto.builder().id(3L).build();
    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        donacionId, LocalDate.now(), donanteDto, "Donacion propia", List.of());

    when(donacionService.getDonacion(donacionId)).thenReturn(responseDto);

    mockMvc.perform(get("/api/donaciones/{id}", donacionId)
            .requestAttr("jwtClaims", claimsConIdYRol(3L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donacionId));
  }

  @Test
  @DisplayName("Failing Path (IDOR): GET /api/donaciones/{id} de otro donante retorna 403")
  void getDonacion_ShouldReturnForbidden_WhenDonanteNoEsDueno() throws Exception {
    Long donacionId = 2L;
    DonanteDto donanteAjeno = DonanteDto.builder().id(4L).build();
    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        donacionId, LocalDate.now(), donanteAjeno, "Donacion ajena", List.of());

    when(donacionService.getDonacion(donacionId)).thenReturn(responseDto);

    mockMvc.perform(get("/api/donaciones/{id}", donacionId)
            .requestAttr("jwtClaims", claimsConIdYRol(3L, "DONANTE")))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Failing Path: GET /api/donaciones/{id} sin claims retorna 403")
  void getDonacion_ShouldReturnForbidden_WhenSinClaims() throws Exception {
    mockMvc.perform(get("/api/donaciones/{id}", 1L))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).getDonacion(any());
  }

  @Test
  void changeDonacionState_ShouldReturnOk_WhenValidTransition() throws Exception {
    Long segmentadaId = 1L;
    ComandoTransicionDto comandoDto = new ComandoTransicionDto(
        ComandoTransicion.ENTREGAR, "Entrega exitosa", 2L, null);
    DonacionSegmentadaDto responseDto = new DonacionSegmentadaDto(
        LocalDate.now(), null, "Arroz", null, null, null, 0,
        segmentadaId, "ENTREGADA", null, List.of(), null);

    when(donacionService.changeDonacionState(eq(segmentadaId), any(ComandoTransicionDto.class)))
        .thenReturn(responseDto);

    mockMvc.perform(post("/api/donaciones/segmentadas/{id}/transiciones", segmentadaId)
            .requestAttr("jwtClaims", claimsConRol("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(comandoDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(segmentadaId))
        .andExpect(jsonPath("$.estado").value("ENTREGADA"));
  }

  @Test
  void changeDonacionState_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
    Long segmentadaId = 1L;
    ComandoTransicionDto comandoDto = new ComandoTransicionDto(
        ComandoTransicion.ENTREGAR, "Entrega exitosa", 2L, null);

    mockMvc.perform(post("/api/donaciones/segmentadas/{id}/transiciones", segmentadaId)
            .requestAttr("jwtClaims", claimsConRol("DONANTE"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(comandoDto)))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Failing Path: POST transiciones con rol CHOFER retorna 403 Forbidden")
  void changeDonacionState_ShouldReturnForbidden_WhenChofer() throws Exception {
    ComandoTransicionDto comandoDto = new ComandoTransicionDto(
        ComandoTransicion.VENCER, "Motivo", null, null);

    mockMvc.perform(post("/api/donaciones/segmentadas/{id}/transiciones", 1L)
            .requestAttr("jwtClaims", claimsConRol("CHOFER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(comandoDto)))
        .andExpect(status().isForbidden());
  }

  @Test
  void getDonacionesSegmentada_ShouldReturnList() throws Exception {
    DonacionSegmentadaDto donacion1 = new DonacionSegmentadaDto(
        LocalDate.now(), null, "Arroz", null, null, null, 0, 1L,
        "EN_DEPOSITO", null, List.of(), null);
    List<DonacionSegmentadaDto> list = List.of(donacion1);

    when(donacionService.getDonacionesSegmentadas(any())).thenReturn(new PageImpl<>(list));

    mockMvc.perform(get("/api/donaciones/segmentadas"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(1))
        .andExpect(jsonPath("$.content.length()").value(1));
  }

  @Test
  void getDonacionesSegmentada_ShouldReturnBadRequest_WhenInvalidEstado() throws Exception {
    mockMvc.perform(get("/api/donaciones/segmentadas?estado=ESTADO_INVALIDO"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deleteDonacionEntrante_ShouldReturnOk() throws Exception {
    Long donacionId = 1L;
    DonanteDto donanteDto = DonanteDto.builder().id(1L).build();
    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        donacionId, LocalDate.now(), donanteDto, "Donacion eliminada", List.of());

    when(donacionService.deleteDonacionEntrante(donacionId)).thenReturn(responseDto);

    mockMvc.perform(delete("/api/donaciones/{id}", donacionId)
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donacionId));
  }

  @Test
  @DisplayName("Failing Path: DELETE /api/donaciones/{id} con rol CHOFER retorna 403 Forbidden")
  void deleteDonacionEntrante_ShouldReturnForbidden_WhenChofer() throws Exception {
    mockMvc.perform(delete("/api/donaciones/{id}", 1L)
            .requestAttr("jwtClaims", claimsConRol("CHOFER")))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).deleteDonacionEntrante(any());
  }

  @Test
  @DisplayName("GET /api/donaciones/segmentadas/{id} retorna 200 cuando existe y 404 cuando falta")
  void getDonacionSegmentadaById_RetornaOkONotFound() throws Exception {
    DonacionSegmentadaDto dto = new DonacionSegmentadaDto(
        LocalDate.now(), null, "Sillas tapizadas", null, null, null, 10, 2L,
        "EN_DEPOSITO", null, List.of(), null);
    when(donacionService.getDonacionSegmentadaById(2L)).thenReturn(dto);
    when(donacionService.getDonacionSegmentadaById(999999L))
        .thenThrow(new DonacionNullException("La donación segmentada no fue encontrada"));

    mockMvc.perform(get("/api/donaciones/segmentadas/2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.estado").value("EN_DEPOSITO"));

    mockMvc.perform(get("/api/donaciones/segmentadas/999999"))
        .andExpect(status().isNotFound());
  }
}
