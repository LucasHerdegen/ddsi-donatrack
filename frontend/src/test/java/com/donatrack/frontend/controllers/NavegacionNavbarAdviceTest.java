package com.donatrack.frontend.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NavegacionNavbarAdviceTest {

  @Test
  @DisplayName("Normaliza gatewayPublicUrl removiendo espacios y barras finales")
  void testNormalizaGatewayPublicUrl() {
    NavegacionNavbarAdvice advice =
        new NavegacionNavbarAdvice("  https://donatrack.duckdns.org///  ");

    assertThat(advice.gatewayPublicUrl()).isEqualTo("https://donatrack.duckdns.org");
  }

  @Test
  @DisplayName("Devuelve cadena vacía cuando PUBLIC_GATEWAY_URL no está configurado")
  void testGatewayPublicUrlVacioEnLocal() {
    NavegacionNavbarAdvice adviceVacio = new NavegacionNavbarAdvice("");
    NavegacionNavbarAdvice adviceNulo = new NavegacionNavbarAdvice(null);

    assertThat(adviceVacio.gatewayPublicUrl()).isEmpty();
    assertThat(adviceNulo.gatewayPublicUrl()).isEmpty();
  }

  @Test
  @DisplayName("Calcula currentPath removiendo contextPath cuando corresponde")
  void testCurrentPathSinContextPath() {
    NavegacionNavbarAdvice advice = new NavegacionNavbarAdvice("");
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/app/mis-donaciones");
    when(request.getContextPath()).thenReturn("/app");

    assertThat(advice.currentPath(request)).isEqualTo("/mis-donaciones");
  }
}
