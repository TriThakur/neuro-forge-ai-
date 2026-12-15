package ui.components;

import javax.swing.*;
import java.awt.*;

public class ShadowPanel extends JPanel {

    private final int radius = 20;

    public ShadowPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Soft shadow
        for (int i = 6; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 8));
            g2.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, radius, radius);
        }

        // Card background
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, radius, radius);

        // Border
        g2.setColor(new Color(225, 230, 235));
        g2.drawRoundRect(0, 0, getWidth() - 7, getHeight() - 7, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}
