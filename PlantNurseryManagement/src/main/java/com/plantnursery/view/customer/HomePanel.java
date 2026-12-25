package com.plantnursery.view.customer;

import com.plantnursery.model.Plant;
import com.plantnursery.utils.ImageUtils;
import com.plantnursery.view.common.BotanicalIcon;
import com.plantnursery.view.common.CategoryCard;
import com.plantnursery.view.common.ProductCard;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

/**
 * Customer landing page recreating the Root & Bloom Nursery visual reference top-to-bottom.
 */
public class HomePanel extends JPanel {

    private final JPanel featuredGrid = new JPanel(new GridLayout(1, 4, 16, 16));
    private final Consumer<Plant> onViewDetails;
    private final Consumer<Plant> onAddToCart;
    private final Consumer<Plant> onToggleWishlist;

    public HomePanel(Runnable onExplorePlants, Consumer<String> onSelectCategory,
                     Consumer<Plant> onViewDetails, Consumer<Plant> onAddToCart,
                     Consumer<Plant> onToggleWishlist) {
        this.onViewDetails = onViewDetails;
        this.onAddToCart = onAddToCart;
        this.onToggleWishlist = onToggleWishlist;

        setBackground(Theme.WARM_IVORY);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // 1. Split Hero Section
        add(buildHeroSection(onExplorePlants));

        // 2. Service Highlights Bar (#F4F0E5 with vertical dividers)
        add(buildServiceHighlights());
        add(Box.createVerticalStrut(28));

        // 3. Category Section: "Find plants for your space"
        add(buildCategorySection(onSelectCategory));
        add(Box.createVerticalStrut(30));

        // 4. Featured Plants: "The nursery favourites"
        add(buildFeaturedSection(onExplorePlants));
        add(Box.createVerticalStrut(30));

        // 5. Bottom Promotional Banner: "New to plants?"
        add(buildPromoBanner(onExplorePlants));
        add(Box.createVerticalStrut(24));
    }

