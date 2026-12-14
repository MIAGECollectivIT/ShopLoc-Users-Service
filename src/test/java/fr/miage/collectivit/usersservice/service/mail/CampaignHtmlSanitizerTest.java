package fr.miage.collectivit.usersservice.service.mail;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CampaignHtmlSanitizerTest {

  @Test
  void shouldStripXssPayloadsIncludingEncodedSchemesAndNestedTags() {
    String malicious =
        "<p>Hello {{firstName}}</p>"
            + "<script>alert(1)</script>"
            + "<scr<script>ipt>alert(2)</scr</script>ipt>"
            + "<svg onload=alert(3)></svg>"
            + "<a href=\"java&#x09;script:alert(4)\" onclick=\"steal()\">Click</a>"
            + "<img src=\"https://cdn.shop-loc.fr/banner.png\" onerror=\"alert(5)\">";

    String sanitized = CampaignHtmlSanitizer.sanitize(malicious);

    assertThat(sanitized)
        .contains("<p>Hello {{firstName}}</p>")
        .contains("https://cdn.shop-loc.fr/banner.png")
        .doesNotContain("<script")
        .doesNotContain("alert(1)")
        .doesNotContain("alert(3)")
        .doesNotContain("alert(4)")
        .doesNotContain("alert(5)")
        .doesNotContain("onload")
        .doesNotContain("onclick")
        .doesNotContain("onerror")
        .doesNotContain("javascript:")
        .doesNotContain("<svg");
  }

  @Test
  void shouldPreserveUnsubscribePlaceholderAndSafeLinks() {
    String html = "<p>Offre</p><a href=\"{{unsubscribeUrl}}\" target=\"_blank\">Se désabonner</a>";

    String sanitized = CampaignHtmlSanitizer.sanitize(html);

    assertThat(sanitized).contains("href=\"{{unsubscribeUrl}}\"").contains("Se désabonner");
  }
}
