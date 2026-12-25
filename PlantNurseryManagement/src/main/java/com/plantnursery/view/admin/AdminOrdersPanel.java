package com.plantnursery.view.admin;

import com.plantnursery.dao.OrderDAO;
import com.plantnursery.model.Admin;
import com.plantnursery.model.Order;
import com.plantnursery.model.OrderItem;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Order Management & State-Machine Status Transition Panel.
 */
public class AdminOrdersPanel extends JPanel {

    private final NurseryService nurseryService = new NurseryService();
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{
            "All", "Placed", "Confirmed", "Packed", "Shipped", "Delivered", "Cancelled"
    });
    private final DefaultTableModel ordersModel = new DefaultTableModel(
            new String[]{"Order ID", "Customer", "Date", "Amount (₹)", "Payment", "Pay Status", "Order Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable ordersTable = new JTable(ordersModel);
    private final DefaultTableModel itemsModel = new DefaultTableModel(
            new String[]{"Plant", "Qty", "Unit Price (₹)", "Subtotal (₹)"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable itemsTable = new JTable(itemsModel);
    private final JLabel selectedMetaLabel = new JLabel("Select an order to inspect items and update status.");

    private final RoundedButton confirmBtn = RoundedButton.secondary("Confirm Order");
    private final RoundedButton packBtn = RoundedButton.secondary("Mark Packed");
    private final RoundedButton shipBtn = RoundedButton.secondary("Dispatch / Ship");
    private final RoundedButton deliverBtn = RoundedButton.primary("Mark Delivered");
    private final RoundedButton cancelBtn = RoundedButton.outline("Cancel Order");

    private List<Order> currentOrders = new ArrayList<>();

    public AdminOrdersPanel() {
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(22, 26, 26, 26));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Order Management & Fulfillment");
        title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
        title.setForeground(Theme.FOREST_GREEN);
        top.add(title, BorderLayout.WEST);

        JPanel filterBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterBox.setOpaque(false);
        filterBox.add(new JLabel("Filter Status:"));
        statusFilter.addActionListener(e -> reload());
        filterBox.add(statusFilter);
        RoundedButton refreshBtn = RoundedButton.outline("Refresh");
        refreshBtn.setPreferredSize(new Dimension(88, 32));
        refreshBtn.addActionListener(e -> reload());
        filterBox.add(refreshBtn);
        top.add(filterBox, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Orders table
        RoundedPanel ordersCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        ordersCard.setLayout(new BorderLayout());
        ordersCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        ordersTable.setRowHeight(30);
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelectionDetails();
        });
        ordersCard.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        add(ordersCard, BorderLayout.CENTER);

        // Bottom: Order Items + Status Transition Bar
        RoundedPanel detailCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        detailCard.setLayout(new BorderLayout(0, 10));
        detailCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        detailCard.setPreferredSize(new Dimension(800, 230));

        selectedMetaLabel.setFont(Theme.SANS_SMALL_BOLD);
        selectedMetaLabel.setForeground(Theme.FOREST_GREEN);
        detailCard.add(selectedMetaLabel, BorderLayout.NORTH);

        itemsTable.setRowHeight(26);
        detailCard.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnRow.setOpaque(false);
        confirmBtn.addActionListener(e -> transitionSelected("Confirmed"));
        packBtn.addActionListener(e -> transitionSelected("Packed"));
        shipBtn.addActionListener(e -> transitionSelected("Shipped"));
        deliverBtn.addActionListener(e -> transitionSelected("Delivered"));
        cancelBtn.setForeground(Theme.DANGER_RED);
        cancelBtn.addActionListener(e -> {
            Order o = getSelectedOrder();
            if (o == null) return;
            int res = JOptionPane.showConfirmDialog(this,
                    "Cancel Order #" + o.getOrderId() + " and restore stock to inventory?",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                transitionSelected("Cancelled");
            }
        });

        btnRow.add(confirmBtn);
        btnRow.add(packBtn);
        btnRow.add(shipBtn);
        btnRow.add(deliverBtn);
        btnRow.add(cancelBtn);
        detailCard.add(btnRow, BorderLayout.SOUTH);

        add(detailCard, BorderLayout.SOUTH);
        reload();
    }

    public void reload() {
        try {
            String filter = (String) statusFilter.getSelectedItem();
            currentOrders = nurseryService.getAllOrders(filter);
            ordersModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm");
            for (Order o : currentOrders) {
                ordersModel.addRow(new Object[]{
                        o.getOrderId(),
                        o.getCustomerName(),
                        sdf.format(o.getOrderDate()),
                        o.getTotalAmount().toPlainString(),
                        o.getPaymentMethod(),
                        o.getPaymentStatus(),
                        o.getOrderStatus()
                });
            }
            updateSelectionDetails();
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Failed to load orders: " + ex.getMessage(), true);
        }
    }

    private Order getSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) return null;
        return currentOrders.get(row);
    }

    private void updateSelectionDetails() {
        Order o = getSelectedOrder();
        itemsModel.setRowCount(0);
        if (o == null) {
            selectedMetaLabel.setText("Select an order to inspect items and update status.");
            confirmBtn.setEnabled(false);
            packBtn.setEnabled(false);
            shipBtn.setEnabled(false);
            deliverBtn.setEnabled(false);
            cancelBtn.setEnabled(false);
            return;
        }
        selectedMetaLabel.setText("Order #" + o.getOrderId() + "  •  " + o.getCustomerName() +
                " (" + o.getContactNumber() + ")  •  Ship to: " + o.getDeliveryAddress() + ", " +
                o.getCity() + " - " + o.getPincode());
        for (OrderItem oi : o.getItems()) {
            itemsModel.addRow(new Object[]{
                    oi.getPlantName(), oi.getQuantity(),
                    oi.getUnitPrice().toPlainString(), oi.getSubtotal().toPlainString()
            });
        }
        String st = o.getOrderStatus();
        confirmBtn.setEnabled(OrderDAO.isValidTransition(st, "Confirmed"));
        packBtn.setEnabled(OrderDAO.isValidTransition(st, "Packed"));
        shipBtn.setEnabled(OrderDAO.isValidTransition(st, "Shipped"));
        deliverBtn.setEnabled(OrderDAO.isValidTransition(st, "Delivered"));
        cancelBtn.setEnabled(OrderDAO.isValidTransition(st, "Cancelled"));
    }

    private void transitionSelected(String targetStatus) {
        Order o = getSelectedOrder();
        if (o == null) return;
        try {
            Admin admin = SessionManager.getInstance().getCurrentAdmin();
            String by = admin != null ? admin.getEmail() : "Admin";
            nurseryService.updateOrderStatus(o.getOrderId(), targetStatus, by);
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Order #" + o.getOrderId() + " updated to " + targetStatus, false);
            reload();
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
        }
    }
}
