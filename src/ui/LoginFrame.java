
package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Stock Trading Simulator - Login");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(20, 28, 45));
        mainPanel.setLayout(new GridBagLayout());

        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(30, 41, 59));
        formPanel.setPreferredSize(new Dimension(340, 300));
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );
        formPanel.setLayout(new GridLayout(0, 1, 5, 5));

        JLabel title = new JLabel("STOCK SIMULATOR");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setForeground(Color.WHITE);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(Color.WHITE);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(34, 197, 94));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);

        JButton registerButton = new JButton("CREATE ACCOUNT");
        registerButton.setBackground(new Color(51, 65, 85));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());

        formPanel.add(title);
        formPanel.add(subtitle);
        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(loginButton);
        formPanel.add(registerButton);

        mainPanel.add(formPanel);
        add(mainPanel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password."
            );
            return;
        }

        User user = userDAO.login(username, password);

        if (user != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Welcome, " + user.getFullName() + "!"
            );

            dispose();

            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void register() {
        JTextField nameField = new JTextField();
        JTextField usernameInput = new JTextField();
        JPasswordField passwordInput = new JPasswordField();

        Object[] fields = {
                "Full name:", nameField,
                "Username:", usernameInput,
                "Password:", passwordInput
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Create Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String username = usernameInput.getText().trim();
        String password = new String(passwordInput.getPassword());

        if (name.isEmpty() || username.isEmpty()
                || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "All fields are required."
            );
            return;
        }

        if (password.length() < 8) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password must contain at least 8 characters."
            );
            return;
        }

        boolean success = userDAO.register(
                username, password, name
        );

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!"
            );
            usernameField.setText(username);
            passwordField.setText("");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Registration failed. The username may already exist."
            );
        }
    }
}
