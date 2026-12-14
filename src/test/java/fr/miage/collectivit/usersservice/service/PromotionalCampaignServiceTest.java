package fr.miage.collectivit.usersservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.collectivit.usersservice.dto.CreateCampaignRequest;
import fr.miage.collectivit.usersservice.dto.PromotionalCampaignResponse;
import fr.miage.collectivit.usersservice.entity.CampaignCategory;
import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignExecution;
import fr.miage.collectivit.usersservice.entity.CampaignRecurrenceType;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import fr.miage.collectivit.usersservice.entity.CampaignStatus;
import fr.miage.collectivit.usersservice.entity.Client;
import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.entity.UserRole;
import fr.miage.collectivit.usersservice.repository.CampaignExecutionRepository;
import fr.miage.collectivit.usersservice.repository.PromotionalCampaignRepository;
import fr.miage.collectivit.usersservice.repository.UserCampaignNotificationRepository;
import fr.miage.collectivit.usersservice.service.mail.CampaignEmailService;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PromotionalCampaignServiceTest {

  @Mock private PromotionalCampaignRepository campaignRepository;
  @Mock private CampaignExecutionRepository executionRepository;
  @Mock private UserCampaignNotificationRepository notificationRepository;
  @Mock private CampaignAudienceService audienceService;
  @Mock private CampaignEmailService campaignEmailService;

  @InjectMocks private PromotionalCampaignService campaignService;

  private User sampleClient(boolean emailOptIn, boolean inAppOptIn) {
    return Client.builder()
        .publicId(UUID.randomUUID())
        .email("client@shoploc.fr")
        .passwordHash("hash")
        .firstName("Alice")
        .lastName("Martin")
        .birthDate(LocalDate.of(1995, 5, 12))
        .role(UserRole.CLIENT)
        .marketingEmailsEnabled(emailOptIn)
        .inAppPromotionsEnabled(inAppOptIn)
        .createdAt(Instant.now().minusSeconds(86400L * 40))
        .updatedAt(Instant.now())
        .build();
  }

  @Test
  void shouldCreateAndDispatchImmediateOneShotCampaign() {
    User client = sampleClient(true, true);
    when(campaignRepository.save(any(PromotionalCampaign.class)))
        .thenAnswer(
            inv -> {
              PromotionalCampaign c = inv.getArgument(0);
              if (c.getId() == null) {
                c.setId(1L);
              }
              return c;
            });
    when(audienceService.resolveEligibleRecipients(
            CampaignSegmentType.VFP_MEMBERS, null, null, null, CampaignChannel.BOTH))
        .thenReturn(List.of(client));
    when(executionRepository.save(any(CampaignExecution.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    CreateCampaignRequest request =
        new CreateCampaignRequest(
            "Promo VFP",
            "Offre exclusive VFP",
            "<p>Bonjour {{firstName}}</p>",
            CampaignCategory.PROMOTION,
            CampaignChannel.BOTH,
            CampaignSegmentType.VFP_MEMBERS,
            null,
            null,
            null,
            CampaignRecurrenceType.NONE,
            null,
            true);

    PromotionalCampaignResponse response =
        campaignService.createCampaign(request, "admin@shoploc.fr");

    assertThat(response.status()).isEqualTo(CampaignStatus.SENT);
    assertThat(response.lastRecipientCount()).isEqualTo(1);
    assertThat(response.totalRecipientsReached()).isEqualTo(1);
    verify(campaignEmailService).sendCampaignEmail(eq(client), any(PromotionalCampaign.class));
    verify(notificationRepository).saveAll(any());
    verify(executionRepository).save(any(CampaignExecution.class));
  }

  @Test
  void shouldScheduleCampaignWithoutImmediateDispatchWhenSendNowIsFalse() {
    Instant future = Instant.now().plusSeconds(3600);
    when(campaignRepository.save(any(PromotionalCampaign.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    CreateCampaignRequest request =
        new CreateCampaignRequest(
            "Enquête",
            "Votre avis compte",
            "<p>Merci</p>",
            CampaignCategory.SATISFACTION_SURVEY,
            CampaignChannel.EMAIL,
            CampaignSegmentType.ALL_CLIENTS,
            null,
            null,
            null,
            CampaignRecurrenceType.WEEKLY,
            future,
            false);

    PromotionalCampaignResponse response =
        campaignService.createCampaign(request, "admin@shoploc.fr");

    assertThat(response.status()).isEqualTo(CampaignStatus.SCHEDULED);
    assertThat(response.nextRunAt()).isEqualTo(future);
    assertThat(response.lastRecipientCount()).isZero();
  }

  @Test
  void shouldDispatchDueRecurringCampaignAndComputeNextRun() {
    Instant now = Instant.now().minusSeconds(60);
    PromotionalCampaign due =
        PromotionalCampaign.builder()
            .id(10L)
            .publicId(UUID.randomUUID())
            .title("Réactivation")
            .subject("Revenez nous voir")
            .htmlContent("<p>Promo</p>")
            .category(CampaignCategory.REACTIVATION)
            .channel(CampaignChannel.IN_APP)
            .segmentType(CampaignSegmentType.INACTIVE_USERS)
            .inactiveDays(30)
            .recurrenceType(CampaignRecurrenceType.DAILY)
            .status(CampaignStatus.SCHEDULED)
            .nextRunAt(now)
            .build();

    User client = sampleClient(false, true);
    when(campaignRepository.findByStatusAndNextRunAtLessThanEqual(
            eq(CampaignStatus.SCHEDULED), any(Instant.class)))
        .thenReturn(List.of(due));
    when(audienceService.resolveEligibleRecipients(
            CampaignSegmentType.INACTIVE_USERS, null, 30, null, CampaignChannel.IN_APP))
        .thenReturn(List.of(client));
    when(campaignRepository.save(any(PromotionalCampaign.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    when(executionRepository.save(any(CampaignExecution.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    int processed = campaignService.dispatchDueCampaigns();

    assertThat(processed).isEqualTo(1);
    ArgumentCaptor<PromotionalCampaign> captor = ArgumentCaptor.forClass(PromotionalCampaign.class);
    verify(campaignRepository).save(captor.capture());
    assertThat(captor.getValue().getStatus()).isEqualTo(CampaignStatus.SCHEDULED);
    assertThat(captor.getValue().getNextRunAt()).isAfter(now);
    assertThat(captor.getValue().getTotalRecipientsReached()).isEqualTo(1);
  }

  @Test
  void shouldPauseResumeAndCancelCampaign() {
    UUID id = UUID.randomUUID();
    PromotionalCampaign campaign =
        PromotionalCampaign.builder()
            .id(2L)
            .publicId(id)
            .title("Test")
            .subject("Sujet")
            .htmlContent("<p>Hi</p>")
            .category(CampaignCategory.PROMOTION)
            .channel(CampaignChannel.EMAIL)
            .segmentType(CampaignSegmentType.ALL_CLIENTS)
            .recurrenceType(CampaignRecurrenceType.WEEKLY)
            .status(CampaignStatus.SCHEDULED)
            .nextRunAt(Instant.now().plusSeconds(7200))
            .build();

    when(campaignRepository.findByPublicId(id)).thenReturn(Optional.of(campaign));
    when(campaignRepository.save(any(PromotionalCampaign.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    assertThat(campaignService.pauseCampaign(id).status()).isEqualTo(CampaignStatus.PAUSED);
    assertThat(campaignService.resumeCampaign(id).status()).isEqualTo(CampaignStatus.SCHEDULED);
    assertThat(campaignService.cancelCampaign(id).status()).isEqualTo(CampaignStatus.CANCELLED);
  }

  @Test
  void shouldSanitizeMaliciousHtmlWhenCreatingCampaign() {
    CreateCampaignRequest request =
        new CreateCampaignRequest(
            "Campagne XSS",
            "Sujet",
            "<p>Bonjour</p><script>alert(1)</script><img src=\"x\" onerror=\"alert(2)\">"
                + "<a href=\"javascript:alert(3)\">Lien</a><iframe src=\"https://evil.test\"></iframe>",
            CampaignCategory.PROMOTION,
            CampaignChannel.BOTH,
            CampaignSegmentType.ALL_CLIENTS,
            null,
            null,
            null,
            CampaignRecurrenceType.NONE,
            null,
            false);

    when(campaignRepository.save(any(PromotionalCampaign.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    PromotionalCampaignResponse response =
        campaignService.createCampaign(request, "admin@shoploc.fr");

    assertThat(response.htmlContent()).contains("<p>Bonjour</p>");
    assertThat(response.htmlContent()).doesNotContain("<script");
    assertThat(response.htmlContent()).doesNotContain("onerror");
    assertThat(response.htmlContent()).doesNotContain("javascript:");
    assertThat(response.htmlContent()).doesNotContain("<iframe");
  }
}
