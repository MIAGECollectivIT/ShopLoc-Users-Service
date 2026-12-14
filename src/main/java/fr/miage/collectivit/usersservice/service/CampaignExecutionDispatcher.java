package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignExecution;
import fr.miage.collectivit.usersservice.entity.CampaignRecurrenceType;
import fr.miage.collectivit.usersservice.entity.CampaignStatus;
import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.entity.UserCampaignNotification;
import fr.miage.collectivit.usersservice.repository.CampaignExecutionRepository;
import fr.miage.collectivit.usersservice.repository.PromotionalCampaignRepository;
import fr.miage.collectivit.usersservice.repository.UserCampaignNotificationRepository;
import fr.miage.collectivit.usersservice.service.client.UserLoyaltyContext;
import fr.miage.collectivit.usersservice.service.mail.CampaignEmailService;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Executes a single promotional campaign dispatch across email and in-app channels. */
@Slf4j
@Component
@RequiredArgsConstructor
public class CampaignExecutionDispatcher {

  private final PromotionalCampaignRepository campaignRepository;
  private final CampaignExecutionRepository executionRepository;
  private final UserCampaignNotificationRepository notificationRepository;
  private final CampaignAudienceService audienceService;
  private final CampaignEmailService campaignEmailService;

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  public PromotionalCampaign execute(PromotionalCampaign campaign) {
    Instant runTime = Instant.now();
    campaign.setStatus(CampaignStatus.RUNNING);

    try {
      List<User> recipients =
          audienceService.resolveEligibleRecipients(
              campaign.getSegmentType(),
              campaign.getTargetStoreUid(),
              campaign.getInactiveDays(),
              campaign.getNearVfpMinPurchases(),
              campaign.getChannel());
      DispatchOutcome outcome = dispatchToRecipients(campaign, recipients);
      applySuccessOutcome(campaign, runTime, recipients.size(), outcome);
      recordExecution(campaign, runTime, recipients.size(), outcome);
    } catch (RuntimeException ex) {
      if (log.isErrorEnabled()) {
        log.error("Campaign {} execution failed: {}", campaign.getPublicId(), ex.getMessage(), ex);
      }
      String friendlyError = formatUserFriendlyError(ex);
      campaign.setStatus(CampaignStatus.FAILED);
      campaign.setLastRunAt(runTime);
      campaign.setLastError(friendlyError);
      executionRepository.save(
          CampaignExecution.builder()
              .campaign(campaign)
              .executedAt(runTime)
              .status("FAILED")
              .recipientCount(0)
              .emailsSent(0)
              .inAppSent(0)
              .failureCount(1)
              .errorMessage(friendlyError)
              .build());
    }

    return campaignRepository.save(campaign);
  }

