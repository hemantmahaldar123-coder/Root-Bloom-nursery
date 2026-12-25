package com.plantnursery.view.common;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable rounded panel with soft border and optional subtle drop shadow.
 */
public class RoundedPanel extends JPanel {

    private int arc = 18;
    private Color fillColor = Theme.WHITE;
    private Color borderColor = Theme.BORDER_NATURAL;
    private boolean shadow = false;

    public RoundedPanel() {
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    public RoundedPanel(int arc, Color fillColor, Color borderColor, boolean shadow) {
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        this.shadow = shadow;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int pad = shadow ? 3 : 1;

        if (shadow) {
            g2.setColor(new Color(18, 61, 37, 14));
            g2.fill(new RoundRectangle2D.Float(2, 4, w - 4, h - 4, arc, arc));
        }

        g2.setColor(fillColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, w - pad, h - pad, arc, arc));

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - pad - 1f, h - pad - 1f, arc, arc));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
