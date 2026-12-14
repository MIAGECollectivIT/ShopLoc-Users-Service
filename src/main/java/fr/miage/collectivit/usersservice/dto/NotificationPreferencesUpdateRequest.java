package fr.miage.collectivit.usersservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Partial update payload for user notification preferences")
public record NotificationPreferencesUpdateRequest(
    @Schema(
            description = "Enable or disable stock alert emails for the merchant",
            example = "false")
        Boolean stockAlertsEnabled,
    @Schema(description = "Enable or disable promotional/newsletter emails", example = "false")
        Boolean marketingEmailsEnabled,
    @Schema(description = "Enable or disable in-app promotional notifications", example = "false")
        Boolean inAppPromotionsEnabled) {

  public NotificationPreferencesUpdateRequest(Boolean stockAlertsEnabled) {
    this(stockAlertsEnabled, null, null);
  }
}
