package com.plantnursery;

import com.plantnursery.controller.AppController;
import com.plantnursery.view.admin.AdminWorkspacePanel;
import com.plantnursery.view.common.Theme;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScreenshotGeneratorTest {

    @Test
    void generateMainScreenScreenshots() throws Exception {
        File outDir = new File("screenshots");
        outDir.mkdirs();

        Theme.applyFlatLaf();
        AppController controller = new AppController(null);
        JPanel root = controller.getRootPanel();

        File f1 = new File(outDir, "01_customer_landing_page.png");
        renderComponent(root, 1280, 1320, f1);
        assertTrue(f1.exists() && f1.length() > 10000);

        controller.navigateCustomer("SHOP");
        File f2 = new File(outDir, "02_customer_shop_catalogue.png");
        renderComponent(root, 1280, 920, f2);
        assertTrue(f2.exists() && f2.length() > 10000);

        AdminWorkspacePanel adminPanel = new AdminWorkspacePanel(() -> {});
        File f3 = new File(outDir, "03_admin_dashboard.png");
        renderComponent(adminPanel, 1280, 900, f3);
        assertTrue(f3.exists() && f3.length() > 10000);

        com.plantnursery.view.auth.AuthDialog authDlg =
                new com.plantnursery.view.auth.AuthDialog(null, 0, c -> {}, a -> {});
        File f4 = new File(outDir, "04_login_dialog.png");
        renderComponent(authDlg.getRootPane(), 520, 670, f4);
        assertTrue(f4.exists() && f4.length() > 10000);
        authDlg.dispose();
    }

    private static void renderComponent(JComponent comp, int w, int h, File file) throws Exception {
        comp.setSize(w, h);
        layoutTree(comp);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        comp.printAll(g2);
        g2.dispose();
        ImageIO.write(img, "png", file);
    }

    private static void layoutTree(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container sub) {
                layoutTree(sub);
            }
        }
    }
}
