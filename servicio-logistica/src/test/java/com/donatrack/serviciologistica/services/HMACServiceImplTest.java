package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.serviciologistica.services.implem.HMACServiceImpl;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HMACServiceImplTest {

  private static final String SECRET = "clave_secreta_super_segura_12345";
  private static final String ALGORITHM = "HmacSHA256";

  private HMACServiceImpl hmacService;

  @BeforeEach
  void setUp() {
    hmacService = new HMACServiceImpl(SECRET, ALGORITHM);
  }

  @Test
  @DisplayName("Happy Path: Valida firma HMAC-SHA256 correcta para contenido coincidente")
  void validarFirmaValidaRetornaTrue() throws NoSuchAlgorithmException, InvalidKeyException {
    String contenido = "{\"event_type\":\"routing.completed\",\"request_id\":\"abc-123\"}";
    String firmaHex = calcularHmac(SECRET, ALGORITHM, contenido);

    boolean esValido = hmacService.validar(firmaHex, contenido);

    assertThat(esValido).isTrue();
  }

  @Test
  @DisplayName("Failing Path: Rechaza firma si el contenido fue alterado")
  void validarContenidoAlteradoRetornaFalse() throws NoSuchAlgorithmException, InvalidKeyException {
    String contenidoOriginal = "{\"status\":\"ok\"}";
    String contenidoAlterado = "{\"status\":\"tampered\"}";
    String firmaHex = calcularHmac(SECRET, ALGORITHM, contenidoOriginal);

    boolean esValido = hmacService.validar(firmaHex, contenidoAlterado);

    assertThat(esValido).isFalse();
  }

  @Test
  @DisplayName("Failing Path: Rechaza firma alterada o invalida")
  void validarFirmaInvalidaRetornaFalse() {
    String contenido = "{\"event_type\":\"routing.completed\"}";
    String firmaInvalida = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    boolean esValido = hmacService.validar(firmaInvalida, contenido);

    assertThat(esValido).isFalse();
  }

  @Test
  @DisplayName("Failing Path: Retorna false ante parametros nulos o vacios")
  void validarParametrosNulosRetornaFalse() {
    assertThat(hmacService.validar(null, "contenido")).isFalse();
    assertThat(hmacService.validar("1234", null)).isFalse();
    assertThat(hmacService.validar(null, null)).isFalse();
  }

  @Test
  @DisplayName("Failing Path: Retorna false sin lanzar excepcion ante firma no hexadecimal")
  void validarFirmaNoHexadecimalRetornaFalseSinExcepcion() {
    boolean esValido = hmacService.validar("firma_no_hex_invalida!", "contenido");

    assertThat(esValido).isFalse();
  }

  private String calcularHmac(String secret, String algorithm, String data)
      throws NoSuchAlgorithmException, InvalidKeyException {
    Mac mac = Mac.getInstance(algorithm);
    mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
    byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    return HexFormat.of().formatHex(hash);
  }
}
