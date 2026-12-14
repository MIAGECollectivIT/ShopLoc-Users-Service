package fr.miage.collectivit.usersservice.entity;

/** Lifecycle status of a promotional campaign. */
public enum CampaignStatus {
  DRAFT,
  SCHEDULED,
  RUNNING,
  SENT,
  PAUSED,
  CANCELLED,
  FAILED
}
