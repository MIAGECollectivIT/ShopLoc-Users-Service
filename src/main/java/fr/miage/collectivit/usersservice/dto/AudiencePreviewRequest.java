package fr.miage.collectivit.usersservice.dto;

import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AudiencePreviewRequest(
    @NotNull CampaignSegmentType segmentType,
    UUID targetStoreUid,
    Integer inactiveDays,
    Integer nearVfpMinPurchases,
    CampaignChannel channel) {}
