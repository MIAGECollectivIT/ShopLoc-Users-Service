package fr.miage.collectivit.usersservice.datagen;

import java.util.UUID;

public record UserCredentialRecord(
    long id,
    UUID publicId,
    String role,
    String email,
    String clearPassword,
    String passwordHash,
    String clientCode,
    String firstName,
    String lastName,
    String birthDate,
    String licensePlate) {
  public String toCsvLine() {
    return String.format(
        "%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
        id,
        publicId,
        role,
        email,
        clearPassword.replace("\"", "\"\""),
        passwordHash,
        clientCode != null ? clientCode : "",
        firstName,
        lastName,
        birthDate,
        licensePlate != null ? licensePlate : "");
  }
}
