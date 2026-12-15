\# Multi-Threaded Stock Trading Simulator



A Java stock trading simulator backed by JDBC/SQL and a background market-price thread (`MarketPriceThread`), with UI frames (`LoginFrame`, `DashboardFrame`), model classes, and DAO layers.



\## Project Structure

\- `src/main/` — Entry points and test runners (`Main.java`, `DatabaseTest.java`, `UserTest.java`)

\- `src/ui/` — Swing/UI frames (`LoginFrame.java`, `DashboardFrame.java`)\[cite: 5]

\- `src/threads/` — Background simulation threads (`MarketPriceThread.java`)\[cite: 5]

\- `src/dao/` \& `src/model/` — Data access objects and domain models (`Stock`, `User`, `StockPriceDAO`, `PortfolioDAO`, `TradingDAO`, `UserDAO`, `StockDAO`)\[cite: 5]

\- `src/database/` — Database connection handling (`DatabaseConnection.java`)\[cite: 5]

\- `lib/` — MySQL Connector/J library (`mysql-connector-j-26.7.0.jar`)\[cite: 5]



\## Setup \& Run

1\. Ensure your SQL/MySQL database is running and configured in `src/database/DatabaseConnection.java`\[cite: 5].

2\. Open the project in IntelliJ IDEA (or compile with `javac` including `lib/mysql-connector-j-26.7.0.jar` on the classpath) and run `Main`\[cite: 5].

