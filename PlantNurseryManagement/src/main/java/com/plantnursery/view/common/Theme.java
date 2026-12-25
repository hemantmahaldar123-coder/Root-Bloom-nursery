package com.plantnursery.view.common;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

/**
 * Root & Bloom Nursery visual design system.
 * Exact palette and typography matching the botanical landing page reference.
 */
public final class Theme {

    // Core Botanical Palette
    public static final Color WARM_IVORY = Color.decode("#FAF7EF");
    public static final Color FOREST_GREEN = Color.decode("#123D25");
    public static final Color PRIMARY_GREEN = Color.decode("#17652F");
    public static final Color LEAF_GREEN = Color.decode("#83B65C");
    public static final Color PALE_SAGE = Color.decode("#E8EEDB");
    public static final Color SOFT_CREAM = Color.decode("#F4F0E5");
    public static final Color WHITE = Color.decode("#FFFFFF");
    public static final Color TEXT_CHARCOAL = Color.decode("#18291D");

    // Supporting UI Colors
    public static final Color TEXT_MUTED = Color.decode("#5B6B5E");
    public static final Color BORDER_NATURAL = Color.decode("#E3DFD3");
    public static final Color GOLD_STAR = Color.decode("#E5A93B");
    public static final Color BADGE_ORANGE = Color.decode("#D97706");
    public static final Color DANGER_RED = Color.decode("#B91C1C");
    public static final Color DANGER_BG = Color.decode("#FEE2E2");
    public static final Color INFO_BLUE = Color.decode("#1D4ED8");
    public static final Color INFO_BG = Color.decode("#DBEAFE");
    public static final Color WARN_AMBER = Color.decode("#B45309");
    public static final Color WARN_BG = Color.decode("#FEF3C7");

    // Typography
    public static final Font SERIF_HERO = new Font("Georgia", Font.BOLD, 46);
    public static final Font SERIF_HERO_ITALIC = new Font("Georgia", Font.BOLD | Font.ITALIC, 46);
    public static final Font SERIF_SECTION = new Font("Georgia", Font.BOLD, 28);
    public static final Font SERIF_SUBTITLE = new Font("Georgia", Font.BOLD, 20);
    public static final Font SERIF_BRAND = new Font("Georgia", Font.BOLD, 17);

    public static final Font SANS_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SANS_MEDIUM = new Font("Segoe UI", Font.PLAIN, 14).deriveFont(Font.BOLD);
    public static final Font SANS_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font SANS_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font SANS_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font SANS_PRICE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font SANS_KPI = new Font("Georgia", Font.BOLD, 28);

    private Theme() {}

    public static void applyFlatLaf() {
        FlatLightLaf.setup();
        UIManager.put("Panel.background", WARM_IVORY);
        UIManager.put("ScrollPane.background", WARM_IVORY);
        UIManager.put("Viewport.background", WARM_IVORY);
        UIManager.put("Component.focusColor", PRIMARY_GREEN);
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 16);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.alternateRowColor", WARM_IVORY);
        UIManager.put("Table.selectionBackground", PALE_SAGE);
        UIManager.put("Table.selectionForeground", FOREST_GREEN);
        UIManager.put("TableHeader.background", SOFT_CREAM);
        UIManager.put("TableHeader.foreground", FOREST_GREEN);
        UIManager.put("TableHeader.font", SANS_SMALL_BOLD);
        UIManager.put("defaultFont", SANS_REGULAR);
    }
}
