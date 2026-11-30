package com.donatrack.apigateway.ratelimit;

public record ResultadoRateLimit(
    boolean permitido,
    long restantes,
    long reintentarEnSegundos,
    String mensaje) {
}
