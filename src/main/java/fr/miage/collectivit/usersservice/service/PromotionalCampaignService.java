package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.dto.AudiencePreviewRequest;
import fr.miage.collectivit.usersservice.dto.CampaignExecutionResponse;
import fr.miage.collectivit.usersservice.dto.CreateCampaignRequest;
import fr.miage.collectivit.usersservice.dto.PromotionalCampaignResponse;
import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignRecurrenceType;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import fr.miage.collectivit.usersservice.entity.CampaignStatus;
import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import fr.miage.collectivit.usersservice.repository.CampaignExecutionRepository;
import fr.miage.collectivit.usersservice.repository.PromotionalCampaignRepository;
import fr.miage.collectivit.usersservice.repository.UserCampaignNotificationRepository;
import fr.miage.collectivit.usersservice.service.mail.CampaignEmailService;
import fr.miage.collectivit.usersservice.service.mail.CampaignHtmlSanitizer;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Orchestrates promotional campaign creation, scheduling, recurrence management, and multi-channel
 * dispatch (HTML email + in-app notifications) (SLE-67 / SLE-346).
 */
@Service
@SuppressWarnings("PMD.TooManyMethods")
public class PromotionalCampaignService {

  private final PromotionalCampaignRepository campaignRepository;
  private final CampaignExecutionRepository executionRepository;
  private final CampaignAudienceService audienceService;
  private final CampaignExecutionDispatcher executionDispatcher;

  public PromotionalCampaignService(
      PromotionalCampaignRepository campaignRepository,
      CampaignExecutionRepository executionRepository,
      UserCampaignNotificationRepository notificationRepository,
      CampaignAudienceService audienceService,
      CampaignEmailService campaignEmailService) {
    this(
        campaignRepository,
        executionRepository,
        audienceService,
        new CampaignExecutionDispatcher(
            campaignRepository,
            executionRepository,
            notificationRepository,
            audienceService,
            campaignEmailService));
  }

  @Autowired
  public PromotionalCampaignService(
      PromotionalCampaignRepository campaignRepository,
      CampaignExecutionRepository executionRepository,
      CampaignAudienceService audienceService,
      CampaignExecutionDispatcher executionDispatcher) {
    this.campaignRepository = campaignRepository;
    this.executionRepository = executionRepository;
    this.audienceService = audienceService;
    this.executionDispatcher = executionDispatcher;
  }

  @Transactional(readOnly = true)
  public List<PromotionalCampaignResponse> listCampaigns() {
    return campaignRepository.findAllByOrderByCreatedAtDesc().stream()
        .map(PromotionalCampaignResponse::fromEntity)
        .toList();
  }

  @Transactional(readOnly = true)
  public PromotionalCampaignResponse getCampaign(UUID publicId) {
    return PromotionalCampaignResponse.fromEntity(findByPublicIdOrThrow(publicId));
  }

  @Transactional(readOnly = true)
  public List<CampaignExecutionResponse> getCampaignExecutions(UUID publicId) {
    PromotionalCampaign campaign = findByPublicIdOrThrow(publicId);
    return executionRepository.findTop20ByCampaignIdOrderByExecutedAtDesc(campaign.getId()).stream()
        .map(CampaignExecutionResponse::fromEntity)
        .toList();
  }

  @Transactional(readOnly = true)
  public int previewAudienceCount(AudiencePreviewRequest request) {
    CampaignChannel channel = request.channel() != null ? request.channel() : CampaignChannel.EMAIL;
    return audienceService
        .resolveEligibleRecipients(
            request.segmentType(),
            request.targetStoreUid(),
            request.inactiveDays(),
            request.nearVfpMinPurchases(),
            channel)
        .size();
  }

