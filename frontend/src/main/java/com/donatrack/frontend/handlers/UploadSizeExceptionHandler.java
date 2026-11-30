package com.donatrack.frontend.handlers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URI;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice
public class UploadSizeExceptionHandler {

  private static final String MENSAJE_TAMANO_EXCEDIDO =
      "Los archivos adjuntos superan el límite máximo permitido por el servidor (50 MB). "
          + "Reducí el tamaño o la cantidad de imágenes e intentá nuevamente.";
  private static final String RUTA_POR_DEFECTO = "/donantes";

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public String manejarTamanoExcedido(
      MaxUploadSizeExceededException ex,
      HttpServletRequest request,
      HttpServletResponse response) {
    FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
    flashMap.put("error", MENSAJE_TAMANO_EXCEDIDO);
    flashMap.put("mensajeError", MENSAJE_TAMANO_EXCEDIDO);

    FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);
    if (flashMapManager != null) {
      flashMapManager.saveOutputFlashMap(flashMap, request, response);
    }

    return "redirect:" + resolverDestinoSeguro(
        request.getHeader("Referer"), request.getServerName());
  }

  private String resolverDestinoSeguro(String referer, String serverName) {
    if (referer == null || referer.isBlank()) {
      return RUTA_POR_DEFECTO;
    }
    try {
      URI uri = URI.create(referer.trim());
      if (uri.getHost() != null
          && serverName != null
          && !uri.getHost().equalsIgnoreCase(serverName)) {
        return RUTA_POR_DEFECTO;
      }
      String path = uri.getPath();
      if (path != null && path.matches("^/[a-zA-Z0-9/_-]+$")) {
        return path;
      }
    } catch (IllegalArgumentException ignored) {
      return RUTA_POR_DEFECTO;
    }
    return RUTA_POR_DEFECTO;
  }
}
