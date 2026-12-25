package com.plantnursery.view.common;

import com.plantnursery.utils.ImageUtils;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Full-bleed rounded botanical category card with dynamically centered cover photography.
 */
public class CategoryCard extends RoundedPanel {

    public CategoryCard(String categoryName, String imagePath, BotanicalIcon.Type iconType, Runnable onClick) {
        super(16, Theme.PALE_SAGE, Theme.BORDER_NATURAL, true);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(214, 168));
        setMinimumSize(new Dimension(180, 168));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        BufferedImage rawImg = ImageUtils.loadRawImage(imagePath);

        // Top full-bleed centered photo
        JPanel imgPanel = new JPanel() {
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
        imgPanel.setOpaque(false);
        add(imgPanel, BorderLayout.CENTER);

        // Flush pale-sage footer with outline icon + label
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PALE_SAGE);
                g2.fill(new RoundRectangle2D.Float(1, 0, getWidth() - 3, getHeight() - 2, 14, 14));
                g2.fillRect(1, 0, getWidth() - 3, 10);
                g2.dispose();
            }
        };
        footer.setOpaque(false);
        footer.add(new JLabel(new BotanicalIcon(iconType, 16, Theme.PRIMARY_GREEN)));
        JLabel nameLabel = new JLabel(categoryName);
        nameLabel.setFont(Theme.SANS_SMALL_BOLD.deriveFont(13f));
        nameLabel.setForeground(Theme.FOREST_GREEN);
        footer.add(nameLabel);
        add(footer, BorderLayout.SOUTH);

        MouseAdapter hoverClick = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorderColor(Theme.LEAF_GREEN);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorderColor(Theme.BORDER_NATURAL);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null) onClick.run();
            }
        };
        addMouseListener(hoverClick);
        imgPanel.addMouseListener(hoverClick);
        footer.addMouseListener(hoverClick);
    }
}