  @Transactional
  public PromotionalCampaignResponse createCampaign(
      CreateCampaignRequest request, String adminEmail) {
    validateSegmentParameters(request);
    CampaignRecurrenceType recurrence =
        request.recurrenceType() != null ? request.recurrenceType() : CampaignRecurrenceType.NONE;
    boolean sendNow = Boolean.TRUE.equals(request.sendNow());
    Instant now = Instant.now();
    Instant effectiveSchedule = request.scheduledAt() != null ? request.scheduledAt() : now;

    PromotionalCampaign campaign =
        PromotionalCampaign.builder()
            .publicId(UUID.randomUUID())
            .title(request.title().trim())
            .subject(request.subject().trim())
            .htmlContent(CampaignHtmlSanitizer.sanitize(request.htmlContent()))
            .category(request.category())
            .channel(request.channel())
            .segmentType(request.segmentType())
            .targetStoreUid(request.targetStoreUid())
            .inactiveDays(request.inactiveDays())
            .nearVfpMinPurchases(request.nearVfpMinPurchases())
            .recurrenceType(recurrence)
            .status(CampaignStatus.SCHEDULED)
            .scheduledAt(effectiveSchedule)
            .nextRunAt(sendNow ? now : effectiveSchedule)
            .createdBy(adminEmail)
            .build();

    PromotionalCampaign saved = campaignRepository.save(campaign);
    if (sendNow) {
      saved = executionDispatcher.execute(saved);
    }
    return PromotionalCampaignResponse.fromEntity(saved);
  }

  @Transactional
  public PromotionalCampaignResponse sendNow(UUID publicId) {
    PromotionalCampaign campaign = findByPublicIdOrThrow(publicId);
    if (campaign.getStatus() == CampaignStatus.CANCELLED) {
      throw new IllegalArgumentException("Impossible d'envoyer une campagne annulée.");
    }
    return PromotionalCampaignResponse.fromEntity(executionDispatcher.execute(campaign));
  }

  @Transactional
  public PromotionalCampaignResponse pauseCampaign(UUID publicId) {
    PromotionalCampaign campaign = findByPublicIdOrThrow(publicId);
    if (campaign.getStatus() == CampaignStatus.CANCELLED
        || campaign.getStatus() == CampaignStatus.SENT) {
      throw new IllegalArgumentException(
          "Seule une campagne programmée ou en cours peut être suspendue.");
    }
    campaign.setStatus(CampaignStatus.PAUSED);
    return PromotionalCampaignResponse.fromEntity(campaignRepository.save(campaign));
  }

  @Transactional
  public PromotionalCampaignResponse resumeCampaign(UUID publicId) {
    PromotionalCampaign campaign = findByPublicIdOrThrow(publicId);
    if (campaign.getStatus() != CampaignStatus.PAUSED) {
      throw new IllegalArgumentException("Seule une campagne suspendue peut être réactivée.");
    }
    Instant now = Instant.now();
    if (campaign.getNextRunAt() == null || campaign.getNextRunAt().isBefore(now)) {
      campaign.setNextRunAt(
          CampaignExecutionDispatcher.computeNextRun(now, campaign.getRecurrenceType()));
    }
    campaign.setStatus(CampaignStatus.SCHEDULED);
    return PromotionalCampaignResponse.fromEntity(campaignRepository.save(campaign));
  }

  @Transactional
  public PromotionalCampaignResponse cancelCampaign(UUID publicId) {
    PromotionalCampaign campaign = findByPublicIdOrThrow(publicId);
    campaign.setStatus(CampaignStatus.CANCELLED);
    campaign.setNextRunAt(null);
    return PromotionalCampaignResponse.fromEntity(campaignRepository.save(campaign));
  }

  @Transactional
  public int dispatchDueCampaigns() {
    List<PromotionalCampaign> dueCampaigns =
        campaignRepository.findByStatusAndNextRunAtLessThanEqual(
            CampaignStatus.SCHEDULED, Instant.now());
    int count = 0;
    for (PromotionalCampaign campaign : dueCampaigns) {
      executionDispatcher.execute(campaign);
      count++;
    }
    return count;
  }

  private static void validateSegmentParameters(CreateCampaignRequest request) {
    if (request.segmentType() == CampaignSegmentType.STORE_CUSTOMERS
        && request.targetStoreUid() == null) {
      throw new IllegalArgumentException(
          "L'identifiant du commerce partenaire est obligatoire pour le segment clients d'un"
              + " commerce.");
    }
  }

  private PromotionalCampaign findByPublicIdOrThrow(UUID publicId) {
    return campaignRepository
        .findByPublicId(publicId)
        .orElseThrow(
            () ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Campagne promotionnelle introuvable : " + publicId));
  }
}
