package ui.dispatch;

import config.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DispatchQueue extends JFrame {
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel waitingLabel;

    public DispatchQueue() {
        setTitle("Dispatch Queue");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Premium header panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        titlePanel.setBackground(Color.WHITE);

        // Left: vertical box with title and waiting label
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        JLabel title = new JLabel("Dispatch Queue");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        waitingLabel = new JLabel();
        waitingLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        waitingLabel.setForeground(new Color(50, 50, 50));
        waitingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(title);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(waitingLabel);
        titlePanel.add(leftPanel, BorderLayout.WEST);

        // Right: search, filter, refresh in a FlowLayout(RIGHT)
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        JTextField searchField = new JTextField(20);
        JComboBox<String> filterBox = new JComboBox<>(new String[]{"Waiting", "Completed", "All"});
        JButton refreshBtn = new JButton("Refresh");
        rightPanel.add(searchField);
        rightPanel.add(filterBox);
        rightPanel.add(refreshBtn);
        titlePanel.add(rightPanel, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);

        // Table setup
        String[] columnNames = {
                "ID",
                "Vehicle Number",
                "Driver Name",
                "Party Name",
                "Arrival Time",
                "Waiting Time",
                "Status"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        // Improved table appearance
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(32,48,64));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220,235,255));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(235,235,235));
        table.setShowVerticalLines(false);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setPreferredSize(new Dimension(0, 60));
        JButton addVehicleBtn = new JButton("Add Vehicle");
        JButton dispatchVehicleBtn = new JButton("Dispatch Vehicle");
        Dimension btnSize = new Dimension(170, 40);
        addVehicleBtn.setPreferredSize(btnSize);
        dispatchVehicleBtn.setPreferredSize(btnSize);
        refreshBtn.setPreferredSize(btnSize);
        buttonPanel.add(addVehicleBtn);
        buttonPanel.add(dispatchVehicleBtn);
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Add Vehicle button functionality with input form and database logic
        addVehicleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
                JTextField vehicleNumberField = new JTextField();
                JTextField driverNameField = new JTextField();

                // Create partyNameComboBox and populate it with unique party names from production_history
                JComboBox<String> partyNameComboBox = new JComboBox<>();
                partyNameComboBox.setEditable(false);
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "SELECT DISTINCT party_name FROM production_history WHERE party_name IS NOT NULL AND party_name <> '' ORDER BY party_name"
                     )) {
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String partyName = rs.getString("party_name");
                            partyNameComboBox.addItem(partyName);
                        }
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            DispatchQueue.this,
                            "Database error while loading party names: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

                JTextField statusField = new JTextField("Waiting");
                formPanel.add(new JLabel("Vehicle Number:"));
                formPanel.add(vehicleNumberField);
                formPanel.add(new JLabel("Driver Name:"));
                formPanel.add(driverNameField);
                formPanel.add(new JLabel("Party Name:"));
                formPanel.add(partyNameComboBox);
                formPanel.add(new JLabel("Status:"));
                formPanel.add(statusField);

                int result = JOptionPane.showConfirmDialog(
                        DispatchQueue.this,
                        formPanel,
                        "Add Vehicle to Dispatch Queue",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );
                if (result == JOptionPane.OK_OPTION) {
                    String vehicleNumber = vehicleNumberField.getText().trim();
                    String driverName = driverNameField.getText().trim();
                    String partyName = (String) partyNameComboBox.getSelectedItem();
                    String status = statusField.getText().trim();
                    if (vehicleNumber.isEmpty() || driverName.isEmpty() || partyName == null || partyName.isEmpty() || status.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                DispatchQueue.this,
                                "All fields are required.",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }
                    try (Connection conn = DatabaseConnection.getConnection()) {
                        // Check if dispatch_queue table exists
                        boolean tableExists = false;
                        try (PreparedStatement checkPs = conn.prepareStatement("SHOW TABLES LIKE 'dispatch_queue'")) {
                            try (ResultSet checkRs = checkPs.executeQuery()) {
                                if (checkRs.next()) {
                                    tableExists = true;
                                }
                            }
                        }
                        // If not, create it
                        if (!tableExists) {
                            try (Statement stmt = conn.createStatement()) {
                                stmt.executeUpdate(
                                        "CREATE TABLE dispatch_queue (" +
                                                "id INT AUTO_INCREMENT PRIMARY KEY," +
                                                "vehicle_number VARCHAR(30) NOT NULL," +
                                                "driver_name VARCHAR(100)," +
                                                "party_name VARCHAR(150)," +
                                                "arrival_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                                "status VARCHAR(30) DEFAULT 'Waiting'" +
                                        ")"
                                );
                            }
                        }
                        // Insert the values
                        try (PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO dispatch_queue(vehicle_number, driver_name, party_name, status) VALUES(?,?,?,?)"
                        )) {
                            ps.setString(1, vehicleNumber);
                            ps.setString(2, driverName);
                            ps.setString(3, partyName);
                            ps.setString(4, status);
                            int inserted = ps.executeUpdate();
                            if (inserted > 0) {
                                JOptionPane.showMessageDialog(
                                        DispatchQueue.this,
                                        "Vehicle added to Dispatch Queue.",
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                                loadQueue();
                            } else {
                                JOptionPane.showMessageDialog(
                                        DispatchQueue.this,
                                        "Failed to add vehicle.",
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(
                                DispatchQueue.this,
                                "Database error: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        });

        dispatchVehicleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    Object idObj = tableModel.getValueAt(selectedRow, 0);
                    if (idObj != null) {
                        int id = Integer.parseInt(idObj.toString());
                        try (Connection conn = DatabaseConnection.getConnection();
                             PreparedStatement ps = conn.prepareStatement("UPDATE dispatch_queue SET status='Completed' WHERE id=?")) {
                            ps.setInt(1, id);
                            int updated = ps.executeUpdate();
                            if (updated > 0) {
                                JOptionPane.showMessageDialog(DispatchQueue.this, "Vehicle dispatched successfully.");
                                loadQueue();
                            } else {
                                JOptionPane.showMessageDialog(DispatchQueue.this, "Failed to update the selected vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (SQLException ex) {
                            JOptionPane.showMessageDialog(DispatchQueue.this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(DispatchQueue.this, "Please select a vehicle to dispatch.", "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Note: refreshBtn already added to rightPanel and buttonPanel, but only one will show.
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadQueue();
            }
        });

        loadQueue();
    }

    // Helper to update the waiting label
    private void updateWaitingLabel() {
        int waitingCount = tableModel.getRowCount();
        waitingLabel.setText("Vehicles Waiting : " + waitingCount + "   |   Live Dispatch Queue");
    }

    private void loadQueue() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Check if the table exists
            boolean tableExists = false;
            try (PreparedStatement checkPs = conn.prepareStatement("SHOW TABLES LIKE 'dispatch_queue'")) {
                try (ResultSet checkRs = checkPs.executeQuery()) {
                    if (checkRs.next()) {
                        tableExists = true;
                    }
                }
            }
            if (!tableExists) {
                // Table does not exist; set waiting label to 0 and return gracefully.
                waitingLabel.setText("Vehicles Waiting: 0");
                return;
            }
            // Table exists, proceed with normal query
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, vehicle_number, driver_name, party_name, arrival_time, status FROM dispatch_queue WHERE status='Waiting' ORDER BY arrival_time ASC")) {
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String vehicleNumber = rs.getString("vehicle_number");
                    String driverName = rs.getString("driver_name");
                    String partyName = rs.getString("party_name");
                    Timestamp ts = rs.getTimestamp("arrival_time");
                    String status = rs.getString("status");

                    Duration duration = Duration.between(ts.toLocalDateTime(), java.time.LocalDateTime.now());
                    long totalMinutes = duration.toMinutes();
                    if(totalMinutes < 0) totalMinutes = 0;
                    long hours = totalMinutes / 60;
                    long minutes = totalMinutes % 60;
                    String waitingTime = String.format("%d hrs %d min", hours, minutes);

                    String arrivalTimeStr = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(ts);

                    Object[] row = new Object[] {
                            id,
                            vehicleNumber,
                            driverName,
                            partyName,
                            arrivalTimeStr,
                            waitingTime,
                            status
                    };
                    tableModel.addRow(row);
                }
                updateWaitingLabel();
            }
        } catch (SQLException e) {
            // Only show dialog for unexpected database errors (not missing table)
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DispatchQueue dq = new DispatchQueue();
            dq.setVisible(true);
        });
    }
}
