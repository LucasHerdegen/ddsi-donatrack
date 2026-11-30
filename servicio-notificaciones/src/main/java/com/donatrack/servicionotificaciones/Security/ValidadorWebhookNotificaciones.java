package com.donatrack.servicionotificaciones.Security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Validador HMAC-SHA256 para los webhooks entrantes de proveedores externos (SendGrid / Twilio).
 */
public class ValidadorWebhookNotificaciones {

  private static final String PREFIJO_FIRMA = "sha256=";
  private static final String ALGORITMO_HMAC = "HmacSHA256";

  private final String sendgridSecret;
  private final String twilioSecret;

  public ValidadorWebhookNotificaciones(String sendgridSecret, String twilioSecret) {
    this.sendgridSecret = sendgridSecret;
    this.twilioSecret = twilioSecret;
  }

  public boolean validarSendgrid(String firmaHeader, String payload) {
    return validarFirmaHmac(firmaHeader, payload, this.sendgridSecret);
  }

  public boolean validarTwilio(String firmaHeader, String payload) {
    return validarFirmaHmac(firmaHeader, payload, this.twilioSecret);
  }

  private boolean validarFirmaHmac(String firmaHeader, String payload, String secret) {
    if (secret == null || secret.isBlank()
        || firmaHeader == null || !firmaHeader.startsWith(PREFIJO_FIRMA)
        || payload == null) {
      return false;
    }
    String firmaRecibida = firmaHeader.substring(PREFIJO_FIRMA.length()).trim();
    if (firmaRecibida.isEmpty()) {
      return false;
    }
    String firmaEsperada = calcularHmacHex(secret, payload);
    return MessageDigest.isEqual(
        firmaEsperada.getBytes(StandardCharsets.UTF_8),
        firmaRecibida.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
  }

  private String calcularHmacHex(String secret, String payload) {
    try {
      Mac mac = Mac.getInstance(ALGORITMO_HMAC);
      SecretKeySpec keySpec = new SecretKeySpec(
          secret.getBytes(StandardCharsets.UTF_8), ALGORITMO_HMAC);
      mac.init(keySpec);
      byte[] hmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hmac);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("No se pudo calcular la firma HMAC-SHA256", ex);
    }
  }
}
