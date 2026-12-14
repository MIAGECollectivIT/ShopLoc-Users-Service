package fr.miage.collectivit.usersservice.dto;

/**
 * Strictly anonymized user profile summary for Observability Service CSV export (SLE-66). Contains
 * zero PII: userHash is a one-way SHA-256 digest used solely for server-side join with Sales.
 */
public record AnonymizedUserProfileStatDto(
    String userHash, String ageBracket, String status, String userCategory) {}

