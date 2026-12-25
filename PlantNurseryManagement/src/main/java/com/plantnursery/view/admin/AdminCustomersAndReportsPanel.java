package com.plantnursery.view.admin;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.Admin;
import com.plantnursery.model.Customer;
import com.plantnursery.model.Order;
import com.plantnursery.model.Plant;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer Management, Sales & Inventory Reports (with Date Filter & CSV Export), and Settings panels.
 */
public final class AdminCustomersAndReportsPanel {

    private AdminCustomersAndReportsPanel() {}

    public static class CustomersPanel extends JPanel {
        private final NurseryService nurseryService = new NurseryService();
        private final JTextField searchField = new JTextField(18);
        private final DefaultTableModel custModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone", "City", "PIN", "Registered"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        private final JTable custTable = new JTable(custModel);
        private final DefaultTableModel historyModel = new DefaultTableModel(
                new String[]{"Order ID", "Date", "Amount (₹)", "Payment", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        private final JTable historyTable = new JTable(historyModel);
        private final JLabel historyTitle = new JLabel("Select a customer to view purchase history.");
        private List<Customer> currentCustomers = new ArrayList<>();

        public CustomersPanel() {
            setBackground(Theme.WARM_IVORY);
            setLayout(new BorderLayout(0, 14));
            setBorder(new EmptyBorder(22, 26, 26, 26));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel title = new JLabel("Customer Directory");
            title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
            title.setForeground(Theme.FOREST_GREEN);
            top.add(title, BorderLayout.WEST);

            JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            searchRow.setOpaque(false);
            searchField.putClientProperty("JTextField.placeholderText", "Search name, email, city...");
            searchField.addActionListener(e -> reload());
            RoundedButton btn = RoundedButton.primary("Search");
            btn.setPreferredSize(new Dimension(90, 32));
            btn.addActionListener(e -> reload());
            searchRow.add(searchField);
            searchRow.add(btn);
            top.add(searchRow, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);

            RoundedPanel custCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
            custCard.setLayout(new BorderLayout());
            custCard.setBorder(new EmptyBorder(12, 14, 12, 14));
            custTable.setRowHeight(30);
            custTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) loadHistory();
            });
            custCard.add(new JScrollPane(custTable), BorderLayout.CENTER);
            add(custCard, BorderLayout.CENTER);

            RoundedPanel histCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
            histCard.setLayout(new BorderLayout(0, 8));
            histCard.setBorder(new EmptyBorder(12, 14, 12, 14));
            histCard.setPreferredSize(new Dimension(800, 210));
            historyTitle.setFont(Theme.SANS_SMALL_BOLD);
            historyTitle.setForeground(Theme.FOREST_GREEN);
            histCard.add(historyTitle, BorderLayout.NORTH);
            historyTable.setRowHeight(26);
            histCard.add(new JScrollPane(historyTable), BorderLayout.CENTER);
            add(histCard, BorderLayout.SOUTH);

            reload();
        }

        public void reload() {
            try {
                currentCustomers = nurseryService.getAllCustomers(searchField.getText());
                custModel.setRowCount(0);
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
                for (Customer c : currentCustomers) {
                    custModel.addRow(new Object[]{
                            c.getCustomerId(), c.getName(), c.getEmail(), c.getPhone(),
                            c.getCity(), c.getPincode(), sdf.format(c.getCreatedAt())
                    });
                }
            } catch (Exception ex) {
                ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
            }
        }

