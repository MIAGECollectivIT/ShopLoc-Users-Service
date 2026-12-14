package fr.miage.collectivit.usersservice.dto;

import fr.miage.collectivit.usersservice.entity.CampaignCategory;
import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignRecurrenceType;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import fr.miage.collectivit.usersservice.entity.CampaignStatus;
import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import java.time.Instant;
import java.util.UUID;

public record PromotionalCampaignResponse(
    UUID publicId,
    String title,
    String subject,
    String htmlContent,
    CampaignCategory category,
    CampaignChannel channel,
    CampaignSegmentType segmentType,
    UUID targetStoreUid,
    Integer inactiveDays,
    Integer nearVfpMinPurchases,
    CampaignRecurrenceType recurrenceType,
    CampaignStatus status,
    Instant scheduledAt,
    Instant nextRunAt,
    Instant lastRunAt,
    int lastRecipientCount,
    int totalRecipientsReached,
    String lastError,
    String createdBy,
    Instant createdAt,
    Instant updatedAt) {

  public static PromotionalCampaignResponse fromEntity(PromotionalCampaign c) {
    return new PromotionalCampaignResponse(
        c.getPublicId(),
        c.getTitle(),
        c.getSubject(),
        c.getHtmlContent(),
        c.getCategory(),
        c.getChannel(),
        c.getSegmentType(),
        c.getTargetStoreUid(),
        c.getInactiveDays(),
        c.getNearVfpMinPurchases(),
        c.getRecurrenceType(),
        c.getStatus(),
        c.getScheduledAt(),
        c.getNextRunAt(),
        c.getLastRunAt(),
        c.getLastRecipientCount(),
        c.getTotalRecipientsReached(),
        c.getLastError(),
        c.getCreatedBy(),
        c.getCreatedAt(),
        c.getUpdatedAt());
  }
}
