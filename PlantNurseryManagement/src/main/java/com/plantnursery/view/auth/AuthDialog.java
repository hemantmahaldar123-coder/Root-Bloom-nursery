package com.plantnursery.view.auth;

import com.plantnursery.model.Admin;
import com.plantnursery.model.Customer;
import com.plantnursery.service.AuthService;
import com.plantnursery.view.common.BotanicalIcon;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.function.Consumer;

/**
 * Modern botanical authentication dialog with pill-segmented navigation
 * for Customer Sign In, Registration, and Admin Portal.
 */
public class AuthDialog extends JDialog {

    private final AuthService authService = new AuthService();
    private final Consumer<Customer> onCustomerSuccess;
    private final Consumer<Admin> onAdminSuccess;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);
    private final JButton[] segButtons = new JButton[3];
    private int activeTab = 0;

    public AuthDialog(Frame owner, int initialTab, Consumer<Customer> onCustomerSuccess, Consumer<Admin> onAdminSuccess) {
        super(owner, "Root & Bloom Nursery — Account Access", true);
        this.onCustomerSuccess = onCustomerSuccess;
        this.onAdminSuccess = onAdminSuccess;

        setSize(520, 670);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout());

        // Top brand + modern pill-segmented switcher
        JPanel top = new JPanel();
        top.setBackground(Theme.WARM_IVORY);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(20, 28, 12, 28));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        brandRow.setOpaque(false);
        brandRow.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 28, Theme.PRIMARY_GREEN)));
        JLabel title = new JLabel("Root & Bloom Nursery");
        title.setFont(Theme.SERIF_SUBTITLE.deriveFont(22f));
        title.setForeground(Theme.FOREST_GREEN);
        brandRow.add(title);
        top.add(brandRow);
        top.add(Box.createVerticalStrut(14));

        RoundedPanel switcher = new RoundedPanel(20, Theme.SOFT_CREAM, Theme.BORDER_NATURAL, false);
        switcher.setLayout(new GridLayout(1, 3, 4, 0));
        switcher.setBorder(new EmptyBorder(4, 4, 4, 4));
        switcher.setMaximumSize(new Dimension(460, 44));

        String[] labels = {"Sign In", "Create Account", "Admin Portal"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            JButton b = new JButton(labels[i]) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (activeTab == idx) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(Theme.WHITE);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            b.setFont(Theme.SANS_SMALL_BOLD);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> selectTab(idx));
            segButtons[i] = b;
            switcher.add(b);
        }
        top.add(switcher);
        add(top, BorderLayout.NORTH);

        cardContainer.setBackground(Theme.WARM_IVORY);
        cardContainer.add(buildCustomerLoginTab(), "TAB_0");
        cardContainer.add(buildRegisterTab(), "TAB_1");
        cardContainer.add(buildAdminLoginTab(), "TAB_2");
        add(cardContainer, BorderLayout.CENTER);

        selectTab(initialTab >= 0 && initialTab < 3 ? initialTab : 0);
    }

    private void selectTab(int idx) {
        this.activeTab = idx;
        cardLayout.show(cardContainer, "TAB_" + idx);
        for (int i = 0; i < segButtons.length; i++) {
            segButtons[i].setForeground(i == idx ? Theme.FOREST_GREEN : Theme.TEXT_MUTED);
            segButtons[i].repaint();
        }
    }

    private JPanel buildCustomerLoginTab() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.WARM_IVORY);
        wrap.setBorder(new EmptyBorder(10, 28, 28, 28));

        RoundedPanel card = new RoundedPanel(22, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(Theme.SERIF_SECTION.deriveFont(24f));
        heading.setForeground(Theme.FOREST_GREEN);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to manage your cart, track deliveries & review plants.");
        sub.setFont(Theme.SANS_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JTextField emailField = createField("ananya@example.com", "you@example.com");
        JPasswordField passField = createPassField("customer123", "Enter your password");
        JLabel errorLabel = createErrorLabel();

        RoundedButton loginBtn = RoundedButton.primary("Sign In to Root & Bloom");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> {
            errorLabel.setText(" ");
            try {
                Customer c = authService.loginCustomer(emailField.getText(), new String(passField.getPassword()));
                dispose();
                if (onCustomerSuccess != null) onCustomerSuccess.accept(c);
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        RoundedPanel demoPill = new RoundedPanel(12, Theme.PALE_SAGE, null, false);
        demoPill.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        demoPill.setAlignmentX(LEFT_ALIGNMENT);
        demoPill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel hint = new JLabel("Demo Customer: ananya@example.com  /  customer123");
        hint.setFont(Theme.SANS_SMALL);
        hint.setForeground(Theme.FOREST_GREEN);
        demoPill.add(hint);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(22));
        card.add(labeled("Email Address", emailField));
        card.add(Box.createVerticalStrut(14));
        card.add(labeled("Password", passField));
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(18));
        card.add(demoPill);

        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel buildRegisterTab() {
        RoundedPanel card = new RoundedPanel(22, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel heading = new JLabel("Create your account");
        heading.setFont(Theme.SERIF_SECTION.deriveFont(22f));
        heading.setForeground(Theme.FOREST_GREEN);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(14));

        JTextField nameField = createField("", "Full name");
        JTextField emailField = createField("", "Email address");
        JTextField phoneField = createField("", "10-digit mobile number");
        JPasswordField passField = createPassField("", "Min 6 characters");
        JPasswordField confirmField = createPassField("", "Re-enter password");
        JTextField addressField = createField("", "House no., street, landmark");
        JTextField cityField = createField("", "City");
        JTextField pincodeField = createField("", "PIN code");
        JLabel errorLabel = createErrorLabel();

        card.add(labeled("Full Name *", nameField));
        card.add(Box.createVerticalStrut(10));

        JPanel contactRow = new JPanel(new GridLayout(1, 2, 10, 0));
        contactRow.setOpaque(false);
        contactRow.setAlignmentX(LEFT_ALIGNMENT);
        contactRow.add(labeled("Email Address *", emailField));
        contactRow.add(labeled("Phone Number *", phoneField));
        card.add(contactRow);
        card.add(Box.createVerticalStrut(10));

        JPanel passRow = new JPanel(new GridLayout(1, 2, 10, 0));
        passRow.setOpaque(false);
        passRow.setAlignmentX(LEFT_ALIGNMENT);
        passRow.add(labeled("Password *", passField));
        passRow.add(labeled("Confirm Password *", confirmField));
        card.add(passRow);
        card.add(Box.createVerticalStrut(10));

        card.add(labeled("Delivery Address *", addressField));
        card.add(Box.createVerticalStrut(10));

        JPanel locRow = new JPanel(new GridLayout(1, 2, 10, 0));
        locRow.setOpaque(false);
        locRow.setAlignmentX(LEFT_ALIGNMENT);
        locRow.add(labeled("City *", cityField));
        locRow.add(labeled("PIN Code *", pincodeField));
        card.add(locRow);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));

        RoundedButton regBtn = RoundedButton.primary("Create Botanical Account");
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        regBtn.setAlignmentX(LEFT_ALIGNMENT);
        regBtn.addActionListener(e -> {
            errorLabel.setText(" ");
            try {
                Customer c = authService.registerCustomer(
                        nameField.getText(), emailField.getText(), phoneField.getText(),
                        new String(passField.getPassword()), new String(confirmField.getPassword()),
                        addressField.getText(), cityField.getText(), pincodeField.getText()
                );
                dispose();
                if (onCustomerSuccess != null) onCustomerSuccess.accept(c);
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
            }
        });
        card.add(regBtn);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(new EmptyBorder(8, 24, 20, 24));
        scroll.getViewport().setBackground(Theme.WARM_IVORY);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.WARM_IVORY);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildAdminLoginTab() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.WARM_IVORY);
        wrap.setBorder(new EmptyBorder(10, 28, 28, 28));

        RoundedPanel card = new RoundedPanel(22, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel heading = new JLabel("Nursery Manager Portal");
        heading.setFont(Theme.SERIF_SECTION.deriveFont(24f));
        heading.setForeground(Theme.FOREST_GREEN);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Authorized access for inventory, fulfillment & sales analytics.");
        sub.setFont(Theme.SANS_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JTextField emailField = createField("admin@rootandbloom.com", "Admin email");
        JPasswordField passField = createPassField("admin123", "Admin password");
        JLabel errorLabel = createErrorLabel();

        RoundedButton loginBtn = RoundedButton.primary("Open Admin Console");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> {
            errorLabel.setText(" ");
            try {
                Admin admin = authService.loginAdmin(emailField.getText(), new String(passField.getPassword()));
                dispose();
                if (onAdminSuccess != null) onAdminSuccess.accept(admin);
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        RoundedPanel demoPill = new RoundedPanel(12, Theme.PALE_SAGE, null, false);
        demoPill.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        demoPill.setAlignmentX(LEFT_ALIGNMENT);
        demoPill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel hint = new JLabel("Seeded Admin: admin@rootandbloom.com  /  admin123");
        hint.setFont(Theme.SANS_SMALL);
        hint.setForeground(Theme.FOREST_GREEN);
        demoPill.add(hint);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(22));
        card.add(labeled("Administrator Email", emailField));
        card.add(Box.createVerticalStrut(14));
        card.add(labeled("Password", passField));
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(18));
        card.add(demoPill);

        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel labeled(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.SANS_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_CHARCOAL);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    private JTextField createField(String initial, String placeholder) {
        JTextField tf = new JTextField(initial);
        tf.setFont(Theme.SANS_REGULAR);
        tf.setPreferredSize(new Dimension(200, 40));
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.putClientProperty("FlatLaf.style", "arc: 12; focusWidth: 1; margin: 4,10,4,10");
        return tf;
    }

    private JPasswordField createPassField(String initial, String placeholder) {
        JPasswordField pf = new JPasswordField(initial);
        pf.setFont(Theme.SANS_REGULAR);
        pf.setPreferredSize(new Dimension(200, 40));
        pf.putClientProperty("JTextField.placeholderText", placeholder);
        pf.putClientProperty("FlatLaf.style", "arc: 12; focusWidth: 1; margin: 4,10,4,10");
        return pf;
    }

    private JLabel createErrorLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(Theme.SANS_SMALL);
        lbl.setForeground(Theme.DANGER_RED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }
}
