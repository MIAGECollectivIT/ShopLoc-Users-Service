package fr.miage.collectivit.usersservice.datagen;

import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedShop;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

final class LoyaltySqlWriter {

  private LoyaltySqlWriter() {}

  static void writeLoyaltySql(
      Path file,
      List<GeneratedShop> shops,
      List<UserCredentialRecord> activeClients,
      SecureRandom random)
      throws IOException {
    try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
      w.write("-- Reset and Seed for ShopLoc Loyalty DB\n");
      w.write(
          "TRUNCATE TABLE vfp_parking_sessions, user_vfp_history, user_vfp_status, loyalty_gifts, loyalty_points_transactions, loyalty_points_accounts, merchant_loyalty_rates RESTART IDENTITY CASCADE;\n\n");

      writeLoyaltyRatesInsert(w, shops);
      writeLoyaltyAccountsInsert(w, activeClients, random);
      writeLoyaltyGiftsInsert(w, shops, random);
      writeVfpStatusInsert(w, activeClients);
      SeedSqlWriter.writeSequenceReset(w, "merchant_loyalty_rates");
      SeedSqlWriter.writeSequenceReset(w, "loyalty_points_accounts");
      SeedSqlWriter.writeSequenceReset(w, "loyalty_gifts");
    }
  }

  private static void writeLoyaltyRatesInsert(BufferedWriter w, List<GeneratedShop> shops)
      throws IOException {
    w.write(
        "INSERT INTO merchant_loyalty_rates (id, uid, store_id, store_uid, euro_amount, points_reward) VALUES\n");
    for (int i = 0; i < shops.size(); i++) {
      GeneratedShop s = shops.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', %d, '%s', 1.00, 1.0)%s\n",
              i + 1,
              UUID.randomUUID(),
              s.id(),
              s.uid(),
              SeedSqlWriter.rowSeparator(i, shops.size())));
    }
  }

  private static void writeLoyaltyAccountsInsert(
      BufferedWriter w, List<UserCredentialRecord> activeClients, SecureRandom random)
      throws IOException {
    w.write(
        "\nINSERT INTO loyalty_points_accounts (id, uid, user_id, client_code, balance) VALUES\n");
    for (int i = 0; i < activeClients.size(); i++) {
      UserCredentialRecord c = activeClients.get(i);
      int pts = 150 + random.nextInt(350);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', '%s', '%s', %.1f)%s\n",
              i + 1,
              UUID.randomUUID(),
              c.publicId(),
              c.clientCode(),
              (double) pts,
              SeedSqlWriter.rowSeparator(i, activeClients.size())));
    }
  }

  private static void writeLoyaltyGiftsInsert(
      BufferedWriter w, List<GeneratedShop> shops, SecureRandom random) throws IOException {
    w.write(
        "\nINSERT INTO loyalty_gifts (id, uid, store_id, store_uid, name, description, points_cost, stock, image_url, is_active, vfp_exclusive) VALUES\n");
    List<LilleLocationPool.GiftTemplate> standardGifts =
        LilleLocationPool.getLoyaltyGiftsTemplates();
    for (int i = 1; i <= 150; i++) {
      writeGiftRow(
          w,
          i,
          shops,
          standardGifts.get((i - 1) % standardGifts.size()),
          15 + random.nextInt(35),
          false,
          ",");
    }

    List<LilleLocationPool.GiftTemplate> vfpGifts = LilleLocationPool.getVfpPrivilegesTemplates();
    for (int i = 151; i <= 300; i++) {
      writeGiftRow(
          w,
          i,
          shops,
          vfpGifts.get((i - 151) % vfpGifts.size()),
          10 + random.nextInt(25),
          true,
          SeedSqlWriter.rowSeparator(i - 151, 150));
    }
  }

  private static void writeGiftRow(
      BufferedWriter w,
      int id,
      List<GeneratedShop> shops,
      LilleLocationPool.GiftTemplate template,
      int stock,
      boolean vfpExclusive,
      String separator)
      throws IOException {
    GeneratedShop s = shops.get((id - 1) % shops.size());
    w.write(
        String.format(
            Locale.ROOT,
            "(%d, '%s', %d, '%s', '%s', '%s', %d, %d, '%s', true, %s)%s\n",
            id,
            UUID.randomUUID(),
            s.id(),
            s.uid(),
            SeedSqlWriter.escapeSql(template.name()),
            SeedSqlWriter.escapeSql(template.description()),
            template.pointsCost(),
            stock,
            template.imageUrl(),
            vfpExclusive,
            separator));
  }

  private static void writeVfpStatusInsert(
      BufferedWriter w, List<UserCredentialRecord> activeClients) throws IOException {
    w.write(
        "\nINSERT INTO user_vfp_status (user_id, is_vfp, granted_at, revoked_at, last_evaluated_at) VALUES\n");
    for (int i = 0; i < activeClients.size(); i++) {
      UserCredentialRecord c = activeClients.get(i);
      String vfpValues =
          i < 75 ? "true, CURRENT_TIMESTAMP - INTERVAL '15 days', NULL" : "false, NULL, NULL";
      w.write(
          String.format(
              Locale.ROOT,
              "('%s', %s, CURRENT_TIMESTAMP)%s\n",
              c.publicId(),
              vfpValues,
              SeedSqlWriter.rowSeparator(i, activeClients.size())));
    }
  }
}
