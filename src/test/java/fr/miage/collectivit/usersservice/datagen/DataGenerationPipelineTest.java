package fr.miage.collectivit.usersservice.datagen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.crypto.password.PasswordEncoder;

class DataGenerationPipelineTest {

  private static final PasswordEncoder FAST_ENCODER =
      new PasswordEncoder() {
        @Override
        public String encode(CharSequence rawPassword) {
          return "$2a$12$testHash_" + rawPassword.length();
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
          return encode(rawPassword).equals(encodedPassword);
        }
      };

  @Test
  void shouldGenerateAllSeedSqlFilesAndCredentialsCsv(@TempDir Path tempDir) throws IOException {
    DataGenerationRunner.generateAll(tempDir, FAST_ENCODER);

    Path csvPath = tempDir.resolve("credentials.csv");
    Path usersSqlPath = tempDir.resolve("generate_users_data.sql");
    Path storeSqlPath = tempDir.resolve("generate_store_data.sql");
    Path salesSqlPath = tempDir.resolve("generate_sales_data.sql");
    Path loyaltySqlPath = tempDir.resolve("generate_loyalty_data.sql");

    assertTrue(Files.exists(csvPath));
    assertTrue(Files.exists(usersSqlPath));
    assertTrue(Files.exists(storeSqlPath));
    assertTrue(Files.exists(salesSqlPath));
    assertTrue(Files.exists(loyaltySqlPath));

    List<String> csvLines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
    assertEquals(606, csvLines.size(), "Expected header + 605 user credential lines");

    String usersSql = Files.readString(usersSqlPath, StandardCharsets.UTF_8);
    assertTrue(usersSql.contains("collectivitcontact@gmail.com"));
    assertTrue(usersSql.contains("deloisonantonin8@gmail.com"));
    assertTrue(usersSql.contains("leodefossez6259@gmail.com"));
    assertTrue(usersSql.contains("'Léo'"));
    assertTrue(usersSql.contains("TRUNCATE TABLE"));
    assertTrue(usersSql.contains("setval(pg_get_serial_sequence('users', 'id')"));

    String storeSql = Files.readString(storeSqlPath, StandardCharsets.UTF_8);
    assertTrue(storeSql.contains("Boulangerie du Théâtre"));
    assertTrue(storeSql.contains("25 Avenue de l''Opéra, 75001 Paris"));
    assertTrue(storeSql.contains("setval(pg_get_serial_sequence('shops', 'id')"));

    String salesSql = Files.readString(salesSqlPath, StandardCharsets.UTF_8);
    assertTrue(salesSql.contains("INSERT INTO orders"));
    assertTrue(
        salesSql.contains(
            "INSERT INTO order_items (id, uid, order_id, store_id, store_uid, store_name, product_id, product_uid, product_name, unit_price, quantity, total_price)"));
    assertTrue(salesSql.contains("INSERT INTO wallets"));
    assertTrue(salesSql.contains("setval(pg_get_serial_sequence('wallets', 'id')"));

    String loyaltySql = Files.readString(loyaltySqlPath, StandardCharsets.UTF_8);
    long standardGifts = loyaltySql.lines().filter(line -> line.contains("true, false)")).count();
    long vfpGifts = loyaltySql.lines().filter(line -> line.contains("true, true)")).count();
    long activeVfpUsers =
        loyaltySql
            .lines()
            .filter(line -> line.contains("true, CURRENT_TIMESTAMP - INTERVAL"))
            .count();

    assertEquals(150, standardGifts, "Expected 150 standard loyalty gifts");
    assertEquals(150, vfpGifts, "Expected 150 VFP-exclusive loyalty gifts");
    assertEquals(75, activeVfpUsers, "Expected 75 active VFP clients");
    assertTrue(loyaltySql.contains("setval(pg_get_serial_sequence('loyalty_gifts', 'id')"));
  }

  @Test
  void shouldExposeValidLilleLocationPoolTemplates() {
    assertFalse(LilleLocationPool.getShops().isEmpty());
    assertFalse(LilleLocationPool.getProductsCatalog().isEmpty());
    assertEquals(15, LilleLocationPool.getLoyaltyGiftsTemplates().size());
    assertEquals(15, LilleLocationPool.getVfpPrivilegesTemplates().size());

    LilleLocationPool.getProductsCatalog()
        .forEach(p -> assertTrue(p.price() > 0 && p.stockQuantity() > 0));
    LilleLocationPool.getLoyaltyGiftsTemplates().forEach(g -> assertTrue(g.pointsCost() > 0));
    LilleLocationPool.getVfpPrivilegesTemplates().forEach(g -> assertTrue(g.pointsCost() >= 150));
  }

  @Test
  void shouldEscapeSqlAndFormatCsvProperly() {
    assertEquals("", SeedSqlWriter.escapeSql(null));
    assertEquals("O''Connor", SeedSqlWriter.escapeSql("O'Connor"));

    UserCredentialRecord record =
        new UserCredentialRecord(
            1L,
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "CLIENT",
            "test@example.com",
            "pass\"quote",
            "$2a$12$hash",
            "CL00001",
            "Léo",
            "D'Artagnan",
            "2000-01-01",
            null);
    String csvLine = record.toCsvLine();
    assertTrue(csvLine.contains("\"pass\"\"quote\""));
    assertTrue(csvLine.endsWith(",\"\""));

    CnilPasswordGenerator fallbackGen = new CnilPasswordGenerator(null);
    assertEquals(CnilPasswordGenerator.PASSWORD_LENGTH, fallbackGen.generatePassword().length());
  }
}