        private void loadHistory() {
            int row = custTable.getSelectedRow();
            historyModel.setRowCount(0);
            if (row < 0 || row >= currentCustomers.size()) return;
            Customer c = currentCustomers.get(row);
            historyTitle.setText("Purchase History — " + c.getName() + " (" + c.getAddress() + ", " + c.getCity() + ")");
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm");
                for (Order o : nurseryService.getCustomerOrders(c.getCustomerId())) {
                    historyModel.addRow(new Object[]{
                            o.getOrderId(), sdf.format(o.getOrderDate()),
                            o.getTotalAmount().toPlainString(), o.getPaymentMethod(), o.getOrderStatus()
                    });
                }
            } catch (Exception ex) {
                ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
            }
        }
    }

    public static class ReportsPanel extends JPanel {
        private final NurseryService nurseryService = new NurseryService();
        private final JComboBox<String> reportType = new JComboBox<>(new String[]{
                "Daily Sales Report", "Monthly Sales Report", "Most Popular Plants", "Low-Stock Report"
        });
        private final JTextField fromField = new JTextField(LocalDate.now().minusDays(60).toString(), 10);
        private final JTextField toField = new JTextField(LocalDate.now().toString(), 10);
        private final DefaultTableModel model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        private final JTable table = new JTable(model);

        public ReportsPanel() {
            setBackground(Theme.WARM_IVORY);
            setLayout(new BorderLayout(0, 14));
            setBorder(new EmptyBorder(22, 26, 26, 26));

            JPanel top = new JPanel(new BorderLayout(10, 8));
            top.setOpaque(false);
            JLabel title = new JLabel("Sales & Nursery Reports");
            title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
            title.setForeground(Theme.FOREST_GREEN);
            top.add(title, BorderLayout.NORTH);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            controls.setOpaque(false);
            controls.add(new JLabel("Report:"));
            reportType.addActionListener(e -> reload());
            controls.add(reportType);
            controls.add(new JLabel("From (YYYY-MM-DD):"));
            controls.add(fromField);
            controls.add(new JLabel("To:"));
            controls.add(toField);

            RoundedButton runBtn = RoundedButton.primary("Generate");
            runBtn.setPreferredSize(new Dimension(100, 32));
            runBtn.addActionListener(e -> reload());

            RoundedButton csvBtn = RoundedButton.secondary("Export CSV");
            csvBtn.setPreferredSize(new Dimension(112, 32));
            csvBtn.addActionListener(e -> exportCsv());

            controls.add(runBtn);
            controls.add(csvBtn);
            top.add(controls, BorderLayout.CENTER);
            add(top, BorderLayout.NORTH);

            RoundedPanel card = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
            card.setLayout(new BorderLayout());
            card.setBorder(new EmptyBorder(12, 14, 12, 14));
            table.setRowHeight(30);
            card.add(new JScrollPane(table), BorderLayout.CENTER);
            add(card, BorderLayout.CENTER);

            reload();
        }

        public void reload() {
            try {
                LocalDate from = LocalDate.parse(fromField.getText().trim());
                LocalDate to = LocalDate.parse(toField.getText().trim());
                int idx = reportType.getSelectedIndex();

                model.setRowCount(0);
                switch (idx) {
                    case 0 -> {
                        model.setColumnIdentifiers(new String[]{"Date", "Total Orders", "Delivered", "Cancelled", "Revenue (₹)"});
                        for (String[] r : nurseryService.getDailySalesReport(from, to)) model.addRow(r);
                    }
                    case 1 -> {
                        model.setColumnIdentifiers(new String[]{"Month", "Total Orders", "Delivered", "Cancelled", "Revenue (₹)"});
                        for (String[] r : nurseryService.getMonthlySalesReport(from, to)) model.addRow(r);
                    }
                    case 2 -> {
                        model.setColumnIdentifiers(new String[]{"Plant Name", "Category", "Units Sold", "Total Revenue (₹)"});
                        for (String[] r : nurseryService.getPopularPlantsReport(from, to)) model.addRow(r);
                    }
                    case 3 -> {
                        model.setColumnIdentifiers(new String[]{"Plant ID", "Plant Name", "Category", "Current Stock", "Price (₹)"});
                        for (Plant p : nurseryService.getLowStockPlants()) {
                            model.addRow(new Object[]{
                                    p.getPlantId(), p.getName(), p.getCategoryName(),
                                    p.getStockQuantity(), p.getPrice().toPlainString()
                            });
                        }
                    }
                }
            } catch (Exception ex) {
                ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                        "Report error: " + ex.getMessage(), true);
            }
        }

        private void exportCsv() {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new java.io.File("root_bloom_report.csv"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
                int cols = model.getColumnCount();
                for (int c = 0; c < cols; c++) {
                    pw.print(escapeCsv(model.getColumnName(c)));
                    if (c < cols - 1) pw.print(",");
                }
                pw.println();
                for (int r = 0; r < model.getRowCount(); r++) {
                    for (int c = 0; c < cols; c++) {
                        Object val = model.getValueAt(r, c);
                        pw.print(escapeCsv(val == null ? "" : val.toString()));
                        if (c < cols - 1) pw.print(",");
                    }
                    pw.println();
                }
                ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                        "CSV exported to " + fc.getSelectedFile().getName(), false);
            } catch (Exception ex) {
                ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                        "Export failed: " + ex.getMessage(), true);
            }
        }

        private String escapeCsv(String v) {
            if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
                return "\"" + v.replace("\"", "\"\"") + "\"";
            }
            return v;
        }
    }

    public static class SettingsPanel extends JPanel {
        private final NurseryService nurseryService = new NurseryService();
        private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(8, 0, 100, 1));
        private final JLabel adminInfoLabel = new JLabel();

        public SettingsPanel() {
            setBackground(Theme.WARM_IVORY);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(22, 26, 26, 26));

            JLabel title = new JLabel("Nursery Settings & System Status");
            title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
            title.setForeground(Theme.FOREST_GREEN);
            title.setAlignmentX(LEFT_ALIGNMENT);
            add(title);
            add(Box.createVerticalStrut(18));

            RoundedPanel card = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(new EmptyBorder(20, 22, 20, 22));
            card.setAlignmentX(LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(640, 280));

            Admin admin = SessionManager.getInstance().getCurrentAdmin();
            adminInfoLabel.setText("Signed-in Administrator: " +
                    (admin != null ? admin.getName() + " (" + admin.getEmail() + ")" : "Not signed in"));
            adminInfoLabel.setFont(Theme.SANS_SMALL_BOLD);
            adminInfoLabel.setForeground(Theme.FOREST_GREEN);

            JLabel dbLabel = new JLabel("MySQL Connection (" + DBConnection.getUrl() + "): " +
                    (DBConnection.testConnection() ? "Connected" : "Disconnected"));
            dbLabel.setFont(Theme.SANS_SMALL);
            dbLabel.setForeground(Theme.TEXT_CHARCOAL);

            JPanel threshRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            threshRow.setOpaque(false);
            threshRow.setAlignmentX(LEFT_ALIGNMENT);
            threshRow.add(new JLabel("Low-Stock Alert Threshold:"));
            thresholdSpinner.setPreferredSize(new Dimension(70, 32));
            threshRow.add(thresholdSpinner);
            RoundedButton saveBtn = RoundedButton.primary("Save");
            saveBtn.setPreferredSize(new Dimension(90, 32));
            saveBtn.addActionListener(e -> {
                try {
                    nurseryService.setLowStockThreshold((Integer) thresholdSpinner.getValue());
                    ToastNotification.show(SwingUtilities.getWindowAncestor(this), "Settings saved.", false);
                } catch (Exception ex) {
                    ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
                }
            });
            threshRow.add(saveBtn);

            card.add(adminInfoLabel);
            card.add(Box.createVerticalStrut(10));
            card.add(dbLabel);
            card.add(Box.createVerticalStrut(14));
            card.add(threshRow);
            add(card);

            reload();
        }

        public void reload() {
            try {
                thresholdSpinner.setValue(nurseryService.getLowStockThreshold());
                Admin admin = SessionManager.getInstance().getCurrentAdmin();
                if (admin != null) {
                    adminInfoLabel.setText("Signed-in Administrator: " + admin.getName() + " (" + admin.getEmail() + ")");
                }
            } catch (Exception ignored) {}
        }
    }
}
