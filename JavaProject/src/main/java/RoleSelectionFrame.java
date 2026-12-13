import com.formdev.flatlaf.FlatDarkLaf;
import net.miginfocom.swing.MigLayout;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import java.awt.*;

/**
 * STEP 1 of the app: the person chooses User or Admin.
 * This is the class you run (it has the main method).
 */
public class RoleSelectionFrame extends JFrame {

    public RoleSelectionFrame() {

        setTitle("meki - Choose Role");
        setSize(820, 520);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(
                new MigLayout(
                        "fill, insets 30",
                        "[grow]",
                        "[]8[]30[grow]"
                )
        );

        root.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Welcome to meki");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Choose how you want to continue");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(Theme.MUTED);

        root.add(title, "center, wrap");
        root.add(subtitle, "center, wrap");

        JPanel options = new JPanel(
                new MigLayout(
                        "insets 0, gap 28",
                        "[300!][300!]",
                        "[]"
                )
        );

        options.setOpaque(false);

        options.add(
                createRoleCard(
                        "User",
                        "Browse products and add them to your cart. No sign in needed.",
                        FontAwesomeSolid.USER,
                        Theme.GREEN,
                        "Continue as User",
                        this::openUser
                ), "h 270!"
        );

        options.add(
                createRoleCard(
                        "Admin",
                        "Manage products, sales and reports. Sign in required.",
                        FontAwesomeSolid.USER_SHIELD,
                        Theme.BLUE,
                        "Sign in as Admin",
                        this::openAdminLogin
                ), "h 270!"
        );

        root.add(options, "center");

        setContentPane(root);
    }

    // =========================================
    // ROLE CARD
    // =========================================

    private JPanel createRoleCard(
            String name,
            String description,
            FontAwesomeSolid icon,
            Color accent,
            String buttonText,
            Runnable action
    ) {

        JPanel card = new JPanel(
                new MigLayout(
                        "wrap, fillx, insets 24",
                        "[grow]",
                        "[]14[]8[]push[]"
                )
        );

        card.setBackground(Theme.CARD);

        JLabel iconLabel = new JLabel(FontIcon.of(icon, 46, accent));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
        nameLabel.setForeground(Theme.TEXT);

        JLabel descLabel = new JLabel(
                "<html><div style='width:230px; text-align:center'>"
                        + description + "</div></html>"
        );
        descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        descLabel.setForeground(Theme.MUTED);

        JButton button = new JButton(buttonText);
        button.setBackground(accent);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());

        card.add(iconLabel, "center");
        card.add(nameLabel, "center");
        card.add(descLabel, "center");
        card.add(button, "growx, h 42!");

        return card;
    }

    // =========================================
    // NAVIGATION
    // =========================================

    private void openUser() {
        new UserFrame().setVisible(true);
        dispose();
    }

    private void openAdminLogin() {
        new AdminLoginFrame().setVisible(true);
        dispose();
    }

    // =========================================
    // MAIN METHOD (run this class)
    // =========================================

    public static void main(String[] args) {

        FlatDarkLaf.setup();

        SwingUtilities.invokeLater(() ->
                new RoleSelectionFrame().setVisible(true)
        );
    }
}
