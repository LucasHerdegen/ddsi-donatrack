package com.donatrack.frontend.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.web.client.RestClientResponseException;

public final class ExtractorMensajeError {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
  private static final int MAX_LONGITUD_MENSAJE = 280;
  private static final List<String> CLAVES_PRIORITARIAS =
      List.of("message", "detail", "motivo", "error");
  private static final Set<String> CLAVES_IGNORADAS =
      Set.of("status", "timestamp", "path", "service");
  private static final Set<String> MENSAJES_GENERICOS_HTTP = Set.of(
      "internal server error",
      "bad gateway",
      "service unavailable",
      "gateway timeout",
      "bad request",
      "not found",
      "method not allowed",
      "forbidden",
      "unauthorized");

  private ExtractorMensajeError() {
  }

  public static String extraer(RestClientResponseException ex, String mensajePorDefecto) {
    if (ex == null) {
      return mensajePorDefecto;
    }
    return extraerDeCuerpo(ex.getResponseBodyAsString(), mensajePorDefecto);
  }

  public static String extraerDeCuerpo(String body, String mensajePorDefecto) {
    if (body == null || body.isBlank()) {
      return mensajePorDefecto;
    }

    String limpio = body.trim();
    String minusculas = limpio.toLowerCase(Locale.ROOT);
    if (minusculas.startsWith("<html")
        || minusculas.startsWith("<!doctype")
        || minusculas.contains("<body")) {
      return mensajePorDefecto;
    }

    if (limpio.startsWith("{")) {
      return extraerDeJsonObjeto(limpio, mensajePorDefecto);
    }

    if (limpio.startsWith("[")) {
      return mensajePorDefecto;
    }

    return limpiarTextoPlano(limpio, mensajePorDefecto);
  }

  private static String extraerDeJsonObjeto(String json, String mensajePorDefecto) {
    try {
      JsonNode nodo = OBJECT_MAPPER.readTree(json);
      if (nodo == null || !nodo.isObject()) {
        return mensajePorDefecto;
      }

      for (String clave : CLAVES_PRIORITARIAS) {
        if (nodo.hasNonNull(clave) && nodo.get(clave).isTextual()) {
          String candidato = limpiarTextoPlano(nodo.get(clave).asText(), null);
          if (candidato != null) {
            return candidato;
          }
        }
      }

      if (nodo.has("errors")) {
        String deErrors = extraerDeNodoErrors(nodo.get("errors"));
        if (deErrors != null) {
          return deErrors;
        }
      }

      Iterator<Map.Entry<String, JsonNode>> campos = nodo.fields();
      while (campos.hasNext()) {
        Map.Entry<String, JsonNode> campo = campos.next();
        if (!CLAVES_IGNORADAS.contains(campo.getKey()) && campo.getValue().isTextual()) {
          String candidato = limpiarTextoPlano(campo.getValue().asText(), null);
          if (candidato != null) {
            return candidato;
          }
        }
      }
    } catch (JsonProcessingException expected) {
      return mensajePorDefecto;
    }

    return mensajePorDefecto;
  }

  private static String extraerDeNodoErrors(JsonNode errors) {
    if (errors == null) {
      return null;
    }
    if (errors.isArray()) {
      for (JsonNode elemento : errors) {
        if (elemento.isTextual()) {
          String candidato = limpiarTextoPlano(elemento.asText(), null);
          if (candidato != null) {
            return candidato;
          }
        } else if (elemento.isObject() && elemento.hasNonNull("message")) {
          String candidato = limpiarTextoPlano(elemento.get("message").asText(), null);
          if (candidato != null) {
            return candidato;
          }
        }
      }
    } else if (errors.isObject()) {
      Iterator<JsonNode> valores = errors.elements();
      while (valores.hasNext()) {
        JsonNode valor = valores.next();
        if (valor.isTextual()) {
          String candidato = limpiarTextoPlano(valor.asText(), null);
          if (candidato != null) {
            return candidato;
          }
        }
      }
    }
    return null;
  }

  private static String limpiarTextoPlano(String texto, String mensajePorDefecto) {
    if (texto == null || texto.isBlank()) {
      return mensajePorDefecto;
    }
    String limpio = texto.trim();
    if (MENSAJES_GENERICOS_HTTP.contains(limpio.toLowerCase(Locale.ROOT))) {
      return mensajePorDefecto;
    }
    if (limpio.length() > MAX_LONGITUD_MENSAJE
        || limpio.contains("{")
        || limpio.contains("}")
        || limpio.contains("<")
        || limpio.contains("Exception")
        || limpio.contains("http://")
        || limpio.contains("https://")) {
      return mensajePorDefecto;
    }
    return limpio;
  }
}
