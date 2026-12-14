package fr.miage.collectivit.usersservice.dto;

import fr.miage.collectivit.usersservice.entity.CampaignExecution;
import java.time.Instant;
import java.util.UUID;

public record CampaignExecutionResponse(
    UUID publicId,
    Instant executedAt,
    String status,
    int recipientCount,
    int emailsSent,
    int inAppSent,
    int failureCount,
    String errorMessage) {

  public static CampaignExecutionResponse fromEntity(CampaignExecution e) {
    return new CampaignExecutionResponse(
        e.getPublicId(),
        e.getExecutedAt(),
        e.getStatus(),
        e.getRecipientCount(),
        e.getEmailsSent(),
        e.getInAppSent(),
        e.getFailureCount(),
        e.getErrorMessage());
  }
}
