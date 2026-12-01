package fr.miage.collectivit.usersservice.datagen;

import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedOrder;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedProduct;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedShop;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedWallet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public final class DataGenerationRunner {

  private static final Logger LOGGER = LoggerFactory.getLogger(DataGenerationRunner.class);
  private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder(12);
  private static final CnilPasswordGenerator PWD_GEN = new CnilPasswordGenerator();
  private static final SecureRandom RANDOM = new SecureRandom();

  private static final String ROLE_ADMIN = "ADMIN";
  private static final String ROLE_MERCHANT = "MERCHANT";
  private static final String ROLE_CLIENT = "CLIENT";

  private static final String[] FIRST_NAMES = {
    "Thomas",
    "Camille",
    "Nicolas",
    "Sarah",
    "Alexandre",
    "Emma",
    "Maxime",
    "Juliette",
    "Lucas",
    "Lea",
    "Antoine",
    "Manon",
    "Hugo",
    "Chloe",
    "Julien",
    "Ines",
    "Romain",
    "Clara",
    "Clement",
    "Marie",
    "Louis",
    "Pauline",
    "Adrien",
    "Mathilde",
    "Florian",
    "Laura",
    "Alexis",
    "Angele",
    "Arthur",
    "Justine",
    "Benoit",
    "Lucie",
    "Theo",
    "Marine",
    "Guillaume",
    "Elise",
    "Valentin",
    "Margaux",
    "Gabriel",
    "Alice",
    "Paul",
    "Audrey",
    "Simon",
    "Charlotte",
    "Sebastien",
    "Agathe",
    "Corentin",
    "Oceane",
    "Bastien",
    "Clemence"
  };

  private static final String[] LAST_NAMES = {
    "Dubois",
    "Lefebvre",
    "Leroy",
    "Roux",
    "David",
    "Bertrand",
    "Morel",
    "Fournier",
    "Girard",
    "Bonnet",
    "Dupont",
    "Lambert",
    "Fontaine",
    "Rousseau",
    "Vincent",
    "Muller",
    "Lefevre",
    "Faure",
    "Andre",
    "Mercier",
    "Blanc",
    "Guerin",
    "Boyer",
    "Garnier",
    "Chevalier",
    "Francois",
    "Legrand",
    "Gauthier",
    "Garcia",
    "Perrin",
    "Robin",
    "Clement",
    "Morin",
    "Nicolas",
    "Henry",
    "Roussel",
    "Mathieu",
    "Gautier",
    "Masson",
    "Marchand",
    "Duval",
    "Denis",
    "Dumont",
    "Marie",
    "Lemaire",
    "Noel",
    "Meyer",
    "Dufour",
    "Meunier",
    "Brun"
  };

  private DataGenerationRunner() {}

  public static void main(String[] args) throws IOException {
    Path outputDir = args.length > 0 ? Paths.get(args[0]) : Paths.get("data-seed");
    generateAll(outputDir, ENCODER);
  }

  static void generateAll(Path outputDir, PasswordEncoder encoder) throws IOException {
    Files.createDirectories(outputDir);

    LOGGER.info("Starting ShopLoc data generation...");

    AtomicLong idSeq = new AtomicLong(1);
    List<UserCredentialRecord> admins = generateAdmins(idSeq, encoder);
    List<UserCredentialRecord> merchants = generateMerchants(idSeq, encoder);
    List<UserCredentialRecord> clients = generateClients(idSeq, encoder);

    Path csvPath = outputDir.resolve("credentials.csv");
    SeedSqlWriter.exportCredentialsCsv(csvPath, admins, merchants, clients);
    if (LOGGER.isInfoEnabled()) {
      LOGGER.info("Exported credentials to: {}", csvPath.toAbsolutePath());
    }

    List<GeneratedShop> generatedShops = CommerceDataGenerator.generateShops(merchants, RANDOM);
    List<GeneratedProduct> generatedProducts =
        CommerceDataGenerator.generateProducts(generatedShops, RANDOM);
    List<UserCredentialRecord> activeClients = clients.subList(0, 250);
    List<GeneratedOrder> generatedOrders =
        CommerceDataGenerator.generateOrders(
            activeClients, generatedShops, generatedProducts, RANDOM);
    List<GeneratedWallet> generatedWallets =
        CommerceDataGenerator.generateWallets(activeClients, RANDOM);

    SeedSqlWriter.writeUsersSql(
        outputDir.resolve("generate_users_data.sql"), admins, merchants, clients, generatedShops);
    StoreSalesSqlWriter.writeStoreSql(
        outputDir.resolve("generate_store_data.sql"), generatedShops, generatedProducts);
    StoreSalesSqlWriter.writeSalesSql(
        outputDir.resolve("generate_sales_data.sql"), generatedOrders, generatedWallets);
    LoyaltySqlWriter.writeLoyaltySql(
        outputDir.resolve("generate_loyalty_data.sql"), generatedShops, activeClients, RANDOM);

    if (LOGGER.isInfoEnabled()) {
      LOGGER.info(
          "All seed and SQL files generated successfully in {}", outputDir.toAbsolutePath());
    }
  }

  private static List<UserCredentialRecord> generateAdmins(
      AtomicLong idSeq, PasswordEncoder encoder) {
    List<UserCredentialRecord> admins = new ArrayList<>();
    String admin1Pwd = "AdminShopLoc2026!SecuriseCnil";
    admins.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            ROLE_ADMIN,
            "marius.vasseur@shop-loc.fr",
            admin1Pwd,
            encoder.encode(admin1Pwd),
            "AD82001",
            "Marius",
            "Vasseur",
            "1982-05-14",
            null));

    String admin2Pwd = PWD_GEN.generatePassword();
    admins.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.randomUUID(),
            ROLE_ADMIN,
            "claire.bernard@shop-loc.fr",
            admin2Pwd,
            encoder.encode(admin2Pwd),
            "AD90002",
            "Claire",
            "Bernard",
            "1990-03-22",
            null));

    String admin3Pwd = PWD_GEN.generatePassword();
    admins.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.randomUUID(),
            ROLE_ADMIN,
            "collectivitcontact@gmail.com",
            admin3Pwd,
            encoder.encode(admin3Pwd),
            "AD90003",
            "CollectivIT",
            "Contact",
            "1995-01-01",
            null));
    return admins;
  }

  private static List<UserCredentialRecord> generateMerchants(
      AtomicLong idSeq, PasswordEncoder encoder) {
    List<UserCredentialRecord> merchants = new ArrayList<>();
    String suzannePwd = "MerchantShopLoc2026!SecuriseCnil";
    merchants.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.fromString("22222222-2222-2222-2222-222222222222"),
            ROLE_MERCHANT,
            "suzanne.morel@shop-loc.fr",
            suzannePwd,
            encoder.encode(suzannePwd),
            "MR47001",
            "Suzanne",
            "Morel",
            "1987-09-23",
            null));

    String antoninPwd = PWD_GEN.generatePassword();
    merchants.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.randomUUID(),
            ROLE_MERCHANT,
            "deloisonantonin8@gmail.com",
            antoninPwd,
            encoder.encode(antoninPwd),
            "MR47002",
            "Antonin",
            "Deloison",
            "2001-05-15",
            null));

    String leoPwd = PWD_GEN.generatePassword();
    merchants.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.randomUUID(),
            ROLE_MERCHANT,
            "leodefossez6259@gmail.com",
            leoPwd,
            encoder.encode(leoPwd),
            "MR47003",
            "Léo",
            "Defossez",
            "2001-09-10",
            null));

    List<UserCredentialRecord> generated =
        IntStream.rangeClosed(2, 100)
            .parallel()
            .mapToObj(index -> createRandomMerchant(index, encoder))
            .toList();

    for (UserCredentialRecord record : generated) {
      merchants.add(assignSequentialId(record, idSeq.getAndIncrement()));
    }
    return merchants;
  }

  private static UserCredentialRecord createRandomMerchant(int index, PasswordEncoder encoder) {
    String fn = FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)];
    String ln = LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
    String email =
        String.format(
            Locale.ROOT,
            "%s.%s%d@commercant-lille.fr",
            fn.toLowerCase(Locale.ROOT),
            ln.toLowerCase(Locale.ROOT),
            index);
    String pwd = PWD_GEN.generatePassword();
    String code = String.format(Locale.ROOT, "MR%05d", index);
    return new UserCredentialRecord(
        0L,
        UUID.randomUUID(),
        ROLE_MERCHANT,
        email,
        pwd,
        encoder.encode(pwd),
        code,
        fn,
        ln,
        randomBirthDate(1965, 35),
        null);
  }

  private static List<UserCredentialRecord> generateClients(
      AtomicLong idSeq, PasswordEncoder encoder) {
    List<UserCredentialRecord> clients = new ArrayList<>();
    String pierrePwd = "ClientShopLoc2026!SecuriseCnil";
    clients.add(
        new UserCredentialRecord(
            idSeq.getAndIncrement(),
            UUID.fromString("33333333-3333-3333-3333-333333333333"),
            ROLE_CLIENT,
            "pierre.dufour@shop-loc.fr",
            pierrePwd,
            encoder.encode(pierrePwd),
            "CL95001",
            "Pierre",
            "Dufour",
            "1995-11-04",
            "AA-123-BB"));

    List<UserCredentialRecord> generated =
        IntStream.rangeClosed(2, 500)
            .parallel()
            .mapToObj(index -> createRandomClient(index, encoder))
            .toList();

    for (UserCredentialRecord record : generated) {
      clients.add(assignSequentialId(record, idSeq.getAndIncrement()));
    }
    return clients;
  }

  private static UserCredentialRecord createRandomClient(int index, PasswordEncoder encoder) {
    String fn = FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)];
    String ln = LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
    String email =
        String.format(
            Locale.ROOT,
            "%s.%s%d@citoyen-lille.fr",
            fn.toLowerCase(Locale.ROOT),
            ln.toLowerCase(Locale.ROOT),
            index);
    String pwd = PWD_GEN.generatePassword();
    String code = String.format(Locale.ROOT, "CL%05d", index);
    String plate =
        String.format(
            Locale.ROOT,
            "%c%c-%03d-%c%c",
            (char) ('A' + RANDOM.nextInt(26)),
            (char) ('A' + RANDOM.nextInt(26)),
            100 + RANDOM.nextInt(900),
            (char) ('A' + RANDOM.nextInt(26)),
            (char) ('A' + RANDOM.nextInt(26)));
    return new UserCredentialRecord(
        0L,
        UUID.randomUUID(),
        ROLE_CLIENT,
        email,
        pwd,
        encoder.encode(pwd),
        code,
        fn,
        ln,
        randomBirthDate(1970, 35),
        plate);
  }

  private static UserCredentialRecord assignSequentialId(UserCredentialRecord r, long id) {
    return new UserCredentialRecord(
        id,
        r.publicId(),
        r.role(),
        r.email(),
        r.clearPassword(),
        r.passwordHash(),
        r.clientCode(),
        r.firstName(),
        r.lastName(),
        r.birthDate(),
        r.licensePlate());
  }

  private static String randomBirthDate(int baseYear, int yearSpan) {
    int year = baseYear + RANDOM.nextInt(yearSpan);
    int month = 1 + RANDOM.nextInt(12);
    int day = 1 + RANDOM.nextInt(28);
    return String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day);
  }
}
