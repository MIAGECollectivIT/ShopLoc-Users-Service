package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.repository.UserRepository;
import fr.miage.collectivit.usersservice.service.client.CampaignSegmentsClient;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves eligible active client recipients for promotional campaigns by combining inter-service
 * segment criteria with user notification preferences and account status (SLE-345).
 */
@Service
@RequiredArgsConstructor
public class CampaignAudienceService {

  private static final int DEFAULT_INACTIVE_DAYS = 30;
  private static final int DEFAULT_NEAR_VFP_MIN_PURCHASES = 3;

  private final UserRepository userRepository;
  private final CampaignSegmentsClient segmentsClient;

  @Transactional(readOnly = true)
  public List<User> resolveEligibleRecipients(
      CampaignSegmentType segmentType,
      UUID storeUid,
      Integer inactiveDays,
      Integer nearVfpMinPurchases,
      CampaignChannel channel) {
    List<User> candidates =
        resolveSegmentCandidates(segmentType, storeUid, inactiveDays, nearVfpMinPurchases);
    CampaignChannel effectiveChannel = channel != null ? channel : CampaignChannel.EMAIL;
    return candidates.stream()
        .filter(u -> u.getRevokedAt() == null && !u.isLocked())
        .filter(u -> isChannelOptedIn(u, effectiveChannel))
        .toList();
  }

  private List<User> resolveSegmentCandidates(
      CampaignSegmentType segmentType,
      UUID storeUid,
      Integer inactiveDays,
      Integer nearVfpMinPurchases) {
    if (segmentType == null) {
      return List.of();
    }
    return switch (segmentType) {
      case ALL_CLIENTS -> userRepository.findAllActiveClients();
      case VFP_MEMBERS -> fetchClientsByStringIds(segmentsClient.getActiveVfpUserIds());
      case NEAR_VFP ->
          fetchClientsByStringIds(
              segmentsClient.getNearVfpUserIds(
                  resolvePositiveOrDefault(nearVfpMinPurchases, DEFAULT_NEAR_VFP_MIN_PURCHASES)));
      case STORE_CUSTOMERS ->
          storeUid == null
              ? List.of()
              : fetchClientsByStringIds(segmentsClient.getStoreCustomerIds(storeUid));
      case INACTIVE_USERS -> resolveInactiveUsers(inactiveDays);
    };
  }

  private List<User> resolveInactiveUsers(Integer inactiveDays) {
    int days = resolvePositiveOrDefault(inactiveDays, DEFAULT_INACTIVE_DAYS);
    Instant createdBefore = Instant.now().minus(days, ChronoUnit.DAYS);
    Set<String> activeIds = new HashSet<>(segmentsClient.getActiveUserIdsSinceDays(days));
    return userRepository.findActiveClientsCreatedBefore(createdBefore).stream()
        .filter(u -> u.getPublicId() != null && !activeIds.contains(u.getPublicId().toString()))
        .toList();
  }

  private static int resolvePositiveOrDefault(Integer value, int defaultValue) {
    return value != null && value > 0 ? value : defaultValue;
  }

  private List<User> fetchClientsByStringIds(List<String> rawIds) {
    if (rawIds == null || rawIds.isEmpty()) {
      return List.of();
    }
    List<UUID> uuids =
        rawIds.stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .map(CampaignAudienceService::parseUuidOrNull)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    if (uuids.isEmpty()) {
      return List.of();
    }
    return userRepository.findActiveClientsByPublicIds(uuids);
  }

  private static UUID parseUuidOrNull(String value) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }

  private static boolean isChannelOptedIn(User user, CampaignChannel channel) {
    return switch (channel) {
      case EMAIL -> user.isMarketingEmailsEnabled();
      case IN_APP -> user.isInAppPromotionsEnabled();
      case BOTH -> user.isMarketingEmailsEnabled() || user.isInAppPromotionsEnabled();
    };
  }
}
