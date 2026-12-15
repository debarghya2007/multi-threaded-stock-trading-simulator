package dao;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StockPriceDAO {

    private final Random random = new Random();

    public void updateStockPrices() {

        String selectSql = """
                SELECT stock_id, current_price
                FROM stocks
                """;

        String updateSql = """
                UPDATE stocks
                SET previous_price = current_price,
                    current_price = ?
                WHERE stock_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement selectPs = con.prepareStatement(selectSql);
             PreparedStatement updatePs = con.prepareStatement(updateSql)) {

            ResultSet rs = selectPs.executeQuery();

            while (rs.next()) {

                int stockId = rs.getInt("stock_id");
                double currentPrice = rs.getDouble("current_price");

                double changePercent =
                        (random.nextDouble() * 0.04) - 0.02;

                double newPrice =
                        currentPrice + (currentPrice * changePercent);

                if (newPrice < 1) {
                    newPrice = 1;
                }

                updatePs.setDouble(1, newPrice);
                updatePs.setInt(2, stockId);

                updatePs.addBatch();
            }

            updatePs.executeBatch();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
