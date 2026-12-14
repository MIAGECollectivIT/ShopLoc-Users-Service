package fr.miage.collectivit.usersservice.service.client;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Inter-service client for resolving target audience user IDs from Loyalty and Sales services. */
public interface CampaignSegmentsClient {

  List<String> getActiveVfpUserIds();

  List<String> getNearVfpUserIds(int minPurchases);

  List<String> getStoreCustomerIds(UUID storeUid);

  List<String> getActiveUserIdsSinceDays(int days);

  default UserLoyaltyContext getUserLoyaltyContext(UUID userPublicId) {
    return UserLoyaltyContext.empty();
  }

  default Map<UUID, UserLoyaltyContext> getUsersLoyaltyContext(List<UUID> userPublicIds) {
    return Map.of();
  }
}
