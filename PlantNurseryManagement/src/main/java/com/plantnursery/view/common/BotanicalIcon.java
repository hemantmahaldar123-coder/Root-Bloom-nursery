package com.plantnursery.view.common;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;

/**
 * Crisp Java2D outline & botanical vector icons matching the Root & Bloom aesthetic.
 */
public class BotanicalIcon implements Icon {

    public enum Type {
        LEAF_LOGO, SEARCH, USER, CART, HEART_OUTLINE, HEART_FILLED,
        STAR_FILLED, STAR_EMPTY, PLANT_POT, TRUCK, BOOK,
        HOME, FLOWER, MOON, LOTUS, HERB, DROPLET, SUN, SOIL,
        DASHBOARD, ORDERS, CUSTOMERS, CHART, SETTINGS, LOGOUT, ARROW_RIGHT
    }

    private final Type type;
    private final int size;
    private final Color color;

    public BotanicalIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(color);
        float s = size / 24f;
        g2.scale(s, s);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case LEAF_LOGO -> drawLeafLogo(g2);
            case SEARCH -> {
                g2.drawOval(3, 3, 14, 14);
                g2.drawLine(15, 15, 20, 20);
            }
            case USER -> {
                g2.drawOval(8, 3, 8, 8);
                g2.draw(new Arc2D.Float(4, 14, 16, 12, 0, 180, Arc2D.OPEN));
            }
            case CART -> {
                g2.drawLine(2, 4, 5, 4);
                g2.drawLine(5, 4, 7, 15);
                g2.drawLine(7, 15, 19, 15);
                g2.drawLine(19, 15, 21, 7);
                g2.drawLine(6, 7, 21, 7);
                g2.fillOval(8, 18, 3, 3);
                g2.fillOval(16, 18, 3, 3);
            }
            case HEART_OUTLINE -> drawHeart(g2, false);
            case HEART_FILLED -> drawHeart(g2, true);
            case STAR_FILLED -> drawStar(g2, true);
            case STAR_EMPTY -> drawStar(g2, false);
            case PLANT_POT -> {
                g2.drawRect(7, 13, 10, 8);
                g2.drawLine(5, 13, 19, 13);
                g2.drawLine(12, 13, 12, 5);
                g2.drawArc(6, 4, 7, 6, 0, 180);
                g2.drawArc(11, 5, 7, 6, 0, 180);
            }
            case TRUCK -> {
                g2.drawRect(2, 6, 13, 10);
                g2.drawLine(15, 9, 19, 9);
                g2.drawLine(19, 9, 22, 13);
                g2.drawLine(22, 13, 22, 16);
                g2.drawLine(15, 16, 22, 16);
                g2.drawOval(5, 16, 4, 4);
                g2.drawOval(16, 16, 4, 4);
            }
            case BOOK -> {
                g2.drawRect(4, 4, 8, 15);
                g2.drawRect(12, 4, 8, 15);
            }
            case HOME -> {
                g2.drawLine(3, 11, 12, 3);
                g2.drawLine(12, 3, 21, 11);
                g2.drawRect(5, 11, 14, 10);
            }
            case FLOWER -> {
                g2.drawOval(9, 9, 6, 6);
                g2.drawOval(9, 3, 6, 6);
                g2.drawOval(9, 15, 6, 6);
                g2.drawOval(3, 9, 6, 6);
                g2.drawOval(15, 9, 6, 6);
            }
            case MOON -> g2.draw(new Arc2D.Float(5, 4, 14, 16, 60, 240, Arc2D.OPEN));
            case LOTUS -> {
                g2.drawArc(8, 4, 8, 14, 0, 360);
                g2.drawArc(3, 8, 8, 10, 0, 180);
                g2.drawArc(13, 8, 8, 10, 0, 180);
            }
            case HERB -> {
                g2.drawLine(12, 20, 12, 5);
                g2.drawOval(6, 7, 6, 4);
                g2.drawOval(12, 10, 6, 4);
                g2.drawOval(7, 13, 5, 4);
            }
            case DROPLET -> {
                GeneralPath p = new GeneralPath();
                p.moveTo(12, 3);
                p.curveTo(17, 10, 19, 13, 19, 16);
                p.curveTo(19, 19.5, 16, 21, 12, 21);
                p.curveTo(8, 21, 5, 19.5, 5, 16);
                p.curveTo(5, 13, 7, 10, 12, 3);
                g2.draw(p);
            }
            case SUN -> {
                g2.drawOval(7, 7, 10, 10);
                g2.drawLine(12, 2, 12, 5);
                g2.drawLine(12, 19, 12, 22);
                g2.drawLine(2, 12, 5, 12);
                g2.drawLine(19, 12, 22, 12);
            }
            case SOIL -> {
                g2.drawArc(4, 10, 16, 10, 0, 180);
                g2.drawLine(3, 16, 21, 16);
                g2.drawLine(6, 20, 18, 20);
            }
            case DASHBOARD -> {
                g2.drawRect(3, 3, 8, 8);
                g2.drawRect(13, 3, 8, 8);
                g2.drawRect(3, 13, 8, 8);
                g2.drawRect(13, 13, 8, 8);
            }
            case ORDERS -> {
                g2.drawRect(4, 3, 16, 18);
                g2.drawLine(8, 8, 16, 8);
                g2.drawLine(8, 12, 16, 12);
                g2.drawLine(8, 16, 13, 16);
            }
            case CUSTOMERS -> {
                g2.drawOval(6, 4, 6, 6);
                g2.draw(new Arc2D.Float(3, 13, 12, 8, 0, 180, Arc2D.OPEN));
                g2.drawOval(14, 6, 5, 5);
                g2.draw(new Arc2D.Float(13, 14, 8, 7, 0, 180, Arc2D.OPEN));
            }
            case CHART -> {
                g2.drawLine(4, 20, 20, 20);
                g2.drawLine(4, 4, 4, 20);
                g2.drawRect(7, 12, 3, 8);
                g2.drawRect(12, 7, 3, 13);
                g2.drawRect(17, 10, 3, 10);
            }
            case SETTINGS -> {
                g2.drawOval(8, 8, 8, 8);
                g2.drawOval(4, 4, 16, 16);
            }
            case LOGOUT -> {
                g2.drawLine(9, 4, 4, 4);
                g2.drawLine(4, 4, 4, 20);
                g2.drawLine(4, 20, 9, 20);
                g2.drawLine(10, 12, 20, 12);
                g2.drawLine(16, 8, 20, 12);
                g2.drawLine(16, 16, 20, 12);
            }
            case ARROW_RIGHT -> {
                g2.drawLine(4, 12, 20, 12);
                g2.drawLine(14, 6, 20, 12);
                g2.drawLine(14, 18, 20, 12);
            }
        }
        g2.dispose();
    }

    private void drawLeafLogo(Graphics2D g2) {
        g2.setColor(Theme.PRIMARY_GREEN);
        g2.drawLine(12, 21, 12, 5);
        GeneralPath left = new GeneralPath();
        left.moveTo(12, 16);
        left.curveTo(5, 16, 3, 10, 6, 6);
        left.curveTo(10, 7, 12, 11, 12, 16);
        g2.fill(left);
        GeneralPath right = new GeneralPath();
        right.moveTo(12, 13);
        right.curveTo(19, 13, 21, 7, 18, 3);
        right.curveTo(14, 4, 12, 8, 12, 13);
        g2.setColor(Theme.LEAF_GREEN);
        g2.fill(right);
    }

    private void drawHeart(Graphics2D g2, boolean filled) {
        GeneralPath heart = new GeneralPath();
        heart.moveTo(12, 20);
        heart.curveTo(4, 14, 3, 8, 6, 5.5);
        heart.curveTo(8.5, 3.5, 11.5, 5, 12, 7.5);
        heart.curveTo(12.5, 5, 15.5, 3.5, 18, 5.5);
        heart.curveTo(21, 8, 20, 14, 12, 20);
        if (filled) {
            g2.fill(heart);
        } else {
            g2.draw(heart);
        }
    }

    private void drawStar(Graphics2D g2, boolean filled) {
        GeneralPath star = new GeneralPath();
        double cx = 12, cy = 12, outer = 9, inner = 4.2;
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outer : inner;
            double angle = Math.toRadians(-90 + i * 36);
            double px = cx + r * Math.cos(angle);
            double py = cy + r * Math.sin(angle);
            if (i == 0) star.moveTo(px, py);
            else star.lineTo(px, py);
        }
        star.closePath();
        if (filled) g2.fill(star);
        else g2.draw(star);
    }

    @Override
    public int getIconWidth() { return size; }

    @Override
    public int getIconHeight() { return size; }
}
