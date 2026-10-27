package com.donatrack.apigateway.ratelimit;

import java.time.Duration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ServicioRateLimitRedis {

  private static final String PREFIJO_GENERAL = "ratelimit:general:";
  private static final String PREFIJO_AUTH_BLOCK = "ratelimit:auth:block:";
  private static final String PREFIJO_AUTH_FAILS = "ratelimit:auth:fails:";
  private static final String PREFIJO_AUTH_STAGE = "ratelimit:auth:stage:";

  private final ReactiveStringRedisTemplate redisTemplate;
  private final PropiedadesRateLimit propiedades;

  public ServicioRateLimitRedis(
      ReactiveStringRedisTemplate redisTemplate,
      PropiedadesRateLimit propiedades) {
    this.redisTemplate = redisTemplate;
    this.propiedades = propiedades;
  }

  public Mono<ResultadoRateLimit> verificarRutaGeneral(String claveCliente) {
    String redisKey = PREFIJO_GENERAL + claveCliente;
    long limite = this.propiedades.getGeneralLimitePorMinuto();
    long ventana = this.propiedades.getGeneralVentanaSegundos();
    long cooldown = this.propiedades.getGeneralCooldownSegundos();

    return this.redisTemplate.opsForValue().increment(redisKey)
        .flatMap(contador -> {
          if (contador == 1L) {
            return this.redisTemplate.expire(redisKey, Duration.ofSeconds(ventana))
                .thenReturn(new ResultadoRateLimit(
                    true, Math.max(0L, limite - 1L), ventana, null));
          }
          if (contador <= limite) {
            return Mono.just(new ResultadoRateLimit(
                true, limite - contador, ventana, null));
          }
          if (contador == limite + 1L) {
            String mensaje = "Superaste el límite de " + limite
                + " solicitudes por minuto. Debés esperar "
                + formatearTiempo(cooldown) + " antes de volver a intentar.";
            return this.redisTemplate.expire(redisKey, Duration.ofSeconds(cooldown))
                .thenReturn(new ResultadoRateLimit(false, 0L, cooldown, mensaje));
          }
          return this.redisTemplate.getExpire(redisKey)
              .defaultIfEmpty(Duration.ofSeconds(cooldown))
              .map(ttl -> {
                long segundos = obtenerSegundosRestantes(ttl, cooldown);
                String mensaje = "Superaste el límite de " + limite
                    + " solicitudes por minuto. Debés esperar "
                    + formatearTiempo(segundos) + " antes de volver a intentar.";
                return new ResultadoRateLimit(false, 0L, segundos, mensaje);
              });
        });
  }

  public Mono<ResultadoRateLimit> verificarBloqueoAuth(String claveCliente) {
    String blockKey = PREFIJO_AUTH_BLOCK + claveCliente;
    String failsKey = PREFIJO_AUTH_FAILS + claveCliente;
    long maxIntentos = this.propiedades.getAuthMaxIntentosFallidos();

    return this.redisTemplate.getExpire(blockKey)
        .defaultIfEmpty(Duration.ZERO)
        .flatMap(ttl -> {
          if (!ttl.isZero() && !ttl.isNegative() && ttl.toSeconds() > 0L) {
            long segundos = ttl.toSeconds();
            String mensaje = "Demasiados intentos fallidos de autenticación. "
                + "Debés esperar " + formatearTiempo(segundos)
                + " antes de volver a intentar.";
            return Mono.just(new ResultadoRateLimit(false, 0L, segundos, mensaje));
          }
          return this.redisTemplate.opsForValue().get(failsKey)
              .map(this::parsearContador)
              .defaultIfEmpty(0L)
              .map(fallos -> new ResultadoRateLimit(
                  true, Math.max(0L, maxIntentos - fallos), 0L, null));
        });
  }

  public Mono<ResultadoRateLimit> registrarResultadoAuth(String claveCliente, boolean exitoso) {
    String failsKey = PREFIJO_AUTH_FAILS + claveCliente;
    String stageKey = PREFIJO_AUTH_STAGE + claveCliente;
    String blockKey = PREFIJO_AUTH_BLOCK + claveCliente;
    long maxIntentos = this.propiedades.getAuthMaxIntentosFallidos();
    long ttlEstado = this.propiedades.getAuthTtlEstadoSegundos();

    if (exitoso) {
      return this.redisTemplate.delete(failsKey, stageKey)
          .thenReturn(new ResultadoRateLimit(true, maxIntentos, 0L, null));
    }

    return this.redisTemplate.opsForValue().increment(failsKey)
        .flatMap(fallos -> {
          if (fallos < maxIntentos) {
            return this.redisTemplate.expire(failsKey, Duration.ofSeconds(ttlEstado))
                .thenReturn(new ResultadoRateLimit(
                    true, maxIntentos - fallos, 0L, null));
          }
          return this.redisTemplate.delete(failsKey)
              .then(this.redisTemplate.opsForValue().increment(stageKey))
              .flatMap(etapa -> {
                long cooldown = calcularCooldownSegundos(etapa);
                String mensaje = "Superaste el límite de " + maxIntentos
                    + " intentos fallidos. Debés esperar "
                    + formatearTiempo(cooldown) + " antes de volver a intentar.";
                return this.redisTemplate.expire(stageKey, Duration.ofSeconds(ttlEstado))
                    .then(this.redisTemplate.opsForValue().set(
                        blockKey, String.valueOf(etapa), Duration.ofSeconds(cooldown)))
                    .thenReturn(new ResultadoRateLimit(false, 0L, cooldown, mensaje));
              });
        });
  }

  private long calcularCooldownSegundos(long etapa) {
    if (etapa <= 1L) {
      return this.propiedades.getAuthCooldownNivel1Segundos();
    }
    if (etapa == 2L) {
      return this.propiedades.getAuthCooldownNivel2Segundos();
    }
    return this.propiedades.getAuthCooldownNivel3Segundos();
  }

  private long obtenerSegundosRestantes(Duration ttl, long valorPorDefecto) {
    if (ttl == null || ttl.isZero() || ttl.isNegative()) {
      return valorPorDefecto;
    }
    return Math.max(1L, ttl.toSeconds());
  }

  private long parsearContador(String valor) {
    try {
      return Long.parseLong(valor);
    } catch (NumberFormatException e) {
      return 0L;
    }
  }

  public static String formatearTiempo(long segundos) {
    if (segundos >= 3600L) {
      long horas = segundos / 3600L;
      return horas == 1L ? "1 hora" : horas + " horas";
    }
    if (segundos >= 60L) {
      long minutos = segundos / 60L;
      return minutos == 1L ? "1 minuto" : minutos + " minutos";
    }
    return segundos == 1L ? "1 segundo" : segundos + " segundos";
  }
}
