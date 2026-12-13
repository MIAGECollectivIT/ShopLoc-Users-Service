package fr.miage.collectivit.usersservice.repository;

import fr.miage.collectivit.usersservice.entity.UserCampaignNotification;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCampaignNotificationRepository
    extends JpaRepository<UserCampaignNotification, Long> {

  List<UserCampaignNotification> findTop30ByUserPublicIdOrderByCreatedAtDesc(UUID userPublicId);

  Optional<UserCampaignNotification> findByUidAndUserPublicId(UUID uid, UUID userPublicId);

  @Modifying
  @Query(
      "UPDATE UserCampaignNotification n SET n.read = true, n.readAt = :readAt "
          + "WHERE n.userPublicId = :userPublicId AND n.read = false")
  int markAllReadByUserPublicId(
      @Param("userPublicId") UUID userPublicId, @Param("readAt") Instant readAt);
}
