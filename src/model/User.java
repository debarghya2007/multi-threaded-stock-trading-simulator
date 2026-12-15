
package model;

public class User {

    private int userId;
    private String username;
    private String fullName;
    private double balance;

    public User(int userId, String username,
                String fullName, double balance) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.balance = balance;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
