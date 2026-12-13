
import net.miginfocom.swing.MigLayout;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * Admin must sign in before accessing the dashboard.
 */
public class AdminLoginFrame extends JFrame {

    private final AdminDAO adminDAO = new AdminDAO();

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_SECONDS = 10;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton signInButton = new JButton("Sign In");

    private int failedAttempts = 0;

    public AdminLoginFrame() {

        setTitle("meki - Admin Sign In");
        setSize(480, 620);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(
                new MigLayout(
                        "fill, insets 20",
                        "[grow]",
                        "[grow]"
                )
        );

        root.setBackground(Theme.BACKGROUND);

        JPanel card = new JPanel(
                new MigLayout(
                        "wrap, fillx, insets 32",
                        "[grow]",
                        ""
                )
        );

        card.setBackground(Theme.CARD);

        // Header
        JLabel icon = new JLabel(
                FontIcon.of(FontAwesomeSolid.LOCK, 40, Theme.BLUE)
        );

        JLabel title = new JLabel("Admin Sign In");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Enter your credentials to continue");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);

        card.add(icon, "center");
        card.add(title, "center, gaptop 8");
        card.add(subtitle, "center, gapbottom 20");

        // Username
        card.add(createLabel("Username"));

        usernameField.putClientProperty(
                "JTextField.placeholderText", "Enter username"
        );

        card.add(usernameField, "growx, h 40!");

        // Password
        card.add(createLabel("Password"), "gaptop 12");

        passwordField.putClientProperty(
                "JTextField.placeholderText", "Enter password"
        );

        passwordField.putClientProperty(
                "JPasswordField.showRevealButton", true
        );

        card.add(passwordField, "growx, h 40!");

        // Error message
        errorLabel.setForeground(Theme.RED);
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        card.add(errorLabel, "gaptop 8");

        // Sign in button
        signInButton.setBackground(Theme.BLUE);
        signInButton.setForeground(Color.WHITE);
        signInButton.setFont(new Font("Arial", Font.BOLD, 15));
        signInButton.setFocusPainted(false);
        signInButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        signInButton.addActionListener(e -> attemptLogin());

        card.add(signInButton, "growx, h 44!, gaptop 6");

        // Back button
        JButton back = new JButton(
                "Back",
                FontIcon.of(FontAwesomeSolid.ARROW_LEFT, 14, Theme.MUTED)
        );

        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setForeground(Theme.MUTED);
        back.setFocusPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));

        back.addActionListener(e -> goBack());

        card.add(back, "center, gaptop 6");

        root.add(card, "center, growx");

        setContentPane(root);

        // Press Enter to sign in
        getRootPane().setDefaultButton(signInButton);
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(Theme.TEXT);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        return label;
    }

    // =========================================
    // LOGIN LOGIC
    // =========================================

    private void attemptLogin() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {

            Arrays.fill(password, '\0');

            errorLabel.setText(
                    "Please enter both username and password."
            );

            return;
        }

        try {

            // Create default admin if no admin exists
            adminDAO.createDefaultAdminIfEmpty();

            // Authenticate using MySQL
            boolean valid = adminDAO.authenticate(username, password);

            if (valid) {

                // Retrieve logged-in admin information
                Admin loggedInAdmin =
                        adminDAO.getAdminByUsername(username);

                if (loggedInAdmin != null) {

                    new TestUI(loggedInAdmin).setVisible(true);
                    dispose();

                } else {

                    errorLabel.setText("Unable to load admin information.");

                    JOptionPane.showMessageDialog(
                            this,
                            "Unable to load admin information.",
                            "Login Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

            } else {

                // Wrong password or username
                failedAttempts++;

                passwordField.setText("");

                if (failedAttempts >= MAX_ATTEMPTS) {

                    failedAttempts = 0;
                    lockTemporarily();

                } else {

                    errorLabel.setText(
                            "Wrong username or password. Attempts left: "
                                    + (MAX_ATTEMPTS - failedAttempts)
                    );

                    passwordField.requestFocusInWindow();
                }
            }

        } catch (Exception ex) {

            Arrays.fill(password, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Login failed:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // TEMPORARY LOCKOUT
    // =========================================

    private void lockTemporarily() {

        setFormEnabled(false);

        final int[] remaining = {LOCK_SECONDS};

        errorLabel.setText(
                "Too many attempts. Try again in "
                        + remaining[0] + "s"
        );

        Timer timer = new Timer(1000, null);

        timer.addActionListener(e -> {

            remaining[0]--;

            if (remaining[0] <= 0) {

                timer.stop();

                setFormEnabled(true);

                errorLabel.setText(" ");

                usernameField.requestFocusInWindow();

            } else {

                errorLabel.setText(
                        "Too many attempts. Try again in "
                                + remaining[0] + "s"
                );
            }
        });

        timer.start();
    }

    private void setFormEnabled(boolean enabled) {

        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        signInButton.setEnabled(enabled);
    }

    // =========================================
    // BACK BUTTON
    // =========================================

    private void goBack() {

        new RoleSelectionFrame().setVisible(true);
        dispose();
    }
}
