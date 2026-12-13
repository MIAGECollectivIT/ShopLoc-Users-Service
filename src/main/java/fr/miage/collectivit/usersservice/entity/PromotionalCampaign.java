package fr.miage.collectivit.usersservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "promotional_campaigns")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SuppressWarnings("PMD.TooManyFields")
public class PromotionalCampaign {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "public_id", nullable = false, unique = true)
  private UUID publicId;

  @Column(nullable = false, length = 180)
  private String title;

  @Column(nullable = false, length = 255)
  private String subject;

  @Column(name = "html_content", nullable = false, columnDefinition = "TEXT")
  private String htmlContent;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private CampaignCategory category;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private CampaignChannel channel;

  @Enumerated(EnumType.STRING)
  @Column(name = "segment_type", nullable = false, length = 40)
  private CampaignSegmentType segmentType;

  @Column(name = "target_store_uid")
  private UUID targetStoreUid;

  @Column(name = "inactive_days")
  private Integer inactiveDays;

  @Column(name = "near_vfp_min_purchases")
  private Integer nearVfpMinPurchases;

  @Enumerated(EnumType.STRING)
  @Column(name = "recurrence_type", nullable = false, length = 20)
  @Builder.Default
  private CampaignRecurrenceType recurrenceType = CampaignRecurrenceType.NONE;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  @Builder.Default
  private CampaignStatus status = CampaignStatus.SCHEDULED;

  @Column(name = "scheduled_at")
  private Instant scheduledAt;

  @Column(name = "next_run_at")
  private Instant nextRunAt;

  @Column(name = "last_run_at")
  private Instant lastRunAt;

  @Column(name = "last_recipient_count", nullable = false)
  private int lastRecipientCount;

  @Column(name = "total_recipients_reached", nullable = false)
  private int totalRecipientsReached;

  @Column(name = "last_error", columnDefinition = "TEXT")
  private String lastError;

  @Column(name = "created_by", length = 255)
  private String createdBy;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @PrePersist
  void onCreate() {
    Instant now = Instant.now();
    if (publicId == null) {
      publicId = UUID.randomUUID();
    }
    if (createdAt == null) {
      createdAt = now;
    }
    if (updatedAt == null) {
      updatedAt = now;
    }
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = Instant.now();
  }
}
