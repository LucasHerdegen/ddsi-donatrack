package com.donatrack.apigateway.resilience;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propiedades de configuración para Circuit Breakers y TimeLimiters de Resilience4j
 * en {@code api-gateway}.
 */
@Component
@ConfigurationProperties(prefix = "gateway.resilience")
public class PropiedadesResilienciaGateway {

  private int slidingWindowSize = 10;
  private int minimumNumberOfCalls = 5;
  private float failureRateThreshold = 50.0f;
  private long waitDurationInOpenStateSeconds = 10L;
  private int permittedNumberOfCallsInHalfOpenState = 3;
  private long timeoutSeconds = 10L;
  private long uploadTimeoutSeconds = 45L;

  public int getSlidingWindowSize() {
    return this.slidingWindowSize;
  }

  public void setSlidingWindowSize(int slidingWindowSize) {
    this.slidingWindowSize = slidingWindowSize;
  }

  public int getMinimumNumberOfCalls() {
    return this.minimumNumberOfCalls;
  }

  public void setMinimumNumberOfCalls(int minimumNumberOfCalls) {
    this.minimumNumberOfCalls = minimumNumberOfCalls;
  }

  public float getFailureRateThreshold() {
    return this.failureRateThreshold;
  }

  public void setFailureRateThreshold(float failureRateThreshold) {
    this.failureRateThreshold = failureRateThreshold;
  }

  public long getWaitDurationInOpenStateSeconds() {
    return this.waitDurationInOpenStateSeconds;
  }

  public void setWaitDurationInOpenStateSeconds(long waitDurationInOpenStateSeconds) {
    this.waitDurationInOpenStateSeconds = waitDurationInOpenStateSeconds;
  }

  public int getPermittedNumberOfCallsInHalfOpenState() {
    return this.permittedNumberOfCallsInHalfOpenState;
  }

  public void setPermittedNumberOfCallsInHalfOpenState(
      int permittedNumberOfCallsInHalfOpenState) {
    this.permittedNumberOfCallsInHalfOpenState = permittedNumberOfCallsInHalfOpenState;
  }

  public long getTimeoutSeconds() {
    return this.timeoutSeconds;
  }

  public void setTimeoutSeconds(long timeoutSeconds) {
    this.timeoutSeconds = timeoutSeconds;
  }

  public long getUploadTimeoutSeconds() {
    return this.uploadTimeoutSeconds;
  }

  public void setUploadTimeoutSeconds(long uploadTimeoutSeconds) {
    this.uploadTimeoutSeconds = uploadTimeoutSeconds;
  }
}