  private DispatchOutcome dispatchToRecipients(
      PromotionalCampaign campaign, List<User> recipients) {
    boolean sendEmail =
        campaign.getChannel() == CampaignChannel.EMAIL
            || campaign.getChannel() == CampaignChannel.BOTH;
    boolean sendInApp =
        campaign.getChannel() == CampaignChannel.IN_APP
            || campaign.getChannel() == CampaignChannel.BOTH;

    int emailsSent = 0;
    int failures = 0;
    String lastError = null;
    List<UserCampaignNotification> inAppBatch = new ArrayList<>();
    Map<UUID, UserLoyaltyContext> loyaltyContexts =
        campaignEmailService.preloadLoyaltyContextsIfNeeded(campaign, recipients);

    for (User recipient : recipients) {
      UserLoyaltyContext ctx = loyaltyContexts.get(recipient.getPublicId());
      if (sendEmail && recipient.isMarketingEmailsEnabled()) {
        String err = trySendEmail(campaign, recipient, ctx);
        if (err == null) {
          emailsSent++;
        } else {
          failures++;
          lastError = err;
        }
      }
      if (sendInApp && recipient.isInAppPromotionsEnabled()) {
        inAppBatch.add(buildInAppNotification(campaign, recipient, ctx));
      }
    }

    if (!inAppBatch.isEmpty()) {
      notificationRepository.saveAll(inAppBatch);
    }
    return new DispatchOutcome(emailsSent, inAppBatch.size(), failures, lastError);
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  private String trySendEmail(
      PromotionalCampaign campaign, User recipient, UserLoyaltyContext preloadedContext) {
    try {
      if (preloadedContext != null) {
        campaignEmailService.sendCampaignEmail(recipient, campaign, preloadedContext);
      } else {
        campaignEmailService.sendCampaignEmail(recipient, campaign);
      }
      return null;
    } catch (RuntimeException ex) {
      if (log.isWarnEnabled()) {
        log.warn(
            "Campaign {} email failed for user {}: {}",
            campaign.getPublicId(),
            recipient.getPublicId(),
            ex.getMessage());
      }
      return formatUserFriendlyError(ex);
    }
  }

  private UserCampaignNotification buildInAppNotification(
      PromotionalCampaign campaign, User recipient, UserLoyaltyContext preloadedContext) {
    String personalizedHtml =
        preloadedContext != null
            ? campaignEmailService.renderInAppHtmlForRecipient(
                campaign, recipient, preloadedContext)
            : campaignEmailService.renderInAppHtmlForRecipient(campaign, recipient);
    return UserCampaignNotification.builder()
        .userPublicId(recipient.getPublicId())
        .campaignPublicId(campaign.getPublicId())
        .category(campaign.getCategory())
        .title(campaign.getTitle())
        .message(campaign.getSubject())
        .htmlContent(personalizedHtml != null ? personalizedHtml : campaign.getHtmlContent())
        .build();
  }

  private void applySuccessOutcome(
      PromotionalCampaign campaign, Instant runTime, int totalRecipients, DispatchOutcome outcome) {
    campaign.setLastRunAt(runTime);
    campaign.setLastRecipientCount(totalRecipients);
    campaign.setTotalRecipientsReached(campaign.getTotalRecipientsReached() + totalRecipients);
    campaign.setLastError(outcome.lastError());

    if (campaign.getRecurrenceType() != null
        && campaign.getRecurrenceType() != CampaignRecurrenceType.NONE) {
      campaign.setStatus(CampaignStatus.SCHEDULED);
      campaign.setNextRunAt(computeNextRun(runTime, campaign.getRecurrenceType()));
    } else {
      boolean allFailed =
          outcome.failures() > 0 && outcome.emailsSent() == 0 && outcome.inAppSent() == 0;
      campaign.setStatus(allFailed ? CampaignStatus.FAILED : CampaignStatus.SENT);
      campaign.setNextRunAt(null);
    }
  }

  private void recordExecution(
      PromotionalCampaign campaign, Instant runTime, int totalRecipients, DispatchOutcome outcome) {
    executionRepository.save(
        CampaignExecution.builder()
            .campaign(campaign)
            .executedAt(runTime)
            .status(outcome.failures() > 0 ? "PARTIAL" : "SENT")
            .recipientCount(totalRecipients)
            .emailsSent(outcome.emailsSent())
            .inAppSent(outcome.inAppSent())
            .failureCount(outcome.failures())
            .errorMessage(outcome.lastError())
            .build());
  }

  static Instant computeNextRun(Instant from, CampaignRecurrenceType recurrence) {
    if (recurrence == null || recurrence == CampaignRecurrenceType.NONE) {
      return null;
    }
    return switch (recurrence) {
      case DAILY -> from.plus(1, ChronoUnit.DAYS);
      case WEEKLY -> from.plus(7, ChronoUnit.DAYS);
      case MONTHLY -> ZonedDateTime.ofInstant(from, ZoneOffset.UTC).plusMonths(1).toInstant();
      case NONE -> null;
    };
  }

  private static String formatUserFriendlyError(Exception ex) {
    String msg = ex.getMessage();
    if (msg == null || msg.isBlank()) {
      return "Une erreur technique est survenue lors de l'envoi de la campagne.";
    }
    String lower = msg.toLowerCase(Locale.ROOT);
    if (lower.contains("mailconnectexception")
        || lower.contains("mail server connection failed")
        || lower.contains("connection refused")) {
      return "L'envoi des e-mails a échoué : le serveur SMTP était inaccessible.";
    }
    if (lower.contains("authenticationfailed") || lower.contains("535")) {
      return "L'envoi des e-mails a échoué : identifiants SMTP invalides.";
    }
    return msg;
  }

  private record DispatchOutcome(int emailsSent, int inAppSent, int failures, String lastError) {}
}
