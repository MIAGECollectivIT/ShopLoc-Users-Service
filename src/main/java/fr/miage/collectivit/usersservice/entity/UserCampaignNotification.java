package fr.miage.collectivit.usersservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_campaign_notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCampaignNotification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private UUID uid;

  @Column(name = "user_public_id", nullable = false)
  private UUID userPublicId;

  @Column(name = "campaign_public_id", nullable = false)
  private UUID campaignPublicId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private CampaignCategory category;

  @Column(nullable = false, length = 180)
  private String title;

  @Column(nullable = false, length = 500)
  private String message;

  @Column(name = "html_content", columnDefinition = "TEXT")
  private String htmlContent;

  @Column(name = "is_read", nullable = false)
  private boolean read;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "read_at")
  private Instant readAt;

  @PrePersist
  void onCreate() {
    if (uid == null) {
      uid = UUID.randomUUID();
    }
    if (createdAt == null) {
      createdAt = Instant.now();
    }
  }
}
