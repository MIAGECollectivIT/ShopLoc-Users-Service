package fr.miage.collectivit.usersservice.datagen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miage.collectivit.usersservice.validation.ValidPasswordValidator;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class CnilPasswordGeneratorTest {

  private final CnilPasswordGenerator generator = new CnilPasswordGenerator();
  private final ValidPasswordValidator validator = new ValidPasswordValidator();

  @Test
  void shouldGeneratePasswordOfExactLength30() {
    String password = generator.generatePassword();
    assertEquals(30, password.length());
  }

  @RepeatedTest(50)
  void shouldPassValidPasswordValidatorConsistently() {
    String password = generator.generatePassword();
    assertEquals(30, password.length());
    assertTrue(
        validator.isValid(password, null),
        "Password should satisfy application validator: " + password);
  }
}
