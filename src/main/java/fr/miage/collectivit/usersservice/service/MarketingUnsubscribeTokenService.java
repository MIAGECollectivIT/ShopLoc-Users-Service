package fr.miage.collectivit.usersservice.service;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Verifies stateless HMAC-SHA256 tokens for one-click promotional/newsletter email unsubscription
 * links.
 */
@Service
public class MarketingUnsubscribeTokenService {

  private static final Logger log = LoggerFactory.getLogger(MarketingUnsubscribeTokenService.class);

  private final byte[] secretKeyBytes;

  public MarketingUnsubscribeTokenService(
      @Value("${app.marketing.unsubscribe-secret:}") String explicitSecret) {
    this.secretKeyBytes =
        HmacUnsubscribeTokenSupport.resolveSecretKey(
            explicitSecret, "app.marketing.unsubscribe-secret", log);
  }

  public String generateToken(UUID userId) {
    return HmacUnsubscribeTokenSupport.generateToken(userId, secretKeyBytes);
  }

  public boolean isValidToken(UUID userId, String token) {
    return HmacUnsubscribeTokenSupport.isValidToken(userId, token, secretKeyBytes);
  }
}
