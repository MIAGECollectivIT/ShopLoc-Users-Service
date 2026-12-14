package fr.miage.collectivit.usersservice.service.mail;

import java.util.regex.Pattern;

/**
 * Server-side HTML sanitizer for promotional campaigns. Strips dangerous tags, inline event
 * handlers, and unsafe URL schemes before persistence or email/in-app rendering.
 */
public final class CampaignHtmlSanitizer {

  private static final Pattern BLOCK_TAGS_PATTERN =
      Pattern.compile(
          "<(script|style|iframe|object|embed|svg|math|form|noscript|template)\\b[^>]*>[\\s\\S]*?</\\1\\s*>",
          Pattern.CASE_INSENSITIVE);

  private static final Pattern VOID_OR_UNCLOSED_DANGEROUS_TAGS_PATTERN =
      Pattern.compile(
          "</?(script|style|iframe|object|embed|svg|math|form|input|button|textarea|select|link|meta|base|noscript|template)\\b[^>]*>",
          Pattern.CASE_INSENSITIVE);

  private static final Pattern EVENT_HANDLER_ATTR_PATTERN =
      Pattern.compile(
          "\\s+on\\w+\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+)", Pattern.CASE_INSENSITIVE);

  private static final Pattern SRCDOC_ATTR_PATTERN =
      Pattern.compile(
          "\\s+srcdoc\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+)", Pattern.CASE_INSENSITIVE);

  private static final Pattern DANGEROUS_URL_ATTR_PATTERN =
      Pattern.compile(
          "\\s+(?:href|src|action|formaction|xlink:href|srcset|poster)\\s*=\\s*(?:\"\\s*(?:javascript|vbscript|data):[^\"]*\"|'\\s*(?:javascript|vbscript|data):[^']*'|\\s*(?:javascript|vbscript|data):[^\\s>]+)",
          Pattern.CASE_INSENSITIVE);

  private CampaignHtmlSanitizer() {}

  public static String sanitize(String rawHtml) {
    if (rawHtml == null || rawHtml.isBlank()) {
      return "";
    }
    String sanitized = BLOCK_TAGS_PATTERN.matcher(rawHtml).replaceAll("");
    sanitized = VOID_OR_UNCLOSED_DANGEROUS_TAGS_PATTERN.matcher(sanitized).replaceAll("");
    sanitized = EVENT_HANDLER_ATTR_PATTERN.matcher(sanitized).replaceAll("");
    sanitized = SRCDOC_ATTR_PATTERN.matcher(sanitized).replaceAll("");
    sanitized = DANGEROUS_URL_ATTR_PATTERN.matcher(sanitized).replaceAll("");
    return sanitized.trim();
  }
}
