package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.exceptions.SesionExpiradaException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class RestClientConfig {

  private static final Duration ESPERA_PARA_CONECTAR = Duration.ofSeconds(5);
  private static final Duration ESPERA_PARA_RESPONDER = Duration.ofSeconds(15);
  private static final Duration ESPERA_PARA_RESPONDER_UPLOAD = Duration.ofSeconds(45);
  private static final String HEADER_FORWARDED = "X-Forwarded-For";
  private static final String HEADER_RETRY_AFTER = "Retry-After";
  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  @Bean
  @Primary
  public RestClient restClient(@Value("${api.base-url}") String baseUrl) {
    return construirRestClient(baseUrl, ESPERA_PARA_RESPONDER);
  }

  @Bean(name = "uploadRestClient")
  public RestClient uploadRestClient(@Value("${api.base-url}") String baseUrl) {
    return construirRestClient(baseUrl, ESPERA_PARA_RESPONDER_UPLOAD);
  }

  private RestClient construirRestClient(String baseUrl, Duration esperaRespuesta) {
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(conTimeouts(esperaRespuesta))
        .requestInterceptor(interceptorJwtDeSesion())
        .defaultStatusHandler(
            status -> status.value() == HttpStatus.TOO_MANY_REQUESTS.value(),
            (request, response) -> {
              throw construirExcepcionRateLimit(response);
            })
        .defaultStatusHandler(
            status -> status.value() == HttpStatus.UNAUTHORIZED.value(),
            this::manejarNoAutorizado)
        .build();
  }

  private void manejarNoAutorizado(HttpRequest request, ClientHttpResponse response)
      throws IOException {
    String path = request.getURI().getPath();
    boolean esRutaAuth = path != null && path.startsWith("/api/auth/");
    if (!esRutaAuth && request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
      throw new SesionExpiradaException(AuthController.MENSAJE_SESION_EXPIRADA);
    }
    byte[] bodyBytes;
    try (InputStream bodyStream = response.getBody()) {
      bodyBytes = bodyStream.readAllBytes();
    }
    throw HttpClientErrorException.create(
        HttpStatus.UNAUTHORIZED,
        response.getStatusText(),
        response.getHeaders(),
        bodyBytes,
        StandardCharsets.UTF_8);
  }

  private ClientHttpRequestInterceptor interceptorJwtDeSesion() {
    return (request, body, execution) -> {
      RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
      if (attributes instanceof ServletRequestAttributes servletAttributes) {
        HttpServletRequest servletRequest = servletAttributes.getRequest();
        propagarIpCliente(servletRequest, request.getHeaders());

        String path = request.getURI().getPath();
        boolean esRutaAuthPublica = path != null && (
            path.endsWith("/api/auth/login")
                || path.endsWith("/api/auth/register")
                || path.endsWith("/api/auth/social-login")
                || path.endsWith("/api/auth/refresh"));
        boolean esRutaFotoPublica = path != null
            && path.matches("^/api/entregas/\\d+/fotos/\\d+$");

        if (!esRutaAuthPublica
            && !esRutaFotoPublica
            && !request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
          HttpSession session = servletRequest.getSession(false);
          if (session != null) {
            Object sesionObj = session.getAttribute(AuthController.ATRIBUTO_SESION);
            if (sesionObj instanceof SesionUsuario sesion
                && sesion.token() != null
                && !sesion.token().isBlank()) {
              request.getHeaders().setBearerAuth(sesion.token());
            }
          }
        }
      }
      return execution.execute(request, body);
    };
  }

  private void propagarIpCliente(HttpServletRequest servletRequest, HttpHeaders headers) {
    if (headers.containsKey(HEADER_FORWARDED)) {
      return;
    }
    String forwarded = servletRequest.getHeader(HEADER_FORWARDED);
    if (forwarded != null && !forwarded.isBlank()) {
      headers.set(HEADER_FORWARDED, forwarded);
      return;
    }
    String remoteAddr = servletRequest.getRemoteAddr();
    if (remoteAddr != null && !remoteAddr.isBlank()) {
      headers.set(HEADER_FORWARDED, remoteAddr);
    }
  }

  private DemasiadasSolicitudesException construirExcepcionRateLimit(
      ClientHttpResponse response) {
    long segundosEspera = extraerRetryAfter(response.getHeaders());
    String detalle = extraerMensajeCuerpo(response);
    return DemasiadasSolicitudesException.desdeRespuesta(segundosEspera, detalle);
  }

  private long extraerRetryAfter(HttpHeaders headers) {
    if (headers == null) {
      return 60L;
    }
    String valor = headers.getFirst(HEADER_RETRY_AFTER);
    if (valor == null || valor.isBlank()) {
      return 60L;
    }
    try {
      return Long.parseLong(valor.trim());
    } catch (NumberFormatException e) {
      return 60L;
    }
  }

  private String extraerMensajeCuerpo(ClientHttpResponse response) {
    try (InputStream bodyStream = response.getBody()) {
      if (bodyStream == null) {
        return null;
      }
      JsonNode nodo = OBJECT_MAPPER.readTree(bodyStream);
      if (nodo != null && nodo.hasNonNull("message")) {
        return nodo.get("message").asText();
      }
    } catch (IOException expected) {
      // Si el cuerpo no es JSON válido, se usa el mensaje por defecto basado en Retry-After
    }
    return null;
  }

  private ClientHttpRequestFactory conTimeouts(Duration esperaRespuesta) {
    HttpClient httpClient = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(ESPERA_PARA_CONECTAR)
        .build();

    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
    factory.setReadTimeout(esperaRespuesta);

    return factory;
  }
}
