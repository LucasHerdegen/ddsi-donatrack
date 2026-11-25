package com.donatrack.frontend.handlers;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

class UploadSizeExceptionHandlerTest {

  private final UploadSizeExceptionHandler handler = new UploadSizeExceptionHandler();

  @Test
  @DisplayName("Happy Path: redirige al path del mismo host con mensaje flash amigable")
  void manejarTamanoExcedido_RefererMismoHost_RedirigeConFlash() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/donaciones");
    request.setServerName("donatrack-g04.duckdns.org");
    request.addHeader("Referer", "https://donatrack-g04.duckdns.org/donaciones/nuevo/4");
    request.setAttribute(
        "org.springframework.web.servlet.DispatcherServlet.OUTPUT_FLASH_MAP", new FlashMap());
    request.setAttribute(
        "org.springframework.web.servlet.DispatcherServlet.FLASH_MAP_MANAGER",
        new SessionFlashMapManager());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = handler.manejarTamanoExcedido(
        new MaxUploadSizeExceededException(50L * 1024 * 1024), request, response);

    assertThat(view).isEqualTo("redirect:/donaciones/nuevo/4");
    FlashMap output = (FlashMap) request.getAttribute(
        "org.springframework.web.servlet.DispatcherServlet.OUTPUT_FLASH_MAP");
    assertThat(output.get("error")).asString().contains("50 MB");
    assertThat(output.get("mensajeError")).asString().contains("50 MB");
  }

  @Test
  @DisplayName("Failing Path (Seguridad): ignora Referer externo y cae en /donantes")
  void manejarTamanoExcedido_RefererExterno_RedirigeADonantes() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/donaciones");
    request.setServerName("donatrack-g04.duckdns.org");
    request.addHeader("Referer", "https://evil.example.com/phishing");
    request.setAttribute(
        "org.springframework.web.servlet.DispatcherServlet.OUTPUT_FLASH_MAP", new FlashMap());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = handler.manejarTamanoExcedido(
        new MaxUploadSizeExceededException(50L * 1024 * 1024), request, response);

    assertThat(view).isEqualTo("redirect:/donantes");
  }
}
