package fr.miage.collectivit.usersservice.datagen;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * CNIL compliant password generator. Produces exactly 30-character passwords with lowercase,
 * uppercase, digits and special characters.
 */
public class CnilPasswordGenerator {

  public static final int PASSWORD_LENGTH = 30;

  private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
  private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
  private static final String DIGITS = "0123456789";
  // Safe symbols allowed and compliant with application validators
  private static final String SPECIAL = "!@#$%^&*()-_=+[]{}|;:,.<>?";
  private static final String ALL_CHARS = LOWERCASE + UPPERCASE + DIGITS + SPECIAL;

  private final SecureRandom secureRandom;

  public CnilPasswordGenerator() {
    this.secureRandom = new SecureRandom();
  }

  public CnilPasswordGenerator(SecureRandom secureRandom) {
    this.secureRandom = secureRandom != null ? secureRandom : new SecureRandom();
  }

  /**
   * Generates a 30-character random password respecting CNIL rules: at least 6 lowercase, 6
   * uppercase, 6 digits, 6 special chars, and 6 random chars. Shuffled using Fisher-Yates
   * algorithm.
   */
  public String generatePassword() {
    List<Character> chars = new ArrayList<>(PASSWORD_LENGTH);

    // Guaranteed characters
    for (int i = 0; i < 6; i++) {
      chars.add(LOWERCASE.charAt(secureRandom.nextInt(LOWERCASE.length())));
    }
    for (int i = 0; i < 6; i++) {
      chars.add(UPPERCASE.charAt(secureRandom.nextInt(UPPERCASE.length())));
    }
    for (int i = 0; i < 6; i++) {
      chars.add(DIGITS.charAt(secureRandom.nextInt(DIGITS.length())));
    }
    for (int i = 0; i < 6; i++) {
      chars.add(SPECIAL.charAt(secureRandom.nextInt(SPECIAL.length())));
    }

    // Remaining 6 characters chosen from full character set
    for (int i = 0; i < 6; i++) {
      chars.add(ALL_CHARS.charAt(secureRandom.nextInt(ALL_CHARS.length())));
    }

    // Shuffle characters to remove any positional bias
    Collections.shuffle(chars, secureRandom);

    StringBuilder sb = new StringBuilder(PASSWORD_LENGTH);
    for (char c : chars) {
      sb.append(c);
    }
    return sb.toString();
  }
}
