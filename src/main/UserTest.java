
package main;

import dao.UserDAO;
import model.User;

public class UserTest {

    public static void main(String[] args) {

        UserDAO dao = new UserDAO();

        // Register a test user
        boolean registered = dao.register(
                "testuser",
                "test123",
                "Test User"
        );

        System.out.println(
                "Registration: " + registered
        );

        // Login
        User user = dao.login(
                "testuser",
                "test123"
        );

        if (user != null) {
            System.out.println("Login successful!");
            System.out.println(
                    "Welcome, " + user.getFullName()
            );
            System.out.println(
                    "Balance: " + user.getBalance()
            );
        } else {
            System.out.println("Login unsuccessful!");
        }
    }
}
