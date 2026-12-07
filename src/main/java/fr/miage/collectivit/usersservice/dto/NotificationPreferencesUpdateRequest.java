package fr.miage.collectivit.usersservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Partial update payload for user email notification preferences")
public record NotificationPreferencesUpdateRequest(
    @Schema(
            description = "Enable or disable stock alert emails for the merchant",
            example = "false")
        Boolean stockAlertsEnabled) {}
