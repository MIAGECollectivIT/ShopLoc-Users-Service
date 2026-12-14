package fr.miage.collectivit.usersservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import fr.miage.collectivit.usersservice.controller.UserNotificationPreferencesController;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class StockAlertUnsubscribeTokenServiceTest {

  @Mock private UserProfileService userProfileService;

  @Test
  void shouldValidateTokenAndUnsubscribeUser() {
    StockAlertUnsubscribeTokenService tokenService =
        new StockAlertUnsubscribeTokenService("shared-secret", "");
    UserNotificationPreferencesController controller =
        new UserNotificationPreferencesController(userProfileService, tokenService);
    UUID userId = UUID.randomUUID();
    String validToken = tokenService.generateToken(userId);

    assertThat(tokenService.isValidToken(userId, validToken)).isTrue();
    assertThat(tokenService.isValidToken(UUID.randomUUID(), validToken)).isFalse();

    ResponseEntity<Map<String, String>> okResponse =
        controller.unsubscribeStockAlerts(userId, "Bearer " + validToken);
    assertThat(okResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(okResponse.getBody()).containsEntry("status", "unsubscribed");
    verify(userProfileService).unsubscribeStockAlerts(userId);

    ResponseEntity<Map<String, String>> badResponse =
        controller.unsubscribeStockAlerts(userId, "Bearer bad-token");
    assertThat(badResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(badResponse.getBody()).containsEntry("status", "invalid");
    verify(userProfileService, never()).unsubscribeStockAlerts(UUID.randomUUID());
  }

  @Test
  void shouldNotDeriveDeterministicKeyFromPublicKeyWhenSecretIsBlank() {
    String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAtest";
    StockAlertUnsubscribeTokenService first = new StockAlertUnsubscribeTokenService("", publicKey);
    StockAlertUnsubscribeTokenService second = new StockAlertUnsubscribeTokenService("", publicKey);
    UUID userId = UUID.randomUUID();

    String token = first.generateToken(userId);
    assertThat(second.isValidToken(userId, token)).isFalse();
  }
}
