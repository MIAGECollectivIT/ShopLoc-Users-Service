package fr.miage.collectivit.usersservice.datagen;

import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedOrder;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedOrderItem;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedProduct;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedShop;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedWallet;
import fr.miage.collectivit.usersservice.datagen.CommerceDataGenerator.GeneratedWalletTx;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class StoreSalesSqlWriter {

  private StoreSalesSqlWriter() {}

  static void writeStoreSql(Path file, List<GeneratedShop> shops, List<GeneratedProduct> products)
      throws IOException {
    try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
      w.write("-- Reset and Seed for ShopLoc Store DB\n");
      w.write("TRUNCATE TABLE store_absences, products, shops RESTART IDENTITY CASCADE;\n\n");

      writeShopsInsert(w, shops);
      writeProductsInsert(w, products);
      writeStoreAbsencesInsert(w, shops.size());
      SeedSqlWriter.writeSequenceReset(w, "shops");
      SeedSqlWriter.writeSequenceReset(w, "products");
      SeedSqlWriter.writeSequenceReset(w, "store_absences");
    }
  }

  private static void writeShopsInsert(BufferedWriter w, List<GeneratedShop> shops)
      throws IOException {
    w.write(
        "INSERT INTO shops (id, uid, name, address, url, category, rib, user_id, owner_uid, latitude, longitude) VALUES\n");
    for (int i = 0; i < shops.size(); i++) {
      GeneratedShop s = shops.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', '%s', '%s', '%s', '%s', '%s', %d, '%s', %.7f, %.7f)%s\n",
              s.id(),
              s.uid(),
              SeedSqlWriter.escapeSql(s.name()),
              SeedSqlWriter.escapeSql(s.address()),
              s.url(),
              SeedSqlWriter.escapeSql(s.category()),
              s.rib(),
              s.merchantUserId(),
              s.ownerUid(),
              s.latitude(),
              s.longitude(),
              SeedSqlWriter.rowSeparator(i, shops.size())));
    }
  }

  private static void writeProductsInsert(BufferedWriter w, List<GeneratedProduct> products)
      throws IOException {
    w.write(
        "\nINSERT INTO products (id, uid, store_id, reference, name, description, price, stock_quantity, image_url) VALUES\n");
    for (int i = 0; i < products.size(); i++) {
      GeneratedProduct p = products.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', %d, '%s', '%s', '%s', %.2f, %d, '%s')%s\n",
              p.id(),
              p.uid(),
              p.storeId(),
              p.reference(),
              SeedSqlWriter.escapeSql(p.name()),
              SeedSqlWriter.escapeSql(p.description()),
              p.price(),
              p.stockQuantity(),
              p.imageUrl(),
              SeedSqlWriter.rowSeparator(i, products.size())));
    }
  }

  private static void writeStoreAbsencesInsert(BufferedWriter w, int shopsCount)
      throws IOException {
    w.write(
        "\n-- Store absences\nINSERT INTO store_absences (store_id, start_date, end_date, reason) VALUES\n");
    for (int i = 1; i <= 40; i++) {
      long storeId = (long) (i * 3) % shopsCount + 1;
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '2026-08-01 08:00:00+02', '2026-08-15 20:00:00+02', 'Congés annuels d''été')%s\n",
              storeId,
              SeedSqlWriter.rowSeparator(i - 1, 40)));
    }
  }

  static void writeSalesSql(Path file, List<GeneratedOrder> orders, List<GeneratedWallet> wallets)
      throws IOException {
    try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
      w.write("-- Reset and Seed for ShopLoc Sales DB\n");
      w.write(
          "TRUNCATE TABLE wallet_transactions, wallets, order_items, orders, sale_transaction_items, sales_transactions, physical_sales_transactions, payment_transactions RESTART IDENTITY CASCADE;\n\n");

      writeOrdersInsert(w, orders);
      writeOrderItemsInsert(w, orders);
      writeWalletsInsert(w, wallets);
      writeWalletTransactionsInsert(w, wallets);
      SeedSqlWriter.writeSequenceReset(w, "orders");
      SeedSqlWriter.writeSequenceReset(w, "order_items");
      SeedSqlWriter.writeSequenceReset(w, "wallets");
      SeedSqlWriter.writeSequenceReset(w, "wallet_transactions");
    }
  }

  private static void writeOrdersInsert(BufferedWriter w, List<GeneratedOrder> orders)
      throws IOException {
    w.write(
        "INSERT INTO orders (id, uid, order_reference, customer_id, customer_email, client_code, total_amount, currency, status, expires_at) VALUES\n");
    for (int i = 0; i < orders.size(); i++) {
      GeneratedOrder o = orders.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', '%s', '%s', '%s', '%s', %.2f, 'EUR', '%s', CURRENT_TIMESTAMP + INTERVAL '2 days')%s\n",
              o.id(),
              o.uid(),
              o.orderReference(),
              o.customerId(),
              o.customerEmail(),
              o.clientCode(),
              o.totalAmount(),
              o.status(),
              SeedSqlWriter.rowSeparator(i, orders.size())));
    }
  }

  private static void writeOrderItemsInsert(BufferedWriter w, List<GeneratedOrder> orders)
      throws IOException {
    w.write(
        "\nINSERT INTO order_items (id, uid, order_id, store_id, store_uid, store_name, product_id, product_uid, product_name, unit_price, quantity, total_price) VALUES\n");
    List<GeneratedOrderItem> allItems = new ArrayList<>();
    for (GeneratedOrder o : orders) {
      allItems.addAll(o.items());
    }
    for (int i = 0; i < allItems.size(); i++) {
      GeneratedOrderItem item = allItems.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', %d, %d, '%s', '%s', %d, '%s', '%s', %.2f, %d, %.2f)%s\n",
              item.id(),
              item.uid(),
              item.orderId(),
              item.storeId(),
              item.storeUid(),
              SeedSqlWriter.escapeSql(item.storeName()),
              item.productId(),
              item.productUid(),
              SeedSqlWriter.escapeSql(item.productName()),
              item.unitPrice(),
              item.quantity(),
              item.totalPrice(),
              SeedSqlWriter.rowSeparator(i, allItems.size())));
    }
  }

  private static void writeWalletsInsert(BufferedWriter w, List<GeneratedWallet> wallets)
      throws IOException {
    w.write("\nINSERT INTO wallets (id, uid, user_id, balance, currency) VALUES\n");
    for (int i = 0; i < wallets.size(); i++) {
      GeneratedWallet wallet = wallets.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', '%s', %.2f, 'EUR')%s\n",
              wallet.id(),
              wallet.uid(),
              wallet.userId(),
              wallet.balance(),
              SeedSqlWriter.rowSeparator(i, wallets.size())));
    }
  }

  private static void writeWalletTransactionsInsert(BufferedWriter w, List<GeneratedWallet> wallets)
      throws IOException {
    w.write(
        "\nINSERT INTO wallet_transactions (id, uid, wallet_id, user_id, transaction_reference, amount, type, balance_after) VALUES\n");
    List<GeneratedWalletTx> allTxs = new ArrayList<>();
    for (GeneratedWallet wal : wallets) {
      allTxs.addAll(wal.transactions());
    }
    for (int i = 0; i < allTxs.size(); i++) {
      GeneratedWalletTx tx = allTxs.get(i);
      w.write(
          String.format(
              Locale.ROOT,
              "(%d, '%s', %d, '%s', '%s', %.2f, '%s', %.2f)%s\n",
              tx.id(),
              tx.uid(),
              tx.walletId(),
              tx.userId(),
              tx.ref(),
              tx.amount(),
              tx.type(),
              tx.balanceAfter(),
              SeedSqlWriter.rowSeparator(i, allTxs.size())));
    }
  }
}
