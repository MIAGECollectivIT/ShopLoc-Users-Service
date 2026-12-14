package fr.miage.collectivit.usersservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.collectivit.usersservice.dto.UserCampaignNotificationResponse;
import fr.miage.collectivit.usersservice.entity.CampaignCategory;
import fr.miage.collectivit.usersservice.entity.UserCampaignNotification;
import fr.miage.collectivit.usersservice.repository.UserCampaignNotificationRepository;
import fr.miage.collectivit.usersservice.service.impl.UserCampaignNotificationServiceImpl;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UserCampaignNotificationServiceTest {

  @Mock private UserCampaignNotificationRepository notificationRepository;

  @InjectMocks private UserCampaignNotificationServiceImpl service;

  @Test
  void listUserNotificationsMapsEntities() {
    UUID userPublicId = UUID.randomUUID();
    UserCampaignNotification entity =
        UserCampaignNotification.builder()
            .uid(UUID.randomUUID())
            .campaignPublicId(UUID.randomUUID())
            .userPublicId(userPublicId)
            .category(CampaignCategory.PROMOTION)
            .title("Promo")
            .message("Message")
            .htmlContent("<p>Hello</p>")
            .read(false)
            .createdAt(Instant.now())
            .build();
    when(notificationRepository.findTop30ByUserPublicIdOrderByCreatedAtDesc(userPublicId))
        .thenReturn(List.of(entity));

    List<UserCampaignNotificationResponse> result = service.listUserNotifications(userPublicId);

    assertEquals(1, result.size());
    assertEquals("Promo", result.getFirst().title());
  }

  @Test
  void markAsReadMarksUnreadNotificationAndSaves() {
    UUID userPublicId = UUID.randomUUID();
    UUID uid = UUID.randomUUID();
    UserCampaignNotification entity =
        UserCampaignNotification.builder()
            .uid(uid)
            .campaignPublicId(UUID.randomUUID())
            .userPublicId(userPublicId)
            .category(CampaignCategory.PROMOTION)
            .title("Promo")
            .message("Message")
            .htmlContent("<p>Hello</p>")
            .read(false)
            .createdAt(Instant.now())
            .build();
    when(notificationRepository.findByUidAndUserPublicId(uid, userPublicId))
        .thenReturn(Optional.of(entity));
    when(notificationRepository.save(entity)).thenReturn(entity);

    UserCampaignNotificationResponse response = service.markAsRead(uid, userPublicId);

    assertTrue(response.read());
    verify(notificationRepository).save(entity);
  }

  @Test
  void markAsReadThrowsNotFoundWhenMissing() {
    UUID userPublicId = UUID.randomUUID();
    UUID uid = UUID.randomUUID();
    when(notificationRepository.findByUidAndUserPublicId(uid, userPublicId))
        .thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> service.markAsRead(uid, userPublicId));
  }

  @Test
  void markAllAsReadDelegatesToRepository() {
    UUID userPublicId = UUID.randomUUID();
    when(notificationRepository.markAllReadByUserPublicId(eq(userPublicId), any(Instant.class)))
        .thenReturn(3);

    assertEquals(3, service.markAllAsRead(userPublicId));
  }
}
