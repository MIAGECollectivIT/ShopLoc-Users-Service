package fr.miage.collectivit.usersservice.service.mail;

import fr.miage.collectivit.usersservice.entity.PromotionalCampaign;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.service.MarketingUnsubscribeTokenService;
import fr.miage.collectivit.usersservice.service.client.CampaignSegmentsClient;
import fr.miage.collectivit.usersservice.service.client.UserLoyaltyContext;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

/**
 * Dispatches personalized HTML promotional/survey/reactivation emails with RFC-8058
 * List-Unsubscribe headers and one-click legal unsubscribe links.
 */
@Slf4j
@Service
@SuppressWarnings("PMD.TooManyMethods")
public class CampaignEmailService {

  private final ObjectProvider<JavaMailSender> mailSenderProvider;
  private final MarketingUnsubscribeTokenService unsubscribeTokenService;
  private final CampaignSegmentsClient segmentsClient;
  private final String fromEmail;
  private final String frontendBaseUrl;

  public CampaignEmailService(
      ObjectProvider<JavaMailSender> mailSenderProvider,
      MarketingUnsubscribeTokenService unsubscribeTokenService,
      String fromEmail,
      String frontendBaseUrl) {
    this(mailSenderProvider, unsubscribeTokenService, null, fromEmail, frontendBaseUrl);
  }

  @Autowired
  public CampaignEmailService(
      ObjectProvider<JavaMailSender> mailSenderProvider,
      MarketingUnsubscribeTokenService unsubscribeTokenService,
      @Autowired(required = false) CampaignSegmentsClient segmentsClient,
      @Value("${spring.mail.from:collectivitcontact@gmail.com}") String fromEmail,
      @Value("${app.frontend.base-url:http://localhost:4321}") String frontendBaseUrl) {
    this.mailSenderProvider = mailSenderProvider;
    this.unsubscribeTokenService = unsubscribeTokenService;
    this.segmentsClient = segmentsClient;
    this.fromEmail = fromEmail;
    this.frontendBaseUrl = frontendBaseUrl.replaceAll("/+$", "");
  }

  public void sendCampaignEmail(User recipient, PromotionalCampaign campaign) {
    sendCampaignEmail(recipient, campaign, null);
  }

  public void sendCampaignEmail(
      User recipient, PromotionalCampaign campaign, UserLoyaltyContext preloadedContext) {
    if (recipient == null || recipient.getEmail() == null || recipient.getEmail().isBlank()) {
      return;
    }
    JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
    if (mailSender == null) {
      if (log.isWarnEnabled()) {
        log.warn(
            "JavaMailSender is not configured. Skipping campaign email '{}' for user {}",
            campaign.getTitle(),
            recipient.getPublicId());
      }
      return;
    }

    String unsubscribeUrl = buildUnsubscribeUrl(recipient);
    String htmlBody = renderHtmlForRecipient(campaign, recipient, preloadedContext);

    try {
      MimeMessage mimeMessage = mailSender.createMimeMessage();
      MimeMessageHelper helper =
          new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
      helper.setFrom(fromEmail);
      helper.setTo(recipient.getEmail().trim());
      helper.setSubject(sanitizeHeaderValue(campaign.getSubject()));
      helper.setText(stripHtml(htmlBody), htmlBody);

      mimeMessage.addHeader("List-Unsubscribe", "<" + unsubscribeUrl + ">");
      mimeMessage.addHeader("List-Unsubscribe-Post", "List-Unsubscribe=One-Click");

      mailSender.send(mimeMessage);
    } catch (MessagingException ex) {
      throw new IllegalStateException(
          "Failed to send campaign email to user " + recipient.getPublicId(), ex);
    }
  }

  public String renderHtmlForRecipient(PromotionalCampaign campaign, User recipient) {
    return renderHtmlForRecipient(campaign, recipient, null);
  }

  public String renderHtmlForRecipient(
      PromotionalCampaign campaign, User recipient, UserLoyaltyContext preloadedContext) {
    String unsubscribeUrl = buildUnsubscribeUrl(recipient);
    String rawHtml =
        campaign.getHtmlContent() != null
            ? CampaignHtmlSanitizer.sanitize(campaign.getHtmlContent())
            : "";
    boolean hasExplicitUnsubscribePlaceholder = rawHtml.contains("{{unsubscribeUrl}}");

    String rendered = applyPlaceholders(rawHtml, recipient, unsubscribeUrl, preloadedContext);

    if (!hasExplicitUnsubscribePlaceholder) {
      String legalUrl = frontendBaseUrl + "/mentions-legales";
      rendered +=
          """
          <div style="margin-top:32px;padding-top:16px;border-top:1px solid #e2e8f0;text-align:center;font-size:12px;color:#64748b;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;line-height:1.5;">
            <p style="margin:0 0 6px 0;">Vous recevez cet e-mail de la part de <strong>ShopLoc (Collectiv'IT)</strong> conformément à vos préférences de communication.</p>
            <p style="margin:0 0 6px 0;"><a href="%s" style="color:#0284c7;text-decoration:underline;">Se désabonner en un clic</a> · <a href="%s" style="color:#64748b;text-decoration:underline;">Mentions légales &amp; RGPD</a></p>
            <p style="margin:0;font-size:11px;color:#94a3b8;">Exercer vos droits RGPD (DPO) : <a href="mailto:collectivitcontact@gmail.com" style="color:#64748b;">collectivitcontact@gmail.com</a></p>
          </div>
          """
              .formatted(unsubscribeUrl, legalUrl);
    }

    String trimmedLower = rendered.trim().toLowerCase(Locale.ROOT);
    if (trimmedLower.startsWith("<!doctype") || trimmedLower.startsWith("<html")) {
      return rendered;
    }
    return """
        <!DOCTYPE html>
        <html lang="fr">
        <head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"></head>
        <body style="margin:0;padding:24px;background-color:#f8fafc;color:#0f172a;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;">
          <div style="max-width:640px;margin:0 auto;background:#ffffff;border-radius:12px;border:1px solid #e2e8f0;padding:24px;">
            %s
          </div>
        </body>
        </html>
        """
        .formatted(rendered);
  }

