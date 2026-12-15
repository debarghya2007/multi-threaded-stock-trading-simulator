
package dao;

import database.DatabaseConnection;
import model.Stock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

    public List<Stock> getAllStocks() {
        List<Stock> stocks = new ArrayList<>();

        String sql = "SELECT * FROM stocks ORDER BY symbol";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Stock stock = new Stock(
                        rs.getInt("stock_id"),
                        rs.getString("symbol"),
                        rs.getString("stock_name"),
                        rs.getDouble("current_price"),
                        rs.getDouble("previous_price")
                );

                stocks.add(stock);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stocks;
    }
}
