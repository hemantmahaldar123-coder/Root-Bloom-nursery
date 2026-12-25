package com.plantnursery.view.admin;

import com.plantnursery.model.Admin;
import com.plantnursery.model.Category;
import com.plantnursery.model.Plant;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Plant Catalogue CRUD: Add, Search, View, Edit, Soft-Deactivate / Restore.
 */
public class AdminPlantsPanel extends JPanel {

    private final NurseryService nurseryService = new NurseryService();
    private final JTextField searchField = new JTextField(18);
    private final JCheckBox showInactiveCheck = new JCheckBox("Include Inactive");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Category", "Price (₹)", "Stock", "Rating", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<Plant> currentPlants = new ArrayList<>();

    public AdminPlantsPanel() {
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(22, 26, 26, 26));

        JPanel top = new JPanel(new BorderLayout(12, 10));
        top.setOpaque(false);
        JLabel title = new JLabel("Manage Plants");
        title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
        title.setForeground(Theme.FOREST_GREEN);
        top.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        searchField.putClientProperty("JTextField.placeholderText", "Search plant name...");
        searchField.addActionListener(e -> reload());
        showInactiveCheck.setOpaque(false);
        showInactiveCheck.addActionListener(e -> reload());

        RoundedButton searchBtn = RoundedButton.outline("Search");
        searchBtn.setPreferredSize(new Dimension(84, 34));
        searchBtn.addActionListener(e -> reload());

        RoundedButton addBtn = RoundedButton.primary("+ Add Plant");
        addBtn.setPreferredSize(new Dimension(128, 34));
        addBtn.addActionListener(e -> openPlantForm(null));

        RoundedButton editBtn = RoundedButton.secondary("Edit Selected");
        editBtn.setPreferredSize(new Dimension(120, 34));
        editBtn.addActionListener(e -> {
            Plant sel = getSelectedPlant();
            if (sel != null) openPlantForm(sel);
        });

        RoundedButton toggleBtn = RoundedButton.outline("Deactivate / Delete");
        toggleBtn.setPreferredSize(new Dimension(150, 34));
        toggleBtn.addActionListener(e -> handleDeactivateOrDelete());

        actions.add(searchField);
        actions.add(showInactiveCheck);
        actions.add(searchBtn);
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(toggleBtn);
        top.add(actions, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(32);
        table.setFont(Theme.SANS_SMALL);
        RoundedPanel tableCard = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        reload();
    }

    public void reload() {
        try {
            currentPlants = nurseryService.searchPlants(
                    searchField.getText(), null, null, null, false, "DEFAULT",
                    !showInactiveCheck.isSelected()
            );
            model.setRowCount(0);
            for (Plant p : currentPlants) {
                model.addRow(new Object[]{
                        p.getPlantId(),
                        p.getName(),
                        p.getCategoryName(),
                        p.getPrice().toPlainString(),
                        p.getStockQuantity(),
                        String.format("%.1f (%d)", p.getAverageRating(), p.getReviewCount()),
                        p.isActive() ? "Active" : "Inactive"
                });
            }
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Failed to load plants: " + ex.getMessage(), true);
        }
    }

