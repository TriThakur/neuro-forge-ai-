package ui.finance;

import dao.FinancialDAO;
import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class FinancialDashboard extends JFrame {
    // Card value labels as instance fields
    private JLabel todayRevenueLabel;
    private JLabel todayPurchaseLabel;
    private JLabel todayProfitLabel;
    private JLabel outstandingLabel;
    private JLabel monthlyRevenueLabel;
    private JLabel monthlyPurchaseLabel;
    private JLabel monthlyProfitLabel;
    private JLabel cashFlowLabel;
    private final FinancialDAO dao;

    public FinancialDashboard() {
        setTitle("Financial Dashboard - MSI ERP");
        setSize(1400, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(236,240,245));
        setLayout(new BorderLayout(15,15));

        dao = new FinancialDAO();

        // Title panel with refresh button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("💰 Financial Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(BorderFactory.createEmptyBorder(20,20,10,20));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        refreshButton.addActionListener(e -> loadDashboardData(dao));
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        rightPanel.setOpaque(false);
        rightPanel.add(refreshButton);
        titlePanel.add(title, BorderLayout.WEST);
        titlePanel.add(rightPanel, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(2,4,20,20));
        cards.setBackground(new Color(236,240,245));
        cards.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        todayRevenueLabel = new JLabel();
        todayPurchaseLabel = new JLabel();
        todayProfitLabel = new JLabel();
        outstandingLabel = new JLabel();
        monthlyRevenueLabel = new JLabel();
        monthlyPurchaseLabel = new JLabel();
        monthlyProfitLabel = new JLabel();
        cashFlowLabel = new JLabel();

        cards.add(createCard("Today's Revenue", todayRevenueLabel, "📈"));
        cards.add(createCard("Today's Purchase", todayPurchaseLabel, "📦"));
        cards.add(createCard("Today's Profit", todayProfitLabel, "💰"));
        cards.add(createCard("Outstanding", outstandingLabel, "⏳"));
        cards.add(createCard("Monthly Revenue", monthlyRevenueLabel, "📊"));
        cards.add(createCard("Monthly Purchase", monthlyPurchaseLabel, "🏭"));
        cards.add(createCard("Monthly Profit", monthlyProfitLabel, "💵"));
        cards.add(createCard("Cash Flow", cashFlowLabel, "💳"));

        JTextArea analytics = new JTextArea();
        analytics.setEditable(false);
        analytics.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        analytics.setText(
                "Revenue Analytics\n\n"
                + "• Top Customers\n"
                + "• Top Selling Brands\n"
                + "• Monthly Sales Trend\n"
                + "• Profit Analysis\n"
                + "• Pending Payments\n\n"
                + "Financial values are calculated from Purchase = Coil Weight × Purchase Rate and Sales = Dispatch Weight × Selling Rate."
        );

        JScrollPane scroll = new JScrollPane(analytics);
        scroll.setBorder(BorderFactory.createTitledBorder("Analytics"));

        add(titlePanel, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        // Load data after building UI
        loadDashboardData(dao);
    }

    private JPanel createCard(String title, JLabel valueLabel, String icon) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220)),
                BorderFactory.createEmptyBorder(20,20,20,20)));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(37,99,235));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(iconLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(valueLabel);

        return panel;
    }

    // Helper method to load and format dashboard data, and update card labels
    private void loadDashboardData(FinancialDAO dao) {
        NumberFormat inr = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
        todayRevenueLabel.setText(inr.format(dao.getTodaySales()));
        todayPurchaseLabel.setText(inr.format(dao.getTodayPurchase()));
        todayProfitLabel.setText(inr.format(dao.getTodaySales() - dao.getTodayPurchase()));
        outstandingLabel.setText("N/A");
        monthlyRevenueLabel.setText(inr.format(dao.getTotalSales()));
        monthlyPurchaseLabel.setText(inr.format(dao.getTotalPurchase()));
        monthlyProfitLabel.setText(inr.format(dao.getProfit()));
        cashFlowLabel.setText(inr.format(dao.getTotalSales() - dao.getTotalPurchase()));
    }
}
