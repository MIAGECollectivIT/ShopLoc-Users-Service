package fr.miage.collectivit.usersservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    description = "Modular email and in-app notification preferences for the authenticated user")
public record NotificationPreferencesResponse(
    @Schema(
            description =
                "Whether the merchant receives stock threshold / out-of-stock alert emails",
            example = "true")
        Boolean stockAlertsEnabled,
    @Schema(
            description =
                "Whether the user receives promotional, reactivation or satisfaction survey emails",
            example = "true")
        Boolean marketingEmailsEnabled,
    @Schema(
            description =
                "Whether the user receives promotional notifications inside the application",
            example = "true")
        Boolean inAppPromotionsEnabled) {

  public NotificationPreferencesResponse(Boolean stockAlertsEnabled) {
    this(stockAlertsEnabled, true, true);
  }
}
