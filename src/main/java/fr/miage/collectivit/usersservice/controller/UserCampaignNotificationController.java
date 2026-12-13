package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.UserCampaignNotificationResponse;
import fr.miage.collectivit.usersservice.entity.UserCampaignNotification;
import fr.miage.collectivit.usersservice.exception.UnauthorizedException;
import fr.miage.collectivit.usersservice.repository.UserCampaignNotificationRepository;
import fr.miage.collectivit.usersservice.security.JwtAuthInterceptor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/v1/users/me/campaign-notifications")
@RequiredArgsConstructor
@Tag(
    name = "User Campaign Notifications",
    description = "Notifications in-app de campagnes promotionnelles et enquêtes")
public class UserCampaignNotificationController {

  private final UserCampaignNotificationRepository notificationRepository;

  @GetMapping
  @Operation(
      summary = "Lister les notifications promotionnelles in-app de l'utilisateur connecté",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<List<UserCampaignNotificationResponse>> listMyNotifications(
      HttpServletRequest request) {
    UUID userPublicId = resolveUserPublicId(request);
    return ResponseEntity.ok(
        notificationRepository.findTop30ByUserPublicIdOrderByCreatedAtDesc(userPublicId).stream()
            .map(UserCampaignNotificationResponse::fromEntity)
            .toList());
  }

  @PatchMapping("/{uid}/read")
  @Transactional
  @Operation(
      summary = "Marquer une notification promotionnelle comme lue",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<UserCampaignNotificationResponse> markRead(
      @PathVariable UUID uid, HttpServletRequest request) {
    UUID userPublicId = resolveUserPublicId(request);
    UserCampaignNotification notification =
        notificationRepository
            .findByUidAndUserPublicId(uid, userPublicId)
            .orElseThrow(
                () ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification introuvable : " + uid));
    if (!notification.isRead()) {
      notification.setRead(true);
      notification.setReadAt(Instant.now());
      notification = notificationRepository.save(notification);
    }
    return ResponseEntity.ok(UserCampaignNotificationResponse.fromEntity(notification));
  }

  @PostMapping("/read-all")
  @Transactional
  @Operation(
      summary = "Marquer toutes les notifications promotionnelles comme lues",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<Map<String, Integer>> markAllRead(HttpServletRequest request) {
    UUID userPublicId = resolveUserPublicId(request);
    int updated = notificationRepository.markAllReadByUserPublicId(userPublicId, Instant.now());
    return ResponseEntity.ok(Map.of("updatedCount", updated));
  }

  private static UUID resolveUserPublicId(HttpServletRequest request) {
    Object attr = request.getAttribute(JwtAuthInterceptor.ATTR_USER_ID);
    if (attr == null) {
      throw new UnauthorizedException("Authentification requise.");
    }
    try {
      return UUID.fromString(attr.toString().trim());
    } catch (IllegalArgumentException ex) {
      throw new ResponseStatusException(
          HttpStatus.UNAUTHORIZED, "Identifiant utilisateur invalide.", ex);
    }
  }
}
