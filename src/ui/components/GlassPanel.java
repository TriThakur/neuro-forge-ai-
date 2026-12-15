package ui.components;

import javax.swing.*;
import java.awt.*;

public class GlassPanel extends JPanel {

    private final int radius = 24;

    public GlassPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Glass background
        g2.setColor(new Color(255, 255, 255, 180));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        // Top highlight
        g2.setColor(new Color(255, 255, 255, 90));
        g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() / 3, radius, radius);

        // Border
        g2.setColor(new Color(255, 255, 255, 150));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}