package fr.miage.collectivit.usersservice.dto;

import fr.miage.collectivit.usersservice.entity.CampaignCategory;
import fr.miage.collectivit.usersservice.entity.UserCampaignNotification;
import java.time.Instant;
import java.util.UUID;

public record UserCampaignNotificationResponse(
    UUID uid,
    UUID campaignPublicId,
    CampaignCategory category,
    String title,
    String message,
    String htmlContent,
    boolean read,
    Instant createdAt,
    Instant readAt) {

  public static UserCampaignNotificationResponse fromEntity(UserCampaignNotification n) {
    return new UserCampaignNotificationResponse(
        n.getUid(),
        n.getCampaignPublicId(),
        n.getCategory(),
        n.getTitle(),
        n.getMessage(),
        n.getHtmlContent(),
        n.isRead(),
        n.getCreatedAt(),
        n.getReadAt());
  }
}
