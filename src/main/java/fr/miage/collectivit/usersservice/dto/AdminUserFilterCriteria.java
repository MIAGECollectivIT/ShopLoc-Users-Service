package fr.miage.collectivit.usersservice.dto;

import fr.miage.collectivit.usersservice.entity.UserRole;
import java.time.Instant;

public record AdminUserFilterCriteria(
    String query,
    UserRole role,
    Boolean locked,
    Boolean revoked,
    Boolean eligibleForStore,
    Instant from,
    Instant to) {}
