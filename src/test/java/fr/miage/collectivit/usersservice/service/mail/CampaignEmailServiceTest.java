package fr.miage.collectivit.usersservice.service.mail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.collectivit.usersservice.entity.CampaignCategory;
import fr.miage.collectivit.usersservice.entity.CampaignChannel;
import fr.miage.collectivit.usersservice.entity.CampaignRecurrenceType;
import fr.miage.collectivit.usersservice.entity.CampaignSegmentType;
import fr.miage.collectivit.usersservice.entity.Client;
import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import fr.miage.collectivit.usersservice.service.MarketingUnsubscribeTokenService;
import fr.miage.collectivit.usersservice.service.client.CampaignSegmentsClient;
import fr.miage.collectivit.usersservice.service.client.UserLoyaltyContext;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.util.Properties;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;

class CampaignEmailServiceTest {

  @Test
  void shouldBuildPersonalizedHtmlWithLegalUnsubscribeFooter() {
    MarketingUnsubscribeTokenService tokenService = new MarketingUnsubscribeTokenService("secret");
    @SuppressWarnings("unchecked")
    ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
    CampaignEmailService service =
        new CampaignEmailService(
            provider, tokenService, "contact@shop-loc.fr", "http://localhost:4321");

    Client user =
        Client.builder()
            .publicId(UUID.randomUUID())
            .email("jean@shoploc.fr")
            .passwordHash("h")
            .firstName("<Jean>")
            .lastName("Dupont")
            .birthDate(LocalDate.of(1990, 1, 1))
            .clientCode("C123456")
            .build();
    PromotionalCampaign campaign =
        PromotionalCampaign.builder()
            .publicId(UUID.randomUUID())
            .title("Promo")
            .subject("Offre")
            .htmlContent("<p>Bonjour {{firstName}} !</p>")
            .category(CampaignCategory.PROMOTION)
            .channel(CampaignChannel.EMAIL)
            .segmentType(CampaignSegmentType.ALL_CLIENTS)
            .recurrenceType(CampaignRecurrenceType.NONE)
            .build();

    String rendered = service.renderHtmlForRecipient(campaign, user);

    assertThat(rendered).contains("&lt;Jean&gt;");
    assertThat(rendered).contains("/marketing/unsubscribe/" + user.getPublicId());
    assertThat(rendered).contains("Se désabonner");
    assertThat(rendered).contains("/mentions-legales");
    assertThat(rendered).contains("collectivitcontact@gmail.com");
  }

  @Test
  void shouldSendMimeMessageWhenMailSenderIsAvailable() throws Exception {
    MarketingUnsubscribeTokenService tokenService = new MarketingUnsubscribeTokenService("secret");
    JavaMailSender mailSender = mock(JavaMailSender.class);
    MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    @SuppressWarnings("unchecked")
    ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
    when(provider.getIfAvailable()).thenReturn(mailSender);

    CampaignEmailService service =
        new CampaignEmailService(
            provider, tokenService, "contact@shop-loc.fr", "http://localhost:4321");

    Client user =
        Client.builder()
            .publicId(UUID.randomUUID())
            .email("alice@shoploc.fr")
            .passwordHash("h")
            .firstName("Alice")
            .lastName("Martin")
            .birthDate(LocalDate.of(1992, 2, 2))
            .build();
    PromotionalCampaign campaign =
        PromotionalCampaign.builder()
            .publicId(UUID.randomUUID())
            .title("Promo")
            .subject("Sujet test")
            .htmlContent("<p>Contenu</p>")
            .category(CampaignCategory.PROMOTION)
            .channel(CampaignChannel.EMAIL)
            .segmentType(CampaignSegmentType.ALL_CLIENTS)
            .recurrenceType(CampaignRecurrenceType.NONE)
            .build();

    service.sendCampaignEmail(user, campaign);

    verify(mailSender).send(mimeMessage);
    assertThat(mimeMessage.getHeader("List-Unsubscribe")).isNotEmpty();
  }

  @Test
  void shouldSubstituteLoyaltyAndPickupVariablesWhenPresent() {
    MarketingUnsubscribeTokenService tokenService = new MarketingUnsubscribeTokenService("secret");
    @SuppressWarnings("unchecked")
    ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
    CampaignSegmentsClient segmentsClient = mock(CampaignSegmentsClient.class);
    UUID userId = UUID.randomUUID();
    when(segmentsClient.getUserLoyaltyContext(userId))
        .thenReturn(new UserLoyaltyContext(420, true, 4L, 0, 2));

    CampaignEmailService service =
        new CampaignEmailService(
            provider, tokenService, segmentsClient, "contact@shop-loc.fr", "http://localhost:3000");

    Client user =
        Client.builder()
            .publicId(userId)
            .email("bob@shoploc.fr")
            .passwordHash("h")
            .firstName("Bob")
            .lastName("Durand")
            .birthDate(LocalDate.of(1990, 1, 1))
            .pickupLocation("Mairie annexe")
            .build();
    PromotionalCampaign campaign =
        PromotionalCampaign.builder()
            .publicId(UUID.randomUUID())
            .title("VFP")
            .subject("Votre VFP expire bientôt")
            .htmlContent(
                "<p>Il reste {{vfpDaysRemaining}} jours et {{vfpMaintainPurchases}} achat(s). "
                    + "Points: {{pointsBalance}}. Retrait: {{pickupLocation}}</p>")
            .category(CampaignCategory.VFP_INFO)
            .channel(CampaignChannel.EMAIL)
            .segmentType(CampaignSegmentType.VFP_MEMBERS)
            .recurrenceType(CampaignRecurrenceType.NONE)
            .build();

    String rendered = service.renderHtmlForRecipient(campaign, user);

    assertThat(rendered)
        .contains("Il reste 4 jours et 2 achat(s). Points: 420. Retrait: Mairie annexe");
  }
}
