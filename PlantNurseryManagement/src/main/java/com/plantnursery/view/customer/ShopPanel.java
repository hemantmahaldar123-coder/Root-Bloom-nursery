package com.plantnursery.view.customer;

import com.plantnursery.model.Category;
import com.plantnursery.model.Plant;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.ProductCard;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Full Plant Catalogue with MySQL search, category, price range, stock filter, and sorting.
 */
public class ShopPanel extends JPanel {

    private final NurseryService nurseryService = new NurseryService();
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<Category> categoryCombo = new JComboBox<>();
    private final JTextField minPriceField = new JTextField(6);
    private final JTextField maxPriceField = new JTextField(6);
    private final JCheckBox inStockCheck = new JCheckBox("In Stock Only");
    private final JCheckBox wishlistOnlyCheck = new JCheckBox("Wishlist");
    private final JComboBox<String> sortCombo = new JComboBox<>(new String[]{
            "Featured Order", "Price: Low to High", "Price: High to Low", "Top Rated"
    });
    private final JLabel countLabel = new JLabel("Loading plants...");
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 4, 14, 16));

    private final Consumer<Plant> onViewDetails;
    private final Consumer<Plant> onAddToCart;
    private final Consumer<Plant> onToggleWishlist;

    public ShopPanel(Consumer<Plant> onViewDetails, Consumer<Plant> onAddToCart, Consumer<Plant> onToggleWishlist) {
        this.onViewDetails = onViewDetails;
        this.onAddToCart = onAddToCart;
        this.onToggleWishlist = onToggleWishlist;

        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(0, 18));
        setBorder(new EmptyBorder(24, 24, 32, 24));

        // Top heading + filter bar
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Shop All Plants");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        countLabel.setFont(Theme.SANS_SMALL);
        countLabel.setForeground(Theme.TEXT_MUTED);
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(countLabel, BorderLayout.EAST);
        top.add(titleRow);

        RoundedPanel filterBar = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        filterBar.setLayout(new BoxLayout(filterBar, BoxLayout.Y_AXIS));
        filterBar.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row1.setOpaque(false);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row2.setOpaque(false);

        searchField.putClientProperty("JTextField.placeholderText", "Search plant name...");
        searchField.putClientProperty("FlatLaf.style", "arc: 10; margin: 2,8,2,8");
        minPriceField.putClientProperty("JTextField.placeholderText", "Min ₹");
        maxPriceField.putClientProperty("JTextField.placeholderText", "Max ₹");
        inStockCheck.setOpaque(false);
        wishlistOnlyCheck.setOpaque(false);

        row1.add(new JLabel("Search:"));
        row1.add(searchField);
        row1.add(new JLabel("Category:"));
        categoryCombo.setPreferredSize(new Dimension(170, 32));
        row1.add(categoryCombo);
        row1.add(new JLabel("Sort:"));
        row1.add(sortCombo);
        row1.add(inStockCheck);
        row1.add(wishlistOnlyCheck);

        row2.add(new JLabel("Price Range (₹):"));
        row2.add(minPriceField);
        row2.add(new JLabel("to"));
        row2.add(maxPriceField);

        RoundedButton applyBtn = RoundedButton.primary("Apply Filters");
        applyBtn.setPreferredSize(new Dimension(118, 32));
        applyBtn.addActionListener(e -> reloadCatalogue());
        RoundedButton resetBtn = RoundedButton.outline("Reset");
        resetBtn.setPreferredSize(new Dimension(78, 32));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryCombo.setSelectedIndex(0);
            minPriceField.setText("");
            maxPriceField.setText("");
            inStockCheck.setSelected(false);
            wishlistOnlyCheck.setSelected(false);
            sortCombo.setSelectedIndex(0);
            reloadCatalogue();
        });
        row2.add(applyBtn);
        row2.add(resetBtn);

        filterBar.add(row1);
        filterBar.add(row2);

        searchField.addActionListener(e -> reloadCatalogue());
        categoryCombo.addActionListener(e -> reloadCatalogue());
        sortCombo.addActionListener(e -> reloadCatalogue());
        inStockCheck.addActionListener(e -> reloadCatalogue());
        wishlistOnlyCheck.addActionListener(e -> reloadCatalogue());

        JPanel filterWrap = new JPanel(new BorderLayout());
        filterWrap.setOpaque(false);
        filterWrap.setBorder(new EmptyBorder(12, 0, 0, 0));
        filterWrap.add(filterBar, BorderLayout.CENTER);
        top.add(filterWrap);

        add(top, BorderLayout.NORTH);

        gridPanel.setOpaque(false);
        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setOpaque(false);
        gridHolder.add(gridPanel, BorderLayout.NORTH);
        add(gridHolder, BorderLayout.CENTER);

        loadCategories();
    }

    public void loadCategories() {
        try {
            categoryCombo.removeAllItems();
            categoryCombo.addItem(new Category(0, "All Categories", ""));
            for (Category c : nurseryService.getAllCategories()) {
                categoryCombo.addItem(c);
            }
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Could not load categories: " + ex.getMessage(), true);
        }
    }

    public void applyQuickFilter(String keyword, String categoryName) {
        searchField.setText(keyword != null ? keyword : "");
        if (categoryName != null && !categoryName.isBlank()) {
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                if (categoryCombo.getItemAt(i).getCategoryName().equalsIgnoreCase(categoryName)) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
        } else {
            if (categoryCombo.getItemCount() > 0) categoryCombo.setSelectedIndex(0);
        }
        reloadCatalogue();
    }

    public void reloadCatalogue() {
        try {
            Category selectedCat = (Category) categoryCombo.getSelectedItem();
            Integer catId = (selectedCat != null && selectedCat.getCategoryId() > 0)
                    ? selectedCat.getCategoryId() : null;

            BigDecimal minPrice = parseDecimal(minPriceField.getText());
            BigDecimal maxPrice = parseDecimal(maxPriceField.getText());

            String sortOrder = switch (sortCombo.getSelectedIndex()) {
                case 1 -> "PRICE_ASC";
                case 2 -> "PRICE_DESC";
                case 3 -> "RATING_DESC";
                default -> "DEFAULT";
            };

            List<Plant> plants = nurseryService.searchPlants(
                    searchField.getText(), catId, minPrice, maxPrice,
                    inStockCheck.isSelected(), sortOrder, true
            );

            if (wishlistOnlyCheck.isSelected()) {
                Set<Integer> wishIds = SessionManager.getInstance().getWishlistIds();
                plants = plants.stream()
                        .filter(p -> wishIds.contains(p.getPlantId()))
                        .collect(Collectors.toList());
            }

            gridPanel.removeAll();
            for (Plant p : plants) {
                gridPanel.add(new ProductCard(p, onViewDetails, onAddToCart, onToggleWishlist));
            }
            countLabel.setText("Showing " + plants.size() + " botanical varieties");
            gridPanel.revalidate();
            gridPanel.repaint();
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Failed to load plants: " + ex.getMessage(), true);
        }
    }

    private BigDecimal parseDecimal(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
