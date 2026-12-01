package fr.miage.collectivit.usersservice.datagen;

import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedShop;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class SeedSqlWriter {

  private static final String CSV_HEADER =
      "id,public_id,role,email,clear_password,password_hash,client_code,first_name,last_name,birth_date,license_plate\n";

  private SeedSqlWriter() {}

  static void exportCredentialsCsv(
      Path csvPath,
      List<UserCredentialRecord> admins,
      List<UserCredentialRecord> merchants,
      List<UserCredentialRecord> clients)
      throws IOException {
    List<UserCredentialRecord> allUsers = new ArrayList<>();
    allUsers.addAll(admins);
    allUsers.addAll(merchants);
    allUsers.addAll(clients);

    try (BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8)) {
      writer.write(CSV_HEADER);
      for (UserCredentialRecord record : allUsers) {
        writer.write(record.toCsvLine());
        writer.write('\n');
      }
    }
  }

  static void writeUsersSql(
      Path file,
      List<UserCredentialRecord> admins,
      List<UserCredentialRecord> merchants,
      List<UserCredentialRecord> clients,
      List<GeneratedShop> shops)
      throws IOException {
    try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
      w.write("-- Reset and Seed for ShopLoc Users DB\n");
      w.write(
          "TRUNCATE TABLE physical_card_notifications, user_stores, revoked_tokens, clients, merchants, admins, users RESTART IDENTITY CASCADE;\n\n");

      List<UserCredentialRecord> allUsers = new ArrayList<>();
      allUsers.addAll(admins);
      allUsers.addAll(merchants);
      allUsers.addAll(clients);

      writeUsersInsert(w, allUsers);
      writeIdOnlyInsert(w, "Admins", "admins", admins);
      writeIdOnlyInsert(w, "Merchants", "merchants", merchants);
      writeClientsInsert(w, clients);
      writeUserStoresInsert(w, shops);
      writeSequenceReset(w, "users");
      writeSequenceReset(w, "user_stores");
    }
  }

  private static void writeUsersInsert(BufferedWriter w, List<UserCredentialRecord> all)
      throws IOException {
    w.write(
        "INSERT INTO users (id, public_id, email, password_hash, role, first_name, last_name, birth_date, created_at, updated_at) VALUES\n");
    for (int i = 0; i < all.size(); i++) {
      UserCredentialRecord u = all.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', '%s', '%s', '%s', '%s', '%s', '%s', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)%s\n",
              u.id(),
              u.publicId(),
              u.email(),
              u.passwordHash(),
              u.role(),
              escapeSql(u.firstName()),
              escapeSql(u.lastName()),
              u.birthDate(),
              rowSeparator(i, all.size())));
    }
  }

  private static void writeIdOnlyInsert(
      BufferedWriter w, String comment, String table, List<UserCredentialRecord> records)
      throws IOException {
    w.write("\n-- " + comment + "\nINSERT INTO " + table + " (id) VALUES\n");
    for (int i = 0; i < records.size(); i++) {
      w.write(
          String.format(
              Locale.ROOT, "(%d)%s\n", records.get(i).id(), rowSeparator(i, records.size())));
    }
  }

  private static void writeClientsInsert(BufferedWriter w, List<UserCredentialRecord> clients)
      throws IOException {
    w.write(
        "\n-- Clients\nINSERT INTO clients (id, client_code, pickup_location, license_plates) VALUES\n");
    for (int i = 0; i < clients.size(); i++) {
      UserCredentialRecord c = clients.get(i);
      String plates =
          c.licensePlate() != null ? "ARRAY['" + c.licensePlate() + "']::TEXT[]" : "'{}'::TEXT[]";
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', NULL, %s)%s\n",
              c.id(),
              c.clientCode(),
              plates,
              rowSeparator(i, clients.size())));
    }
  }

  private static void writeUserStoresInsert(BufferedWriter w, List<GeneratedShop> shops)
      throws IOException {
    w.write(
        "\n-- Merchant store associations (user_stores for merchants only)\nINSERT INTO user_stores (user_id, store_id, store_uid) VALUES\n");
    for (int i = 0; i < shops.size(); i++) {
      GeneratedShop s = shops.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, %d, '%s')%s\n",
              s.merchantUserId(),
              s.id(),
              s.uid(),
              rowSeparator(i, shops.size())));
    }
  }

  static void writeSequenceReset(BufferedWriter w, String tableName) throws IOException {
    w.write(
        String.format(
            Locale.ROOT,
            "\nSELECT setval(pg_get_serial_sequence('%s', 'id'), COALESCE((SELECT MAX(id) FROM %s), 1));\n",
            tableName,
            tableName));
  }

  static String rowSeparator(int index, int size) {
    return index == size - 1 ? ";" : ",";
  }

  static String escapeSql(String s) {
    if (s == null) {
      return "";
    }
    return s.replace("'", "''");
  }
}
