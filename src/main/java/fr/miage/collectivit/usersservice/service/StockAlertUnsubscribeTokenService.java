package fr.miage.collectivit.usersservice.service;
package fr.miage.collectivit.usersservice.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Verifies stateless HMAC-SHA256 tokens for one-click stock-alert email unsubscription links. */
@Service
public class StockAlertUnsubscribeTokenService {

  private static final String HMAC_ALGORITHM = "HmacSHA256";

  private final byte[] secretKeyBytes;

  public StockAlertUnsubscribeTokenService(
      @Value("${app.stock-alerts.unsubscribe-secret:}") String explicitSecret,
      @Value("${application.security.jwt.public-key:}") String jwtPublicKey) {
    this.secretKeyBytes = resolveSecretKey(explicitSecret, jwtPublicKey);
  }

  public String generateToken(UUID userId) {
    if (userId == null) {
      throw new IllegalArgumentException("userId must not be null");
    }
    try {
      Mac mac = Mac.getInstance(HMAC_ALGORITHM);
      mac.init(new SecretKeySpec(secretKeyBytes, HMAC_ALGORITHM));
      byte[] digest = mac.doFinal(userId.toString().getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("Failed to compute stock alert unsubscribe HMAC", ex);
    }
  }

  public boolean isValidToken(UUID userId, String token) {
    if (userId == null || token == null || token.isBlank()) {
      return false;
    }
    String expected = generateToken(userId);
    return MessageDigest.isEqual(
        expected.getBytes(StandardCharsets.UTF_8), token.trim().getBytes(StandardCharsets.UTF_8));
  }

  private static byte[] resolveSecretKey(String explicitSecret, String jwtPublicKey) {
    if (explicitSecret != null && !explicitSecret.isBlank()) {
      return sha256(explicitSecret.getBytes(StandardCharsets.UTF_8));
    }
    String normalizedKey = normalizeKeyMaterial(jwtPublicKey);
    if (!normalizedKey.isBlank()) {
      return sha256(
          (normalizedKey + ":shoploc-stock-alert-unsubscribe").getBytes(StandardCharsets.UTF_8));
    }
    byte[] randomKey = new byte[32];
    new SecureRandom().nextBytes(randomKey);
    return randomKey;
  }

  private static String normalizeKeyMaterial(String rawKey) {
    if (rawKey == null || rawKey.isBlank()) {
      return "";
    }
    return rawKey
        .replace("-----BEGIN PUBLIC KEY-----", "")
        .replace("-----END PUBLIC KEY-----", "")
        .replace("\\n", "")
        .replaceAll("\\s+", "");
  }

  private static byte[] sha256(byte[] input) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(input);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Verifies stateless HMAC-SHA256 tokens for one-click stock-alert email unsubscription links.
 */
@Service
public class StockAlertUnsubscribeTokenService {

  private static final String HMAC_ALGORITHM = "HmacSHA256";

  private final byte[] secretKeyBytes;

  public StockAlertUnsubscribeTokenService(
      @Value("${app.stock-alerts.unsubscribe-secret:}") String explicitSecret,
      @Value("${application.security.jwt.public-key:}") String jwtPublicKey) {
    this.secretKeyBytes = resolveSecretKey(explicitSecret, jwtPublicKey);
  }

  public String generateToken(UUID userId) {
    if (userId == null) {
      throw new IllegalArgumentException("userId must not be null");
    }
    try {
      Mac mac = Mac.getInstance(HMAC_ALGORITHM);
      mac.init(new SecretKeySpec(secretKeyBytes, HMAC_ALGORITHM));
      byte[] digest = mac.doFinal(userId.toString().getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("Failed to compute stock alert unsubscribe HMAC", ex);
    }
  }

  public boolean isValidToken(UUID userId, String token) {
    if (userId == null || token == null || token.isBlank()) {
      return false;
    }
    String expected = generateToken(userId);
    return MessageDigest.isEqual(
        expected.getBytes(StandardCharsets.UTF_8), token.trim().getBytes(StandardCharsets.UTF_8));
  }

  private static byte[] resolveSecretKey(String explicitSecret, String jwtPublicKey) {
    if (explicitSecret != null && !explicitSecret.isBlank()) {
      return sha256(explicitSecret.getBytes(StandardCharsets.UTF_8));
    }
    String normalizedKey = normalizeKeyMaterial(jwtPublicKey);
    if (!normalizedKey.isBlank()) {
      return sha256(
          (normalizedKey + ":shoploc-stock-alert-unsubscribe").getBytes(StandardCharsets.UTF_8));
    }
    byte[] randomKey = new byte[32];
    new SecureRandom().nextBytes(randomKey);
    return randomKey;
  }

  private static String normalizeKeyMaterial(String rawKey) {
    if (rawKey == null || rawKey.isBlank()) {
      return "";
    }
    return rawKey
        .replace("-----BEGIN PUBLIC KEY-----", "")
        .replace("-----END PUBLIC KEY-----", "")
        .replace("\\n", "")
        .replaceAll("\\s+", "");
  }

  private static byte[] sha256(byte[] input) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(input);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
