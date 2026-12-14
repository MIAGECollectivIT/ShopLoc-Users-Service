package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.NotificationPreferencesResponse;
import fr.miage.collectivit.usersservice.dto.NotificationPreferencesUpdateRequest;
import fr.miage.collectivit.usersservice.security.AuthenticatedCallerResolver;
import fr.miage.collectivit.usersservice.service.MarketingUnsubscribeTokenService;
import fr.miage.collectivit.usersservice.service.StockAlertUnsubscribeTokenService;
import fr.miage.collectivit.usersservice.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/users", "/api/v1/users"})
@Tag(
    name = "User Notification Preferences",
    description = "Operations related to email notification preferences and unsubscribes")
public class UserNotificationPreferencesController {

  private static final String HEADER_USER_ID = "X-User-Id";
  private static final String BEARER_PREFIX = "Bearer ";

  private final UserProfileService userProfileService;
  private final StockAlertUnsubscribeTokenService unsubscribeTokenService;
  private final MarketingUnsubscribeTokenService marketingUnsubscribeTokenService;

  public UserNotificationPreferencesController(
      UserProfileService userProfileService,
      StockAlertUnsubscribeTokenService unsubscribeTokenService) {
    this(userProfileService, unsubscribeTokenService, null);
  }

  public UserNotificationPreferencesController(
      UserProfileService userProfileService,
      MarketingUnsubscribeTokenService marketingUnsubscribeTokenService) {
    this(userProfileService, null, marketingUnsubscribeTokenService);
  }

  @Autowired
  public UserNotificationPreferencesController(
      UserProfileService userProfileService,
      StockAlertUnsubscribeTokenService unsubscribeTokenService,
      MarketingUnsubscribeTokenService marketingUnsubscribeTokenService) {
    this.userProfileService = userProfileService;
    this.unsubscribeTokenService = unsubscribeTokenService;
    this.marketingUnsubscribeTokenService = marketingUnsubscribeTokenService;
  }

  @GetMapping("/me/notification-preferences")
  @Operation(
      summary = "Get current user email notification preferences",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<NotificationPreferencesResponse> getNotificationPreferences(
      @RequestHeader(value = HEADER_USER_ID, required = false) String userIdHeader,
      HttpServletRequest servletRequest) {
    String authUserId = AuthenticatedCallerResolver.resolveAuthId(userIdHeader, servletRequest);
    return ResponseEntity.ok(userProfileService.getNotificationPreferences(authUserId));
  }

  @PatchMapping("/me/notification-preferences")
  @Operation(
      summary = "Update current user email notification preferences",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<NotificationPreferencesResponse> updateNotificationPreferences(
      @RequestBody NotificationPreferencesUpdateRequest request,
      @RequestHeader(value = HEADER_USER_ID, required = false) String userIdHeader,
      HttpServletRequest servletRequest) {
    String authUserId = AuthenticatedCallerResolver.resolveAuthId(userIdHeader, servletRequest);
    return ResponseEntity.ok(userProfileService.updateNotificationPreferences(authUserId, request));
  }

  @PostMapping(
      value = "/{userId}/stock-alerts/unsubscribe",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Unsubscribe user from stock alert emails via signed Bearer token")
  public ResponseEntity<Map<String, String>> unsubscribeStockAlerts(
      @PathVariable UUID userId,
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
    return unsubscribeWithToken(
        userId,
        authHeader,
        unsubscribeTokenService == null ? null : unsubscribeTokenService::isValidToken,
        userProfileService::unsubscribeStockAlerts,
        "Vous ne recevrez plus d'emails d'alerte de stock pour votre compte commerçant.");
  }

  @PostMapping(
      value = "/{userId}/marketing-emails/unsubscribe",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Unsubscribe user from promotional/newsletter emails via signed Bearer token")
  public ResponseEntity<Map<String, String>> unsubscribeMarketingEmails(
      @PathVariable UUID userId,
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
    return unsubscribeWithToken(
        userId,
        authHeader,
        marketingUnsubscribeTokenService == null
            ? null
            : marketingUnsubscribeTokenService::isValidToken,
        userProfileService::unsubscribeMarketingEmails,
        "Vous ne recevrez plus d'e-mails promotionnels, d'enquêtes ou de newsletters ShopLoc.");
  }

  private ResponseEntity<Map<String, String>> unsubscribeWithToken(
      UUID userId,
      String authHeader,
      BiPredicate<UUID, String> tokenValidator,
      Consumer<UUID> unsubscribeAction,
      String successMessage) {
    String token =
        authHeader != null && authHeader.startsWith(BEARER_PREFIX)
            ? authHeader.substring(BEARER_PREFIX.length()).trim()
            : "";
    if (tokenValidator == null || !tokenValidator.test(userId, token)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(
              Map.of(
                  "status",
                  "invalid",
                  "message",
                  "Ce lien de désabonnement est invalide ou a expiré."));
    }
    unsubscribeAction.accept(userId);
    return ResponseEntity.ok(Map.of("status", "unsubscribed", "message", successMessage));
  }
}
