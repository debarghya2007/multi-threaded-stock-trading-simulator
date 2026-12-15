
package dao;

import database.DatabaseConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TradingDAO {

    public String buyStock(int userId, String symbol, int quantity) {
        if (quantity <= 0) {
            return "Quantity must be greater than zero.";
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Lock the user row to prevent concurrent balance changes.
                BigDecimal balance;

                String userSql =
                        "SELECT balance FROM users " +
                                "WHERE user_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(userSql)) {
                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("User not found.");
                        }
                        balance = rs.getBigDecimal("balance");
                    }
                }

                // Lock the stock row and read its current price.
                int stockId;
                BigDecimal price;

                String stockSql =
                        "SELECT stock_id, current_price FROM stocks " +
                                "WHERE symbol = ? FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(stockSql)) {
                    ps.setString(1, symbol);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Stock not found.");
                        }
                        stockId = rs.getInt("stock_id");
                        price = rs.getBigDecimal("current_price");
                    }
                }

                BigDecimal total = price.multiply(
                        BigDecimal.valueOf(quantity)
                ).setScale(2, RoundingMode.HALF_UP);

                if (balance.compareTo(total) < 0) {
                    con.rollback();
                    return "Insufficient virtual balance.";
                }

                // Deduct the purchase amount.
                String updateBalance =
                        "UPDATE users SET balance = balance - ? " +
                                "WHERE user_id = ?";

                try (PreparedStatement ps =
                             con.prepareStatement(updateBalance)) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }

                // Lock existing portfolio holding, if any.
                int oldQuantity = 0;
                BigDecimal oldAverage = BigDecimal.ZERO;

                String portfolioSql =
                        "SELECT quantity, average_price FROM portfolio " +
                                "WHERE user_id = ? AND stock_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(portfolioSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, stockId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            oldQuantity = rs.getInt("quantity");
                            oldAverage = rs.getBigDecimal("average_price");
                        }
                    }
                }

                int newQuantity = oldQuantity + quantity;

                BigDecimal newAverage = oldAverage
                        .multiply(BigDecimal.valueOf(oldQuantity))
                        .add(total)
                        .divide(BigDecimal.valueOf(newQuantity),
                                2, RoundingMode.HALF_UP);

                if (oldQuantity == 0) {
                    String insertPortfolio =
                            "INSERT INTO portfolio " +
                                    "(user_id, stock_id, quantity, average_price) " +
                                    "VALUES (?, ?, ?, ?)";

                    try (PreparedStatement ps =
                                 con.prepareStatement(insertPortfolio)) {
                        ps.setInt(1, userId);
                        ps.setInt(2, stockId);
                        ps.setInt(3, newQuantity);
                        ps.setBigDecimal(4, newAverage);
                        ps.executeUpdate();
                    }
                } else {
                    String updatePortfolio =
                            "UPDATE portfolio SET quantity = ?, " +
                                    "average_price = ? " +
                                    "WHERE user_id = ? AND stock_id = ?";

                    try (PreparedStatement ps =
                                 con.prepareStatement(updatePortfolio)) {
                        ps.setInt(1, newQuantity);
                        ps.setBigDecimal(2, newAverage);
                        ps.setInt(3, userId);
                        ps.setInt(4, stockId);
                        ps.executeUpdate();
                    }
                }

                // Record the purchase.
                insertTransaction(con, userId, stockId,
                        "BUY", quantity, price, total);

                con.commit();
                return "Successfully purchased " + quantity
                        + " shares of " + symbol + ".";

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Purchase failed: " + e.getMessage();
        }
    }

    public String sellStock(int userId, String symbol, int quantity) {
        if (quantity <= 0) {
            return "Quantity must be greater than zero.";
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Lock user balance.
                String userSql =
                        "SELECT user_id FROM users " +
                                "WHERE user_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(userSql)) {
                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("User not found.");
                        }
                    }
                }

                // Lock stock and read its price.
                int stockId;
                BigDecimal price;

                String stockSql =
                        "SELECT stock_id, current_price FROM stocks " +
                                "WHERE symbol = ? FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(stockSql)) {
                    ps.setString(1, symbol);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Stock not found.");
                        }
                        stockId = rs.getInt("stock_id");
                        price = rs.getBigDecimal("current_price");
                    }
                }

                // Check existing holdings.
                int ownedQuantity;

                String portfolioSql =
                        "SELECT quantity FROM portfolio " +
                                "WHERE user_id = ? AND stock_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(portfolioSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, stockId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "You do not own this stock.";
                        }
                        ownedQuantity = rs.getInt("quantity");
                    }
                }

                if (quantity > ownedQuantity) {
                    con.rollback();
                    return "You do not have enough shares to sell.";
                }

                BigDecimal total = price.multiply(
                        BigDecimal.valueOf(quantity)
                ).setScale(2, RoundingMode.HALF_UP);

                // Add sale proceeds to the user's balance.
                String updateBalance =
                        "UPDATE users SET balance = balance + ? " +
                                "WHERE user_id = ?";

                try (PreparedStatement ps =
                             con.prepareStatement(updateBalance)) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }

                // Update or remove the holding.
                int remaining = ownedQuantity - quantity;

                if (remaining == 0) {
                    String deletePortfolio =
                            "DELETE FROM portfolio " +
                                    "WHERE user_id = ? AND stock_id = ?";

                    try (PreparedStatement ps =
                                 con.prepareStatement(deletePortfolio)) {
                        ps.setInt(1, userId);
                        ps.setInt(2, stockId);
                        ps.executeUpdate();
                    }
                } else {
                    String updatePortfolio =
                            "UPDATE portfolio SET quantity = ? " +
                                    "WHERE user_id = ? AND stock_id = ?";

                    try (PreparedStatement ps =
                                 con.prepareStatement(updatePortfolio)) {
                        ps.setInt(1, remaining);
                        ps.setInt(2, userId);
                        ps.setInt(3, stockId);
                        ps.executeUpdate();
                    }
                }

                // Record the sale.
                insertTransaction(con, userId, stockId,
                        "SELL", quantity, price, total);

                con.commit();
                return "Successfully sold " + quantity
                        + " shares of " + symbol + ".";

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Sale failed: " + e.getMessage();
        }
    }

    private void insertTransaction(
            Connection con, int userId, int stockId,
            String type, int quantity,
            BigDecimal price, BigDecimal total
    ) throws SQLException {

        String sql =
                "INSERT INTO transactions " +
                        "(user_id, stock_id, transaction_type, " +
                        "quantity, price, total_amount) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            ps.setString(3, type);
            ps.setInt(4, quantity);
            ps.setBigDecimal(5, price);
            ps.setBigDecimal(6, total);
            ps.executeUpdate();
        }
    }
}
