package fr.miage.collectivit.usersservice.datagen;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

final class CommerceDataGenerator {

  private CommerceDataGenerator() {}

  public record GeneratedShop(
      long id,
      UUID uid,
      String name,
      String address,
      String url,
      String category,
      String rib,
      long merchantUserId,
      UUID ownerUid,
      double latitude,
      double longitude) {}

  public record GeneratedProduct(
      long id,
      UUID uid,
      long storeId,
      String reference,
      String name,
      String description,
      double price,
      int stockQuantity,
      String imageUrl) {}

  public record GeneratedOrderItem(
      long id,
      UUID uid,
      long orderId,
      long storeId,
      UUID storeUid,
      String storeName,
      long productId,
      UUID productUid,
      String productName,
      double unitPrice,
      int quantity,
      double totalPrice) {}

  public record GeneratedOrder(
      long id,
      UUID uid,
      String orderReference,
      String customerId,
      String customerEmail,
      String clientCode,
      double totalAmount,
      String status,
      List<GeneratedOrderItem> items) {}

  public record GeneratedWallet(
      long id, UUID uid, String userId, double balance, List<GeneratedWalletTx> transactions) {}

  public record GeneratedWalletTx(
      long id,
      UUID uid,
      long walletId,
      String userId,
      String ref,
      double amount,
      String type,
      double balanceAfter) {}

  static List<GeneratedShop> generateShops(
      List<UserCredentialRecord> merchants, SecureRandom random) {
    List<GeneratedShop> shops = new ArrayList<>();
    long shopId = 1;

    UserCredentialRecord suzanne = merchants.get(0);
    shops.add(
        new GeneratedShop(
            shopId++,
            UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
            "Burger King Lille",
            "10 Rue Nationale, 59000 Lille",
            "https://www.urban-coeurcommerce.com/wp-content/uploads/2025/01/photo-13-7-1-1.jpg",
            "Restauration",
            "FR7630006000011234567890189",
            suzanne.id(),
            suzanne.publicId(),
            50.6356,
            3.0617));

    shops.add(
        new GeneratedShop(
            shopId++,
            UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"),
            "Printemps Paris",
            "25 Avenue de l'Opéra, 75001 Paris",
            "https://cdn.prod.website-files.com/69c11320dc2f4180f9b647cc/69c11320dc2f4180f9b64a86_printemps-mobile.webp",
            "Commerce de détail",
            "FR7630006000011234567890189",
            suzanne.id(),
            suzanne.publicId(),
            48.8698,
            2.3323));

    List<LilleLocationPool.ShopTemplate> shopTemplates = LilleLocationPool.getShops();
    int templateIdx = 0;
    int templateSize = shopTemplates.size();

    for (int m = 1; m < merchants.size(); m++) {
      UserCredentialRecord merchant = merchants.get(m);
      int shopCount = m <= 19 ? 2 : 1;
      for (int s = 0; s < shopCount; s++) {
        LilleLocationPool.ShopTemplate tmpl = shopTemplates.get(templateIdx % templateSize);
        templateIdx++;
        shops.add(
            createGeneratedShop(
                shopId++, merchant, tmpl, s > 0, templateIdx, templateSize, random));
      }
    }
    return shops;
  }

  private static GeneratedShop createGeneratedShop(
      long id,
      UserCredentialRecord merchant,
      LilleLocationPool.ShopTemplate tmpl,
      boolean isAnnex,
      int templateIdx,
      int templateSize,
      SecureRandom random) {
    StringBuilder name = new StringBuilder(tmpl.name());
    if (isAnnex) {
      name.append(" Annexe");
    }
    if (templateIdx > templateSize) {
      name.append(' ').append(templateIdx / templateSize + 1);
    }

    double lat = tmpl.latitude() + ((random.nextDouble() - 0.5) * 0.003);
    double lon = tmpl.longitude() + ((random.nextDouble() - 0.5) * 0.003);

    return new GeneratedShop(
        id,
        UUID.randomUUID(),
        name.toString(),
        tmpl.address(),
        tmpl.imageUrl(),
        tmpl.category(),
        String.format(Locale.ROOT, "FR7630006000%012d", id + 1),
        merchant.id(),
        merchant.publicId(),
        lat,
        lon);
  }

  static List<GeneratedProduct> generateProducts(List<GeneratedShop> shops, SecureRandom random) {
    List<GeneratedProduct> products = new ArrayList<>();
    List<LilleLocationPool.ProductTemplate> catalog = LilleLocationPool.getProductsCatalog();
    long prodId = 1;
    int catSize = catalog.size();

    for (GeneratedShop shop : shops) {
      int count = 12 + random.nextInt(2);
      for (int i = 0; i < count; i++) {
        LilleLocationPool.ProductTemplate tmpl = catalog.get((int) ((prodId - 1) % catSize));
        products.add(createGeneratedProduct(prodId++, shop, tmpl));
      }
    }
    return products;
  }

