package com.donatrack.apigateway.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import java.time.Duration;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura los parámetros por defecto de Resilience4j (Circuit Breaker + TimeLimiter) para todas
 * las rutas REST de {@code api-gateway}.
 */
@Configuration
public class ResilienceGatewayConfiguration {

  @Bean
  public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCircuitBreakerCustomizer(
      PropiedadesResilienciaGateway propiedades) {
    return factory -> {
      CircuitBreakerConfig circuitBreakerConfig = CircuitBreakerConfig.custom()
          .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
          .slidingWindowSize(propiedades.getSlidingWindowSize())
          .minimumNumberOfCalls(propiedades.getMinimumNumberOfCalls())
          .failureRateThreshold(propiedades.getFailureRateThreshold())
          .waitDurationInOpenState(
              Duration.ofSeconds(propiedades.getWaitDurationInOpenStateSeconds()))
          .permittedNumberOfCallsInHalfOpenState(
              propiedades.getPermittedNumberOfCallsInHalfOpenState())
          .build();

      factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
          .circuitBreakerConfig(circuitBreakerConfig)
          .timeLimiterConfig(TimeLimiterConfig.custom()
              .timeoutDuration(Duration.ofSeconds(propiedades.getTimeoutSeconds()))
              .build())
          .build());

      factory.configure(builder -> builder
              .circuitBreakerConfig(circuitBreakerConfig)
              .timeLimiterConfig(TimeLimiterConfig.custom()
                  .timeoutDuration(Duration.ofSeconds(propiedades.getUploadTimeoutSeconds()))
                  .build()),
          "cb-donaciones-uploads",
          "cb-logistica-uploads");
    };
  }
}
