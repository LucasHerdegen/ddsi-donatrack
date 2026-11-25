package com.donatrack.frontend.controllers;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.frontend.dto.vistas.UbicacionCamionDto;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class GrpcMapaCamionesViewTest {

  private static final Pattern PATRON_PERSISTENCIA_NAVEGADOR = Pattern.compile(
      "(localStorage|sessionStorage|indexedDB)\\s*\\.",
      Pattern.CASE_INSENSITIVE
  );

  @Test
  @DisplayName("UbicacionCamionDto mantiene retrocompatibilidad y expone camionId para filtrado gRPC")
  void testUbicacionCamionDtoRetrocompatibleYConCamionId() {
    UbicacionCamionDto legado = new UbicacionCamionDto("AB 123 CD", -34.6037, -58.3816);
    assertThat(legado.camionId()).isNull();
    assertThat(legado.patente()).isEqualTo("AB 123 CD");
    assertThat(legado.latitud()).isEqualTo(-34.6037);
    assertThat(legado.longitud()).isEqualTo(-58.3816);

    UbicacionCamionDto conId =
        new UbicacionCamionDto("671ff001a1b2c3d4e5f60001", "AB 123 CD", -34.61, -58.39);
    assertThat(conId.camionId()).isEqualTo("671ff001a1b2c3d4e5f60001");
    assertThat(conId.patente()).isEqualTo("AB 123 CD");
  }

  @Test
  @DisplayName("Cliente JS gRPC-Web apunta a CamionTrackingService y decodifica frames sin usar otros protocolos")
  void testClienteJsGrpcWebPresenteYExclusivoGrpc() throws IOException {
    String jsCliente = leerRecurso("static/js/camiones/grpc-camiones-client.js");

    assertThat(jsCliente)
        .contains("/com.donatrack.logistica.grpc.CamionTrackingService")
        .contains("/SeguirCamiones")
        .contains("/ObtenerDashboardUbicaciones")
        .contains("application/grpc-web+proto")
        .contains("X-Grpc-Web");

    assertThat(jsCliente)
        .doesNotContain("WebSocket(")
        .doesNotContain("EventSource(");
  }

  @Test
  @DisplayName("Plantillas de mapa actualizan marcadores en memoria con setLatLng sin persistencia local")
  void testPlantillasMapaSinPersistenciaLocal() throws IOException {
    List<String> recursos = List.of(
        "static/js/camiones/grpc-camiones-client.js",
        "static/js/entidadesBeneficiarias/mapa-donaciones.js",
        "templates/donaciones/fragments/mapa-camiones.html",
        "templates/entidadBeneficiaria/fragments/mapa-donaciones.html"
    );

    for (String ruta : recursos) {
      String contenido = leerRecurso(ruta);
      assertThat(PATRON_PERSISTENCIA_NAVEGADOR.matcher(contenido).find())
          .as("El recurso %s no debe persistir ubicaciones en almacenamiento del navegador", ruta)
          .isFalse();
    }

    String mapaDonante = leerRecurso("templates/donaciones/fragments/mapa-camiones.html");
    assertThat(mapaDonante)
        .contains("id=\"mapa-camiones\"")
        .contains("grpc-camiones-client.js")
        .contains("setLatLng")
        .contains("DonaTrackGrpcCamiones.seguirCamiones");

    String layoutBase = leerRecurso("templates/layout/base.html");
    assertThat(layoutBase)
        .contains("gatewayPublicUrl")
        .contains("window.DONATRACK_GATEWAY_URL");
  }

  @Test
  @DisplayName("Mapa público limita la altura del popup con scroll interno para evitar recortes")
  void testMapaPublicoLimitaAlturaPopupConScroll() throws IOException {
    String mapaPublicoJs = leerRecurso("static/js/donaciones/mapa.js");

    assertThat(mapaPublicoJs)
        .contains("overflow-y-auto")
        .contains("calcularAnchoPopup")
        .contains("calcularAltoListaPopup")
        .contains("autoPanPaddingTopLeft");
  }

  @Test
  @DisplayName("Confirmación de recepción mantiene botón quitar visible y formatos alineados")
  void testConfirmacionRecepcionFormatosYBotonQuitarVisible() throws IOException {
    String formHtml =
        leerRecurso("templates/entidadBeneficiaria/fragments/formulario-imagenes.html");
    String formJs = leerRecurso("static/js/entidadesBeneficiarias/formulario-imagenes.js");
    String mapaEntidadHtml =
        leerRecurso("templates/entidadBeneficiaria/fragments/mapa-donaciones.html");

    assertThat(formHtml)
        .contains("accept=\"image/png, image/jpeg, image/webp\"")
        .contains("PNG, JPG, JPEG o WebP");
    assertThat(formJs)
        .contains("image/webp")
        .contains("MAX_FOTOS_CONFIRMACION = 10")
        .contains("MAX_FOTO_BYTES = 5 * 1024 * 1024")
        .doesNotContain("sm:opacity-0");
    assertThat(mapaEntidadHtml)
        .contains("Confirmar recepción")
        .doesNotContain("Ver donación");
  }

  private String leerRecurso(String path) throws IOException {
    ClassPathResource resource = new ClassPathResource(path);
    assertThat(resource.exists()).as("Debe existir el recurso %s", path).isTrue();
    try (InputStream is = resource.getInputStream()) {
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}

