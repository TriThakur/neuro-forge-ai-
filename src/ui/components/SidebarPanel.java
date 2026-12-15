package ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SidebarPanel extends JPanel {

    public SidebarPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(17, 24, 39));
        setPreferredSize(new Dimension(240, 0));
        setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel title = new JLabel("MSI ERP");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);

        add(Box.createVerticalStrut(30));

        add(createButton("🏠 Dashboard"));
        add(createButton("📦 View Stock"));
        add(createButton("➕ Add Stock"));
        add(createButton("🏭 Production"));
        add(createButton("🚚 Dispatch"));
        add(createButton("📊 Reports"));
        add(createButton("⚙ Settings"));

        add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Powered by NeuroForge AI");
        footer.setForeground(new Color(180, 180, 180));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(footer);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        button.setFocusPainted(false);
        button.setBackground(new Color(31, 41, 55));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(10, 15, 10, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createVerticalStrut(10));
        return button;
    }
}
