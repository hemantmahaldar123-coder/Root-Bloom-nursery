package com.plantnursery.view.common;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable pill badge for order statuses, stock levels, and payment statuses.
 */
public class StatusBadge extends JLabel {

    private final Color bgColor;

    public StatusBadge(String text, Color bgColor, Color fgColor) {
        super(text);
        this.bgColor = bgColor;
        setForeground(fgColor);
        setFont(Theme.SANS_LABEL);
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setOpaque(false);
    }

    public static StatusBadge forOrderStatus(String status) {
        if (status == null) return new StatusBadge("Unknown", Theme.SOFT_CREAM, Theme.TEXT_CHARCOAL);
        return switch (status) {
            case "Delivered", "Paid" -> new StatusBadge(status, Theme.PALE_SAGE, Theme.FOREST_GREEN);
            case "Shipped", "Confirmed" -> new StatusBadge(status, Theme.INFO_BG, Theme.INFO_BLUE);
            case "Packed", "Placed", "Pending" -> new StatusBadge(status, Theme.WARN_BG, Theme.WARN_AMBER);
            case "Cancelled", "Refunded" -> new StatusBadge(status, Theme.DANGER_BG, Theme.DANGER_RED);
            default -> new StatusBadge(status, Theme.SOFT_CREAM, Theme.TEXT_CHARCOAL);
        };
    }

    public static StatusBadge forStock(int qty, int lowThreshold) {
        if (qty <= 0) {
            return new StatusBadge("Out of Stock", Theme.DANGER_BG, Theme.DANGER_RED);
        } else if (qty <= lowThreshold) {
            return new StatusBadge("Low Stock (" + qty + ")", Theme.WARN_BG, Theme.WARN_AMBER);
        }
        return new StatusBadge("In Stock (" + qty + ")", Theme.PALE_SAGE, Theme.FOREST_GREEN);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
        g2.dispose();
        super.paintComponent(g);
    }
}
