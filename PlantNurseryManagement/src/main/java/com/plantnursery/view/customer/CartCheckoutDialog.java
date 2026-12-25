package com.plantnursery.view.customer;

import com.plantnursery.model.CartItem;
import com.plantnursery.model.Customer;
import com.plantnursery.model.Order;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.ImageUtils;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.StatusBadge;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

/**
 * Shopping Cart, Delivery Checkout, Payment Selection, and Order Confirmation dialog.
 */
public class CartCheckoutDialog extends JDialog {

    private final NurseryService nurseryService = new NurseryService();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootCards = new JPanel(cardLayout);
    private final JPanel itemsListPanel = new JPanel();
    private final JLabel totalLabel = new JLabel("₹0");
    private final JLabel summaryTotalLabel = new JLabel("₹0");
    private final JPanel confirmationPanel = new JPanel(new BorderLayout());

    private final Runnable onRequireLogin;
    private final Consumer<Order> onOrderPlaced;

    public CartCheckoutDialog(Frame owner, Runnable onRequireLogin, Consumer<Order> onOrderPlaced) {
        super(owner, "Shopping Cart & Checkout — Root & Bloom Nursery", true);
        this.onRequireLogin = onRequireLogin;
        this.onOrderPlaced = onOrderPlaced;

        setSize(900, 620);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.WARM_IVORY);

        rootCards.setBackground(Theme.WARM_IVORY);
        rootCards.add(buildCartAndCheckoutView(), "CART");
        rootCards.add(confirmationPanel, "CONFIRM");
        add(rootCards);

