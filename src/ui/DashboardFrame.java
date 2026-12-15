
package ui;

import dao.PortfolioDAO;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import dao.TradingDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import database.DatabaseConnection;
import dao.StockDAO;
import model.Stock;
import model.User;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final User user;
    private final StockDAO stockDAO = new StockDAO();
    private final TradingDAO tradingDAO = new TradingDAO();
    private final PortfolioDAO portfolioDAO = new PortfolioDAO();
    private Timer refreshTimer;

    private JLabel balanceLabel;
    private JTable stockTable;
    private DefaultTableModel tableModel;

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("Stock Trading Simulator - Dashboard");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        createHeader();
        createSidebar();
        createMarketPanel();

        getContentPane().setBackground(new Color(241, 245, 249));
        startRefreshTimer();
    }

    private void createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 28, 45));
        header.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel title = new JLabel("STOCK TRADING SIMULATOR");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel welcome = new JLabel(
                "Welcome, " + user.getFullName()
        );
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(title, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(5, 1, 5, 10));
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(30, 41, 59));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JButton marketButton = createButton("Market");
        JButton portfolioButton = createButton("Portfolio");
        JButton buyButton = createButton("Buy Stock");
        JButton sellButton = createButton("Sell Stock");
        JButton logoutButton = createButton("Logout");

        marketButton.addActionListener(e -> refreshStocks());

        portfolioButton.addActionListener(e -> showPortfolio());

        buyButton.addActionListener(e -> showTradeMessage("BUY"));

        sellButton.addActionListener(e -> showTradeMessage("SELL"));

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(marketButton);
        sidebar.add(portfolioButton);
        sidebar.add(buyButton);
        sidebar.add(sellButton);
        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBackground(new Color(51, 65, 85));
        button.setForeground(Color.WHITE);
        return button;
    }

    private void createMarketPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );
        mainPanel.setBackground(new Color(241, 245, 249));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(241, 245, 249));

        JLabel marketTitle = new JLabel("Market Overview");
        marketTitle.setFont(new Font("Arial", Font.BOLD, 23));

        balanceLabel = new JLabel(
                String.format("Virtual Balance: ₹%.2f",
                        user.getBalance())
        );
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(new Color(22, 163, 74));

        topPanel.add(marketTitle, BorderLayout.WEST);
        topPanel.add(balanceLabel, BorderLayout.EAST);

        String[] columns = {
                "Symbol", "Company", "Current Price",
                "Previous Price", "Change (%)"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        stockTable = new JTable(tableModel);
        stockTable.setRowHeight(30);
        stockTable.setFont(new Font("Arial", Font.PLAIN, 13));
        stockTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(stockTable);

        JButton refreshButton = new JButton("Refresh Market");
        refreshButton.addActionListener(e -> refreshStocks());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(241, 245, 249));
        bottomPanel.add(refreshButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        refreshStocks();
    }

    private void refreshStocks() {

        try {

            List<Stock> stocks = stockDAO.getAllStocks();

            tableModel.setRowCount(0);

            for (Stock stock : stocks) {

                double change =
                        stock.getCurrentPrice()
                                - stock.getPreviousPrice();

                String direction;

                if (change > 0) {
                    direction = "↑";
                } else if (change < 0) {
                    direction = "↓";
                } else {
                    direction = "-";
                }

                tableModel.addRow(new Object[]{
                        stock.getSymbol(),
                        stock.getStockName(),
                        stock.getCurrentPrice(),
                        direction
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showTradeMessage(String type) {
        int selectedRow = stockTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a stock from the market table."
            );
            return;
        }

        String symbol = tableModel.getValueAt(
                selectedRow, 0
        ).toString();

        String input = JOptionPane.showInputDialog(
                this,
                "Enter quantity for " + symbol + ":",
                type + " STOCK",
                JOptionPane.QUESTION_MESSAGE
        );

        if (input == null) {
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(input.trim());

            if (quantity <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid positive whole number."
            );
            return;
        }

        String result;

        if ("BUY".equals(type)) {
            result = tradingDAO.buyStock(
                    user.getUserId(), symbol, quantity
            );
        } else {
            result = tradingDAO.sellStock(
                    user.getUserId(), symbol, quantity
            );
        }

        JOptionPane.showMessageDialog(this, result);

        if (result.startsWith("Successfully")) {
            refreshBalance();
            refreshStocks();
        }
    }

    private void refreshBalance() {
        String sql = "SELECT balance FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, user.getUserId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double balance = rs.getDouble("balance");
                    user.setBalance(balance);

                    balanceLabel.setText(
                            String.format("Virtual Balance: ₹%.2f",
                                    balance)
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Could not refresh balance."
            );
        }
    }

    private void showPortfolio() {

        JFrame portfolioFrame = new JFrame("My Portfolio");
        portfolioFrame.setSize(850, 500);
        portfolioFrame.setLocationRelativeTo(this);
        portfolioFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {
                "Symbol",
                "Stock Name",
                "Quantity",
                "Average Price",
                "Current Price",
                "Current Value"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        List<Object[]> portfolio = portfolioDAO.getPortfolio(user.getUserId());

        double totalValue = 0;

        for (Object[] row : portfolio) {

            model.addRow(row);

            totalValue += (double) row[5];
        }

        JLabel totalLabel = new JLabel(
                String.format("Total Portfolio Value: ₹%.2f", totalValue)
        );

        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));

        portfolioFrame.add(new JScrollPane(table), BorderLayout.CENTER);
        portfolioFrame.add(totalLabel, BorderLayout.SOUTH);

        portfolioFrame.setVisible(true);
    }

    private void startRefreshTimer() {

        refreshTimer = new Timer(5000, e -> {

            refreshStocks();
            refreshBalance();

        });

        refreshTimer.start();
    }
}