  private static GeneratedProduct createGeneratedProduct(
      long id, GeneratedShop shop, LilleLocationPool.ProductTemplate tmpl) {
    String ref = String.format(Locale.ROOT, "REF-%03d-%s", shop.id(), tmpl.reference());
    return new GeneratedProduct(
        id,
        UUID.randomUUID(),
        shop.id(),
        ref,
        tmpl.name() + " (" + shop.name() + ")",
        tmpl.description(),
        tmpl.price(),
        tmpl.stockQuantity(),
        tmpl.imageUrl());
  }

  static List<GeneratedOrder> generateOrders(
      List<UserCredentialRecord> clients,
      List<GeneratedShop> shops,
      List<GeneratedProduct> products,
      SecureRandom random) {
    List<GeneratedOrder> orders = new ArrayList<>();
    Map<Long, GeneratedShop> shopsById = new HashMap<>(shops.size());
    for (GeneratedShop shop : shops) {
      shopsById.put(shop.id(), shop);
    }
    AtomicLong itemIdSeq = new AtomicLong(1);

    for (int i = 0; i < 1000; i++) {
      orders.add(createOrder(i, i + 1L, itemIdSeq, clients, shops, shopsById, products, random));
    }
    return orders;
  }

  private static GeneratedOrder createOrder(
      int index,
      long orderId,
      AtomicLong itemIdSeq,
      List<UserCredentialRecord> clients,
      List<GeneratedShop> shops,
      Map<Long, GeneratedShop> shopsById,
      List<GeneratedProduct> products,
      SecureRandom random) {
    UserCredentialRecord client = clients.get(random.nextInt(clients.size()));
    GeneratedShop fallbackShop = shops.get(random.nextInt(shops.size()));
    String ref = String.format(Locale.ROOT, "ORD-2026-%06d", orderId);

    int itemCount = 1 + random.nextInt(3);
    List<GeneratedOrderItem> items = new ArrayList<>(itemCount);
    double total = 0.0;

    for (int k = 0; k < itemCount; k++) {
      GeneratedProduct p = products.get(random.nextInt(products.size()));
      GeneratedShop itemShop = shopsById.getOrDefault(p.storeId(), fallbackShop);
      int qty = 1 + random.nextInt(2);
      double itemTotal = Math.round(p.price() * qty * 100.0) / 100.0;
      total += itemTotal;
      items.add(createOrderItem(itemIdSeq.getAndIncrement(), orderId, itemShop, p, qty, itemTotal));
    }

    total = Math.round(total * 100.0) / 100.0;
    String status =
        index % 10 == 0 ? "PENDING_PAYMENT" : index % 25 == 0 ? "CANCELLED" : "COMPLETED";

    return new GeneratedOrder(
        orderId,
        UUID.randomUUID(),
        ref,
        client.publicId().toString(),
        client.email(),
        client.clientCode(),
        total,
        status,
        items);
  }

  private static GeneratedOrderItem createOrderItem(
      long id,
      long orderId,
      GeneratedShop shop,
      GeneratedProduct product,
      int qty,
      double itemTotal) {
    return new GeneratedOrderItem(
        id,
        UUID.randomUUID(),
        orderId,
        shop.id(),
        shop.uid(),
        shop.name(),
        product.id(),
        product.uid(),
        product.name(),
        product.price(),
        qty,
        itemTotal);
  }

  static List<GeneratedWallet> generateWallets(
      List<UserCredentialRecord> activeClients, SecureRandom random) {
    List<GeneratedWallet> wallets = new ArrayList<>();
    long walletId = 1;
    AtomicLong txIdSeq = new AtomicLong(1);

    for (UserCredentialRecord client : activeClients) {
      wallets.add(createWallet(walletId++, txIdSeq, client, random));
    }
    return wallets;
  }

  private static GeneratedWallet createWallet(
      long walletId, AtomicLong txIdSeq, UserCredentialRecord client, SecureRandom random) {
    double balance = 50.0 + random.nextInt(150);
    String userUid = client.publicId().toString();
    long reloadId = txIdSeq.getAndIncrement();
    long debitId = txIdSeq.getAndIncrement();

    GeneratedWalletTx reloadTx =
        new GeneratedWalletTx(
            reloadId,
            UUID.randomUUID(),
            walletId,
            userUid,
            String.format(Locale.ROOT, "WTX-%06d", reloadId + 1),
            balance + 40.0,
            "RELOAD",
            balance + 40.0);

    GeneratedWalletTx debitTx =
        new GeneratedWalletTx(
            debitId,
            UUID.randomUUID(),
            walletId,
            userUid,
            String.format(Locale.ROOT, "WTX-%06d", debitId + 1),
            40.0,
            "DEBIT",
            balance);

    return new GeneratedWallet(
        walletId, UUID.randomUUID(), userUid, balance, List.of(reloadTx, debitTx));
  }
}
