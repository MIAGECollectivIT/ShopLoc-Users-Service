package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.dto.UserCampaignNotificationResponse;
import java.util.List;
import java.util.UUID;

/** Manages in-app promotional campaign notifications for authenticated users. */
public interface UserCampaignNotificationService {

  List<UserCampaignNotificationResponse> listUserNotifications(UUID userPublicId);

  UserCampaignNotificationResponse markAsRead(UUID notificationUid, UUID userPublicId);

  int markAllAsRead(UUID userPublicId);
}
