package ui.dispatch;

import ui.Dashboard;
import config.DatabaseConnection;
import dao.DispatchDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class DispatchForm extends JFrame {
    private JComboBox<String> vehicleNumberComboBox;
    private JTextField partyNameField;
    private JTextField billNumberField;
    private JTextField driverNameField;
    private JTextField timeInField;
    private JTextField manualWeightField;
    private JTextField systemWeightField;
    private JTextField averageField;
    private JTable dispatchTable;
    private DefaultTableModel tableModel;

    // Mapping from combo box index to queue id
    private java.util.List<Integer> vehicleQueueIds = new java.util.ArrayList<>();

    public DispatchForm() {
        setTitle("Dispatch Production");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel for dispatch info (expanded)
        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0; gbc.gridx = 0;
        topPanel.add(new JLabel("Select Vehicle Number:"), gbc);
        vehicleNumberComboBox = new JComboBox<>();
        gbc.gridx = 1;
        topPanel.add(vehicleNumberComboBox, gbc);

        JLabel partyLabel = new JLabel("Party Name:");
        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(partyLabel, gbc);
        partyNameField = new JTextField(12);
        partyNameField.setEditable(true);
        gbc.gridx = 1;
        topPanel.add(partyNameField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(new JLabel("Driver Name:"), gbc);
        driverNameField = new JTextField(12);
        gbc.gridx = 1;
        topPanel.add(driverNameField, gbc);

        JLabel billLabel = new JLabel("Bill Number:");
        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(billLabel, gbc);
        billNumberField = new JTextField(12);
        gbc.gridx = 1;
        topPanel.add(billNumberField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(new JLabel("Time In:"), gbc);
        timeInField = new JTextField(12);
        gbc.gridx = 1;
        topPanel.add(timeInField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(new JLabel("Weigh Bridge Weight:"), gbc);
        manualWeightField = new JTextField(12);
        gbc.gridx = 1;
        topPanel.add(manualWeightField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(new JLabel("System Weight:"), gbc);
        systemWeightField = new JTextField(12);
        systemWeightField.setEditable(false);
        gbc.gridx = 1;
        topPanel.add(systemWeightField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        topPanel.add(new JLabel("Average:"), gbc);
        averageField = new JTextField(12);
        averageField.setEditable(false);
        gbc.gridx = 1;
        topPanel.add(averageField, gbc);

        add(topPanel, BorderLayout.NORTH);

        // Table model and JTable
        String[] columns = {"ID", "Party Name", "Bill Number", "Brand", "Thickness", "Colour", "Running Feet", "Weight"};
        tableModel = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        dispatchTable = new JTable(tableModel);
        dispatchTable.setDefaultEditor(Object.class, null);
        dispatchTable.setRowHeight(28);
        dispatchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(dispatchTable);
        add(scrollPane, BorderLayout.CENTER);

        // Add ListSelectionListener to dispatchTable
        dispatchTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = dispatchTable.getSelectedRow();
                if (selectedRow >= 0) {
                    partyNameField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 1)));
                    billNumberField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
                    Object runningFeetObj = tableModel.getValueAt(selectedRow, 6);
                    Object weightObj = tableModel.getValueAt(selectedRow, 7);
                    double runningFeet = 0.0;
                    double weight = 0.0;
                    if (runningFeetObj instanceof Number) {
                        runningFeet = ((Number) runningFeetObj).doubleValue();
                    } else if (runningFeetObj != null) {
                        try {
                            runningFeet = Double.parseDouble(runningFeetObj.toString());
                        } catch (NumberFormatException ex) { runningFeet = 0.0; }
                    }
                    if (weightObj instanceof Number) {
                        weight = ((Number) weightObj).doubleValue();
                    } else if (weightObj != null) {
                        try {
                            weight = Double.parseDouble(weightObj.toString());
                        } catch (NumberFormatException ex) { weight = 0.0; }
                    }
                    systemWeightField.setText(weightObj == null ? "" : weightObj.toString());
                    if (runningFeet > 0) {
                        double average = weight / runningFeet;
                        averageField.setText(String.format("%.3f", average));
                    } else {
                        averageField.setText("");
                    }
                } else {
                    partyNameField.setText("");
                    billNumberField.setText("");
                    systemWeightField.setText("");
                    averageField.setText("");
                }
            }
        });

        // Populate vehicleNumberComboBox from dispatch_queue table
        loadVehicleNumbers();

        // Add ActionListener to vehicleNumberComboBox
        vehicleNumberComboBox.addActionListener(e -> {
            int selectedIndex = vehicleNumberComboBox.getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < vehicleQueueIds.size()) {
                int queueId = vehicleQueueIds.get(selectedIndex);
                String sql = "SELECT vehicle_number, driver_name, party_name, arrival_time FROM dispatch_queue WHERE id=?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, queueId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String vehicleNumber = rs.getString("vehicle_number");
                            String driverName = rs.getString("driver_name");
                            String partyName = rs.getString("party_name");
                            Timestamp arrivalTime = rs.getTimestamp("arrival_time");

                            // Set fields accordingly
                            // vehicleNumberComboBox already set by selection
                            driverNameField.setText(driverName != null ? driverName : "");
                            partyNameField.setText(partyName != null ? partyName : "");
                            if (arrivalTime != null) {
                                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                                timeInField.setText(sdf.format(arrivalTime));
                            } else {
                                timeInField.setText("");
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error loading vehicle details: " + ex.getMessage());
                }
            } else {
                driverNameField.setText("");
                partyNameField.setText("");
                timeInField.setText("");
            }
        });

        // Bottom panel for dispatch button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton dispatchButton = new JButton("Dispatch Selected");
        bottomPanel.add(dispatchButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button action listener
        dispatchButton.addActionListener(e -> {
            int selectedRow = dispatchTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a row to dispatch.");
                return;
            }
            String vehicleNumber = (String) vehicleNumberComboBox.getSelectedItem();
            if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a vehicle number.");
                return;
            }
            int selectedVehicleIndex = vehicleNumberComboBox.getSelectedIndex();
            if (selectedVehicleIndex < 0 || selectedVehicleIndex >= vehicleQueueIds.size()) {
                JOptionPane.showMessageDialog(this, "Please select a valid vehicle.");
                return;
            }
            int queueId = vehicleQueueIds.get(selectedVehicleIndex);

            int productionId = (int) tableModel.getValueAt(selectedRow, 0);
            boolean success = DispatchDAO.dispatchProduction(productionId, vehicleNumber);
            if (success) {
                // Update dispatch_queue status to 'Completed' for dispatched vehicle
                String updateSql = "UPDATE dispatch_queue SET status='Completed' WHERE id=?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, queueId);
                    ps.executeUpdate();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error updating dispatch queue status: " + ex.getMessage());
                }
                loadVehicleNumbers();

                Dashboard.refreshDashboard();
                JOptionPane.showMessageDialog(this, "Dispatch Successful!");
                vehicleNumberComboBox.setSelectedIndex(-1);
                partyNameField.setText("");
                billNumberField.setText("");
                driverNameField.setText("");
                timeInField.setText("");
                manualWeightField.setText("");
                systemWeightField.setText("");
                averageField.setText("");
                loadStock();
            } else {
                JOptionPane.showMessageDialog(this, "Dispatch Failed!");
            }
        });

        loadStock();
    }

    private void loadVehicleNumbers() {
        vehicleNumberComboBox.removeAllItems();
        vehicleQueueIds.clear();
        String sql = "SELECT id, vehicle_number FROM dispatch_queue WHERE status='Waiting' ORDER BY arrival_time ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String vehicleNumber = rs.getString("vehicle_number");
                vehicleQueueIds.add(id);
                vehicleNumberComboBox.addItem(vehicleNumber);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading vehicle numbers: " + ex.getMessage());
        }
        vehicleNumberComboBox.setSelectedIndex(-1);
    }

    private void loadStock() {
        tableModel.setRowCount(0);
        String sql = "SELECT p.id, p.party_name, p.bill_number, p.brand, p.thickness, p.colour, p.running_feet, p.weight " +
                "FROM production_history p " +
                "LEFT JOIN dispatch_history d ON p.id = d.production_id " +
                "WHERE d.production_id IS NULL " +
                "ORDER BY p.production_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("party_name"),
                        rs.getString("bill_number"),
                        rs.getString("brand"),
                        rs.getString("thickness"),
                        rs.getString("colour"),
                        rs.getDouble("running_feet"),
                        rs.getDouble("weight")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading stock: " + ex.getMessage());
        }
    }
}