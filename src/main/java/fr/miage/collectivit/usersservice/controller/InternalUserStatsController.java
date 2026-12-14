package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.AnonymizedUserProfileStatDto;
import fr.miage.collectivit.usersservice.security.RoleAccessChecker;
import fr.miage.collectivit.usersservice.service.InternalUserStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal endpoint exposing strictly anonymized user profile summaries (age bracket, status,
 * category) for Observability Service CSV export (SLE-66).
 */
@RestController
@RequestMapping({"/v1/users/internal/stats", "/api/v1/users/internal/stats"})
@RequiredArgsConstructor
@Tag(
    name = "Internal User Stats",
    description = "Données usagers anonymisées pour export CSV (SLE-66)")
public class InternalUserStatsController {

  private final InternalUserStatsService internalUserStatsService;

  @GetMapping("/anonymized-profiles")
  @Operation(
      summary = "Récupérer les profils usagers anonymisés",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<List<AnonymizedUserProfileStatDto>> getAnonymizedProfiles(
      HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(internalUserStatsService.getAnonymizedProfiles());
  }
}
