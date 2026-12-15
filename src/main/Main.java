package main;

import threads.MarketPriceThread;
import ui.LoginFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        System.out.println("Application starting...");

        SwingUtilities.invokeLater(() -> {

            System.out.println("Opening LoginFrame...");

            LoginFrame loginFrame = new LoginFrame();

            loginFrame.setVisible(true);

            System.out.println("LoginFrame opened.");
        });

        MarketPriceThread marketPriceThread =
                new MarketPriceThread();

        marketPriceThread.setName("Market-Price-Thread");
        marketPriceThread.start();

        System.out.println("Market thread started.");
    }
}
