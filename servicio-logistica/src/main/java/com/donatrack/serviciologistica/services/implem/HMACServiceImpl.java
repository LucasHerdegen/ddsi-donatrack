package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.services.HMACService;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
class HMACServiceImpl implements HMACService {
  private final SecretKeySpec secret;
  private final String algorithm;

  public HMACServiceImpl(@Value("route-generator.api-key") String secret, @Value("route-generator.algorithm") String algorithm) {
    this.secret = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm);
    this.algorithm = algorithm;
  }

  @Override
  public boolean validar(String firma, String contenido) {
    try {
      Mac mac = Mac.getInstance(this.algorithm);
      mac.init(this.secret);

      byte[] firmaEsperadad = mac.doFinal(contenido.getBytes(StandardCharsets.UTF_8));
      byte[] firmaRecibida = HexFormat.of().parseHex(firma);

      return MessageDigest.isEqual(firmaEsperadad, firmaRecibida);
    } catch (NoSuchAlgorithmException error) {
      System.out.print("El algoritmo especificado no es valido");
    } catch (InvalidKeyException error) {
      System.out.print("La llave es invalida");
    }
    return false;
  }
}
