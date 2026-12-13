package fr.miage.collectivit.usersservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import fr.miage.collectivit.usersservice.entity.Client;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.entity.UserRole;
import fr.miage.collectivit.usersservice.repository.UserRepository;
import fr.miage.collectivit.usersservice.service.client.CampaignSegmentsClient;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CampaignAudienceServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private CampaignSegmentsClient segmentsClient;

  @InjectMocks private CampaignAudienceService audienceService;

  private User buildClient(UUID publicId, boolean marketingEmails, boolean inAppPromos) {
    return Client.builder()
        .publicId(publicId)
        .email(publicId + "@shoploc.fr")
        .passwordHash("hash")
        .firstName("Jean")
        .lastName("Dupont")
        .birthDate(LocalDate.of(1995, 1, 1))
        .role(UserRole.CLIENT)
        .marketingEmailsEnabled(marketingEmails)
        .inAppPromotionsEnabled(inAppPromos)
        .createdAt(Instant.now().minusSeconds(86400L * 60))
        .updatedAt(Instant.now())
        .build();
  }

  @Test
  void shouldResolveVfpMembersAndFilterByChannelPreferences() {
    UUID u1 = UUID.randomUUID();
    UUID u2 = UUID.randomUUID();
    when(segmentsClient.getActiveVfpUserIds()).thenReturn(List.of(u1.toString(), u2.toString()));
    when(userRepository.findActiveClientsByPublicIds(List.of(u1, u2)))
        .thenReturn(List.of(buildClient(u1, true, false), buildClient(u2, false, true)));

    List<User> emailRecipients =
        audienceService.resolveEligibleRecipients(
            CampaignSegmentType.VFP_MEMBERS, null, null, null, CampaignChannel.EMAIL);
    assertThat(emailRecipients).extracting(User::getPublicId).containsExactly(u1);

    List<User> inAppRecipients =
        audienceService.resolveEligibleRecipients(
            CampaignSegmentType.VFP_MEMBERS, null, null, null, CampaignChannel.IN_APP);
    assertThat(inAppRecipients).extracting(User::getPublicId).containsExactly(u2);

    List<User> bothRecipients =
        audienceService.resolveEligibleRecipients(
            CampaignSegmentType.VFP_MEMBERS, null, null, null, CampaignChannel.BOTH);
    assertThat(bothRecipients).extracting(User::getPublicId).containsExactlyInAnyOrder(u1, u2);
  }

  @Test
  void shouldResolveInactiveUsersExcludingActiveOnes() {
    UUID activeId = UUID.randomUUID();
    UUID inactiveId = UUID.randomUUID();
    when(segmentsClient.getActiveUserIdsSinceDays(30)).thenReturn(List.of(activeId.toString()));
    when(userRepository.findActiveClientsCreatedBefore(any(Instant.class)))
        .thenReturn(
            List.of(buildClient(activeId, true, true), buildClient(inactiveId, true, true)));

    List<User> result =
        audienceService.resolveEligibleRecipients(
            CampaignSegmentType.INACTIVE_USERS, null, 30, null, CampaignChannel.EMAIL);

    assertThat(result).extracting(User::getPublicId).containsExactly(inactiveId);
  }

  @Test
  void shouldResolveStoreCustomers() {
    UUID storeUid = UUID.randomUUID();
    UUID u1 = UUID.randomUUID();
    when(segmentsClient.getStoreCustomerIds(storeUid))
        .thenReturn(List.of(u1.toString(), "bad-uuid"));
    when(userRepository.findActiveClientsByPublicIds(List.of(u1)))
        .thenReturn(List.of(buildClient(u1, true, true)));

    List<User> result =
        audienceService.resolveEligibleRecipients(
            CampaignSegmentType.STORE_CUSTOMERS, storeUid, null, null, CampaignChannel.BOTH);

    assertThat(result).extracting(User::getPublicId).containsExactly(u1);
  }

  @Test
  void shouldResolveNearVfpUsersWithDefaultThreshold() {
    UUID u1 = UUID.randomUUID();
    when(segmentsClient.getNearVfpUserIds(eq(3))).thenReturn(List.of(u1.toString()));
    when(userRepository.findActiveClientsByPublicIds(List.of(u1)))
        .thenReturn(List.of(buildClient(u1, true, true)));

    List<User> result =
        audienceService.resolveEligibleRecipients(
            CampaignSegmentType.NEAR_VFP, null, null, null, CampaignChannel.EMAIL);

    assertThat(result).extracting(User::getPublicId).containsExactly(u1);
  }
}
