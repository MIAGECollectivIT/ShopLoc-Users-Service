package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.UserCampaignNotificationResponse;
import fr.miage.collectivit.usersservice.security.AuthenticatedCallerResolver;
import fr.miage.collectivit.usersservice.service.UserCampaignNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users/me/campaign-notifications")
@RequiredArgsConstructor
@Tag(
    name = "User Campaign Notifications",
    description = "Notifications in-app de campagnes promotionnelles et enquêtes")
public class UserCampaignNotificationController {

  private final UserCampaignNotificationService notificationService;

  @GetMapping
  @Operation(
      summary = "Lister les notifications promotionnelles in-app de l'utilisateur connecté",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<List<UserCampaignNotificationResponse>> listMyNotifications(
      HttpServletRequest request) {
    UUID userPublicId = AuthenticatedCallerResolver.requireUserPublicId(request);
    return ResponseEntity.ok(notificationService.listUserNotifications(userPublicId));
  }

  @PatchMapping("/{uid}/read")
  @Operation(
      summary = "Marquer une notification promotionnelle comme lue",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<UserCampaignNotificationResponse> markRead(
      @PathVariable UUID uid, HttpServletRequest request) {
    UUID userPublicId = AuthenticatedCallerResolver.requireUserPublicId(request);
    return ResponseEntity.ok(notificationService.markAsRead(uid, userPublicId));
  }

  @PostMapping("/read-all")
  @Operation(
      summary = "Marquer toutes les notifications promotionnelles comme lues",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<Map<String, Integer>> markAllRead(HttpServletRequest request) {
    UUID userPublicId = AuthenticatedCallerResolver.requireUserPublicId(request);
    return ResponseEntity.ok(
        Map.of("updatedCount", notificationService.markAllAsRead(userPublicId)));
  }
}
