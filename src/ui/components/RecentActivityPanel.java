package ui.components;

import config.DatabaseConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import javax.swing.Timer;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class RecentActivityPanel extends JPanel {

    private final DefaultListModel<String> model;
    private final JList<String> activityList;
    private final Timer refreshTimer;

    public RecentActivityPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 0, 15, 0));

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225,225,225),1,true),
            new EmptyBorder(22,22,22,22)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Recent Activity");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Live production & dispatch timeline");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110,110,110));

        titlePanel.add(title);
        titlePanel.add(subtitle);

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearActivities());

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(clearButton, BorderLayout.EAST);
        card.add(headerPanel, BorderLayout.NORTH);

        model = new DefaultListModel<>();
        model.addElement("No recent activity available.");

        activityList = new JList<>(model);
        activityList.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        activityList.setFixedCellHeight(38);
        activityList.setSelectionBackground(new Color(230, 240, 255));
        activityList.setBackground(Color.WHITE);
        activityList.setSelectionForeground(Color.BLACK);
        activityList.setBorder(new EmptyBorder(8,8,8,8));

        JScrollPane scrollPane = new JScrollPane(activityList);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225,225,225),1,true),
            BorderFactory.createEmptyBorder(4,4,4,4)
        ));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        loadActivities();
        refreshTimer = new Timer(3000, e -> loadActivities());
        refreshTimer.start();
    }

    private void loadActivities() {
        model.clear();
        boolean hasActivity = false;
        try (Connection conn = DatabaseConnection.getConnection()) {
            String prodQueueQuery = "SELECT party_name FROM production_queue ORDER BY id DESC LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(prodQueueQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String partyName = rs.getString("party_name");
                    model.addElement("🟡 Production Under Process - " + partyName);
                    hasActivity = true;
                }
            }

            String prodHistoryQuery = "SELECT party_name FROM production_history ORDER BY id DESC LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(prodHistoryQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String partyName = rs.getString("party_name");
                    model.addElement("✅ Production Completed - " + partyName);
                    hasActivity = true;
                }
            }

            String dispatchQueueQuery = "SELECT vehicle_number FROM dispatch_queue ORDER BY id DESC LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(dispatchQueueQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String vehicleNumber = rs.getString("vehicle_number");
                    model.addElement("🚛 Vehicle Entered - " + vehicleNumber);
                    hasActivity = true;
                }
            }

            String dispatchHistoryQuery = "SELECT vehicle_number FROM dispatch_history ORDER BY id DESC LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(dispatchHistoryQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String vehicleNumber = rs.getString("vehicle_number");
                    model.addElement("🚚 Vehicle Dispatched - " + vehicleNumber);
                    hasActivity = true;
                }
            }

            if (!hasActivity) {
                model.addElement("No recent activity available.");
            }
        } catch (Exception e) {
            model.clear();
            model.addElement("Unable to load activities.");
        }
    }

    public void addActivity(String activity) {
        if (model.size() == 1 && model.getElementAt(0).equals("No recent activity available.")) {
            model.clear();
        }
        model.add(0, activity);
        if (model.size() > 100) {
            model.removeElementAt(model.size() - 1);
        }
    }

    public void clearActivities() {
        model.clear();
        model.addElement("No recent activity available.");
    }
}
