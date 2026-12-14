package fr.miage.collectivit.usersservice.service.client;

/** Loyalty and VFP metrics fetched from Loyalty Service for campaign personalization. */
public record UserLoyaltyContext(
    int pointsBalance,
    boolean isVfp,
    long vfpDaysRemaining,
    int vfpRemainingPurchases,
    int vfpMaintainPurchases) {

  public static UserLoyaltyContext empty() {
    return new UserLoyaltyContext(0, false, 0L, 10, 0);
  }
}
