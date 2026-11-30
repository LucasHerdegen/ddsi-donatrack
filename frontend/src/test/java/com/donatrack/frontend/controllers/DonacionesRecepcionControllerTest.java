package com.donatrack.frontend.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.api.donaciones.BienDto;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.dto.vistas.TipoDonante;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.DonanteService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@SpringBootTest
@AutoConfigureMockMvc
class DonacionesRecepcionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonacionService donacionService;

  @MockitoBean
  private DonacionesService donacionesService;

  @MockitoBean
  private DonanteService donanteService;

  private SesionUsuario sesionAdmin() {
    return new SesionUsuario(1L, "admin", "ADMIN", "fake-admin-jwt");
  }

  private SesionUsuario sesionDonante() {
    return new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-donante-jwt");
  }

  private DonanteDto donanteLaura() {
    return new DonanteDto(
        3L,
        "Laura",
        "Gómez",
        null,
        36845120L,
        "Femenino",
        null,
        null,
        null,
        TipoDonante.PERSONA);
  }

  private List<SubcategoriaDto> subcategoriasDePrueba() {
    return List.of(
        new SubcategoriaDto(10L, "No perecederos", 1L, "Alimentos", "paquetes"),
        new SubcategoriaDto(30L, "Sillas y Bancos", 3L, "Mobiliario", "unidades"));
  }

  @Test
  @DisplayName("Happy Path: GET /donaciones/nuevo/3 inicializa Bien #1 con cantidad=1 y foto")
  void formularioNuevaDonacion_RenderizaCamposFlujo3() throws Exception {
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());

    mockMvc.perform(get("/donaciones/nuevo/3")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(content().string(containsString("enctype=\"multipart/form-data\"")))
        .andExpect(content().string(containsString("id=\"donacionForm\" novalidate")))
        .andExpect(content().string(containsString("bienes[0].fotoArchivo")))
        .andExpect(content().string(containsString("Es perecedero")))
        .andExpect(content().string(containsString("value=\"1\"")));
  }

  @Test
  @DisplayName("Happy Path (H-04): /disponibles formatea '1 Unidad' y agrega title a bienes truncados")
  void disponibles_RenderizaSingularYTitleEnBienes() throws Exception {
    BienDto bienSingular = new BienDto(
        "Mesa de comedor nueva de madera maciza", null, null, 1, "Unidades", false, true);
    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        23L,
        "Lote mixto depósito",
        "EN_DEPOSITO",
        List.of(),
        List.of(bienSingular),
        null,
        List.of(),
        1,
        LocalDate.now(),
        new SubcategoriaDto(31L, "Mesas y Pupitres", 3L, "Mobiliario", "unidades"));
    when(donacionService.obtenerDonacionesEnDeposito(1L))
        .thenReturn(new PageImpl<>(List.of(donacion)));

    mockMvc.perform(get("/disponibles")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/disponibles"))
        .andExpect(content().string(containsString("1 Unidad")))
        .andExpect(content().string(containsString("title=\"Mesa de comedor nueva de madera maciza\"")));
  }

  @Test
  @DisplayName("Failing Path: GET /donaciones/nuevo/99999 redirige a /donantes con mensajeError")
  void formularioNuevaDonacion_DonanteInexistente_RedirigeADonantes() throws Exception {
    when(donanteService.obtenerDonantePorId(99999L)).thenReturn(null);

    mockMvc.perform(get("/donaciones/nuevo/99999")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/donantes"))
        .andExpect(flash().attributeExists("mensajeError"));
  }

  @Test
  @DisplayName("Happy Path: POST /donaciones con foto PNG y lote mixto redirige con mensajeExito")
  void crearDonacion_ConFotoYNoPerecederoConVencimiento_CodificaFotoYRedirige() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donacionService.crearDonacion(any(DonacionForm.class))).thenReturn(4);

    MockMultipartFile fotoPng = new MockMultipartFile(
        "bienes[0].fotoArchivo",
        "silla.png",
        "image/png",
        new byte[] {(byte) 137, 80, 78, 71});

    String fechaFutura = LocalDate.now().plusMonths(6).toString();

    mockMvc.perform(multipart("/donaciones")
            .file(fotoPng)
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donanteId", "3")
            .param("descripcion", "Lote mixto con foto")
            .param("bienes[0].descripcion", "Sillas madera usadas")
            .param("bienes[0].subcategoria", "Sillas y Bancos")
            .param("bienes[0].magnitud", "Unidades")
            .param("bienes[0].cantidad", "6")
            .param("bienes[0].esNuevo", "false")
            .param("bienes[0].perecedero", "false")
            .param("bienes[1].descripcion", "Latas de conserva")
            .param("bienes[1].subcategoria", "No perecederos")
            .param("bienes[1].magnitud", "Unidades")
            .param("bienes[1].cantidad", "50")
            .param("bienes[1].esNuevo", "true")
            .param("bienes[1].perecedero", "false")
            .param("bienes[1].fechaVencimiento", fechaFutura))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attribute("mensajeExito", containsString("4 donaciones independientes")));

    ArgumentCaptor<DonacionForm> captor = ArgumentCaptor.forClass(DonacionForm.class);
    verify(donacionService).crearDonacion(captor.capture());

    DonacionForm enviado = captor.getValue();
    assertThat(enviado.getBienes()).hasSize(2);
    assertThat(enviado.getBienes().get(0).getFoto()).startsWith("data:image/png;base64,");
    assertThat(enviado.getBienes().get(1).isPerecedero()).isFalse();
    assertThat(enviado.getBienes().get(1).getFechaVencimiento()).isEqualTo(LocalDate.parse(fechaFutura));
  }

  @Test
  @DisplayName("Failing Path: POST /donaciones rechaza archivo que no es imagen")
  void crearDonacion_FotoNoImagen_RechazaConErrorDeCampo() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());

    MockMultipartFile archivoTxt = new MockMultipartFile(
        "bienes[0].fotoArchivo",
        "notas.txt",
        "text/plain",
        "hola".getBytes(StandardCharsets.UTF_8));

    mockMvc.perform(multipart("/donaciones")
            .file(archivoTxt)
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donanteId", "3")
            .param("descripcion", "Lote con archivo inválido")
            .param("bienes[0].descripcion", "Sillas")
            .param("bienes[0].subcategoria", "Sillas y Bancos")
            .param("bienes[0].magnitud", "Unidades")
            .param("bienes[0].cantidad", "2"))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(model().attributeHasFieldErrors("donacion", "bienes[0].fotoArchivo"));

    verify(donacionService, never()).crearDonacion(any());
  }

  @Test
  @DisplayName("Failing Path: POST /donaciones rechaza MIME falsificado sin magic bytes de imagen")
  void crearDonacion_FotoConMimeFalsificado_RechazaConErrorDeCampo() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());

    MockMultipartFile archivoFalso = new MockMultipartFile(
        "bienes[0].fotoArchivo",
        "falso.jpg",
        "image/jpeg",
        "no es una imagen".getBytes(StandardCharsets.UTF_8));

    mockMvc.perform(multipart("/donaciones")
            .file(archivoFalso)
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donanteId", "3")
            .param("descripcion", "Lote con foto falsificada")
            .param("bienes[0].descripcion", "Sillas")
            .param("bienes[0].subcategoria", "Sillas y Bancos")
            .param("bienes[0].magnitud", "Unidades")
            .param("bienes[0].cantidad", "2"))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(model().attributeHasFieldErrors("donacion", "bienes[0].fotoArchivo"));

    verify(donacionService, never()).crearDonacion(any());
  }

  @Test
  @DisplayName("Failing Path: POST /donaciones rechaza bien perecedero sin fecha de vencimiento")
  void crearDonacion_PerecederoSinFecha_RechazaConErrorDeCampo() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());

    mockMvc.perform(multipart("/donaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donanteId", "3")
            .param("descripcion", "Lote perecedero sin fecha")
            .param("bienes[0].descripcion", "Leche")
            .param("bienes[0].subcategoria", "No perecederos")
            .param("bienes[0].magnitud", "Litros (L)")
            .param("bienes[0].cantidad", "5")
            .param("bienes[0].perecedero", "true"))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(model().attributeHasFieldErrors("donacion", "bienes[0].fechaVencimiento"));

    verify(donacionService, never()).crearDonacion(any());
  }

  @Test
  @DisplayName("Failing Path (RBAC): DONANTE y anónimo no pueden acceder a /donaciones/nuevo/3")
  void formularioNuevaDonacion_RbacBloqueaNoAdmin() throws Exception {
    mockMvc.perform(get("/donaciones/nuevo/3"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    mockMvc.perform(get("/donaciones/nuevo/3")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionDonante()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));
  }

  @Test
  @DisplayName("Error Flow 2 (H-02/H-04): POST /donaciones traduce typeMismatch y muestra error de lista sin bienes")
  void crearDonacion_TraduceTypeMismatchYRenderizaErrorSinBienes() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());

    mockMvc.perform(multipart("/donaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donanteId", "3")
            .param("descripcion", "Lote con cantidad invalida")
            .param("bienes[0].descripcion", "Leche")
            .param("bienes[0].subcategoria", "No perecederos")
            .param("bienes[0].magnitud", "Unidades")
            .param("bienes[0].cantidad", "abc"))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(content().string(containsString("Ingresá una cantidad entera mayor a 0.")))
        .andExpect(content().string(not(containsString("Failed to convert"))));

    mockMvc.perform(multipart("/donaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donanteId", "3")
            .param("descripcion", "Lote sin bienes"))
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(model().attributeHasFieldErrors("donacion", "bienes"))
        .andExpect(content().string(containsString("Debe incluir al menos un bien en la donación")))
        .andExpect(content().string(containsString("bienes[0].descripcion")));

    verify(donacionService, never()).crearDonacion(any());
  }

  @Test
  @DisplayName("Failing Path (H-03): POST /donaciones rechaza lote cuyo peso total supera 25 MB")
  void crearDonacion_TotalFotosExcede25Mb_RechazaConMensajeClaro() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());

    byte[] pngPesado = new byte[4_700_000];
    pngPesado[0] = (byte) 137;
    pngPesado[1] = 80;
    pngPesado[2] = 78;
    pngPesado[3] = 71;

    MockMultipartHttpServletRequestBuilder requestBuilder = multipart("/donaciones");
    requestBuilder
        .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
        .param("donanteId", "3")
        .param("descripcion", "Lote con exceso de peso acumulado");

    for (int i = 0; i < 6; i++) {
      requestBuilder.file(new MockMultipartFile(
          "bienes[" + i + "].fotoArchivo",
          "foto-" + i + ".png",
          "image/png",
          pngPesado));
      requestBuilder.param("bienes[" + i + "].descripcion", "Bien " + i)
          .param("bienes[" + i + "].subcategoria", "Sillas y Bancos")
          .param("bienes[" + i + "].magnitud", "Unidades")
          .param("bienes[" + i + "].cantidad", "1");
    }

    mockMvc.perform(requestBuilder)
        .andExpect(status().isOk())
        .andExpect(view().name("donaciones/donacion"))
        .andExpect(model().attributeExists("error"))
        .andExpect(content().string(containsString("25 MB")));

    verify(donacionService, never()).crearDonacion(any());
  }

  @Test
  @DisplayName("Failing Path (H-02/H-03): POST /donaciones traduce 413, 503 y timeout a mensaje claro")
  void crearDonacion_Errores413YDisponibilidad_MuestraMensajeAmigable() throws Exception {
    when(donacionesService.obtenerTodasSubcategorias()).thenReturn(subcategoriasDePrueba());
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donanteLaura());

    when(donacionService.crearDonacion(any(DonacionForm.class)))
        .thenThrow(HttpClientErrorException.create(
            HttpStatus.PAYLOAD_TOO_LARGE, "Payload Too Large", HttpHeaders.EMPTY, new byte[0], null))
        .thenThrow(HttpServerErrorException.create(
            HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", HttpHeaders.EMPTY, new byte[0], null))
        .thenThrow(new ResourceAccessException("Read timed out"))
        .thenThrow(new BackendNoDisponibleException("Servicio no disponible"));

    for (String esperado : List.of("supera el límite", "demorando demasiado", "demorando demasiado", "demorando demasiado")) {
      mockMvc.perform(multipart("/donaciones")
              .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
              .param("donanteId", "3")
              .param("descripcion", "Lote con error de red")
              .param("bienes[0].descripcion", "Sillas")
              .param("bienes[0].subcategoria", "Sillas y Bancos")
              .param("bienes[0].magnitud", "Unidades")
              .param("bienes[0].cantidad", "2"))
          .andExpect(status().isOk())
          .andExpect(view().name("donaciones/donacion"))
          .andExpect(content().string(containsString(esperado)));
    }
  }
}
