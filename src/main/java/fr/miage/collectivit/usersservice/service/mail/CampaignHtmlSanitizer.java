package fr.miage.collectivit.usersservice.service.mail;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

/**
 * Server-side HTML sanitizer for promotional campaigns using a DOM-based allowlist (Jsoup). Strips
 * dangerous tags, inline event handlers, and unsafe URL schemes before persistence or email/in-app
 * rendering.
 */
public final class CampaignHtmlSanitizer {

  private static final String UNSUBSCRIBE_PLACEHOLDER = "{{unsubscribeUrl}}";
  private static final String UNSUBSCRIBE_SENTINEL =
      "https://unsubscribe.shoploc.invalid/placeholder";

  private static final Safelist CAMPAIGN_SAFELIST =
      Safelist.relaxed()
          .addTags("hr")
          .addAttributes("a", "target")
          .addProtocols("a", "href", "http", "https", "mailto")
          .addProtocols("img", "src", "http", "https");

  private static final Document.OutputSettings OUTPUT_SETTINGS =
      new Document.OutputSettings().prettyPrint(false);

  private CampaignHtmlSanitizer() {}

  public static String sanitize(String rawHtml) {
    if (rawHtml == null || rawHtml.isBlank()) {
      return "";
    }
    String prepared = rawHtml.replace(UNSUBSCRIBE_PLACEHOLDER, UNSUBSCRIBE_SENTINEL);
    String cleaned = Jsoup.clean(prepared, "", CAMPAIGN_SAFELIST, OUTPUT_SETTINGS);
    return cleaned.replace(UNSUBSCRIBE_SENTINEL, UNSUBSCRIBE_PLACEHOLDER).trim();
  }
}
