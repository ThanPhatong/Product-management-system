import net.miginfocom.swing.MigLayout;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * STEP 2 (User): the page a normal customer sees.
 * No sign in. They can search products and add them to a cart.
 */
public class UserFrame extends JFrame {

    // Simple product holder
    private static class Product {
        final String name;
        final int price;
        final FontAwesomeSolid icon;

        Product(String name, int price, FontAwesomeSolid icon) {
            this.name = name;
            this.price = price;
            this.icon = icon;
        }
    }

    private final Product[] products = {
            new Product("Headphones JBL", 703, FontAwesomeSolid.HEADPHONES),
            new Product("Smart watch", 837, FontAwesomeSolid.CLOCK),
            new Product("Sun glasses", 459, FontAwesomeSolid.GLASSES),
            new Product("Eye shadows", 423, FontAwesomeSolid.EYE),
            new Product("Eyelash", 902, FontAwesomeSolid.EYE),
            new Product("Gold side table", 390, FontAwesomeSolid.CUBE),
            new Product("Lawson sofa", 902, FontAwesomeSolid.COUCH),
            new Product("Desk lamp", 85, FontAwesomeSolid.LIGHTBULB)
    };

    // product name -> quantity
    private final Map<String, Integer> cart = new LinkedHashMap<>();
    private final Map<String, Integer> prices = new LinkedHashMap<>();

    private final JTextField searchField = new JTextField();
    private final JButton cartButton = new JButton();
    private final JPanel productGrid = new JPanel(
            new MigLayout(
                    "wrap 4, fillx, insets 0, gap 18",
                    "[grow, fill, sizegroup col]",
                    "[]"
            )
    );

    public UserFrame() {

        setTitle("meki - Shop");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        for (Product p : products) {
            prices.put(p.name, p.price);
        }

        JPanel root = new JPanel(
                new MigLayout(
                        "fill, insets 0, gap 0",
                        "[grow]",
                        "[65!][grow]"
                )
        );

        root.add(createHeader(), "growx, wrap");
        root.add(createBody(), "grow");

        setContentPane(root);

        updateCartButton();
        refreshProducts();
    }

