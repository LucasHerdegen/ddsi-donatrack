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
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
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

  private static final String URL_FOTO_VALIDA = "https://cdn.donatrack.org/foto.jpg";

  @Test
  void registrarDonacion_ShouldReturnCreated_WhenValidDto() throws Exception {
    BienPostDto bienPost = new BienPostDto(
        "Arroz", URL_FOTO_VALIDA, "kg", 10, "Alimentos", true, true, LocalDate.now().plusMonths(1));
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
  @DisplayName("Happy Path (H-02): POST /api/donaciones acepta foto Data URI PNG válido")
  void registrarDonacion_ShouldReturnCreated_WhenFotoPngDataUriValido() throws Exception {
    String dataUriPng = "data:image/png;base64,"
        + Base64.getEncoder().encodeToString(new byte[] {(byte) 137, 80, 78, 71});
    BienPostDto bienConFoto = new BienPostDto(
        "Sillas", dataUriPng, "Unidades", 6, "Sillas y Bancos", false, false, null);
    DonacionEntranteDto responseDto = new DonacionEntranteDto(
        3L, LocalDate.now(), DonanteDto.builder().id(1L).build(), "Lote con foto", List.of());
    when(donacionService.createDonacion(any(DonacionEntrantePostDto.class)))
        .thenReturn(responseDto);

    postearDonacionCon(bienConFoto)
        .andExpect(status().isCreated());
  }

  @Test
  @DisplayName("Failing Path (H-02): POST /api/donaciones rechaza foto SVG, texto o MIME falso")
  void registrarDonacion_ShouldReturnBadRequest_WhenFotoInvalida() throws Exception {
    String svg = "data:image/svg+xml;base64,"
        + Base64.getEncoder().encodeToString("<svg></svg>".getBytes(StandardCharsets.UTF_8));
    String mimeFalso = "data:image/jpeg;base64,"
        + Base64.getEncoder().encodeToString("no es imagen".getBytes(StandardCharsets.UTF_8));

    for (String fotoInvalida : List.of(svg, mimeFalso, "javascript:alert(1)", "no-es-url")) {
      BienPostDto bien = new BienPostDto(
          "Sillas", fotoInvalida, "Unidades", 2, "Sillas y Bancos", false, true, null);
      postearDonacionCon(bien)
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$['bienes[0].fotoValida']").exists());
    }

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  @DisplayName("Failing Path: POST /api/donaciones con rol CHOFER retorna 403 Forbidden")
  void registrarDonacion_ShouldReturnForbidden_WhenChofer() throws Exception {
    BienPostDto bienPost = new BienPostDto(
        "Arroz", URL_FOTO_VALIDA, "kg", 10, "Alimentos", false, true, null);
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
        "Arroz", URL_FOTO_VALIDA, "kg", 10, "Alimentos", true, true, LocalDate.now().plusMonths(1));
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
        "Leche", URL_FOTO_VALIDA, "litros", 10, "Alimentos", true, true,
        LocalDate.now().minusDays(1));

    postearDonacionCon(bienVencido)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$['bienes[0].fechaVencimiento']")
            .value("La fecha de vencimiento no puede ser anterior a hoy"));

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  void registrarDonacion_ShouldReturnBadRequest_WhenPerecederoSinFecha() throws Exception {
    BienPostDto bienSinFecha = new BienPostDto(
        "Leche", URL_FOTO_VALIDA, "litros", 10, "Alimentos", true, true, null);

    postearDonacionCon(bienSinFecha)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$['bienes[0].fechaVencimientoPresenteSiPerecedero']").exists());

    verify(donacionService, never()).createDonacion(any());
  }

  @Test
  void registrarDonacion_ShouldReturnBadRequest_WhenBienIncompleto() throws Exception {
    BienPostDto bienIncompleto = new BienPostDto(
        " ", URL_FOTO_VALIDA, "", 0, "", false, true, null);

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
        "Leche", URL_FOTO_VALIDA, "litros", 10, "Alimentos", true, true, LocalDate.now());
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
  @DisplayName("Happy Path (H-01): GET /api/donaciones/segmentadas?estado=ENTREGADA anónimo omite PII")
  void getDonacionesSegmentada_AnonimoEntregadas_OmitePiiDonante() throws Exception {
    DonanteDto donanteConPii = DonanteDto.builder()
        .id(3L)
        .nombre("Laura")
        .apellido("Gómez")
        .documento(36845120L)
        .build();
    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        LocalDate.now(), donanteConPii, "Arroz", null, null, null, 10, 1L,
        "ENTREGADA", null, List.of(), null);

    when(donacionService.getDonacionesSegmentadas(any())).thenReturn(new PageImpl<>(List.of(donacion)));

    mockMvc.perform(get("/api/donaciones/segmentadas?estado=ENTREGADA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(1))
        .andExpect(jsonPath("$.content[0].donante").doesNotExist())
        .andExpect(jsonPath("$.content.length()").value(1));
  }

  @Test
  @DisplayName("Failing Path (H-01): GET /api/donaciones/segmentadas internas sin token retorna 401")
  void getDonacionesSegmentada_AnonimoEnDeposito_Retorna401() throws Exception {
    mockMvc.perform(get("/api/donaciones/segmentadas?estado=EN_DEPOSITO"))
        .andExpect(status().isUnauthorized());

    verify(donacionService, never()).getDonacionesSegmentadas(any());
  }

  @Test
  @DisplayName("Failing Path (H-01): GET /api/donaciones/segmentadas?estado=EN_DEPOSITO como DONANTE da 403")
  void getDonacionesSegmentada_DonanteEnDepositoTerceros_Retorna403() throws Exception {
    mockMvc.perform(get("/api/donaciones/segmentadas?estado=EN_DEPOSITO")
            .requestAttr("jwtClaims", claimsConIdYRol(3L, "DONANTE")))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).getDonacionesSegmentadas(any());
  }

  @Test
  @DisplayName("Happy Path (H-01): GET /api/donaciones/segmentadas como ADMIN retorna donante completo")
  void getDonacionesSegmentada_Admin_RetornaCompleto() throws Exception {
    DonanteDto donante = DonanteDto.builder().id(3L).nombre("Laura").documento(36845120L).build();
    DonacionSegmentadaDto donacion1 = new DonacionSegmentadaDto(
        LocalDate.now(), donante, "Arroz", null, null, null, 0, 1L,
        "EN_DEPOSITO", null, List.of(), null);

    when(donacionService.getDonacionesSegmentadas(any()))
        .thenReturn(new PageImpl<>(List.of(donacion1)));

    mockMvc.perform(get("/api/donaciones/segmentadas?estado=EN_DEPOSITO")
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(1))
        .andExpect(jsonPath("$.content[0].donante.documento").value(36845120));
  }

  @Test
  @DisplayName("Happy Path / IDOR (H-01): DONANTE solo puede filtrar sus propias donaciones")
  void getDonacionesSegmentada_DonantePropioOkYAjenoForbidden() throws Exception {
    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        LocalDate.now(), DonanteDto.builder().id(3L).build(), "Sillas", null, null, null, 6, 22L,
        "EN_DEPOSITO", null, List.of(), null);
    when(donacionService.getDonacionesSegmentadas(any())).thenReturn(new PageImpl<>(List.of(donacion)));

    mockMvc.perform(get("/api/donaciones/segmentadas?donanteId=3")
            .requestAttr("jwtClaims", claimsConIdYRol(3L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(22));

    mockMvc.perform(get("/api/donaciones/segmentadas?donanteId=4")
            .requestAttr("jwtClaims", claimsConIdYRol(3L, "DONANTE")))
        .andExpect(status().isForbidden());
  }

  @Test
  void getDonacionesSegmentada_ShouldReturnBadRequest_WhenInvalidEstado() throws Exception {
    mockMvc.perform(get("/api/donaciones/segmentadas?estado=ESTADO_INVALIDO")
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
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
  @DisplayName("GET /api/donaciones/segmentadas/{id} valida autenticación, RBAC/ownership y 404")
  void getDonacionSegmentadaById_ValidaSeguridadYNotFound() throws Exception {
    DonanteDto donante = DonanteDto.builder().id(3L).nombre("Laura").documento(36845120L).build();
    EntidadBeneficiariaDto entidad = EntidadBeneficiariaDto.builder()
        .id(17L)
        .usuarioId(17L)
        .razonSocial("Comedor Escobar")
        .build();
    DonacionSegmentadaDto dto = new DonacionSegmentadaDto(
        LocalDate.now(), donante, "Sillas tapizadas", null, null, entidad, 10, 2L,
        "EN_DEPOSITO", null, List.of(), null);
    when(donacionService.getDonacionSegmentadaById(2L)).thenReturn(dto);
    when(donacionService.getDonacionSegmentadaById(999999L))
        .thenThrow(new DonacionNullException("La donación segmentada no fue encontrada"));

    // Anónimo -> 401
    mockMvc.perform(get("/api/donaciones/segmentadas/2"))
        .andExpect(status().isUnauthorized());

    // Admin -> 200 con donante
    mockMvc.perform(get("/api/donaciones/segmentadas/2")
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.donante.documento").value(36845120));

    // Donante dueño -> 200
    mockMvc.perform(get("/api/donaciones/segmentadas/2")
            .requestAttr("jwtClaims", claimsConIdYRol(3L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2));

    // Entidad asignada -> 200 sin PII del donante
    mockMvc.perform(get("/api/donaciones/segmentadas/2")
            .requestAttr("jwtClaims", claimsConIdYRol(17L, "ENTIDAD_BENEFICIARIA")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.donante").doesNotExist());

    // Otro donante -> 403
    mockMvc.perform(get("/api/donaciones/segmentadas/2")
            .requestAttr("jwtClaims", claimsConIdYRol(4L, "DONANTE")))
        .andExpect(status().isForbidden());

    // Inexistente -> 404
    mockMvc.perform(get("/api/donaciones/segmentadas/999999")
            .requestAttr("jwtClaims", claimsConRol("ADMIN")))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Failing Path (Flujo E2): POST /api/donaciones rechaza decimal, null en lista y magnitud > 50")
  void registrarDonacion_RechazaDecimalesNullYLargosExcedidos() throws Exception {
    String jsonDecimal = """
        {
          "donanteId": 3,
          "descripcion": "Lote decimal",
          "bienes": [
            {
              "descripcion": "Leche",
              "magnitud": "Unidades",
              "cantidad": 1.5,
              "subcategoria": "Frescos y Lácteos",
              "perecedero": false,
              "esNuevo": true
            }
          ]
        }
        """;

    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", claimsConRol("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonDecimal))
        .andExpect(status().isBadRequest());

    String jsonElementoNulo = """
        {
          "donanteId": 3,
          "descripcion": "Lote con bien null",
          "bienes": [null]
        }
        """;

    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", claimsConRol("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonElementoNulo))
        .andExpect(status().isBadRequest());

    BienPostDto bienMagnitudLarga = new BienPostDto(
        "Leche", null, "M".repeat(60), 2, "Frescos y Lácteos", false, true, null);
    postearDonacionCon(bienMagnitudLarga)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$['bienes[0].magnitud']").exists());

    verify(donacionService, never()).createDonacion(any());
  }
}
