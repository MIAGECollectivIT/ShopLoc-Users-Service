package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.dto.AnonymizedUserProfileStatDto;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Computes strictly anonymized user profile summaries for audit CSV export (SLE-66). */
@Service
@RequiredArgsConstructor
@SuppressWarnings("PMD.LawOfDemeter")
public class InternalUserStatsService {

  private final UserRepository userRepository;

  @Transactional(readOnly = true)
  public List<AnonymizedUserProfileStatDto> getAnonymizedProfiles() {
    LocalDate today = LocalDate.now(ZoneOffset.UTC);
    return userRepository.findAll().stream()
        .filter(u -> u.getPublicId() != null)
        .map(u -> toDto(u, today))
        .toList();
  }

  private AnonymizedUserProfileStatDto toDto(User user, LocalDate today) {
    String userHash = sha256(user.getPublicId().toString());
    String ageBracket = resolveAgeBracket(user.getBirthDate(), today);
    String status = user.isRevoked() ? "REVOKED" : (user.isLocked() ? "LOCKED" : "ACTIVE");
    String category = user.getRole().name();
    return new AnonymizedUserProfileStatDto(userHash, ageBracket, status, category);
  }

  private static final int AGE_18 = 18;
  private static final int AGE_25 = 25;
  private static final int AGE_35 = 35;
  private static final int AGE_50 = 50;
  private static final int AGE_65 = 65;

  static String resolveAgeBracket(LocalDate birthDate, LocalDate today) {
    if (birthDate == null || birthDate.isAfter(today)) {
      return "Non renseigné";
    }
    int age = Period.between(birthDate, today).getYears();
    if (age < AGE_18) {
      return "< 18 ans";
    }
    if (age <= AGE_25) {
      return "18-25 ans";
    }
    if (age <= AGE_35) {
      return "26-35 ans";
    }
    if (age <= AGE_50) {
      return "36-50 ans";
    }
    if (age <= AGE_65) {
      return "51-65 ans";
    }
    return "65+ ans";
  }

  private static String sha256(String value) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 unavailable", ex);
    }
  }
}