    private JPanel buildHeroSection(Runnable onExplorePlants) {
        BufferedImage heroImg = ImageUtils.loadRawImage("/images/hero.jpg");
        BufferedImage leafLeft = ImageUtils.loadRawImage("/images/leaf-left.png");

        JPanel hero = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(Theme.WARM_IVORY);
                g2.fillRect(0, 0, w, h);

                if (heroImg != null) {
                    int imgStartX = (int) (w * 0.44);
                    int imgW = w - imgStartX;

                    // Organic curved mask blending photo into left warm ivory column
                    GeneralPath clip = new GeneralPath();
                    clip.moveTo(imgStartX + 68, 0);
                    clip.lineTo(w, 0);
                    clip.lineTo(w, h);
                    clip.lineTo(imgStartX - 10, h);
                    clip.curveTo(imgStartX + 6, h * 0.62, imgStartX + 44, h * 0.28, imgStartX + 68, 0);
                    clip.closePath();

                    g2.setClip(clip);
                    double scale = Math.max((double) imgW / heroImg.getWidth(), (double) h / heroImg.getHeight());
                    int sw = (int) Math.round(heroImg.getWidth() * scale);
                    int sh = (int) Math.round(heroImg.getHeight() * scale);
                    int sx = imgStartX + (imgW - sw) / 2;
                    int sy = (h - sh) / 2;
                    g2.drawImage(heroImg, sx, sy, sw, sh, null);
                    g2.setClip(null);
                }

                // Decorative botanical leaf sprig peeking at bottom-left
                if (leafLeft != null) {
                    g2.drawImage(leafLeft, -6, h - 66, 58, 66, null);
                }
                g2.dispose();
            }
        };
        hero.setPreferredSize(new Dimension(1180, 376));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 376));

        // Left hero content (~45%)
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(36, 44, 28, 16));
        left.setPreferredSize(new Dimension(540, 376));

        JPanel tagRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tagRow.setOpaque(false);
        tagRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tagLabel = new JLabel("PLANT NURSERY MANAGEMENT SYSTEM  ");
        tagLabel.setFont(Theme.SANS_LABEL);
        tagLabel.setForeground(Theme.TEXT_CHARCOAL);
        tagRow.add(tagLabel);
        JPanel line = new JPanel();
        line.setBackground(Theme.LEAF_GREEN);
        line.setPreferredSize(new Dimension(34, 2));
        tagRow.add(line);
        left.add(tagRow);
        left.add(Box.createVerticalStrut(12));

        JLabel hLine1 = new JLabel("Bring a little more");
        hLine1.setFont(Theme.SERIF_HERO);
        hLine1.setForeground(Theme.FOREST_GREEN);
        hLine1.setAlignmentX(LEFT_ALIGNMENT);
        left.add(hLine1);

        JPanel hLine2Row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hLine2Row.setOpaque(false);
        hLine2Row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel greenWord = new JLabel("green ") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.LEAF_GREEN);
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int y = getHeight() - 4;
                g2.drawArc(2, y - 5, getWidth() - 16, 8, 8, 164);
                g2.dispose();
            }
        };
        greenWord.setFont(Theme.SERIF_HERO_ITALIC);
        greenWord.setForeground(Color.decode("#2D7A32"));

        JLabel homeWord = new JLabel("home.");
        homeWord.setFont(Theme.SERIF_HERO);
        homeWord.setForeground(Theme.FOREST_GREEN);
        hLine2Row.add(greenWord);
        hLine2Row.add(homeWord);
        left.add(hLine2Row);
        left.add(Box.createVerticalStrut(12));

        JLabel desc = new JLabel("<html><body style='width:390px'>Discover a wide range of healthy, high-quality plants for every space — home, office or garden.</body></html>");
        desc.setFont(Theme.SANS_REGULAR.deriveFont(15f));
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setAlignmentX(LEFT_ALIGNMENT);
        left.add(desc);
        left.add(Box.createVerticalStrut(20));

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton exploreBtn = RoundedButton.primary("Explore Plants  \u2192");
        exploreBtn.setIcon(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 16, Theme.LEAF_GREEN));
        exploreBtn.setIconTextGap(8);
        exploreBtn.setPreferredSize(new Dimension(178, 44));
        exploreBtn.addActionListener(e -> onExplorePlants.run());

        JButton findLink = new JButton("Find your plant") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.LEAF_GREEN);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(4, getHeight() - 6, getWidth() - 8, 5, 8, 164);
                g2.dispose();
            }
        };
        findLink.setFont(Theme.SANS_SMALL_BOLD.deriveFont(13.5f));
        findLink.setForeground(Theme.TEXT_CHARCOAL);
        findLink.setContentAreaFilled(false);
        findLink.setBorderPainted(false);
        findLink.setFocusPainted(false);
        findLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        findLink.addActionListener(e -> onExplorePlants.run());

        btnRow.add(exploreBtn);
        btnRow.add(findLink);
        left.add(btnRow);

        hero.add(left, BorderLayout.WEST);
        return hero;
    }

    private JPanel buildServiceHighlights() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(0, 36, 0, 36));
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        RoundedPanel bar = new RoundedPanel(14, Theme.SOFT_CREAM, Theme.BORDER_NATURAL, true);
        bar.setLayout(new GridLayout(1, 3, 0, 0));
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel s1 = serviceItem(BotanicalIcon.Type.PLANT_POT, "Carefully nurtured", "Healthy, garden-fresh plants", false);
        JPanel s2 = serviceItem(BotanicalIcon.Type.TRUCK, "Secure delivery", "Safe packaging to your doorstep", true);
        JPanel s3 = serviceItem(BotanicalIcon.Type.BOOK, "Plant care guidance", "Simple care tips for lasting greenery", false);

        bar.add(s1);
        bar.add(s2);
        bar.add(s3);

        outer.add(bar, BorderLayout.CENTER);
        return outer;
    }

    private JPanel serviceItem(BotanicalIcon.Type icon, String title, String subtitle, boolean withSideBorders) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 2));
        p.setOpaque(false);
        if (withSideBorders) {
            p.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 1, Theme.BORDER_NATURAL));
        }
        p.add(new JLabel(new BotanicalIcon(icon, 28, Theme.PRIMARY_GREEN)));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.SANS_SMALL_BOLD.deriveFont(13.5f));
        t.setForeground(Theme.TEXT_CHARCOAL);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.SANS_SMALL);
        s.setForeground(Theme.TEXT_MUTED);
        text.add(t);
        text.add(s);
        p.add(text);
        return p;
    }

    private JPanel buildCategorySection(Consumer<String> onSelectCategory) {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBorder(new EmptyBorder(0, 36, 0, 36));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        titleRow.setOpaque(false);
        titleRow.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 20, Theme.LEAF_GREEN)));
        JLabel title = new JLabel("Find plants for your space");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        titleRow.add(title);
        titleRow.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 20, Theme.LEAF_GREEN)));
        section.add(titleRow);
        section.add(Box.createVerticalStrut(16));

        JPanel grid = new JPanel(new GridLayout(1, 5, 14, 14));
        grid.setOpaque(false);
        grid.add(new CategoryCard("Indoor Plants", "/images/cat-indoor.jpg", BotanicalIcon.Type.HOME,
                () -> onSelectCategory.accept("Indoor Plants")));
        grid.add(new CategoryCard("Flowering Plants", "/images/cat-flowering.jpg", BotanicalIcon.Type.FLOWER,
                () -> onSelectCategory.accept("Flowering Plants")));
        grid.add(new CategoryCard("Low-light Plants", "/images/cat-lowlight.jpg", BotanicalIcon.Type.MOON,
                () -> onSelectCategory.accept("Low-light Plants")));
        grid.add(new CategoryCard("Succulents", "/images/cat-succulents.jpg", BotanicalIcon.Type.LOTUS,
                () -> onSelectCategory.accept("Succulents")));
        grid.add(new CategoryCard("Medicinal Plants", "/images/cat-medicinal.jpg", BotanicalIcon.Type.HERB,
                () -> onSelectCategory.accept("Medicinal Plants")));

        section.add(grid);
        return section;
    }

    private JPanel buildFeaturedSection(Runnable onExplorePlants) {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBorder(new EmptyBorder(0, 36, 0, 36));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        leftTitle.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 22, Theme.LEAF_GREEN)));
        JLabel title = new JLabel("The nursery favourites");
        title.setFont(Theme.SERIF_SECTION);
        title.setForeground(Theme.FOREST_GREEN);
        leftTitle.add(title);
        header.add(leftTitle, BorderLayout.WEST);

        JButton viewAll = new JButton("View All Plants \u2192");
        viewAll.setFont(Theme.SANS_SMALL_BOLD.deriveFont(13f));
        viewAll.setForeground(Theme.FOREST_GREEN);
        viewAll.setContentAreaFilled(false);
        viewAll.setBorderPainted(false);
        viewAll.setFocusPainted(false);
        viewAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAll.addActionListener(e -> onExplorePlants.run());
        header.add(viewAll, BorderLayout.EAST);

        section.add(header);
        section.add(Box.createVerticalStrut(14));

        featuredGrid.setOpaque(false);
        section.add(featuredGrid);
        return section;
    }

    private JPanel buildPromoBanner(Runnable onExplorePlants) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(0, 36, 0, 36));
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));

        RoundedPanel banner = new RoundedPanel(18, Theme.SOFT_CREAM, Theme.BORDER_NATURAL, true);
        banner.setLayout(new BorderLayout(14, 0));
        banner.setBorder(new EmptyBorder(8, 14, 8, 16));
        banner.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel leftImg = new JLabel(ImageUtils.getScaledTransparentIcon("/images/banner-plants.png", 175, 108));
        banner.add(leftImg, BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(20, 0));
        center.setOpaque(false);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setBorder(new EmptyBorder(16, 4, 10, 8));
        JLabel h = new JLabel("New to plants?");
        h.setFont(Theme.SERIF_SECTION.deriveFont(25f));
        h.setForeground(Theme.FOREST_GREEN);
        JLabel sub = new JLabel("Start with easy-care favourites.");
        sub.setFont(Theme.SANS_REGULAR.deriveFont(15.5f));
        sub.setForeground(Theme.TEXT_CHARCOAL);
        textCol.add(h);
        textCol.add(Box.createVerticalStrut(4));
        textCol.add(sub);
        center.add(textCol, BorderLayout.WEST);

        JPanel perks = new JPanel(new GridLayout(1, 3, 0, 0));
        perks.setOpaque(false);
        perks.add(promoPerk(BotanicalIcon.Type.LEAF_LOGO, "Easy to grow", false));
        perks.add(promoPerk(BotanicalIcon.Type.DROPLET, "Low maintenance", true));
        perks.add(promoPerk(BotanicalIcon.Type.HOME, "Perfect for home & office", false));
        center.add(perks, BorderLayout.CENTER);

        banner.add(center, BorderLayout.CENTER);

        JLabel rightLeaf = new JLabel(ImageUtils.getScaledTransparentIcon("/images/leaf-right.png", 88, 108));
        banner.add(rightLeaf, BorderLayout.EAST);

        banner.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onExplorePlants.run();
            }
        });

        outer.add(banner, BorderLayout.CENTER);
        return outer;
    }

    private JPanel promoPerk(BotanicalIcon.Type icon, String label, boolean withSideBorders) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(withSideBorders
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 1, 0, 1, Theme.BORDER_NATURAL),
                        new EmptyBorder(22, 8, 10, 8))
                : new EmptyBorder(22, 8, 10, 8));
        JLabel ic = new JLabel(new BotanicalIcon(icon, 24, Theme.PRIMARY_GREEN));
        ic.setAlignmentX(CENTER_ALIGNMENT);
        JLabel tx = new JLabel(label);
        tx.setFont(Theme.SANS_SMALL_BOLD);
        tx.setForeground(Theme.TEXT_CHARCOAL);
        tx.setAlignmentX(CENTER_ALIGNMENT);
        p.add(ic);
        p.add(Box.createVerticalStrut(6));
        p.add(tx);
        return p;
    }

    public void setFeaturedPlants(List<Plant> plants) {
        featuredGrid.removeAll();
        for (Plant p : plants) {
            featuredGrid.add(new ProductCard(p, onViewDetails, onAddToCart, onToggleWishlist));
        }
        featuredGrid.revalidate();
        featuredGrid.repaint();
    }
}
