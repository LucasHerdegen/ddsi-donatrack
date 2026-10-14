package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;

@Configuration
public class RestClientConfig {

  private static final Duration ESPERA_PARA_CONECTAR = Duration.ofSeconds(2);
  private static final Duration ESPERA_PARA_RESPONDER = Duration.ofSeconds(5);

  @Bean
  public RestClient restClientDonaciones(@Value("${donaciones.api.base-url}") String baseUrl) {
    return crearRestClient(baseUrl);
  }

  @Bean
  public RestClient restClientAutenticacion(@Value("${autenticacion.api.base-url}") String baseUrl) {
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(conTimeouts())
        .build();
  }

  @Bean
  public RestClient restClientLogistica(@Value("${logistica.api.base-url}") String baseUrl) {
    return crearRestClient(baseUrl);
  }

  @Bean
  public RestClient restClientIncentivos(@Value("${incentivos.api.base-url}") String baseUrl) {
    return crearRestClient(baseUrl);
  }

  @Bean
  public RestClient restClientNotificaciones(@Value("${notificaciones.api.base-url}") String baseUrl) {
    return crearRestClient(baseUrl);
  }

  private RestClient crearRestClient(String baseUrl) {
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(conTimeouts())
        .requestInterceptor(interceptorJwtDeSesion())
        .build();
  }

  private ClientHttpRequestInterceptor interceptorJwtDeSesion() {
    return (request, body, execution) -> {
      if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
          HttpSession session = servletAttributes.getRequest().getSession(false);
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

  private ClientHttpRequestFactory conTimeouts() {
    HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(ESPERA_PARA_CONECTAR)
        .build();

    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
    factory.setReadTimeout(ESPERA_PARA_RESPONDER);

    return factory;
  }
}
