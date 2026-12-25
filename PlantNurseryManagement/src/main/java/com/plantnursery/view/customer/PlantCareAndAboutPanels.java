package com.plantnursery.view.customer;

import com.plantnursery.view.common.BotanicalIcon;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Botanical Plant Care Guide and About Root & Bloom Nursery views.
 */
public final class PlantCareAndAboutPanels {

    private PlantCareAndAboutPanels() {}

    public static JPanel createPlantCarePanel(Runnable onShopPlants) {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.WARM_IVORY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(28, 56, 36, 56));

        JLabel title = new JLabel("Plant Care & Botanical Guidance");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        title.setAlignmentX(JPanel.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Simple, proven habits to keep your indoor and garden plants thriving year-round.");
        sub.setFont(Theme.SANS_REGULAR);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(JPanel.LEFT_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(22));

        JPanel grid = new JPanel(new GridLayout(2, 2, 18, 18));
        grid.setOpaque(false);
        grid.setAlignmentX(JPanel.LEFT_ALIGNMENT);

        grid.add(careGuideCard(BotanicalIcon.Type.DROPLET, "Mindful Watering",
                "Always check the top 1–2 inches of soil before watering. Most indoor plants prefer drying slightly between waterings rather than sitting in soggy roots."));
        grid.add(careGuideCard(BotanicalIcon.Type.SUN, "Understanding Light",
                "Bright indirect light suits Monstera, Money Plant, and Peace Lily. Snake Plant and ZZ Plant thrive in low-light corners, while Hibiscus loves direct sun."));
        grid.add(careGuideCard(BotanicalIcon.Type.SOIL, "Aerated Potting Mix",
                "Healthy roots need oxygen. Combine garden loam with coco-peat, perlite, and organic compost so excess water drains cleanly through pot holes."));
        grid.add(careGuideCard(BotanicalIcon.Type.LEAF_LOGO, "Seasonal Feeding & Pruning",
                "Feed lightly with organic vermicompost during spring and monsoon growth months. Wipe broad leaves gently with a damp cloth to keep pores clean."));

        panel.add(grid);
        panel.add(Box.createVerticalStrut(24));

        RoundedButton cta = RoundedButton.primary("Browse Easy-Care Plants");
        cta.setPreferredSize(new Dimension(210, 42));
        cta.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        cta.addActionListener(e -> onShopPlants.run());
        panel.add(cta);

        return panel;
    }

    public static JPanel createAboutPanel(Runnable onOpenAdminLogin) {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.WARM_IVORY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(28, 56, 36, 56));

        JLabel title = new JLabel("About Root & Bloom Nursery");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        title.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(14));

        RoundedPanel storyCard = new RoundedPanel(18, Theme.WHITE, Theme.BORDER_NATURAL, true);
        storyCard.setLayout(new BoxLayout(storyCard, BoxLayout.Y_AXIS));
        storyCard.setBorder(new EmptyBorder(24, 26, 24, 26));
        storyCard.setAlignmentX(JPanel.LEFT_ALIGNMENT);

        JLabel story = new JLabel("<html><body style='width:780px'>" +
                "<b>Root &amp; Bloom Nursery</b> is a complete Plant Nursery Management System crafted for " +
                "botanical retail, greenhouse inventory tracking, customer order fulfillment, and data-driven nursery operations.<br/><br/>" +
                "Every plant in our catalogue is nurtured with organic soil blends, inspected prior to dispatch, and " +
                "accompanied by tailored watering, sunlight, and soil care instructions.<br/><br/>" +
                "<b>Architecture:</b> Java 17 Swing + FlatLaf + JFreeChart + JDBC + MySQL 8+ (MVC Architecture)." +
                "</body></html>");
        story.setFont(Theme.SANS_REGULAR);
        story.setForeground(Theme.TEXT_CHARCOAL);
        storyCard.add(story);
        storyCard.add(Box.createVerticalStrut(18));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        RoundedButton adminBtn = RoundedButton.primary("Open Nursery Admin Portal");
        adminBtn.setPreferredSize(new Dimension(220, 40));
        adminBtn.addActionListener(e -> onOpenAdminLogin.run());
        actions.add(adminBtn);
        storyCard.add(actions);

        panel.add(storyCard);
        return panel;
    }

    private static JPanel careGuideCard(BotanicalIcon.Type icon, String title, String body) {
        RoundedPanel card = new RoundedPanel(18, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel head = new JLabel(title, new BotanicalIcon(icon, 20, Theme.PRIMARY_GREEN), JLabel.LEFT);
        head.setFont(Theme.SERIF_SUBTITLE.deriveFont(18f));
        head.setForeground(Theme.FOREST_GREEN);
        head.setIconTextGap(10);

        JLabel text = new JLabel("<html><body style='width:340px'>" + body + "</body></html>");
        text.setFont(Theme.SANS_REGULAR);
        text.setForeground(Theme.TEXT_CHARCOAL);

        card.add(head, BorderLayout.NORTH);
        card.add(text, BorderLayout.CENTER);
        return card;
    }
}
