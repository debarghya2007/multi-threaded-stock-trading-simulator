package dao;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PortfolioDAO {

    public List<Object[]> getPortfolio(int userId) {

        List<Object[]> portfolioList = new ArrayList<>();

        String sql = """
                SELECT s.symbol,
                       s.stock_name,
                       p.quantity,
                       p.average_price,
                       s.current_price,
                       (p.quantity * s.current_price) AS current_value
                FROM portfolio p
                JOIN stocks s ON p.stock_id = s.stock_id
                WHERE p.user_id = ?
                ORDER BY s.symbol
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                portfolioList.add(new Object[]{
                        rs.getString("symbol"),
                        rs.getString("stock_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("average_price"),
                        rs.getDouble("current_price"),
                        rs.getDouble("current_value")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return portfolioList;
    }
}
