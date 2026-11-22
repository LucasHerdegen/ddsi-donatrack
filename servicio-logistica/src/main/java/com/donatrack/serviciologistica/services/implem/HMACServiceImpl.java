package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.services.HMACService;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class HMACServiceImpl implements HMACService {
  private final SecretKeySpec secret;
  private final String algorithm;

  public HMACServiceImpl(
      @Value("${route-generator.client-secret:${route-generator.api-key:dummy_secret}}")
          String secret,
      @Value("${route-generator.algorithm:HmacSHA256}") String algorithm) {
    this.secret = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm);
    this.algorithm = algorithm;
  }

  @Override
  public boolean validar(String firma, String contenido) {
    if (firma == null || contenido == null) {
      return false;
    }
    try {
      Mac mac = Mac.getInstance(this.algorithm);
      mac.init(this.secret);

      byte[] firmaEsperada = mac.doFinal(contenido.getBytes(StandardCharsets.UTF_8));
      byte[] firmaRecibida = HexFormat.of().parseHex(firma);

      return MessageDigest.isEqual(firmaEsperada, firmaRecibida);
    } catch (NoSuchAlgorithmException error) {
      log.error("El algoritmo HMAC especificado no es valido: {}", this.algorithm, error);
    } catch (InvalidKeyException error) {
      log.error("La clave HMAC es invalida", error);
    } catch (IllegalArgumentException error) {
      log.warn("La firma hexadecimal recibida tiene un formato invalido: {}", firma);
    }
    return false;
  }
}

