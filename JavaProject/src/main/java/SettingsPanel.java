import net.miginfocom.swing.MigLayout;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SettingsPanel extends JPanel {

    private final Admin admin;
    private final Consumer<String> themeChangeListener;
    private final StoreSettingsDAO storeSettingsDAO = new StoreSettingsDAO();
    private final AdminDAO adminDAO = new AdminDAO();
    private final AppPreferencesDAO preferencesDAO = new AppPreferencesDAO();

    // Admin Profile fields
    private JTextField usernameField;
    private JTextField fullNameField;

    // Store Information fields
    private JTextField storeNameField;
    private JTextField storePhoneField;
    private JTextField storeEmailField;
    private JTextArea storeAddressArea;

    // Application Preferences fields
    private JComboBox<String> currencyCombo;
    private JComboBox<String> themeCombo;
    private JCheckBox notificationsCheckBox;

    // Change Password fields
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    // Theme colors
    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color MUTED = new Color(145, 160, 185);
    private final Color BLUE = new Color(25, 145, 225);

    public SettingsPanel(Admin admin, Consumer<String> themeChangeListener) {

        this.admin = admin;
        this.themeChangeListener = themeChangeListener;
//        this.admin = admin;

        setLayout(new MigLayout(
                "fill, insets 22",
                "[grow]",
                "[]15[]"
        ));

        setBackground(BACKGROUND);

        JLabel title = new JLabel("Settings");
        title.setForeground(TEXT);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Manage your account and application settings."
        );
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        add(title, "wrap");
        add(subtitle, "wrap");

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Admin Profile", createProfilePanel());
        tabs.addTab("Change Password", createPasswordPanel());
        tabs.addTab("Store Information", createStorePanel());
        tabs.addTab("Preferences", createPreferencesPanel());

        add(tabs, "grow");
    }

    // =========================================
    // ADMIN PROFILE
    // =========================================

    private JPanel createProfilePanel() {

        JPanel panel = createBasePanel();

        JLabel heading = createHeading("Admin Profile");
        JLabel description = createDescription(
                "Update your administrator account information."
        );

        usernameField = new JTextField(admin.getUsername());
        fullNameField = new JTextField(admin.getFullName());

        panel.add(heading, "wrap");
        panel.add(description, "wrap, gapbottom 20");

        panel.add(createLabel("Username"), "wrap");
        panel.add(usernameField, "growx, h 38!, wrap");

        panel.add(createLabel("Full Name"), "wrap, gaptop 12");
        panel.add(fullNameField, "growx, h 38!, wrap");

        JButton saveButton = createButton("Save Profile");
        saveButton.addActionListener(e -> updateProfile());

        panel.add(saveButton, "right, gaptop 20");

        return panel;
    }

    private void updateProfile() {

        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();

        if (username.isEmpty() || fullName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            boolean updated = adminDAO.updateProfile(
                    admin.getAdminId(),
                    username,
                    fullName
            );

            if (updated) {

                admin.setUsername(username);
                admin.setFullName(fullName);

                JOptionPane.showMessageDialog(
                        this,
                        "Admin profile updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No admin record was updated.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update profile:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // CHANGE PASSWORD
    // =========================================

    private JPanel createPasswordPanel() {

        JPanel panel = createBasePanel();

        JLabel heading = createHeading("Change Password");
        JLabel description = createDescription(
                "Update your administrator account password."
        );

        currentPasswordField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        panel.add(heading, "wrap");
        panel.add(description, "wrap, gapbottom 20");

        panel.add(createLabel("Current Password"), "wrap");
        panel.add(currentPasswordField, "growx, h 38!, wrap");

        panel.add(createLabel("New Password"), "wrap, gaptop 12");
        panel.add(newPasswordField, "growx, h 38!, wrap");

        panel.add(createLabel("Confirm New Password"), "wrap, gaptop 12");
        panel.add(confirmPasswordField, "growx, h 38!, wrap");

        JButton changeButton = createButton("Change Password");
        changeButton.addActionListener(e -> changePassword());

        panel.add(changeButton, "right, gaptop 20");

        return panel;
    }

    private void changePassword() {

        char[] currentPassword = currentPasswordField.getPassword();
        char[] newPassword = newPasswordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        try {

            if (currentPassword.length == 0 ||
                    newPassword.length == 0 ||
                    confirmPassword.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please complete all password fields.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (newPassword.length < 8) {

                JOptionPane.showMessageDialog(
                        this,
                        "New password must contain at least 8 characters.",
                        "Weak Password",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (!java.util.Arrays.equals(newPassword, confirmPassword)) {

                JOptionPane.showMessageDialog(
                        this,
                        "New password and confirmation do not match.",
                        "Password Error",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            boolean changed = adminDAO.changePassword(
                    admin.getAdminId(),
                    currentPassword,
                    newPassword
            );

            if (changed) {

                JOptionPane.showMessageDialog(
                        this,
                        "Password changed successfully!"
                );

                currentPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Current password is incorrect or the password could not be changed.",
                        "Change Password Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to change password:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            java.util.Arrays.fill(currentPassword, '\0');
            java.util.Arrays.fill(newPassword, '\0');
            java.util.Arrays.fill(confirmPassword, '\0');
        }
    }

    // =========================================
    // STORE INFORMATION
    // =========================================

    private JPanel createStorePanel() {

        JPanel panel = createBasePanel();

        JLabel heading = createHeading("Store Information");
        JLabel description = createDescription(
                "Manage your store name and contact information."
        );

        storeNameField = new JTextField();
        storePhoneField = new JTextField();
        storeEmailField = new JTextField();

        storeAddressArea = new JTextArea(4, 20);
        storeAddressArea.setLineWrap(true);
        storeAddressArea.setWrapStyleWord(true);

        JScrollPane addressScroll = new JScrollPane(storeAddressArea);

        panel.add(heading, "wrap");
        panel.add(description, "wrap, gapbottom 20");

        panel.add(createLabel("Store Name"), "wrap");
        panel.add(storeNameField, "growx, h 38!, wrap");

        panel.add(createLabel("Phone Number"), "wrap, gaptop 12");
        panel.add(storePhoneField, "growx, h 38!, wrap");

        panel.add(createLabel("Email Address"), "wrap, gaptop 12");
        panel.add(storeEmailField, "growx, h 38!, wrap");

        panel.add(createLabel("Store Address"), "wrap, gaptop 12");
        panel.add(addressScroll, "growx, h 100!, wrap");

        JButton saveButton = createButton("Save Store Information");
        saveButton.addActionListener(e -> updateStoreInformation());

        panel.add(saveButton, "right, gaptop 20");

        loadStoreInformation();

        return panel;
    }

    // LOAD STORE INFORMATION FROM MYSQL
    private void loadStoreInformation() {

        try {

            StoreSettings settings = storeSettingsDAO.getStoreSettings();

            if (settings != null) {

                storeNameField.setText(settings.getStoreName());
                storePhoneField.setText(settings.getPhone());
                storeEmailField.setText(settings.getEmail());
                storeAddressArea.setText(settings.getAddress());

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No store information was found in the database.",
                        "Store Information",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load store information:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // SAVE STORE INFORMATION TO MYSQL
    private void updateStoreInformation() {

        String storeName = storeNameField.getText().trim();
        String phone = storePhoneField.getText().trim();
        String email = storeEmailField.getText().trim();
        String address = storeAddressArea.getText().trim();

        if (storeName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Store name cannot be empty.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!email.isEmpty() &&
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        StoreSettings settings = new StoreSettings(
                1,
                storeName,
                phone,
                email,
                address
        );

        try {

            boolean updated = storeSettingsDAO.updateStoreSettings(settings);

            if (updated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Store information updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No store record was updated. Please check your database.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update store information:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // APPLICATION PREFERENCES
    // =========================================

    private JPanel createPreferencesPanel() {

        JPanel panel = createBasePanel();

        JLabel heading = createHeading("Application Preferences");
        JLabel description = createDescription(
                "Choose your preferred currency, application theme, and notifications."
        );

        currencyCombo = new JComboBox<>(
                new String[]{"USD", "KHR", "USD + KHR"}
        );

        themeCombo = new JComboBox<>(
                new String[]{"Dark", "Light"}
        );

        notificationsCheckBox = new JCheckBox(
                "Enable application notifications"
        );
        notificationsCheckBox.setForeground(TEXT);
        notificationsCheckBox.setBackground(CARD);
        notificationsCheckBox.setFont(new Font("Arial", Font.PLAIN, 13));
        notificationsCheckBox.setFocusPainted(false);

        panel.add(heading, "wrap");
        panel.add(description, "wrap, gapbottom 20");

        panel.add(createLabel("Currency"), "wrap");
        panel.add(currencyCombo, "growx, h 38!, wrap");

        panel.add(createLabel("Application Theme"), "wrap, gaptop 12");
        panel.add(themeCombo, "growx, h 38!, wrap");

        panel.add(notificationsCheckBox, "wrap, gaptop 18");

        JButton saveButton = createButton("Save Preferences");
        saveButton.addActionListener(e -> updatePreferences());

        panel.add(saveButton, "right, gaptop 20");

        loadPreferences();

        return panel;
    }

    // LOAD APPLICATION PREFERENCES FROM MYSQL
    private void loadPreferences() {

        try {

            AppPreferences preferences = preferencesDAO.getPreferences();

            if (preferences != null) {

                currencyCombo.setSelectedItem(preferences.getCurrency());
                themeCombo.setSelectedItem(preferences.getTheme());
                notificationsCheckBox.setSelected(
                        preferences.isNotificationsEnabled()
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No application preferences were found in the database.",
                        "Application Preferences",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load application preferences:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // SAVE APPLICATION PREFERENCES TO MYSQL
    private void updatePreferences() {

        String currency = (String) currencyCombo.getSelectedItem();
        String theme = (String) themeCombo.getSelectedItem();
        boolean notificationsEnabled = notificationsCheckBox.isSelected();

        if (currency == null || theme == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a currency and application theme.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }



        AppPreferences preferences = new AppPreferences(
                1,
                currency,
                theme,
                notificationsEnabled
        );

        try {

            boolean updated = preferencesDAO.updatePreferences(preferences);

            if (updated) {

                themeChangeListener.accept(theme);

                JOptionPane.showMessageDialog(
                        this,
                        "Application preferences saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No preferences record was updated. Please check your database.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save application preferences:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // COMING SOON PANEL
    // =========================================

    private JPanel createComingSoonPanel(String name) {

        JPanel panel = createBasePanel();

        JLabel label = createHeading(name);
        JLabel description = createDescription(
                "This section will be implemented in the next step."
        );

        panel.add(label, "wrap");
        panel.add(description, "wrap");

        return panel;
    }

    // =========================================
    // UI COMPONENTS
    // =========================================

    private JPanel createBasePanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fillx, insets 25",
                        "[grow]",
                        "[]10[]"
                )
        );

        panel.setBackground(CARD);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        return panel;
    }

    private JLabel createHeading(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Arial", Font.BOLD, 21));

        return label;
    }

    private JLabel createDescription(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font("Arial", Font.PLAIN, 13));

        return label;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }
}
