package com.plantnursery.utils;

import com.plantnursery.view.common.Theme;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads local images from classpath (/images/...) or filesystem with caching,
 * consistent cover-cropping, rounded corners, and graceful botanical placeholders.
 */
public final class ImageUtils {

    private static final Map<String, BufferedImage> RAW_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, ImageIcon> SCALED_CACHE = new ConcurrentHashMap<>();

    private ImageUtils() {}

    public static BufferedImage loadRawImage(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        return RAW_CACHE.computeIfAbsent(imagePath, path -> {
            String normalized = path.startsWith("/") ? path : "/" + path;
            try (InputStream in = ImageUtils.class.getResourceAsStream(normalized)) {
                if (in != null) {
                    return ImageIO.read(in);
                }
            } catch (Exception ignored) {
            }
            // Fallback to local file path if admin chose a file from disk
            try {
                File f = new File(path);
                if (f.exists() && f.isFile()) {
                    return ImageIO.read(f);
                }
            } catch (Exception ignored) {
            }
            return null;
        });
    }

    public static ImageIcon getCoverIcon(String imagePath, int width, int height, int arc) {
        String key = (imagePath == null ? "placeholder" : imagePath) + "|" + width + "x" + height + "|" + arc;
        return SCALED_CACHE.computeIfAbsent(key, k -> {
            BufferedImage raw = loadRawImage(imagePath);
            BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = canvas.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (arc > 0) {
                g2.setClip(new RoundRectangle2D.Float(0, 0, width, height, arc, arc));
            }

            if (raw != null) {
                double scale = Math.max((double) width / raw.getWidth(), (double) height / raw.getHeight());
                int sw = (int) Math.round(raw.getWidth() * scale);
                int sh = (int) Math.round(raw.getHeight() * scale);
                int sx = (width - sw) / 2;
                int sy = (height - sh) / 2;
                g2.drawImage(raw, sx, sy, sw, sh, null);
            } else {
                drawPlaceholder(g2, width, height);
            }
            g2.dispose();
            return new ImageIcon(canvas);
        });
    }

    public static ImageIcon getScaledTransparentIcon(String imagePath, int width, int height) {
        String key = "trans|" + imagePath + "|" + width + "x" + height;
        return SCALED_CACHE.computeIfAbsent(key, k -> {
            BufferedImage raw = loadRawImage(imagePath);
            if (raw == null) {
                BufferedImage blank = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                return new ImageIcon(blank);
            }
            Image scaled = raw.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        });
    }

    private static void drawPlaceholder(Graphics2D g2, int w, int h) {
        g2.setColor(Theme.PALE_SAGE);
        g2.fillRect(0, 0, w, h);
        g2.setColor(Theme.LEAF_GREEN);
        g2.setStroke(new BasicStroke(2f));
        int cx = w / 2;
        int cy = h / 2 - 8;
        g2.drawOval(cx - 18, cy - 22, 36, 44);
        g2.drawLine(cx, cy - 18, cx, cy + 28);
        g2.setColor(Theme.FOREST_GREEN);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        String txt = "Root & Bloom";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, cy + 44);
    }
}
