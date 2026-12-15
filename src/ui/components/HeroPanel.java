package ui.components;

import javax.swing.*;
import java.awt.*;

public class HeroPanel extends JPanel {

    public HeroPanel(String username) {
        setOpaque(false);
        setPreferredSize(new Dimension(0, 210));
        setLayout(new BorderLayout(30, 0));
        setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome back, " + username + " 👋");
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Monitor production, dispatch and inventory in real time");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(220,220,220));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonPanel.setOpaque(false);

        String[] names = {"Add Stock", "Production", "Dispatch", "View Stock"};
        for (String name : names) {
            JButton button = new JButton(name);
            button.setFocusPainted(false);
            button.setFont(new Font("Segoe UI", Font.BOLD, 14));
            button.setBackground(new Color(37, 99, 235));
            button.setForeground(Color.WHITE);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setPreferredSize(new Dimension(140, 42));
            buttonPanel.add(button);
        }

        left.add(title);
        left.add(Box.createVerticalStrut(8));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(22));
        left.add(buttonPanel);

        JLabel icon = new JLabel("🏭");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 82));
        icon.setHorizontalAlignment(SwingConstants.CENTER);

        add(left, BorderLayout.CENTER);
        add(icon, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, new Color(30, 64, 175), getWidth(), getHeight(), new Color(15, 23, 42));
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
        g2.dispose();
    }
}
