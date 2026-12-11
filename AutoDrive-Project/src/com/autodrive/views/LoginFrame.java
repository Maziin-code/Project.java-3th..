package com.autodrive.views;

import com.autodrive.dao.UserDAO;
import com.autodrive.models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = UITheme.textField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JButton loginButton = UITheme.button("Sign in to dashboard", true);

    public LoginFrame() {
        setTitle("AutoDrive | Sign in");
        setSize(510, 610);
        setMinimumSize(new Dimension(460, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.NAVY);
        setLayout(new GridBagLayout());

        JPanel card = UITheme.card(new GridBagLayout());
        card.setBorder(new EmptyBorder(35, 38, 35, 38));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel brand = new JLabel("AutoDrive", SwingConstants.CENTER);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brand.setForeground(UITheme.BLUE);
        card.add(brand, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(12, 0, 5, 0);
        JLabel title = new JLabel("Welcome back", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UITheme.TEXT);
        card.add(title, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 27, 0);
        JLabel subtitle = new JLabel("Sign in to manage your rental business", SwingConstants.CENTER);
        subtitle.setFont(UITheme.REGULAR);
        subtitle.setForeground(UITheme.MUTED);
        card.add(subtitle, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(fieldLabel("USERNAME"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(usernameField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(fieldLabel("PASSWORD"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 24, 0);
        passwordField.setFont(UITheme.REGULAR);
        passwordField.setBorder(usernameField.getBorder());
        card.add(passwordField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(loginButton, gbc);
        add(card);

        loginButton.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginButton);
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(UITheme.MUTED);
        return label;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0');

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both your username and password.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws SQLException {
                return new UserDAO().authenticate(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign in to dashboard");
                passwordField.setText("");
                try {
                    User user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "The username or password is incorrect. Check your details and try again.",
                                "Sign-in failed", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    new MainDashboardFrame(user).setVisible(true);
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Sign-in was interrupted. Please try again.",
                            "Sign-in interrupted", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            databaseErrorMessage(cause),
                            "Database connection problem", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private String databaseErrorMessage(Throwable cause) {
        if (cause instanceof SQLException) {
            SQLException sqlException = (SQLException) cause;
            int code = sqlException.getErrorCode();
            if (code == 1045) {
                return "MySQL rejected the database username or password. Check DB_USER and DB_PASSWORD.\n\n"
                        + sqlException.getMessage();
            }
            if (code == 1049 || code == 1146) {
                return "The AutoDrive database or its tables are missing. Run the DatabaseSetup wizard.\n\n"
                        + sqlException.getMessage();
            }
            if (sqlException.getSQLState() != null
                    && sqlException.getSQLState().startsWith("08")) {
                return "Could not reach MySQL. Start it in XAMPP and check DB_HOST and DB_PORT.\n\n"
                        + sqlException.getMessage();
            }
        }
        return "Could not verify the account because the database request failed.\n\n"
                + (cause == null ? "Unknown database error." : cause.getMessage());
    }
}