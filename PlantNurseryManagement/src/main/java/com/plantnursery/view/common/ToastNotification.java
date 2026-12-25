package com.plantnursery.view.common;

import javax.swing.JLabel;
import javax.swing.JWindow;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Window;

/**
 * Lightweight non-blocking toast notification for cart, auth, and admin actions.
 */
public final class ToastNotification {

    private ToastNotification() {}

    public static void show(Window owner, String message, boolean isError) {
        JWindow toast = new JWindow(owner);
        RoundedPanel panel = new RoundedPanel(18,
                isError ? Theme.DANGER_RED : Theme.FOREST_GREEN,
                isError ? Theme.DANGER_RED : Theme.PRIMARY_GREEN, true);
        panel.setBorder(new EmptyBorder(10, 18, 10, 18));

        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(Theme.SANS_SMALL_BOLD);
        panel.add(label);

        toast.setBackground(new Color(0, 0, 0, 0));
        toast.add(panel);
        toast.pack();

        if (owner != null && owner.isShowing()) {
            int x = owner.getX() + (owner.getWidth() - toast.getWidth()) / 2;
            int y = owner.getY() + owner.getHeight() - toast.getHeight() - 36;
            toast.setLocation(x, y);
        } else {
            toast.setLocationRelativeTo(null);
        }
        toast.setVisible(true);

        Timer timer = new Timer(2400, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}
