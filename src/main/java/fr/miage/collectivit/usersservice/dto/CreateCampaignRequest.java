package fr.miage.collectivit.usersservice.dto;

import fr.miage.collectivit.usersservice.entity.CampaignCategory;
import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignRecurrenceType;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record CreateCampaignRequest(
    @NotBlank(message = "Le titre est obligatoire") @Size(max = 180) String title,
    @NotBlank(message = "L'objet du message est obligatoire") @Size(max = 255) String subject,
    @NotBlank(message = "Le contenu HTML est obligatoire") String htmlContent,
    @NotNull(message = "La catégorie est obligatoire") CampaignCategory category,
    @NotNull(message = "Le canal d'envoi est obligatoire") CampaignChannel channel,
    @NotNull(message = "Le segment cible est obligatoire") CampaignSegmentType segmentType,
    UUID targetStoreUid,
    @Min(1) @Max(365) Integer inactiveDays,
    @Min(1) @Max(9) Integer nearVfpMinPurchases,
    CampaignRecurrenceType recurrenceType,
    Instant scheduledAt,
    Boolean sendNow) {}
