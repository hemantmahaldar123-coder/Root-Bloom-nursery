package com.plantnursery.view.admin;

import com.plantnursery.model.Admin;
import com.plantnursery.model.Plant;
import com.plantnursery.model.StockLog;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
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
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Inventory Management: Stock levels, low-stock alerts, threshold config, and stock audit logs.
 */
public class AdminInventoryPanel extends JPanel {

    private final NurseryService nurseryService = new NurseryService();
    private final JComboBox<String> filterCombo = new JComboBox<>(new String[]{
            "All Active Plants", "Low Stock Only", "Out of Stock Only"
    });
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(8, 0, 100, 1));
    private final JLabel alertBanner = new JLabel("Checking inventory...");

    private final DefaultTableModel stockModel = new DefaultTableModel(
            new String[]{"ID", "Plant Name", "Category", "Available Stock", "Alert Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable stockTable = new JTable(stockModel);

    private final DefaultTableModel logModel = new DefaultTableModel(
            new String[]{"Log ID", "Plant", "Prev", "New", "Reason", "Updated By", "Timestamp"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable logTable = new JTable(logModel);

    private final JSpinner newQtySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
    private final JTextField reasonField = new JTextField(20);
    private List<Plant> displayedPlants = new ArrayList<>();

    public AdminInventoryPanel() {
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(22, 26, 26, 26));

        // Header + Threshold Config
        JPanel top = new JPanel(new BorderLayout(12, 8));
        top.setOpaque(false);

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Inventory & Stock Control");
        title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
        title.setForeground(Theme.FOREST_GREEN);
        alertBanner.setFont(Theme.SANS_SMALL_BOLD);
        alertBanner.setForeground(Theme.WARN_AMBER);
        titleCol.add(title);
        titleCol.add(Box.createVerticalStrut(4));
        titleCol.add(alertBanner);
        top.add(titleCol, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        controls.setOpaque(false);
        controls.add(new JLabel("Filter:"));
        filterCombo.addActionListener(e -> reload());
        controls.add(filterCombo);
        controls.add(new JLabel("Low-Stock Threshold:"));
        thresholdSpinner.setPreferredSize(new Dimension(64, 32));
        controls.add(thresholdSpinner);

        RoundedButton saveThreshBtn = RoundedButton.secondary("Save Threshold");
        saveThreshBtn.setPreferredSize(new Dimension(126, 32));
        saveThreshBtn.addActionListener(e -> {
            try {
                nurseryService.setLowStockThreshold((Integer) thresholdSpinner.getValue());
                ToastNotification.show(SwingUtilities.getWindowAncestor(this), "Threshold updated.", false);
                reload();
            } catch (Exception ex) {
                ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
            }
        });
        controls.add(saveThreshBtn);
        top.add(controls, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Center: Stock Table + Quick Update Bar + Logs Table
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 14));
        center.setOpaque(false);

        RoundedPanel stockCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        stockCard.setLayout(new BorderLayout(0, 10));
        stockCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        stockTable.setRowHeight(30);
        stockTable.getSelectionModel().addListSelectionListener(e -> {
            int row = stockTable.getSelectedRow();
            if (row >= 0 && row < displayedPlants.size()) {
                newQtySpinner.setValue(displayedPlants.get(row).getStockQuantity());
            }
        });
        stockCard.add(new JScrollPane(stockTable), BorderLayout.CENTER);

        JPanel updateBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        updateBar.setOpaque(false);
        updateBar.add(new JLabel("Selected Plant New Stock:"));
        newQtySpinner.setPreferredSize(new Dimension(80, 32));
        updateBar.add(newQtySpinner);
        updateBar.add(new JLabel("Reason:"));
        reasonField.putClientProperty("JTextField.placeholderText", "e.g., Fresh nursery batch received");
        updateBar.add(reasonField);

        RoundedButton updateBtn = RoundedButton.primary("Update Stock");
        updateBtn.setPreferredSize(new Dimension(130, 34));
        updateBtn.addActionListener(e -> handleStockUpdate());
        updateBar.add(updateBtn);
        stockCard.add(updateBar, BorderLayout.SOUTH);

        RoundedPanel logCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        logCard.setLayout(new BorderLayout(0, 8));
        logCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel logTitle = new JLabel("Recent Stock Update Records");
        logTitle.setFont(Theme.SANS_SMALL_BOLD);
        logTitle.setForeground(Theme.FOREST_GREEN);
        logCard.add(logTitle, BorderLayout.NORTH);
        logTable.setRowHeight(28);
        logCard.add(new JScrollPane(logTable), BorderLayout.CENTER);

        center.add(stockCard);
        center.add(logCard);
        add(center, BorderLayout.CENTER);

        reload();
    }

    public void reload() {
        try {
            int threshold = nurseryService.getLowStockThreshold();
            thresholdSpinner.setValue(threshold);

            List<Plant> all = nurseryService.searchPlants(null, null, null, null, false, "DEFAULT", true);
            long lowCount = all.stream().filter(p -> p.getStockQuantity() > 0 && p.getStockQuantity() <= threshold).count();
            long outCount = all.stream().filter(p -> p.getStockQuantity() <= 0).count();
            alertBanner.setText("Low Stock: " + lowCount + " plants   •   Out of Stock: " + outCount + " plants");
            alertBanner.setForeground((lowCount + outCount) > 0 ? Theme.DANGER_RED : Theme.PRIMARY_GREEN);

            int filterIdx = filterCombo.getSelectedIndex();
            displayedPlants = new ArrayList<>();
            stockModel.setRowCount(0);
            for (Plant p : all) {
                if (filterIdx == 1 && (p.getStockQuantity() <= 0 || p.getStockQuantity() > threshold)) continue;
                if (filterIdx == 2 && p.getStockQuantity() > 0) continue;
                displayedPlants.add(p);
                String status = p.getStockQuantity() <= 0 ? "OUT OF STOCK"
                        : (p.getStockQuantity() <= threshold ? "LOW STOCK" : "Healthy");
                stockModel.addRow(new Object[]{
                        p.getPlantId(), p.getName(), p.getCategoryName(), p.getStockQuantity(), status
                });
            }

            logModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
            for (StockLog sl : nurseryService.getRecentStockLogs(30)) {
                logModel.addRow(new Object[]{
                        sl.getLogId(), sl.getPlantName(), sl.getPreviousQuantity(),
                        sl.getNewQuantity(), sl.getChangeReason(), sl.getUpdatedBy(),
                        sdf.format(sl.getCreatedAt())
                });
            }
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Inventory load error: " + ex.getMessage(), true);
        }
    }

    private void handleStockUpdate() {
        int row = stockTable.getSelectedRow();
        if (row < 0 || row >= displayedPlants.size()) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this), "Select a plant row to update stock.", true);
            return;
        }
        Plant p = displayedPlants.get(row);
        try {
            int qty = (Integer) newQtySpinner.getValue();
            Admin admin = SessionManager.getInstance().getCurrentAdmin();
            String by = admin != null ? admin.getEmail() : "Admin";
            nurseryService.updatePlantStock(p.getPlantId(), qty, reasonField.getText(), by);
            reasonField.setText("");
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Updated stock for " + p.getName() + " to " + qty, false);
            reload();
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
        }
    }
}
