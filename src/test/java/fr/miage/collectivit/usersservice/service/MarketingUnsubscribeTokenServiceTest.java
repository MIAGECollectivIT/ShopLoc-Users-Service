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
class MarketingUnsubscribeTokenServiceTest {

  @Mock private UserProfileService userProfileService;

  @Test
  void shouldValidateTokenAndUnsubscribeUserFromMarketingEmails() {
    MarketingUnsubscribeTokenService tokenService =
        new MarketingUnsubscribeTokenService("marketing-secret");
    UserNotificationPreferencesController controller =
        new UserNotificationPreferencesController(userProfileService, tokenService);
    UUID userId = UUID.randomUUID();
    String validToken = tokenService.generateToken(userId);

    assertThat(tokenService.isValidToken(userId, validToken)).isTrue();
    assertThat(tokenService.isValidToken(UUID.randomUUID(), validToken)).isFalse();

    ResponseEntity<Map<String, String>> okResponse =
        controller.unsubscribeMarketingEmails(userId, "Bearer " + validToken);
    assertThat(okResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(okResponse.getBody()).containsEntry("status", "unsubscribed");
    verify(userProfileService).unsubscribeMarketingEmails(userId);

    ResponseEntity<Map<String, String>> badResponse =
        controller.unsubscribeMarketingEmails(userId, "Bearer bad-token");
    assertThat(badResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(badResponse.getBody()).containsEntry("status", "invalid");
    verify(userProfileService, never()).unsubscribeMarketingEmails(UUID.randomUUID());
  }

  @Test
  void shouldUseEphemeralKeyWhenSecretIsBlank() {
    MarketingUnsubscribeTokenService first = new MarketingUnsubscribeTokenService("");
    MarketingUnsubscribeTokenService second = new MarketingUnsubscribeTokenService("");
    UUID userId = UUID.randomUUID();

    String token = first.generateToken(userId);
    assertThat(second.isValidToken(userId, token)).isFalse();
  }
}
