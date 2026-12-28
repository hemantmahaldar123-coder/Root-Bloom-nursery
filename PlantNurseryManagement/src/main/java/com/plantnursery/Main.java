package com.plantnursery;

import com.plantnursery.config.DBConnection;
import com.plantnursery.controller.AppController;
import com.plantnursery.view.common.Theme;
import com.plantnursery.web.WebApiServer;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

/**
 * Entry point for Root & Bloom Nursery — Plant Nursery Management System.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.applyFlatLaf();

            if (!DBConnection.testConnection()) {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to MySQL database:\n" + DBConnection.getUrl() + "\n\n" +
                                "Please ensure MySQL is running, database/schema.sql & database/seed_data.sql are imported,\n" +
                                "and credentials in application.properties (or DB_URL/DB_USER/DB_PASSWORD) are correct.",
                        "Root & Bloom Nursery — Database Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            WebApiServer.startIfNotRunning(8080);

            JFrame frame = new JFrame("Root & Bloom Nursery — Plant Nursery Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1280, 840);
            frame.setMinimumSize(new Dimension(1024, 700));
            frame.setLocationRelativeTo(null);

            AppController controller = new AppController(frame);
            frame.setContentPane(controller.getRootPanel());
            frame.setVisible(true);
        });
    }
}
