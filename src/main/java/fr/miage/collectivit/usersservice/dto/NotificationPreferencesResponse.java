package fr.miage.collectivit.usersservice.dto;
package fr.miage.collectivit.usersservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Modular email notification preferences for the authenticated user")
public record NotificationPreferencesResponse(
    @Schema(
            description =
                "Whether the merchant receives stock threshold / out-of-stock alert emails",
            example = "true")
        Boolean stockAlertsEnabled) {}
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Modular email notification preferences for the authenticated user")
public record NotificationPreferencesResponse(
    @Schema(
            description = "Whether the merchant receives stock threshold / out-of-stock alert emails",
            example = "true")
        Boolean stockAlertsEnabled) {}
