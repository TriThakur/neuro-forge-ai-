package ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BusinessOverviewPanel extends JPanel {

    private final JLabel salesValue;
    private final JLabel purchaseValue;
    private final JLabel dispatchValue;
    private final JLabel statusValue;

    public BusinessOverviewPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 0, 15, 0));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225,225,225),1,true),
            new EmptyBorder(22,22,22,22)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Business Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Live Business Summary");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110,110,110));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> JOptionPane.showMessageDialog(this,"Business data refresh will be connected to the database."));

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);

        card.add(headerPanel);
        card.add(Box.createVerticalStrut(20));

        JPanel grid = new JPanel(new GridLayout(2, 2, 18, 18));
        grid.setOpaque(false);

        salesValue = createMetric(grid, "Monthly Sales", "₹0");
        purchaseValue = createMetric(grid, "Monthly Purchase", "₹0");
        dispatchValue = createMetric(grid, "Dispatch Today", "0 Ton");
        statusValue = createMetric(grid, "System Status", "Online");

        card.add(grid);
        add(card, BorderLayout.CENTER);
    }

    private JLabel createMetric(JPanel parent, String title, String value) {
        JPanel metric = new JPanel(new BorderLayout(0, 8));
        metric.setBackground(new Color(250, 252, 255));
        metric.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
                new EmptyBorder(16, 16, 16, 16)));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(new Color(90, 90, 90));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 30));
        val.setForeground(new Color(25, 55, 120));

        metric.add(heading, BorderLayout.NORTH);
        metric.add(val, BorderLayout.CENTER);
        parent.add(metric);
        return val;
    }

    public void setSales(String value) { salesValue.setText(value); }
    public void setPurchase(String value) { purchaseValue.setText(value); }
    public void setDispatch(String value) { dispatchValue.setText(value); }
    public void setStatus(String value) { statusValue.setText(value); }
}