        refreshCart();
    }

    private JPanel buildCartAndCheckoutView() {
        JPanel split = new JPanel(new GridLayout(1, 2, 22, 0));
        split.setBackground(Theme.WARM_IVORY);
        split.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Left: Cart Items
        RoundedPanel cartCard = new RoundedPanel(18, Theme.WHITE, Theme.BORDER_NATURAL, true);
        cartCard.setLayout(new BorderLayout(0, 12));
        cartCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel cartTitle = new JLabel("Your Botanical Cart");
        cartTitle.setFont(Theme.SERIF_SUBTITLE);
        cartTitle.setForeground(Theme.FOREST_GREEN);
        cartCard.add(cartTitle, BorderLayout.NORTH);

        itemsListPanel.setOpaque(false);
        itemsListPanel.setLayout(new BoxLayout(itemsListPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(itemsListPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.WHITE);
        cartCard.add(scroll, BorderLayout.CENTER);

        JPanel cartFooter = new JPanel(new BorderLayout());
        cartFooter.setOpaque(false);
        cartFooter.setBorder(new EmptyBorder(10, 0, 0, 0));
        JLabel subLbl = new JLabel("Order Total");
        subLbl.setFont(Theme.SANS_MEDIUM);
        totalLabel.setFont(Theme.SANS_PRICE);
        totalLabel.setForeground(Theme.FOREST_GREEN);
        cartFooter.add(subLbl, BorderLayout.WEST);
        cartFooter.add(totalLabel, BorderLayout.EAST);
        cartCard.add(cartFooter, BorderLayout.SOUTH);

        // Right: Checkout Form
        RoundedPanel checkoutCard = new RoundedPanel(18, Theme.WHITE, Theme.BORDER_NATURAL, true);
        checkoutCard.setLayout(new BoxLayout(checkoutCard, BoxLayout.Y_AXIS));
        checkoutCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel chkTitle = new JLabel("Delivery & Payment");
        chkTitle.setFont(Theme.SERIF_SUBTITLE);
        chkTitle.setForeground(Theme.FOREST_GREEN);
        chkTitle.setAlignmentX(LEFT_ALIGNMENT);
        checkoutCard.add(chkTitle);
        checkoutCard.add(Box.createVerticalStrut(12));

        Customer c = SessionManager.getInstance().getCurrentCustomer();
        JTextField nameField = new JTextField(c != null ? c.getName() : "");
        JTextField phoneField = new JTextField(c != null ? c.getPhone() : "");
        JTextField addressField = new JTextField(c != null ? c.getAddress() : "");
        JTextField cityField = new JTextField(c != null ? c.getCity() : "");
        JTextField pinField = new JTextField(c != null ? c.getPincode() : "");
        JTextArea notesArea = new JTextArea(2, 20);
        notesArea.setLineWrap(true);

        checkoutCard.add(fieldRow("Recipient Name *", nameField));
        checkoutCard.add(Box.createVerticalStrut(8));
        checkoutCard.add(fieldRow("Contact Number *", phoneField));
        checkoutCard.add(Box.createVerticalStrut(8));
        checkoutCard.add(fieldRow("Delivery Address *", addressField));
        checkoutCard.add(Box.createVerticalStrut(8));

        JPanel cityPin = new JPanel(new GridLayout(1, 2, 10, 0));
        cityPin.setOpaque(false);
        cityPin.setAlignmentX(LEFT_ALIGNMENT);
        cityPin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        cityPin.add(fieldRow("City *", cityField));
        cityPin.add(fieldRow("PIN Code *", pinField));
        checkoutCard.add(cityPin);
        checkoutCard.add(Box.createVerticalStrut(8));

        JLabel notesLbl = new JLabel("Order Notes (Optional)");
        notesLbl.setFont(Theme.SANS_SMALL_BOLD);
        notesLbl.setAlignmentX(LEFT_ALIGNMENT);
        checkoutCard.add(notesLbl);
        checkoutCard.add(Box.createVerticalStrut(4));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        notesScroll.setAlignmentX(LEFT_ALIGNMENT);
        checkoutCard.add(notesScroll);
        checkoutCard.add(Box.createVerticalStrut(10));

        JLabel payLbl = new JLabel("Payment Method");
        payLbl.setFont(Theme.SANS_SMALL_BOLD);
        payLbl.setAlignmentX(LEFT_ALIGNMENT);
        checkoutCard.add(payLbl);

        JRadioButton codRadio = new JRadioButton("Cash on Delivery", true);
        JRadioButton onlineRadio = new JRadioButton("Online Payment - Demo Mode");
        codRadio.setOpaque(false);
        onlineRadio.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(codRadio);
        bg.add(onlineRadio);
        JPanel payRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        payRow.setOpaque(false);
        payRow.setAlignmentX(LEFT_ALIGNMENT);
        payRow.add(codRadio);
        payRow.add(onlineRadio);
        checkoutCard.add(payRow);
        checkoutCard.add(Box.createVerticalStrut(10));

        JPanel finalRow = new JPanel(new BorderLayout());
        finalRow.setOpaque(false);
        finalRow.setAlignmentX(LEFT_ALIGNMENT);
        finalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel finLbl = new JLabel("Payable Amount:");
        finLbl.setFont(Theme.SANS_MEDIUM);
        summaryTotalLabel.setFont(Theme.SANS_PRICE);
        summaryTotalLabel.setForeground(Theme.PRIMARY_GREEN);
        finalRow.add(finLbl, BorderLayout.WEST);
        finalRow.add(summaryTotalLabel, BorderLayout.EAST);
        checkoutCard.add(finalRow);
        checkoutCard.add(Box.createVerticalStrut(12));

        RoundedButton placeOrderBtn = RoundedButton.primary("Place Order");
        placeOrderBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        placeOrderBtn.setAlignmentX(LEFT_ALIGNMENT);
        placeOrderBtn.addActionListener(e -> {
            if (!SessionManager.getInstance().isCustomerLoggedIn()) {
                dispose();
                if (onRequireLogin != null) onRequireLogin.run();
                return;
            }
            try {
                String method = onlineRadio.isSelected() ? "Online Payment - Demo Mode" : "Cash on Delivery";
                Order placed = nurseryService.placeCustomerOrder(
                        SessionManager.getInstance().getCurrentCustomer(),
                        addressField.getText(), cityField.getText(), pinField.getText(),
                        phoneField.getText(), method, notesArea.getText()
                );
                showConfirmation(placed);
                if (onOrderPlaced != null) onOrderPlaced.accept(placed);
            } catch (Exception ex) {
                ToastNotification.show(this, ex.getMessage(), true);
            }
        });
        checkoutCard.add(placeOrderBtn);

        split.add(cartCard);
        split.add(checkoutCard);
        return split;
    }

    private JPanel fieldRow(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        JLabel l = new JLabel(label);
        l.setFont(Theme.SANS_SMALL_BOLD);
        l.setForeground(Theme.TEXT_CHARCOAL);
        field.setPreferredSize(new Dimension(180, 32));
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void refreshCart() {
        itemsListPanel.removeAll();
        List<CartItem> items = SessionManager.getInstance().getCartItems();
        if (items.isEmpty()) {
            JLabel empty = new JLabel("Your cart is currently empty. Add plants from the nursery!");
            empty.setFont(Theme.SANS_REGULAR);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(30, 10, 10, 10));
            itemsListPanel.add(empty);
        } else {
            for (CartItem item : items) {
                RoundedPanel row = new RoundedPanel(12, Theme.WARM_IVORY, Theme.BORDER_NATURAL, false);
                row.setLayout(new BorderLayout(10, 0));
                row.setBorder(new EmptyBorder(8, 10, 8, 10));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

                JLabel thumb = new JLabel(ImageUtils.getCoverIcon(item.getPlant().getImagePath(), 52, 52, 10));
                row.add(thumb, BorderLayout.WEST);

                JPanel info = new JPanel();
                info.setOpaque(false);
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                JLabel name = new JLabel(item.getPlant().getName());
                name.setFont(Theme.SANS_SMALL_BOLD);
                JLabel price = new JLabel("₹" + item.getPlant().getPrice().stripTrailingZeros().toPlainString() +
                        " each  •  Subtotal: ₹" + item.getSubtotal().stripTrailingZeros().toPlainString());
                price.setFont(Theme.SANS_SMALL);
                price.setForeground(Theme.TEXT_MUTED);
                info.add(name);
                info.add(Box.createVerticalStrut(4));
                info.add(price);
                row.add(info, BorderLayout.CENTER);

                JPanel qtyBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 10));
                qtyBox.setOpaque(false);
                JButton minus = new JButton("-");
                JLabel qtyLbl = new JLabel(" " + item.getQuantity() + " ");
                qtyLbl.setFont(Theme.SANS_SMALL_BOLD);
                JButton plus = new JButton("+");
                JButton remove = new JButton("x");
                remove.setForeground(Theme.DANGER_RED);

                minus.addActionListener(e -> {
                    SessionManager.getInstance().updateCartQuantity(item.getPlant().getPlantId(), item.getQuantity() - 1);
                    refreshCart();
                });
                plus.addActionListener(e -> {
                    try {
                        SessionManager.getInstance().updateCartQuantity(item.getPlant().getPlantId(), item.getQuantity() + 1);
                        refreshCart();
                    } catch (Exception ex) {
                        ToastNotification.show(this, ex.getMessage(), true);
                    }
                });
                remove.addActionListener(e -> {
                    SessionManager.getInstance().removeFromCart(item.getPlant().getPlantId());
                    refreshCart();
                });

                qtyBox.add(minus);
                qtyBox.add(qtyLbl);
                qtyBox.add(plus);
                qtyBox.add(remove);
                row.add(qtyBox, BorderLayout.EAST);

                itemsListPanel.add(row);
                itemsListPanel.add(Box.createVerticalStrut(8));
            }
        }
        String formattedTotal = "₹" + SessionManager.getInstance().getCartSubtotal().stripTrailingZeros().toPlainString();
        totalLabel.setText(formattedTotal);
        summaryTotalLabel.setText(formattedTotal);
        itemsListPanel.revalidate();
        itemsListPanel.repaint();
    }

    private void showConfirmation(Order order) {
        confirmationPanel.removeAll();
        confirmationPanel.setBackground(Theme.WARM_IVORY);
        confirmationPanel.setBorder(new EmptyBorder(40, 80, 40, 80));

        RoundedPanel card = new RoundedPanel(20, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 36, 32, 36));

        JLabel title = new JLabel("Order Confirmed!");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel idLbl = new JLabel("Order #" + order.getOrderId() + "  •  ₹" + order.getTotalAmount().toPlainString());
        idLbl.setFont(Theme.SANS_PRICE);
        idLbl.setForeground(Theme.PRIMARY_GREEN);
        idLbl.setAlignmentX(CENTER_ALIGNMENT);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        badgeRow.setOpaque(false);
        badgeRow.add(StatusBadge.forOrderStatus(order.getOrderStatus()));
        badgeRow.add(StatusBadge.forOrderStatus(order.getPaymentStatus()));

        JLabel msg = new JLabel("<html><center>Thank you for choosing Root & Bloom Nursery.<br/>" +
                "Your plants are being prepared with care and will ship to:<br/><b>" +
                order.getDeliveryAddress() + ", " + order.getCity() + " - " + order.getPincode() +
                "</b></center></html>");
        msg.setFont(Theme.SANS_REGULAR);
        msg.setForeground(Theme.TEXT_CHARCOAL);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        RoundedButton doneBtn = RoundedButton.primary("Track My Orders");
        doneBtn.setPreferredSize(new Dimension(180, 42));
        doneBtn.setAlignmentX(CENTER_ALIGNMENT);
        doneBtn.addActionListener(e -> dispose());

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(idLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(badgeRow);
        card.add(Box.createVerticalStrut(14));
        card.add(msg);
        card.add(Box.createVerticalStrut(24));
        card.add(doneBtn);

        confirmationPanel.add(card, BorderLayout.CENTER);
        cardLayout.show(rootCards, "CONFIRM");
    }
}
