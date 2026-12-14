package fr.miage.collectivit.usersservice.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;

/** Shared stateless HMAC-SHA256 helper for one-click email unsubscription tokens. */
final class HmacUnsubscribeTokenSupport {

  private static final String HMAC_ALGORITHM = "HmacSHA256";
  private static final int EPHEMERAL_KEY_BYTES = 32;

  private HmacUnsubscribeTokenSupport() {}

  static byte[] resolveSecretKey(String explicitSecret, String propertyName, Logger log) {
    if (explicitSecret != null && !explicitSecret.isBlank()) {
      return sha256(explicitSecret.getBytes(StandardCharsets.UTF_8));
    }
    if (log.isWarnEnabled()) {
      log.warn("{} is not configured; using ephemeral random HMAC key.", propertyName);
    }
    byte[] randomKey = new byte[EPHEMERAL_KEY_BYTES];
    new SecureRandom().nextBytes(randomKey);
    return randomKey;
  }

  static String generateToken(UUID userId, byte[] secretKeyBytes) {
    if (userId == null) {
      throw new IllegalArgumentException("userId must not be null");
    }
    try {
      Mac mac = Mac.getInstance(HMAC_ALGORITHM);
      mac.init(new SecretKeySpec(secretKeyBytes, HMAC_ALGORITHM));
      byte[] digest = mac.doFinal(userId.toString().getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("Failed to compute unsubscribe HMAC", ex);
    }
  }

  static boolean isValidToken(UUID userId, String token, byte[] secretKeyBytes) {
    if (userId == null || token == null || token.isBlank()) {
      return false;
    }
    String expected = generateToken(userId, secretKeyBytes);
    return MessageDigest.isEqual(
        expected.getBytes(StandardCharsets.UTF_8), token.trim().getBytes(StandardCharsets.UTF_8));
  }

  private static byte[] sha256(byte[] input) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(input);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
