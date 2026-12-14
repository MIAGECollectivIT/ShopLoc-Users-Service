package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.AudiencePreviewRequest;
import fr.miage.collectivit.usersservice.dto.CampaignExecutionResponse;
import fr.miage.collectivit.usersservice.dto.CreateCampaignRequest;
import fr.miage.collectivit.usersservice.dto.PromotionalCampaignResponse;
import fr.miage.collectivit.usersservice.security.JwtAuthInterceptor;
import fr.miage.collectivit.usersservice.security.RoleAccessChecker;
import fr.miage.collectivit.usersservice.service.PromotionalCampaignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/admin/campaigns", "/api/v1/admin/campaigns"})
@RequiredArgsConstructor
@Tag(
    name = "Admin Promotional Campaigns",
    description = "Création, ciblage, planification et suivi des campagnes promotionnelles")
public class AdminCampaignController {

  private final PromotionalCampaignService campaignService;

  @GetMapping
  @Operation(
      summary = "Lister toutes les campagnes promotionnelles",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<List<PromotionalCampaignResponse>> listCampaigns(
      HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.listCampaigns());
  }

  @GetMapping("/{publicId}")
  @Operation(
      summary = "Consulter une campagne promotionnelle",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<PromotionalCampaignResponse> getCampaign(
      @PathVariable UUID publicId, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.getCampaign(publicId));
  }

  @GetMapping("/{publicId}/executions")
  @Operation(
      summary = "Consulter l'historique d'exécution d'une campagne",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<List<CampaignExecutionResponse>> getExecutions(
      @PathVariable UUID publicId, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.getCampaignExecutions(publicId));
  }

  @PostMapping("/preview-audience")
  @Operation(
      summary = "Estimer le nombre de destinataires éligibles pour un segment",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<Map<String, Integer>> previewAudience(
      @Valid @RequestBody AudiencePreviewRequest body, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(
        Map.of("estimatedRecipients", campaignService.previewAudienceCount(body)));
  }

  @PostMapping
  @Operation(
      summary = "Créer et planifier ou envoyer une campagne promotionnelle",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<PromotionalCampaignResponse> createCampaign(
      @Valid @RequestBody CreateCampaignRequest body, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    String adminEmail = (String) request.getAttribute(JwtAuthInterceptor.ATTR_USER_EMAIL);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(campaignService.createCampaign(body, adminEmail));
  }

  @PostMapping("/{publicId}/send-now")
  @Operation(
      summary = "Déclencher l'envoi immédiat d'une campagne",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<PromotionalCampaignResponse> sendNow(
      @PathVariable UUID publicId, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.sendNow(publicId));
  }

  @PostMapping("/{publicId}/pause")
  @Operation(
      summary = "Suspendre une campagne programmée ou récurrente",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<PromotionalCampaignResponse> pauseCampaign(
      @PathVariable UUID publicId, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.pauseCampaign(publicId));
  }

  @PostMapping("/{publicId}/resume")
  @Operation(
      summary = "Réactiver une campagne suspendue",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<PromotionalCampaignResponse> resumeCampaign(
      @PathVariable UUID publicId, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.resumeCampaign(publicId));
  }

  @PostMapping("/{publicId}/cancel")
  @Operation(
      summary = "Annuler une campagne programmée ou récurrente",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<PromotionalCampaignResponse> cancelCampaign(
      @PathVariable UUID publicId, HttpServletRequest request) {
    RoleAccessChecker.requireAdmin(request);
    return ResponseEntity.ok(campaignService.cancelCampaign(publicId));
  }
}
