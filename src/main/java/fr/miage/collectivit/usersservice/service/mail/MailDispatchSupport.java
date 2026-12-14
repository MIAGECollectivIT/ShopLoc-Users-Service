package fr.miage.collectivit.usersservice.service.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

/** Shared helper for resolving {@link JavaMailSender} and building UTF-8 multipart messages. */
final class MailDispatchSupport {

  private MailDispatchSupport() {}

  static JavaMailSender resolveMailSenderOrWarn(
      ObjectProvider<JavaMailSender> mailSenderProvider, Logger log, String skipContext) {
    JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
    if (mailSender == null && log.isWarnEnabled()) {
      log.warn("JavaMailSender is not configured. Skipping {}", skipContext);
    }
    return mailSender;
  }

  static MimeMessageHelper createUtf8MultipartHelper(
      MimeMessage mimeMessage, String fromEmail, String toEmail, String subject)
      throws MessagingException {
    MimeMessageHelper helper =
        new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
    helper.setFrom(fromEmail);
    helper.setTo(toEmail);
    helper.setSubject(subject);
    return helper;
  }
}
