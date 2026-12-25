package com.plantnursery.view.common;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Pill / rounded botanical button with smooth hover transitions.
 */
public class RoundedButton extends JButton {

    private Color normalBg;
    private Color hoverBg;
    private Color borderColor;
    private int arc;
    private boolean hovered = false;

    public RoundedButton(String text, Color bg, Color fg, int arc) {
        super(text);
        this.normalBg = bg;
        this.hoverBg = bg.darker();
        this.arc = arc;
        setForeground(fg);
        setFont(Theme.SANS_SMALL_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public static RoundedButton primary(String text) {
        RoundedButton b = new RoundedButton(text, Theme.FOREST_GREEN, Theme.WHITE, 22);
        b.hoverBg = Theme.PRIMARY_GREEN;
        return b;
    }

    public static RoundedButton secondary(String text) {
        RoundedButton b = new RoundedButton(text, Theme.PALE_SAGE, Theme.FOREST_GREEN, 18);
        b.hoverBg = Color.decode("#DAE4C7");
        b.borderColor = Theme.BORDER_NATURAL;
        return b;
    }

    public static RoundedButton outline(String text) {
        RoundedButton b = new RoundedButton(text, Theme.WHITE, Theme.FOREST_GREEN, 18);
        b.hoverBg = Theme.SOFT_CREAM;
        b.borderColor = Theme.BORDER_NATURAL;
        return b;
    }

    public void setColors(Color normalBg, Color hoverBg, Color fg) {
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        setForeground(fg);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = !isEnabled() ? Theme.BORDER_NATURAL : (hovered ? hoverBg : normalBg);
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
