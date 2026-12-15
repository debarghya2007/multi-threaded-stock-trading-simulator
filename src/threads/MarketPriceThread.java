package threads;

import dao.StockPriceDAO;

public class MarketPriceThread extends Thread {

    private final StockPriceDAO stockPriceDAO;
    private volatile boolean running = true;

    public MarketPriceThread() {
        stockPriceDAO = new StockPriceDAO();
    }

    @Override
    public void run() {

        while (running) {

            try {

                stockPriceDAO.updateStockPrices();

                System.out.println(
                        "Market prices updated by "
                                + Thread.currentThread().getName()
                );

                Thread.sleep(5000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                break;

            } catch (Exception e) {

                e.printStackTrace();
            }
        }
    }

    public void stopThread() {

        running = false;
        interrupt();
    }
}