    private Plant getSelectedPlant() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentPlants.size()) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this), "Please select a plant row first.", true);
            return null;
        }
        return currentPlants.get(row);
    }

    private void handleDeactivateOrDelete() {
        Plant sel = getSelectedPlant();
        if (sel == null) return;
        try {
            if (!sel.isActive()) {
                nurseryService.restorePlant(sel.getPlantId());
                ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                        sel.getName() + " restored to active catalogue.", false);
            } else {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Remove/deactivate '" + sel.getName() + "'?\n" +
                                "(Plants with historical orders will be soft-deactivated to preserve order records.)",
                        "Confirm Action", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                boolean hardDeleted = nurseryService.deactivateOrDeletePlant(sel.getPlantId());
                ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                        hardDeleted ? sel.getName() + " deleted." : sel.getName() + " deactivated (order history preserved).",
                        false);
            }
            reload();
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this), ex.getMessage(), true);
        }
    }

    private void openPlantForm(Plant existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Add New Plant" : "Edit Plant: " + existing.getName(), true);
        dlg.setSize(560, 620);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Theme.WARM_IVORY);

        JPanel form = new JPanel();
        form.setBackground(Theme.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(20, 22, 20, 22));

        JTextField nameField = new JTextField(existing != null ? existing.getName() : "");
        JComboBox<Category> catCombo = new JComboBox<>();
        try {
            for (Category c : nurseryService.getAllCategories()) {
                catCombo.addItem(c);
                if (existing != null && c.getCategoryId() == existing.getCategoryId()) {
                    catCombo.setSelectedItem(c);
                }
            }
        } catch (Exception ignored) {}

        JTextField priceField = new JTextField(existing != null ? existing.getPrice().toPlainString() : "");
        JTextField stockField = new JTextField(existing != null ? String.valueOf(existing.getStockQuantity()) : "10");
        stockField.setEnabled(existing == null); // Stock updates for existing plants go through Inventory or dedicated field

        JTextField imgField = new JTextField(existing != null && existing.getImagePath() != null
                ? existing.getImagePath() : "/images/cat-indoor.jpg");
        RoundedButton browseImg = RoundedButton.outline("Browse");
        browseImg.setPreferredSize(new Dimension(86, 32));
        browseImg.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                imgField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        JTextField waterField = new JTextField(existing != null ? existing.getWateringRequirements() : "");
        JTextField sunField = new JTextField(existing != null ? existing.getSunlightRequirements() : "");
        JTextField soilField = new JTextField(existing != null ? existing.getSoilRequirements() : "");
        JTextArea descArea = new JTextArea(existing != null ? existing.getDescription() : "", 3, 30);
        descArea.setLineWrap(true);
        JTextArea careArea = new JTextArea(existing != null ? existing.getCareInstructions() : "", 3, 30);
        careArea.setLineWrap(true);

        form.add(labeled("Plant Name *", nameField));
        form.add(Box.createVerticalStrut(8));
        form.add(labeled("Category *", catCombo));
        form.add(Box.createVerticalStrut(8));

        JPanel numRow = new JPanel(new GridLayout(1, 2, 10, 0));
        numRow.setOpaque(false);
        numRow.setAlignmentX(LEFT_ALIGNMENT);
        numRow.add(labeled("Price (₹) *", priceField));
        numRow.add(labeled(existing == null ? "Initial Stock *" : "Stock (edit in Inventory)", stockField));
        form.add(numRow);
        form.add(Box.createVerticalStrut(8));

        JPanel imgRow = new JPanel(new BorderLayout(8, 0));
        imgRow.setOpaque(false);
        imgRow.setAlignmentX(LEFT_ALIGNMENT);
        imgRow.add(labeled("Image Path (classpath /images/... or file)", imgField), BorderLayout.CENTER);
        imgRow.add(browseImg, BorderLayout.EAST);
        form.add(imgRow);
        form.add(Box.createVerticalStrut(8));

        form.add(labeled("Watering Requirements", waterField));
        form.add(Box.createVerticalStrut(8));
        form.add(labeled("Sunlight Requirements", sunField));
        form.add(Box.createVerticalStrut(8));
        form.add(labeled("Soil Requirements", soilField));
        form.add(Box.createVerticalStrut(8));
        form.add(labeled("Description", new JScrollPane(descArea)));
        form.add(Box.createVerticalStrut(8));
        form.add(labeled("Care Instructions", new JScrollPane(careArea)));
        form.add(Box.createVerticalStrut(14));

        RoundedButton saveBtn = RoundedButton.primary(existing == null ? "Create Plant" : "Save Changes");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveBtn.setAlignmentX(LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            try {
                Plant p = existing != null ? existing : new Plant();
                p.setName(nameField.getText());
                Category cat = (Category) catCombo.getSelectedItem();
                if (cat != null) p.setCategoryId(cat.getCategoryId());
                p.setPrice(new BigDecimal(priceField.getText().trim()));
                if (existing == null) {
                    p.setStockQuantity(Integer.parseInt(stockField.getText().trim()));
                }
                p.setImagePath(imgField.getText().trim());
                p.setWateringRequirements(waterField.getText().trim());
                p.setSunlightRequirements(sunField.getText().trim());
                p.setSoilRequirements(soilField.getText().trim());
                p.setDescription(descArea.getText().trim());
                p.setCareInstructions(careArea.getText().trim());

                Admin admin = SessionManager.getInstance().getCurrentAdmin();
                String by = admin != null ? admin.getEmail() : "Admin";
                nurseryService.savePlant(p, by);
                ToastNotification.show(dlg, "Plant saved successfully!", false);
                dlg.dispose();
                reload();
            } catch (Exception ex) {
                ToastNotification.show(dlg, "Error: " + ex.getMessage(), true);
            }
        });
        form.add(saveBtn);

        dlg.add(new JScrollPane(form));
        dlg.setVisible(true);
    }

    private JPanel labeled(String title, javax.swing.JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = new JLabel(title);
        l.setFont(Theme.SANS_SMALL_BOLD);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }
}
