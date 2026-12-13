package fr.miage.collectivit.usersservice.repository;

import fr.miage.collectivit.usersservice.entity.CampaignStatus;
import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PromotionalCampaignRepository extends JpaRepository<PromotionalCampaign, Long> {

  Optional<PromotionalCampaign> findByPublicId(UUID publicId);

  List<PromotionalCampaign> findAllByOrderByCreatedAtDesc();

  List<PromotionalCampaign> findByStatusAndNextRunAtLessThanEqual(
      CampaignStatus status, Instant cutoff);
}
