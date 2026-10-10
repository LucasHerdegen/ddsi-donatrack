package com.donatrack.frontend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

  private static final Duration ESPERA_PARA_CONECTAR = Duration.ofSeconds(2);
  private static final Duration ESPERA_PARA_RESPONDER = Duration.ofSeconds(5);

  @Bean
  public RestClient restClientDonaciones(@Value("${donaciones.api.base-url}") String baseUrl) {
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(conTimeouts())
        .build();
  }

  @Bean
  public RestClient restClientAutenticacion(@Value("${autenticacion.api.base-url}") String baseUrl) {
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(conTimeouts())
        .build();
  }

  @Bean
  public RestClient restClientIncentivos(@Value("${incentivos.api.base-url}") String baseUrl) {
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(conTimeouts())
        .build();
  }

  private ClientHttpRequestFactory conTimeouts() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

    factory.setConnectTimeout(ESPERA_PARA_CONECTAR);
    factory.setReadTimeout(ESPERA_PARA_RESPONDER);

    return factory;
  }
}