    // =========================================
    // HEADER
    // =========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new MigLayout(
                        "fill, insets 12 24",
                        "[][grow][][]",
                        "[]"
                )
        );

        header.setBackground(Theme.SIDEBAR);

        JLabel logo = new JLabel("meki");
        logo.setFont(new Font("Arial", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);

        searchField.putClientProperty(
                "JTextField.placeholderText", "Search products..."
        );
        searchField.putClientProperty(
                "JTextField.leadingIcon",
                FontIcon.of(FontAwesomeSolid.SEARCH, 14, Theme.MUTED)
        );

        // Filter the product grid while the user types
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshProducts();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshProducts();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshProducts();
            }
        });

        cartButton.setIcon(
                FontIcon.of(FontAwesomeSolid.SHOPPING_CART, 16, Color.WHITE)
        );
        cartButton.setBackground(Theme.BLUE);
        cartButton.setForeground(Color.WHITE);
        cartButton.setFont(new Font("Arial", Font.BOLD, 13));
        cartButton.setFocusPainted(false);
        cartButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cartButton.addActionListener(e -> showCart());

        JButton switchRole = new JButton(
                "Switch Role",
                FontIcon.of(FontAwesomeSolid.SIGN_OUT_ALT, 15, Theme.TEXT)
        );
        switchRole.setBackground(Theme.CARD);
        switchRole.setForeground(Theme.TEXT);
        switchRole.setFocusPainted(false);
        switchRole.setCursor(new Cursor(Cursor.HAND_CURSOR));
        switchRole.addActionListener(e -> {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        });

        header.add(logo);
        header.add(searchField, "w 320!, h 36!, gapleft 30");
        header.add(cartButton, "h 36!, gapleft push");
        header.add(switchRole, "h 36!, gapleft 12");

        return header;
    }

    // =========================================
    // BODY
    // =========================================

    private JPanel createBody() {

        JPanel body = new JPanel(
                new MigLayout(
                        "fill, insets 24",
                        "[grow]",
                        "[]4[]18[grow]"
                )
        );

        body.setBackground(Theme.BACKGROUND);

        JLabel welcome = new JLabel("Welcome, Guest");
        welcome.setFont(new Font("Arial", Font.BOLD, 24));
        welcome.setForeground(Color.WHITE);

        JLabel hint = new JLabel("Pick something you like and add it to your cart.");
        hint.setFont(new Font("Arial", Font.PLAIN, 13));
        hint.setForeground(Theme.MUTED);

        productGrid.setOpaque(false);

        // Wrapper keeps the cards at the top instead of stretching them
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(productGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(
                wrapper,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        body.add(welcome, "wrap");
        body.add(hint, "wrap");
        body.add(scroll, "grow");

        return body;
    }

    // =========================================
    // PRODUCT GRID
    // =========================================

    private void refreshProducts() {

        String query = searchField.getText().trim().toLowerCase();

        productGrid.removeAll();

        int shown = 0;

        for (Product p : products) {
            if (p.name.toLowerCase().contains(query)) {
                productGrid.add(createProductCard(p), "grow");
                shown++;
            }
        }

        if (shown == 0) {
            JLabel empty = new JLabel("No products found.");
            empty.setForeground(Theme.MUTED);
            empty.setFont(new Font("Arial", Font.PLAIN, 15));
            productGrid.add(empty, "span, center, gaptop 40");
        }

        productGrid.revalidate();
        productGrid.repaint();
    }

    private JPanel createProductCard(Product product) {

        JPanel card = new JPanel(
                new MigLayout(
                        "wrap, fillx, insets 18",
                        "[grow]",
                        "[]12[]4[]14[]"
                )
        );

        card.setBackground(Theme.CARD);

        JLabel icon = new JLabel(
                FontIcon.of(product.icon, 44, Theme.BLUE)
        );
        icon.setBorder(new EmptyBorder(18, 0, 18, 0));

        JLabel name = new JLabel(product.name);
        name.setFont(new Font("Arial", Font.BOLD, 15));
        name.setForeground(Theme.TEXT);

        JLabel price = new JLabel("$" + product.price);
        price.setFont(new Font("Arial", Font.BOLD, 18));
        price.setForeground(Theme.GREEN);

        JButton add = new JButton("Add to Cart");
        add.setBackground(Theme.BLUE);
        add.setForeground(Color.WHITE);
        add.setFocusPainted(false);
        add.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add.addActionListener(e -> addToCart(product));

        card.add(icon, "center");
        card.add(name, "center");
        card.add(price, "center");
        card.add(add, "growx, h 36!");

        return card;
    }

    // =========================================
    // CART
    // =========================================

    private void addToCart(Product product) {
        cart.merge(product.name, 1, Integer::sum);
        updateCartButton();
    }

    private int cartCount() {
        int count = 0;
        for (int qty : cart.values()) {
            count += qty;
        }
        return count;
    }

    private void updateCartButton() {
        cartButton.setText("Cart (" + cartCount() + ")");
    }

    private void showCart() {

        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your cart is empty.",
                    "Cart",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        StringBuilder text = new StringBuilder();
        int total = 0;

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {

            int lineTotal = prices.get(entry.getKey()) * entry.getValue();
            total += lineTotal;

            text.append(entry.getKey())
                    .append("  x")
                    .append(entry.getValue())
                    .append("   $")
                    .append(lineTotal)
                    .append("\n");
        }

        text.append("\nTotal: $").append(total);

        Object[] options = {"Close", "Clear Cart"};

        int choice = JOptionPane.showOptionDialog(
                this,
                text.toString(),
                "Your Cart",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 1) {
            cart.clear();
            updateCartButton();
        }
    }
}
