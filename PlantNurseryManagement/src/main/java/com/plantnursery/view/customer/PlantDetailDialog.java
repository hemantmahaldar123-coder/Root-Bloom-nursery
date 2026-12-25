package com.plantnursery.view.customer;

import com.plantnursery.model.Customer;
import com.plantnursery.model.Plant;
import com.plantnursery.model.Review;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.ImageUtils;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.BotanicalIcon;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.StatusBadge;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;

/**
 * Detailed botanical view for a plant: care specs, stock validation, Add to Cart, and Reviews.
 */
public class PlantDetailDialog extends JDialog {

    private final NurseryService nurseryService = new NurseryService();
    private final Plant plant;
    private final JPanel reviewsContainer = new JPanel();

    public PlantDetailDialog(Frame owner, Plant plant, Runnable onCartUpdated) {
        super(owner, plant.getName() + " — Root & Bloom Nursery", true);
        this.plant = plant;

        setSize(860, 680);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setBackground(Theme.WARM_IVORY);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Top Split: Photo + Details
        JPanel topSplit = new JPanel(new BorderLayout(24, 0));
        topSplit.setOpaque(false);

        JLabel photoLabel = new JLabel(ImageUtils.getCoverIcon(plant.getImagePath(), 330, 330, 20));
        topSplit.add(photoLabel, BorderLayout.WEST);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        badges.setOpaque(false);
        badges.setAlignmentX(LEFT_ALIGNMENT);
        badges.add(new StatusBadge(plant.getCategoryName(), Theme.PALE_SAGE, Theme.FOREST_GREEN));
        badges.add(StatusBadge.forStock(plant.getStockQuantity(), 8));
        details.add(badges);
        details.add(Box.createVerticalStrut(10));

        JLabel nameLbl = new JLabel(plant.getName());
        nameLbl.setFont(Theme.SERIF_SECTION);
        nameLbl.setForeground(Theme.FOREST_GREEN);
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        details.add(nameLbl);
        details.add(Box.createVerticalStrut(6));

        JLabel priceLbl = new JLabel("₹" + plant.getPrice().stripTrailingZeros().toPlainString());
        priceLbl.setFont(Theme.SANS_KPI);
        priceLbl.setForeground(Theme.PRIMARY_GREEN);
        priceLbl.setAlignmentX(LEFT_ALIGNMENT);
        details.add(priceLbl);
        details.add(Box.createVerticalStrut(10));

        JLabel descLbl = new JLabel("<html><body style='width:420px'>" + plant.getDescription() + "</body></html>");
        descLbl.setFont(Theme.SANS_REGULAR);
        descLbl.setForeground(Theme.TEXT_CHARCOAL);
        descLbl.setAlignmentX(LEFT_ALIGNMENT);
        details.add(descLbl);
        details.add(Box.createVerticalStrut(14));

        // Care cards (Watering, Sunlight, Soil)
        JPanel careGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        careGrid.setOpaque(false);
        careGrid.setAlignmentX(LEFT_ALIGNMENT);
        careGrid.add(careCard(BotanicalIcon.Type.DROPLET, "Watering", plant.getWateringRequirements()));
        careGrid.add(careCard(BotanicalIcon.Type.SUN, "Sunlight", plant.getSunlightRequirements()));
        careGrid.add(careCard(BotanicalIcon.Type.SOIL, "Soil", plant.getSoilRequirements()));
        details.add(careGrid);
        details.add(Box.createVerticalStrut(12));

        RoundedPanel careTip = new RoundedPanel(12, Theme.SOFT_CREAM, Theme.BORDER_NATURAL, false);
        careTip.setLayout(new BorderLayout());
        careTip.setBorder(new EmptyBorder(10, 12, 10, 12));
        careTip.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tipText = new JLabel("<html><b>Care Instructions:</b> " + plant.getCareInstructions() + "</html>");
        tipText.setFont(Theme.SANS_SMALL);
        tipText.setForeground(Theme.TEXT_CHARCOAL);
        careTip.add(tipText, BorderLayout.CENTER);
        details.add(careTip);
        details.add(Box.createVerticalStrut(16));

        // Quantity + Add to Cart
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(LEFT_ALIGNMENT);

        int maxQty = Math.max(1, plant.getStockQuantity());
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, maxQty, 1));
        qtySpinner.setPreferredSize(new Dimension(72, 38));
        qtySpinner.setEnabled(plant.getStockQuantity() > 0);

        RoundedButton addBtn = RoundedButton.primary(plant.getStockQuantity() > 0 ? "Add to Cart" : "Out of Stock");
        addBtn.setIcon(new BotanicalIcon(BotanicalIcon.Type.CART, 16, Theme.WHITE));
        addBtn.setIconTextGap(8);
        addBtn.setPreferredSize(new Dimension(170, 40));
        addBtn.setEnabled(plant.getStockQuantity() > 0);
        addBtn.addActionListener(e -> {
            try {
                int qty = (Integer) qtySpinner.getValue();
                SessionManager.getInstance().addToCart(plant, qty);
                ToastNotification.show(this, "Added " + qty + " x " + plant.getName() + " to cart.", false);
                if (onCartUpdated != null) onCartUpdated.run();
                dispose();
            } catch (Exception ex) {
                ToastNotification.show(this, ex.getMessage(), true);
            }
        });

        actionRow.add(new JLabel("Quantity:"));
        actionRow.add(qtySpinner);
        actionRow.add(addBtn);
        details.add(actionRow);

        topSplit.add(details, BorderLayout.CENTER);
        content.add(topSplit);
        content.add(Box.createVerticalStrut(24));

        // Reviews Section
        JLabel revTitle = new JLabel("Customer Reviews");
        revTitle.setFont(Theme.SERIF_SUBTITLE);
        revTitle.setForeground(Theme.FOREST_GREEN);
        revTitle.setAlignmentX(LEFT_ALIGNMENT);
        content.add(revTitle);
        content.add(Box.createVerticalStrut(10));

        reviewsContainer.setOpaque(false);
        reviewsContainer.setLayout(new BoxLayout(reviewsContainer, BoxLayout.Y_AXIS));
        reviewsContainer.setAlignmentX(LEFT_ALIGNMENT);
        content.add(reviewsContainer);

        loadReviews();

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel careCard(BotanicalIcon.Type icon, String title, String value) {
        RoundedPanel card = new RoundedPanel(12, Theme.WHITE, Theme.BORDER_NATURAL, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel t = new JLabel(title, new BotanicalIcon(icon, 15, Theme.PRIMARY_GREEN), JLabel.LEFT);
        t.setFont(Theme.SANS_SMALL_BOLD);
        t.setForeground(Theme.FOREST_GREEN);
        JLabel v = new JLabel("<html><body style='width:115px'>" + (value != null ? value : "-") + "</body></html>");
        v.setFont(Theme.SANS_SMALL.deriveFont(11f));
        v.setForeground(Theme.TEXT_MUTED);
        card.add(t);
        card.add(Box.createVerticalStrut(4));
        card.add(v);
        return card;
    }

    private void loadReviews() {
        reviewsContainer.removeAll();
        try {
            Customer c = SessionManager.getInstance().getCurrentCustomer();
            if (c != null) {
                Integer eligibleOrderId = nurseryService.findReviewableOrderId(c.getCustomerId(), plant.getPlantId());
                if (eligibleOrderId != null) {
                    reviewsContainer.add(buildReviewForm(c.getCustomerId(), eligibleOrderId));
                    reviewsContainer.add(Box.createVerticalStrut(12));
                }
            }

            List<Review> reviews = nurseryService.getReviewsForPlant(plant.getPlantId());
            if (reviews.isEmpty()) {
                JLabel empty = new JLabel("No reviews yet. Be the first to review after delivery!");
                empty.setFont(Theme.SANS_SMALL);
                empty.setForeground(Theme.TEXT_MUTED);
                reviewsContainer.add(empty);
            } else {
                for (Review r : reviews) {
                    RoundedPanel rc = new RoundedPanel(12, Theme.WHITE, Theme.BORDER_NATURAL, false);
                    rc.setLayout(new BorderLayout(8, 4));
                    rc.setBorder(new EmptyBorder(10, 14, 10, 14));
                    rc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

                    JLabel header = new JLabel(r.getCustomerName() + "  •  " + r.getRating() + "/5 ★");
                    header.setFont(Theme.SANS_SMALL_BOLD);
                    header.setForeground(Theme.FOREST_GREEN);
                    JLabel body = new JLabel("<html>" + r.getReviewText() + "</html>");
                    body.setFont(Theme.SANS_SMALL);
                    body.setForeground(Theme.TEXT_CHARCOAL);
                    rc.add(header, BorderLayout.NORTH);
                    rc.add(body, BorderLayout.CENTER);

                    reviewsContainer.add(rc);
                    reviewsContainer.add(Box.createVerticalStrut(8));
                }
            }
        } catch (Exception ex) {
            reviewsContainer.add(new JLabel("Could not load reviews: " + ex.getMessage()));
        }
        reviewsContainer.revalidate();
        reviewsContainer.repaint();
    }

    private JPanel buildReviewForm(int customerId, int orderId) {
        RoundedPanel form = new RoundedPanel(14, Theme.PALE_SAGE, Theme.LEAF_GREEN, false);
        form.setLayout(new BorderLayout(10, 8));
        form.setBorder(new EmptyBorder(12, 14, 12, 14));
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        JLabel lbl = new JLabel("Rate your delivered plant (Order #" + orderId + "):");
        lbl.setFont(Theme.SANS_SMALL_BOLD);
        lbl.setForeground(Theme.FOREST_GREEN);
        JComboBox<Integer> ratingBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        top.add(lbl);
        top.add(ratingBox);
        form.add(top, BorderLayout.NORTH);

        JTextArea commentArea = new JTextArea(2, 40);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        form.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        RoundedButton submitBtn = RoundedButton.primary("Submit Review");
        submitBtn.setPreferredSize(new Dimension(140, 34));
        submitBtn.addActionListener(e -> {
            try {
                nurseryService.submitReview(customerId, plant.getPlantId(), orderId,
                        (Integer) ratingBox.getSelectedItem(), commentArea.getText());
                ToastNotification.show(this, "Thank you for your review!", false);
                loadReviews();
            } catch (Exception ex) {
                ToastNotification.show(this, ex.getMessage(), true);
            }
        });
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrap.setOpaque(false);
        btnWrap.add(submitBtn);
        form.add(btnWrap, BorderLayout.SOUTH);
        return form;
    }
}
