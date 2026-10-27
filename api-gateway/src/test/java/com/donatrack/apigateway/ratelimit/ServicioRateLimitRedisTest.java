package com.donatrack.apigateway.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ServicioRateLimitRedisTest {

  @Mock
  private ReactiveStringRedisTemplate redisTemplate;

  @Mock
  private ReactiveValueOperations<String, String> valueOps;

  private PropiedadesRateLimit propiedades;
  private ServicioRateLimitRedis servicio;

  @BeforeEach
  void setUp() {
    this.propiedades = new PropiedadesRateLimit();
    this.propiedades.setGeneralLimitePorMinuto(100);
    this.propiedades.setGeneralVentanaSegundos(60);
    this.propiedades.setGeneralCooldownSegundos(600);
    this.propiedades.setAuthMaxIntentosFallidos(10);
    this.propiedades.setAuthCooldownNivel1Segundos(60);
    this.propiedades.setAuthCooldownNivel2Segundos(600);
    this.propiedades.setAuthCooldownNivel3Segundos(3600);
    this.propiedades.setAuthTtlEstadoSegundos(86400);

    lenient().when(this.redisTemplate.opsForValue()).thenReturn(this.valueOps);
    this.servicio = new ServicioRateLimitRedis(this.redisTemplate, this.propiedades);
  }

  @Test
  @DisplayName("Happy Path General: primera solicitud dentro de las 100 req/min es permitida")
  void verificarRutaGeneralDentroDelLimitePermiteSolicitud() {
    String key = "ratelimit:general:usr:abc";
    when(this.valueOps.increment(key)).thenReturn(Mono.just(1L));
    when(this.redisTemplate.expire(eq(key), eq(Duration.ofSeconds(60))))
        .thenReturn(Mono.just(true));

    StepVerifier.create(this.servicio.verificarRutaGeneral("usr:abc"))
        .assertNext(res -> {
          assertThat(res.permitido()).isTrue();
          assertThat(res.restantes()).isEqualTo(99L);
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Failing Path General: solicitud 101 supera 100 req/min y aplica cooldown de 10 min")
  void verificarRutaGeneralAlExcederLimiteAplicaCooldownDiezMinutos() {
    String key = "ratelimit:general:ip:10.0.0.1";
    when(this.valueOps.increment(key)).thenReturn(Mono.just(101L));
    when(this.redisTemplate.expire(eq(key), eq(Duration.ofSeconds(600))))
        .thenReturn(Mono.just(true));

    StepVerifier.create(this.servicio.verificarRutaGeneral("ip:10.0.0.1"))
        .assertNext(res -> {
          assertThat(res.permitido()).isFalse();
          assertThat(res.restantes()).isZero();
          assertThat(res.reintentarEnSegundos()).isEqualTo(600L);
          assertThat(res.mensaje()).contains("100").contains("10 minutos");
        })
        .verifyComplete();

    verify(this.redisTemplate).expire(key, Duration.ofSeconds(600));
  }

  @Test
  @DisplayName("Failing Path General: solicitud 102 durante cooldown mantiene TTL restante")
  void verificarRutaGeneralDuranteCooldownRetornaTtlRestante() {
    String key = "ratelimit:general:ip:10.0.0.1";
    when(this.valueOps.increment(key)).thenReturn(Mono.just(102L));
    when(this.redisTemplate.getExpire(key)).thenReturn(Mono.just(Duration.ofSeconds(540)));

    StepVerifier.create(this.servicio.verificarRutaGeneral("ip:10.0.0.1"))
        .assertNext(res -> {
          assertThat(res.permitido()).isFalse();
          assertThat(res.restantes()).isZero();
          assertThat(res.reintentarEnSegundos()).isEqualTo(540L);
          assertThat(res.mensaje()).contains("100");
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Happy Path Auth: cliente sin bloqueo activo puede intentar autenticarse")
  void verificarBloqueoAuthSinBloqueoActivoPermiteSolicitud() {
    String blockKey = "ratelimit:auth:block:ip:1.2.3.4";
    String failsKey = "ratelimit:auth:fails:ip:1.2.3.4";
    when(this.redisTemplate.getExpire(blockKey)).thenReturn(Mono.just(Duration.ZERO));
    when(this.valueOps.get(failsKey)).thenReturn(Mono.just("3"));

    StepVerifier.create(this.servicio.verificarBloqueoAuth("ip:1.2.3.4"))
        .assertNext(res -> {
          assertThat(res.permitido()).isTrue();
          assertThat(res.restantes()).isEqualTo(7L);
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Failing Path Auth: cliente con bloqueo activo en Redis es rechazado con HTTP 429")
  void verificarBloqueoAuthConBloqueoActivoRechazaSolicitud() {
    String blockKey = "ratelimit:auth:block:ip:1.2.3.4";
    when(this.redisTemplate.getExpire(blockKey)).thenReturn(Mono.just(Duration.ofSeconds(520)));

    StepVerifier.create(this.servicio.verificarBloqueoAuth("ip:1.2.3.4"))
        .assertNext(res -> {
          assertThat(res.permitido()).isFalse();
          assertThat(res.restantes()).isZero();
          assertThat(res.reintentarEnSegundos()).isEqualTo(520L);
          assertThat(res.mensaje()).isNotBlank();
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Happy Path Auth: login exitoso (2xx) limpia contadores de fallos y etapas en Redis")
  void registrarResultadoAuthExitosoLimpiaContadores() {
    String failsKey = "ratelimit:auth:fails:ip:1.2.3.4";
    String stageKey = "ratelimit:auth:stage:ip:1.2.3.4";
    when(this.redisTemplate.delete(failsKey, stageKey)).thenReturn(Mono.just(2L));

    StepVerifier.create(this.servicio.registrarResultadoAuth("ip:1.2.3.4", true))
        .assertNext(res -> {
          assertThat(res.permitido()).isTrue();
          assertThat(res.restantes()).isEqualTo(10L);
        })
        .verifyComplete();

    verify(this.redisTemplate).delete(failsKey, stageKey);
  }

  @Test
  @DisplayName("Failing Path Auth Nivel 1: al llegar a 10 fallos bloquea por 1 minuto (60s)")
  void registrarResultadoAuthDecimoFalloEtapa1BloqueaUnMinuto() {
    String failsKey = "ratelimit:auth:fails:ip:1.2.3.4";
    String stageKey = "ratelimit:auth:stage:ip:1.2.3.4";
    String blockKey = "ratelimit:auth:block:ip:1.2.3.4";

    when(this.valueOps.increment(failsKey)).thenReturn(Mono.just(10L));
    when(this.redisTemplate.delete(failsKey)).thenReturn(Mono.just(1L));
    when(this.valueOps.increment(stageKey)).thenReturn(Mono.just(1L));
    when(this.redisTemplate.expire(eq(stageKey), any(Duration.class))).thenReturn(Mono.just(true));
    when(this.valueOps.set(eq(blockKey), eq("1"), eq(Duration.ofSeconds(60))))
        .thenReturn(Mono.just(true));

    StepVerifier.create(this.servicio.registrarResultadoAuth("ip:1.2.3.4", false))
        .assertNext(res -> {
          assertThat(res.permitido()).isFalse();
          assertThat(res.restantes()).isZero();
          assertThat(res.reintentarEnSegundos()).isEqualTo(60L);
          assertThat(res.mensaje()).contains("1 minuto");
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Failing Path Auth Nivel 2: al fallar 10 veces mas bloquea por 10 minutos (600s)")
  void registrarResultadoAuthDecimoFalloEtapa2BloqueaDiezMinutos() {
    String failsKey = "ratelimit:auth:fails:ip:1.2.3.4";
    String stageKey = "ratelimit:auth:stage:ip:1.2.3.4";
    String blockKey = "ratelimit:auth:block:ip:1.2.3.4";

    when(this.valueOps.increment(failsKey)).thenReturn(Mono.just(10L));
    when(this.redisTemplate.delete(failsKey)).thenReturn(Mono.just(1L));
    when(this.valueOps.increment(stageKey)).thenReturn(Mono.just(2L));
    when(this.redisTemplate.expire(eq(stageKey), any(Duration.class))).thenReturn(Mono.just(true));
    when(this.valueOps.set(eq(blockKey), eq("2"), eq(Duration.ofSeconds(600))))
        .thenReturn(Mono.just(true));

    StepVerifier.create(this.servicio.registrarResultadoAuth("ip:1.2.3.4", false))
        .assertNext(res -> {
          assertThat(res.permitido()).isFalse();
          assertThat(res.restantes()).isZero();
          assertThat(res.reintentarEnSegundos()).isEqualTo(600L);
          assertThat(res.mensaje()).contains("10 minutos");
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Failing Path Auth Nivel 3+: al fallar 10 veces mas bloquea por 1 hora (3600s) y se mantiene")
  void registrarResultadoAuthDecimoFalloEtapa3OMasBloqueaUnaHora() {
    String failsKey = "ratelimit:auth:fails:ip:1.2.3.4";
    String stageKey = "ratelimit:auth:stage:ip:1.2.3.4";
    String blockKey = "ratelimit:auth:block:ip:1.2.3.4";

    when(this.valueOps.increment(failsKey)).thenReturn(Mono.just(10L));
    when(this.redisTemplate.delete(failsKey)).thenReturn(Mono.just(1L));
    when(this.valueOps.increment(stageKey)).thenReturn(Mono.just(4L));
    when(this.redisTemplate.expire(eq(stageKey), any(Duration.class))).thenReturn(Mono.just(true));
    when(this.valueOps.set(eq(blockKey), eq("4"), eq(Duration.ofSeconds(3600))))
        .thenReturn(Mono.just(true));

    StepVerifier.create(this.servicio.registrarResultadoAuth("ip:1.2.3.4", false))
        .assertNext(res -> {
          assertThat(res.permitido()).isFalse();
          assertThat(res.restantes()).isZero();
          assertThat(res.reintentarEnSegundos()).isEqualTo(3600L);
          assertThat(res.mensaje()).contains("1 hora");
        })
        .verifyComplete();
  }
}