  public String renderInAppHtmlForRecipient(PromotionalCampaign campaign, User recipient) {
    return renderInAppHtmlForRecipient(campaign, recipient, null);
  }

  public String renderInAppHtmlForRecipient(
      PromotionalCampaign campaign, User recipient, UserLoyaltyContext preloadedContext) {
    String rawHtml =
        campaign.getHtmlContent() != null
            ? CampaignHtmlSanitizer.sanitize(campaign.getHtmlContent())
            : "";
    return applyPlaceholders(rawHtml, recipient, buildUnsubscribeUrl(recipient), preloadedContext);
  }

  public Map<UUID, UserLoyaltyContext> preloadLoyaltyContextsIfNeeded(
      PromotionalCampaign campaign, List<User> recipients) {
    if (segmentsClient == null || recipients == null || recipients.isEmpty()) {
      return Map.of();
    }
    String rawHtml =
        campaign.getHtmlContent() != null
            ? CampaignHtmlSanitizer.sanitize(campaign.getHtmlContent())
            : "";
    if (!containsLoyaltyPlaceholders(rawHtml)) {
      return Map.of();
    }
    List<UUID> ids = recipients.stream().map(User::getPublicId).toList();
    return segmentsClient.getUsersLoyaltyContext(ids);
  }

  private static boolean containsLoyaltyPlaceholders(String html) {
    return html.contains("{{vfpDaysRemaining}}")
        || html.contains("{{vfpRemainingPurchases}}")
        || html.contains("{{vfpMaintainPurchases}}")
        || html.contains("{{pointsBalance}}");
  }

  private String applyPlaceholders(
      String rawHtml, User recipient, String unsubscribeUrl, UserLoyaltyContext preloadedContext) {
    String firstName =
        recipient.getFirstName() != null ? HtmlUtils.htmlEscape(recipient.getFirstName()) : "";
    String lastName =
        recipient.getLastName() != null ? HtmlUtils.htmlEscape(recipient.getLastName()) : "";
    String clientCode =
        recipient.getClientCode() != null ? HtmlUtils.htmlEscape(recipient.getClientCode()) : "";
    String pickupLocation =
        recipient.getPickupLocation() != null
            ? HtmlUtils.htmlEscape(recipient.getPickupLocation())
            : "Mairie centrale";

    String rendered =
        rawHtml
            .replace("{{firstName}}", firstName)
            .replace("{{lastName}}", lastName)
            .replace("{{clientCode}}", clientCode)
            .replace("{{pickupLocation}}", pickupLocation)
            .replace("{{unsubscribeUrl}}", unsubscribeUrl);

    if (containsLoyaltyPlaceholders(rendered)) {
      UserLoyaltyContext ctx =
          preloadedContext != null
              ? preloadedContext
              : (segmentsClient != null
                  ? segmentsClient.getUserLoyaltyContext(recipient.getPublicId())
                  : UserLoyaltyContext.empty());
      rendered =
          rendered
              .replace("{{vfpDaysRemaining}}", String.valueOf(ctx.vfpDaysRemaining()))
              .replace("{{vfpRemainingPurchases}}", String.valueOf(ctx.vfpRemainingPurchases()))
              .replace("{{vfpMaintainPurchases}}", String.valueOf(ctx.vfpMaintainPurchases()))
              .replace("{{pointsBalance}}", String.valueOf(ctx.pointsBalance()));
    }

    return rendered;
  }

  private String buildUnsubscribeUrl(User recipient) {
    String token = unsubscribeTokenService.generateToken(recipient.getPublicId());
    return frontendBaseUrl + "/marketing/unsubscribe/" + recipient.getPublicId() + "#" + token;
  }

  private static String sanitizeHeaderValue(String value) {
    return value == null ? "" : value.replaceAll("[\\r\\n]+", " ").trim();
  }

  private static String stripHtml(String html) {
    return html.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
  }
}
