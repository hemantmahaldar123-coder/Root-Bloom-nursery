package com.plantnursery.view.customer;

import com.plantnursery.model.Customer;
import com.plantnursery.model.Order;
import com.plantnursery.model.OrderItem;
import com.plantnursery.model.Plant;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.StatusBadge;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.function.Consumer;

/**
 * Customer Order Tracking & Post-Delivery Review portal.
 */
public class MyOrdersPanel extends JPanel {

    private static final String[] TRACK_STEPS = {"Placed", "Confirmed", "Packed", "Shipped", "Delivered"};

    private final NurseryService nurseryService = new NurseryService();
    private final JPanel ordersContainer = new JPanel();
    private final Consumer<Plant> onOpenPlantForReview;

    public MyOrdersPanel(Consumer<Plant> onOpenPlantForReview) {
        this.onOpenPlantForReview = onOpenPlantForReview;
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 56, 32, 56));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Orders & Live Tracking");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        top.add(title, BorderLayout.WEST);

        RoundedButton refreshBtn = RoundedButton.secondary("Refresh Orders");
        refreshBtn.setPreferredSize(new Dimension(140, 34));
        refreshBtn.addActionListener(e -> reloadOrders());
        top.add(refreshBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        ordersContainer.setOpaque(false);
        ordersContainer.setLayout(new BoxLayout(ordersContainer, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(ordersContainer, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
    }

    public void reloadOrders() {
        ordersContainer.removeAll();
        Customer c = SessionManager.getInstance().getCurrentCustomer();
        if (c == null) {
            JLabel msg = new JLabel("Please sign in to view and track your orders.");
            msg.setFont(Theme.SANS_REGULAR);
            msg.setForeground(Theme.TEXT_MUTED);
            ordersContainer.add(msg);
            ordersContainer.revalidate();
            ordersContainer.repaint();
            return;
        }

        try {
            List<Order> orders = nurseryService.getCustomerOrders(c.getCustomerId());
            if (orders.isEmpty()) {
                JLabel empty = new JLabel("You haven't placed any orders yet. Explore our plants to get started!");
                empty.setFont(Theme.SANS_REGULAR);
                empty.setForeground(Theme.TEXT_MUTED);
                ordersContainer.add(empty);
            } else {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
                for (Order o : orders) {
                    ordersContainer.add(buildOrderCard(o, sdf));
                    ordersContainer.add(Box.createVerticalStrut(16));
                }
            }
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Could not load orders: " + ex.getMessage(), true);
        }
        ordersContainer.revalidate();
        ordersContainer.repaint();
    }

    private JPanel buildOrderCard(Order o, SimpleDateFormat sdf) {
        RoundedPanel card = new RoundedPanel(18, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel left = new JLabel("Order #" + o.getOrderId() + "   •   " + sdf.format(o.getOrderDate()) +
                "   •   " + o.getPaymentMethod());
        left.setFont(Theme.SANS_SMALL_BOLD);
        left.setForeground(Theme.FOREST_GREEN);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        badges.setOpaque(false);
        badges.add(StatusBadge.forOrderStatus(o.getOrderStatus()));
        badges.add(StatusBadge.forOrderStatus(o.getPaymentStatus()));
        JLabel amt = new JLabel("₹" + o.getTotalAmount().toPlainString());
        amt.setFont(Theme.SANS_PRICE);
        amt.setForeground(Theme.TEXT_CHARCOAL);
        badges.add(amt);

        header.add(left, BorderLayout.WEST);
        header.add(badges, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // Tracking Stepper
        if (!"Cancelled".equalsIgnoreCase(o.getOrderStatus())) {
            card.add(buildStepper(o.getOrderStatus()), BorderLayout.CENTER);
        } else {
            JLabel cancelled = new JLabel("This order was cancelled. Any paid amount is marked Refunded.");
            cancelled.setFont(Theme.SANS_SMALL);
            cancelled.setForeground(Theme.DANGER_RED);
            card.add(cancelled, BorderLayout.CENTER);
        }

        // Items list + Review button if delivered
        JPanel itemsBox = new JPanel();
        itemsBox.setOpaque(false);
        itemsBox.setLayout(new BoxLayout(itemsBox, BoxLayout.Y_AXIS));
        for (OrderItem item : o.getItems()) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(3, 0, 3, 0));
            JLabel itemLbl = new JLabel("• " + item.getPlantName() + "  × " + item.getQuantity() +
                    "   (₹" + item.getSubtotal().toPlainString() + ")");
            itemLbl.setFont(Theme.SANS_SMALL);
            row.add(itemLbl, BorderLayout.WEST);

            if ("Delivered".equalsIgnoreCase(o.getOrderStatus())) {
                RoundedButton revBtn = RoundedButton.secondary("Rate & Review");
                revBtn.setPreferredSize(new Dimension(120, 26));
                revBtn.addActionListener(e -> {
                    try {
                        Plant p = nurseryService.getPlantById(item.getPlantId());
                        if (p != null && onOpenPlantForReview != null) {
                            onOpenPlantForReview.accept(p);
                        }
                    } catch (Exception ex) {
                        ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
                    }
                });
                row.add(revBtn, BorderLayout.EAST);
            }
            itemsBox.add(row);
        }
        card.add(itemsBox, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildStepper(String currentStatus) {
        JPanel stepper = new JPanel(new GridLayout(1, TRACK_STEPS.length, 8, 0));
        stepper.setOpaque(false);
        stepper.setBorder(new EmptyBorder(6, 0, 6, 0));

        int currentIdx = 0;
        for (int i = 0; i < TRACK_STEPS.length; i++) {
            if (TRACK_STEPS[i].equalsIgnoreCase(currentStatus)) {
                currentIdx = i;
                break;
            }
        }

        for (int i = 0; i < TRACK_STEPS.length; i++) {
            boolean done = i <= currentIdx;
            RoundedPanel step = new RoundedPanel(12,
                    done ? Theme.PALE_SAGE : Theme.SOFT_CREAM,
                    done ? Theme.LEAF_GREEN : Theme.BORDER_NATURAL, false);
            step.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 6));
            JLabel lbl = new JLabel((done ? "✓ " : "") + TRACK_STEPS[i]);
            lbl.setFont(Theme.SANS_LABEL);
            lbl.setForeground(done ? Theme.FOREST_GREEN : Theme.TEXT_MUTED);
            step.add(lbl);
            stepper.add(step);
        }
        return stepper;
    }
}
