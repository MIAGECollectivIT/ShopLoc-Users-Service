package fr.miage.collectivit.usersservice.service;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Verifies stateless HMAC-SHA256 tokens for one-click stock-alert email unsubscription links. */
@Service
public class StockAlertUnsubscribeTokenService {

  private static final Logger log =
      LoggerFactory.getLogger(StockAlertUnsubscribeTokenService.class);

  private final byte[] secretKeyBytes;

  public StockAlertUnsubscribeTokenService(
      @Value("${app.stock-alerts.unsubscribe-secret:}") String explicitSecret,
      @Value("${application.security.jwt.public-key:}") String ignoredJwtPublicKey) {
    this.secretKeyBytes =
        HmacUnsubscribeTokenSupport.resolveSecretKey(
            explicitSecret, "app.stock-alerts.unsubscribe-secret", log);
  }

  public String generateToken(UUID userId) {
    return HmacUnsubscribeTokenSupport.generateToken(userId, secretKeyBytes);
  }

  public boolean isValidToken(UUID userId, String token) {
    return HmacUnsubscribeTokenSupport.isValidToken(userId, token, secretKeyBytes);
  }
}
