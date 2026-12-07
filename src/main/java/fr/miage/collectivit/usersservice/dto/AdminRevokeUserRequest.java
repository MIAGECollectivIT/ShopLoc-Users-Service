package fr.miage.collectivit.usersservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to revoke a user account with optional audit reason")
public record AdminRevokeUserRequest(
    @Schema(
            description = "Administrative reason for revoking the account",
            example = "Fermeture définitive de l'activité")
        @Size(max = 500, message = "Le motif ne doit pas dépasser 500 caractères")
        String reason,
    @Schema(
            description = "Summary of store reassignments or revocations performed before revoking",
            example = "Boulangerie Le Moulin Doré -> réassignée à Marc Lambert")
        @Size(max = 2000)
        String storeResolutionSummary,
    @Schema(
            description = "Force revocation even if store links remain (default false)",
            example = "false")
        Boolean force) {}
