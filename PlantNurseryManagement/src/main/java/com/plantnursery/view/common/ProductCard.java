package com.plantnursery.view.common;

import com.plantnursery.model.Plant;
import com.plantnursery.utils.ImageUtils;
import com.plantnursery.utils.SessionManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Full-bleed botanical product card with dynamically centered cover photography.
 */
public class ProductCard extends RoundedPanel {

    private final Plant plant;
    private final JButton heartBtn;

    public ProductCard(Plant plant, Consumer<Plant> onViewDetails, Consumer<Plant> onAddToCart,
                       Consumer<Plant> onToggleWishlist) {
        super(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        this.plant = plant;
        setLayout(new BorderLayout(0, 6));
        setPreferredSize(new Dimension(246, 308));

        BufferedImage rawImg = ImageUtils.loadRawImage(plant.getImagePath());

        // Full-bleed responsive photo panel that always centers & covers the full card width
        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D clip = new RoundRectangle2D.Float(1, 1, w - 3, h + 14, 14, 14);
                g2.setClip(clip);

                if (rawImg != null) {
                    double scale = Math.max((double) w / rawImg.getWidth(), (double) h / rawImg.getHeight());
                    int sw = (int) Math.round(rawImg.getWidth() * scale);
                    int sh = (int) Math.round(rawImg.getHeight() * scale);
                    int sx = (w - sw) / 2;
                    int sy = (h - sh) / 2;
                    g2.drawImage(rawImg, sx, sy, sw, sh, null);
                } else {
                    g2.setColor(Theme.PALE_SAGE);
                    g2.fillRect(0, 0, w, h);
                }
                g2.dispose();
            }
        };
        photoPanel.setOpaque(false);
        photoPanel.setPreferredSize(new Dimension(246, 174));
        photoPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        photoPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onViewDetails != null) onViewDetails.accept(plant);
            }
        });

        heartBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 240));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.BORDER_NATURAL);
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        heartBtn.setPreferredSize(new Dimension(30, 30));
        heartBtn.setBorderPainted(false);
        heartBtn.setContentAreaFilled(false);
        heartBtn.setFocusPainted(false);
        heartBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        updateHeartIcon();
        heartBtn.addActionListener(e -> {
            if (onToggleWishlist != null) onToggleWishlist.accept(plant);
            updateHeartIcon();
        });
        photoPanel.add(heartBtn);

        add(photoPanel, BorderLayout.NORTH);

        // Body content
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(10, 16, 14, 16));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.add(Box.createVerticalStrut(2));

        JLabel nameLabel = new JLabel(plant.getName());
        nameLabel.setFont(Theme.SANS_MEDIUM.deriveFont(15f));
        nameLabel.setForeground(Theme.TEXT_CHARCOAL);
        nameLabel.setToolTipText(plant.getName());
        nameLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nameLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onViewDetails != null) onViewDetails.accept(plant);
            }
        });
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(6));

        // Rating row
        JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        ratingRow.setOpaque(false);
        ratingRow.setAlignmentX(LEFT_ALIGNMENT);
        int filledStars = (int) Math.round(plant.getAverageRating() > 0 ? plant.getAverageRating() : 5.0);
        for (int i = 1; i <= 5; i++) {
            ratingRow.add(new JLabel(new BotanicalIcon(
                    i <= filledStars ? BotanicalIcon.Type.STAR_FILLED : BotanicalIcon.Type.STAR_EMPTY,
                    12, Theme.GOLD_STAR)));
        }
        String ratingText = plant.getReviewCount() > 0
                ? String.format(" %.1f (%d)", plant.getAverageRating(), plant.getReviewCount())
                : " 5.0 (New)";
        JLabel ratingLbl = new JLabel(ratingText);
        ratingLbl.setFont(Theme.SANS_SMALL);
        ratingLbl.setForeground(Theme.TEXT_MUTED);
        ratingRow.add(ratingLbl);
        infoPanel.add(ratingRow);
        body.add(infoPanel, BorderLayout.CENTER);

        // Baseline row: Price + Add to Cart button
        JPanel bottomRow = new JPanel(new BorderLayout(8, 0));
        bottomRow.setOpaque(false);

        JLabel priceLabel = new JLabel("₹" + plant.getPrice().stripTrailingZeros().toPlainString());
        priceLabel.setFont(Theme.SANS_PRICE.deriveFont(19f));
        priceLabel.setForeground(Theme.TEXT_CHARCOAL);
        bottomRow.add(priceLabel, BorderLayout.WEST);

        boolean inStock = plant.getStockQuantity() > 0;
        RoundedButton addBtn = new RoundedButton(inStock ? "Add to Cart" : "Sold Out",
                Theme.PRIMARY_GREEN, Theme.WHITE, 10);
        addBtn.setIcon(new BotanicalIcon(BotanicalIcon.Type.CART, 13, Theme.WHITE));
        addBtn.setIconTextGap(5);
        addBtn.setMargin(new Insets(0, 6, 0, 6));
        addBtn.setPreferredSize(new Dimension(126, 34));
        addBtn.setEnabled(inStock);
        addBtn.addActionListener(e -> {
            if (onAddToCart != null) onAddToCart.accept(plant);
        });
        bottomRow.add(addBtn, BorderLayout.EAST);

        body.add(bottomRow, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorderColor(Theme.LEAF_GREEN);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorderColor(Theme.BORDER_NATURAL);
            }
        });
    }

    private void updateHeartIcon() {
        boolean liked = SessionManager.getInstance().isWishlisted(plant.getPlantId());
        heartBtn.setIcon(new BotanicalIcon(
                liked ? BotanicalIcon.Type.HEART_FILLED : BotanicalIcon.Type.HEART_OUTLINE,
                15, liked ? Theme.DANGER_RED : Theme.TEXT_CHARCOAL));
    }
}
