package fr.miage.collectivit.usersservice.service.impl;

import fr.miage.collectivit.usersservice.dto.UserCampaignNotificationResponse;
import fr.miage.collectivit.usersservice.entity.UserCampaignNotification;
import fr.miage.collectivit.usersservice.repository.UserCampaignNotificationRepository;
import fr.miage.collectivit.usersservice.service.UserCampaignNotificationService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserCampaignNotificationServiceImpl implements UserCampaignNotificationService {

  private final UserCampaignNotificationRepository notificationRepository;

  @Override
  @Transactional(readOnly = true)
  public List<UserCampaignNotificationResponse> listUserNotifications(UUID userPublicId) {
    return notificationRepository.findTop30ByUserPublicIdOrderByCreatedAtDesc(userPublicId).stream()
        .map(UserCampaignNotificationResponse::fromEntity)
        .toList();
  }

  @Override
  @Transactional
  public UserCampaignNotificationResponse markAsRead(UUID notificationUid, UUID userPublicId) {
    UserCampaignNotification notification =
        notificationRepository
            .findByUidAndUserPublicId(notificationUid, userPublicId)
            .orElseThrow(
                () ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification introuvable : " + notificationUid));
    if (!notification.isRead()) {
      notification.setRead(true);
      notification.setReadAt(Instant.now());
      notification = notificationRepository.save(notification);
    }
    return UserCampaignNotificationResponse.fromEntity(notification);
  }

  @Override
  @Transactional
  public int markAllAsRead(UUID userPublicId) {
    return notificationRepository.markAllReadByUserPublicId(userPublicId, Instant.now());
  }
}
