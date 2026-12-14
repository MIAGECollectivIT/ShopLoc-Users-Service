package fr.miage.collectivit.usersservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Periodically dispatches scheduled and recurring promotional campaigns (SLE-346). */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromotionalCampaignScheduler {

  private final PromotionalCampaignService campaignService;

  @Scheduled(cron = "${app.campaigns.dispatch-cron:0 * * * * *}")
  public void runScheduledCampaigns() {
    int processed = campaignService.dispatchDueCampaigns();
    if (processed > 0) {
      log.info("Dispatched {} scheduled/recurring promotional campaign(s).", processed);
    }
  }
}
