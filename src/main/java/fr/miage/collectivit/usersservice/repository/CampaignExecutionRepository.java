package fr.miage.collectivit.usersservice.repository;

import fr.miage.collectivit.usersservice.entity.CampaignExecution;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CampaignExecutionRepository extends JpaRepository<CampaignExecution, Long> {

  List<CampaignExecution> findTop20ByCampaignIdOrderByExecutedAtDesc(Long campaignId);
}
