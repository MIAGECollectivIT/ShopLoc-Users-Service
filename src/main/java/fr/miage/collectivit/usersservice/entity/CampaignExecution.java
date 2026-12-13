package fr.miage.collectivit.usersservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "campaign_executions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignExecution {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "public_id", nullable = false, unique = true)
  private UUID publicId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "campaign_id", nullable = false)
  private PromotionalCampaign campaign;

  @Column(name = "executed_at", nullable = false)
  private Instant executedAt;

  @Column(nullable = false, length = 20)
  private String status;

  @Column(name = "recipient_count", nullable = false)
  private int recipientCount;

  @Column(name = "emails_sent", nullable = false)
  private int emailsSent;

  @Column(name = "in_app_sent", nullable = false)
  private int inAppSent;

  @Column(name = "failure_count", nullable = false)
  private int failureCount;

  @Column(name = "error_message", columnDefinition = "TEXT")
  private String errorMessage;

  @PrePersist
  void onCreate() {
    if (publicId == null) {
      publicId = UUID.randomUUID();
    }
    if (executedAt == null) {
      executedAt = Instant.now();
    }
  }
}
