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
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Verifies stateless HMAC-SHA256 tokens for one-click stock-alert email unsubscription links. */
@Service
public class StockAlertUnsubscribeTokenService {

  private static final Logger log =
      LoggerFactory.getLogger(StockAlertUnsubscribeTokenService.class);
  private static final String HMAC_ALGORITHM = "HmacSHA256";

  private final byte[] secretKeyBytes;

  public StockAlertUnsubscribeTokenService(
      @Value("${app.stock-alerts.unsubscribe-secret:}") String explicitSecret,
      @Value("${application.security.jwt.public-key:}") String ignoredJwtPublicKey) {
    this.secretKeyBytes = resolveSecretKey(explicitSecret);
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

  private static byte[] resolveSecretKey(String explicitSecret) {
    if (explicitSecret != null && !explicitSecret.isBlank()) {
      return sha256(explicitSecret.getBytes(StandardCharsets.UTF_8));
    }
    if (log.isWarnEnabled()) {
      log.warn(
          "app.stock-alerts.unsubscribe-secret is not configured; using ephemeral random HMAC key.");
    }
    byte[] randomKey = new byte[32];
    new SecureRandom().nextBytes(randomKey);
    return randomKey;
  }

  private static byte[] sha256(byte[] input) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(input);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
