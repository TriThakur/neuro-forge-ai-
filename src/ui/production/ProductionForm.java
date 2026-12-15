package ui.production;

import ui.Dashboard;
import dao.ProductionDAO;
import dao.StockDAO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ProductionForm extends JFrame {

    public ProductionForm() {
        setTitle("Production Entry");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        // Order Details panel with titled border
        JPanel orderDetailsPanel = new JPanel();
        orderDetailsPanel.setBackground(Color.WHITE);
        orderDetailsPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Order Details", TitledBorder.LEFT, TitledBorder.TOP));
        orderDetailsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField partyNameField = new JTextField(20);
        JTextField billNumberField = new JTextField(20);
        billNumberField.setEditable(false);
        billNumberField.setText(ProductionDAO.generateNextProductionNumber());
        JTextField productionDateField = new JTextField(20);
        productionDateField.setEditable(false);
        productionDateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        JSpinner dispatchDueDateField = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dueDateEditor = new JSpinner.DateEditor(dispatchDueDateField, "dd-MM-yyyy");
        dispatchDueDateField.setEditor(dueDateEditor);
        JTextField rateField = new JTextField(20);
        // Updated brand, thickness, colour combos
        JComboBox<String> brandCombo = new JComboBox<>(new String[]{
                "JSW 150AZ", "TATA", "AM/NS", "JINDAL", "COLOURSHINE", "SEL TIGER", "JSW IND", "JSW PRAGATI"
        });
        JComboBox<String> thicknessCombo = new JComboBox<>(new String[]{
                "1.50", "1.00", "0.90", "0.80", "0.60", "0.50", "0.45", "0.40", "0.35", "0.30", "0.25"
        });
        JComboBox<String> colourCombo = new JComboBox<>(new String[]{
                "B/R", "O/W", "M/G", "T/B", "RAL7015", "RAL7024", "RAL2008", "Blue", "BGI", "BEIGE"
        });

        // --- Row 1 ---
        gbc.gridy = 0;
        gbc.gridx = 0;
        orderDetailsPanel.add(new JLabel("Party Name:"), gbc);
        gbc.gridx = 1;
        orderDetailsPanel.add(partyNameField, gbc);

        gbc.gridx = 2;
        orderDetailsPanel.add(new JLabel("Production Number:"), gbc);
        gbc.gridx = 3;
        orderDetailsPanel.add(billNumberField, gbc);

        gbc.gridx = 4;
        orderDetailsPanel.add(new JLabel("Date:"), gbc);
        gbc.gridx = 5;
        orderDetailsPanel.add(productionDateField, gbc);

        // --- Row 1.5: Dispatch Due Date ---
        gbc.gridx = 6;
        orderDetailsPanel.add(new JLabel("Dispatch Due Date:"), gbc);
        gbc.gridx = 7;
        orderDetailsPanel.add(dispatchDueDateField, gbc);

        // --- Row 2 ---
        gbc.gridy = 1;
        gbc.gridx = 0;
        orderDetailsPanel.add(new JLabel("Brand:"), gbc);
        gbc.gridx = 1;
        orderDetailsPanel.add(brandCombo, gbc);

        gbc.gridx = 2;
        orderDetailsPanel.add(new JLabel("Thickness:"), gbc);
        gbc.gridx = 3;
        orderDetailsPanel.add(thicknessCombo, gbc);

        gbc.gridx = 4;
        orderDetailsPanel.add(new JLabel("Colour:"), gbc);
        gbc.gridx = 5;
        orderDetailsPanel.add(colourCombo, gbc);

        gbc.gridx = 6;
        orderDetailsPanel.add(new JLabel("Rate:"), gbc);
        // Set up rateField usability and alignment before adding
        rateField.setColumns(6);
        rateField.setPreferredSize(new Dimension(80, rateField.getPreferredSize().height));
        rateField.setHorizontalAlignment(JTextField.RIGHT);
        gbc.gridx = 7;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        orderDetailsPanel.add(rateField, gbc);
        gbc.weightx = 0;

        add(orderDetailsPanel, BorderLayout.NORTH);

        // Size Details panel with titled border
        JPanel sizeDetailsPanel = new JPanel(new BorderLayout(5,5));
        sizeDetailsPanel.setBackground(Color.WHITE);
        sizeDetailsPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Size Details", TitledBorder.LEFT, TitledBorder.TOP));

        String[] columnNames = {"Size (ft)", "Pieces", "Running Feet", "Approx Weight", "Approx Value (₹)", "Taxable Value (₹)"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames,0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only Size (ft) and Pieces editable, others are calculated
                return column == 0 || column == 1;
            }
        };
        JTable sizeTable = new JTable(tableModel);
        sizeTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        sizeTable.setFillsViewportHeight(true);
        sizeTable.setRowHeight(30);
        sizeTable.getTableHeader().setPreferredSize(new Dimension(0,35));
        sizeTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Running Feet
        sizeTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Approx Weight
        sizeTable.getColumnModel().getColumn(4).setPreferredWidth(140); // Approx Value (₹)
        sizeTable.getColumnModel().getColumn(5).setPreferredWidth(140); // Taxable Value (₹)

        // Custom renderers for calculated columns
        // Column 2: Running Feet
        sizeTable.getColumnModel().getColumn(2).setCellRenderer(new TableCellRenderer() {
            private final JLabel label = new JLabel();
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Object sizeObj = table.getValueAt(row, 0);
                Object piecesObj = table.getValueAt(row, 1);
                String thickness = (String) thicknessCombo.getSelectedItem();
                java.util.Map<String, Double> averageMap = new java.util.HashMap<>();
                averageMap.put("1.50", 4.35);
                averageMap.put("1.00", 2.90);
                averageMap.put("0.90", 2.8);
                averageMap.put("0.80", 2.2);
                averageMap.put("0.60", 1.57);
                averageMap.put("0.50", 1.4);
                averageMap.put("0.45", 1.25);
                averageMap.put("0.40", 1.1);
                averageMap.put("0.35", 0.79);
                averageMap.put("0.30", 0.68);
                averageMap.put("0.25", 0.55);
                double runningFeet = 0;
                if (sizeObj != null && piecesObj != null) {
                    try {
                        double size = Double.parseDouble(sizeObj.toString().trim());
                        int pieces = Integer.parseInt(piecesObj.toString().trim());
                        runningFeet = size * pieces;
                    } catch (NumberFormatException ignored) {}
                }
                label.setText(String.format("%.2f", runningFeet));
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                } else {
                    label.setBackground(table.getBackground());
                    label.setForeground(table.getForeground());
                }
                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                return label;
            }
        });
        // Column 3: Approx Weight (move existing renderer here)
        sizeTable.getColumnModel().getColumn(3).setCellRenderer(new TableCellRenderer() {
            private final JLabel label = new JLabel();
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Object sizeObj = table.getValueAt(row, 0);
                Object piecesObj = table.getValueAt(row, 1);
                String thickness = (String) thicknessCombo.getSelectedItem();
                java.util.Map<String, Double> averageMap = new java.util.HashMap<>();
                averageMap.put("1.50", 4.35);
                averageMap.put("1.00", 2.90);
                averageMap.put("0.90", 2.8);
                averageMap.put("0.80", 2.2);
                averageMap.put("0.60", 1.57);
                averageMap.put("0.50", 1.4);
                averageMap.put("0.45", 1.25);
                averageMap.put("0.40", 1.1);
                averageMap.put("0.35", 0.79);
                averageMap.put("0.30", 0.68);
                averageMap.put("0.25", 0.55);
                double average = 0;
                if (thickness != null && averageMap.containsKey(thickness)) {
                    average = averageMap.get(thickness);
                }
                double approxWeight = 0;
                if (sizeObj != null && piecesObj != null) {
                    try {
                        double size = Double.parseDouble(sizeObj.toString().trim());
                        int pieces = Integer.parseInt(piecesObj.toString().trim());
                        double runningFeet = size * pieces;
                        approxWeight = runningFeet * average;
                    } catch (NumberFormatException ignored) {}
                }
                label.setText(String.format("%.2f", approxWeight));
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                } else {
                    label.setBackground(table.getBackground());
                    label.setForeground(table.getForeground());
                }
                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                return label;
            }
        });
        // Column 4: Approx Value (₹)
        sizeTable.getColumnModel().getColumn(4).setCellRenderer(new TableCellRenderer() {
            private final JLabel label = new JLabel();
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Object sizeObj = table.getValueAt(row, 0);
                Object piecesObj = table.getValueAt(row, 1);
                String thickness = (String) thicknessCombo.getSelectedItem();
                java.util.Map<String, Double> averageMap = new java.util.HashMap<>();
                averageMap.put("1.50", 4.35);
                averageMap.put("1.00", 2.90);
                averageMap.put("0.90", 2.8);
                averageMap.put("0.80", 2.2);
                averageMap.put("0.60", 1.57);
                averageMap.put("0.50", 1.4);
                averageMap.put("0.45", 1.25);
                averageMap.put("0.40", 1.1);
                averageMap.put("0.35", 0.79);
                averageMap.put("0.30", 0.68);
                averageMap.put("0.25", 0.55);
                double average = 0;
                if (thickness != null && averageMap.containsKey(thickness)) {
                    average = averageMap.get(thickness);
                }
                double approxWeight = 0;
                if (sizeObj != null && piecesObj != null) {
                    try {
                        double size = Double.parseDouble(sizeObj.toString().trim());
                        int pieces = Integer.parseInt(piecesObj.toString().trim());
                        double runningFeet = size * pieces;
                        approxWeight = runningFeet * average;
                    } catch (NumberFormatException ignored) {}
                }
                double rate = 0;
                try {
                    String rateText = rateField.getText().trim();
                    if (!rateText.isEmpty())
                        rate = Double.parseDouble(rateText);
                } catch (NumberFormatException ex) {
                    rate = 0;
                }
                double approxValue = approxWeight * rate;
                label.setText(String.format("%.2f", approxValue));
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                } else {
                    label.setBackground(table.getBackground());
                    label.setForeground(table.getForeground());
                }
                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                return label;
            }
        });
        // Column 5: Taxable Value (₹)
        sizeTable.getColumnModel().getColumn(5).setCellRenderer(new TableCellRenderer() {
            private final JLabel label = new JLabel();
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Object sizeObj = table.getValueAt(row, 0);
                Object piecesObj = table.getValueAt(row, 1);
                String thickness = (String) thicknessCombo.getSelectedItem();
                java.util.Map<String, Double> averageMap = new java.util.HashMap<>();
                averageMap.put("1.50", 4.35);
                averageMap.put("1.00", 2.90);
                averageMap.put("0.90", 2.8);
                averageMap.put("0.80", 2.2);
                averageMap.put("0.60", 1.57);
                averageMap.put("0.50", 1.4);
                averageMap.put("0.45", 1.25);
                averageMap.put("0.40", 1.1);
                averageMap.put("0.35", 0.79);
                averageMap.put("0.30", 0.68);
                averageMap.put("0.25", 0.55);
                double average = 0;
                if (thickness != null && averageMap.containsKey(thickness)) {
                    average = averageMap.get(thickness);
                }
                double approxWeight = 0;
                if (sizeObj != null && piecesObj != null) {
                    try {
                        double size = Double.parseDouble(sizeObj.toString().trim());
                        int pieces = Integer.parseInt(piecesObj.toString().trim());
                        double runningFeet = size * pieces;
                        approxWeight = runningFeet * average;
                    } catch (NumberFormatException ignored) {}
                }
                double rate = 0;
                try {
                    String rateText = rateField.getText().trim();
                    if (!rateText.isEmpty())
                        rate = Double.parseDouble(rateText);
                } catch (NumberFormatException ex) {
                    rate = 0;
                }
                double approxValue = approxWeight * rate;
                double taxableValue = approxValue * 18.0 / 100.0;
                label.setText(String.format("%.2f", taxableValue));
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                } else {
                    label.setBackground(table.getBackground());
                    label.setForeground(table.getForeground());
                }
                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                return label;
            }
        });

        // Initialize with one empty row
        tableModel.addRow(new Object[]{"", "", "", "", "", ""});

        JScrollPane tableScrollPane = new JScrollPane(sizeTable);
        sizeDetailsPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Buttons panel below table
        JPanel sizeButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton addSizeButton = new JButton("+ Add Size");
        JButton removeSelectedButton = new JButton("Remove Selected");
        sizeButtonsPanel.add(addSizeButton);
        sizeButtonsPanel.add(removeSelectedButton);
        sizeDetailsPanel.add(sizeButtonsPanel, BorderLayout.SOUTH);

        // Modern button styles
        Color primary = Color.WHITE;
        Color danger = Color.WHITE;
        Color success = new Color(46,125,50);
        addSizeButton.setBackground(primary);
        addSizeButton.setForeground(Color.BLUE);
        addSizeButton.setFocusPainted(false);
        addSizeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        removeSelectedButton.setBackground(danger);
        removeSelectedButton.setForeground(Color.BLUE);
        removeSelectedButton.setFocusPainted(false);
        removeSelectedButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        add(sizeDetailsPanel, BorderLayout.CENTER);

        // Bottom panel with total labels and save button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(new Color(245,247,250));
        JPanel labelsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        labelsPanel.setBackground(new Color(245,247,250));
        JLabel totalFeetLabel = new JLabel("Total Running Feet: 0");
        totalFeetLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JLabel estWeightLabel = new JLabel("Estimated Weight: 0 Kg");
        estWeightLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        // New labels for pricing summary
        JLabel totalApproxValueLabel = new JLabel("Approx Value: ₹0.00");
        totalApproxValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JLabel totalTaxableValueLabel = new JLabel("Taxable Value: ₹0.00");
        totalTaxableValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JLabel grandTotalLabel = new JLabel("Grand Total: ₹0.00");
        grandTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        labelsPanel.add(totalFeetLabel);
        labelsPanel.add(estWeightLabel);
        labelsPanel.add(totalApproxValueLabel);
        labelsPanel.add(totalTaxableValueLabel);
        labelsPanel.add(grandTotalLabel);
        // Add current time label
        JLabel currentTimeLabel = new JLabel();
        currentTimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        currentTimeLabel.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        labelsPanel.add(currentTimeLabel);
        // Timer to update current time every second
        new javax.swing.Timer(1000, evt -> {
            currentTimeLabel.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        }).start();
        bottomPanel.add(labelsPanel);

        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        savePanel.setBackground(new Color(245,247,250));
        JButton saveButton = new JButton("Save Production");
        saveButton.setBackground(success);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        savePanel.add(saveButton);
        bottomPanel.add(savePanel);

        add(bottomPanel, BorderLayout.SOUTH);

        // Map for average weights per thickness
        java.util.Map<String, Double> averageMap = new java.util.HashMap<>();
        averageMap.put("1.50", 4.35);
        averageMap.put("1.00", 2.90);
        averageMap.put("0.90", 2.8);
        averageMap.put("0.80", 2.2);
        averageMap.put("0.60", 1.57);
        averageMap.put("0.50", 1.4);
        averageMap.put("0.45", 1.25);
        averageMap.put("0.40", 1.1);
        averageMap.put("0.35", 0.79);
        averageMap.put("0.30", 0.68);
        averageMap.put("0.25", 0.55);

        // Calculation logic adapted for table
        Runnable calculateTotals = () -> {
            double totalFeet = 0;
            double totalWeight = 0;
            double totalApproxValue = 0;
            double totalTaxableValue = 0;
            String thickness = (String) thicknessCombo.getSelectedItem();
            double average = 0;
            double rate = 0;
            try {
                if (!rateField.getText().trim().isEmpty()) {
                    rate = Double.parseDouble(rateField.getText().trim());
                }
            } catch (NumberFormatException ignored) {
                rate = 0;
            }
            if (thickness != null && averageMap.containsKey(thickness)) {
                average = averageMap.get(thickness);
            }
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Object sizeObj = tableModel.getValueAt(i, 0);
                Object piecesObj = tableModel.getValueAt(i, 1);
                if (sizeObj != null && piecesObj != null) {
                    String sizeText = sizeObj.toString().trim();
                    String piecesText = piecesObj.toString().trim();
                    if (!sizeText.isEmpty() && !piecesText.isEmpty()) {
                        try {
                            double size = Double.parseDouble(sizeText);
                            int pieces = Integer.parseInt(piecesText);
                            double runningFeet = size * pieces;
                            double approxWeight = runningFeet * average;
                            totalFeet += runningFeet;
                            totalWeight += approxWeight;
                            // --- New pricing summary calculations ---
                            double approxValue = approxWeight * rate;
                            double taxableValue = approxValue * 0.18;
                            totalApproxValue += approxValue;
                            totalTaxableValue += taxableValue;
                            // ----------------------------------------
                        } catch (NumberFormatException ex) {
                            // Ignore invalid rows
                        }
                    }
                }
            }
            totalFeetLabel.setText("Total Running Feet: " + ((int) totalFeet));
            estWeightLabel.setText(String.format("Estimated Weight: %.2f Kg", totalWeight));
            // Update new pricing summary labels
            totalApproxValueLabel.setText(String.format("Approx Value: ₹%.2f", totalApproxValue));
            totalTaxableValueLabel.setText(String.format("Taxable Value: ₹%.2f", totalTaxableValue));
            grandTotalLabel.setText(String.format("Grand Total: ₹%.2f", totalApproxValue + totalTaxableValue));
        };

        // Call calculateTotals once after adding initial empty row
        calculateTotals.run();

        // Add listeners to update calculations when table changes
        tableModel.addTableModelListener(new TableModelListener() {
            public void tableChanged(TableModelEvent e) {
                if (e.getType() == TableModelEvent.UPDATE && (e.getColumn() == 0 || e.getColumn() == 1)) {
                    SwingUtilities.invokeLater(calculateTotals);
                }
            }
        });

        // Add Size button action
        addSizeButton.addActionListener(e -> {
            tableModel.addRow(new Object[]{"", "", "", "", "", ""});
            calculateTotals.run();
        });

        // Remove Selected button action
        removeSelectedButton.addActionListener(e -> {
            int selectedRow = sizeTable.getSelectedRow();
            if (selectedRow >= 0) {
                tableModel.removeRow(selectedRow);
                calculateTotals.run();
            }
        });

        // Update calculation when thickness changes
        thicknessCombo.addActionListener(e -> {
            calculateTotals.run();
            sizeTable.repaint(); // repaint to update rendered calculated columns
        });

        rateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                calculateTotals.run();
                sizeTable.repaint();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                calculateTotals.run();
                sizeTable.repaint();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                calculateTotals.run();
                sizeTable.repaint();
            }
        });

        // Save button action (unchanged logic except feet and weight source)
        saveButton.addActionListener(e -> {
            try {
                String partyName = partyNameField.getText().trim();
                String billNumber = billNumberField.getText().trim();
                String productionDate = productionDateField.getText().trim();
                String dispatchDueDate = new java.text.SimpleDateFormat("dd-MM-yyyy").format((java.util.Date) dispatchDueDateField.getValue());
                String brand = (String) brandCombo.getSelectedItem();
                String thicknessKey = ((String) thicknessCombo.getSelectedItem()).trim();
                String thickness = thicknessKey + "MM";
                String colour = (String) colourCombo.getSelectedItem();
                String rateVal = rateField.getText().trim();
                double rate = Double.parseDouble(rateVal);

                // Validation for all mandatory fields
                if (partyName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Party Name.");
                    partyNameField.requestFocus();
                    return;
                }
                if (billNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Production Number is missing.");
                    billNumberField.requestFocus();
                    return;
                }
                if (productionDate.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Production Date is missing.");
                    productionDateField.requestFocus();
                    return;
                }
                if (dispatchDueDate.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Dispatch Due Date.");
                    dispatchDueDateField.requestFocus();
                    return;
                }
                if (brand == null || brand.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select Brand.");
                    brandCombo.requestFocus();
                    return;
                }
                if (thicknessKey == null || thicknessKey.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select Thickness.");
                    thicknessCombo.requestFocus();
                    return;
                }
                if (colour == null || colour.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select Colour.");
                    colourCombo.requestFocus();
                    return;
                }
                if (rateVal.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Rate.");
                    rateField.requestFocus();
                    return;
                }

                // Validate at least one valid Size/Pieces row
                boolean hasValidRow = false;
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    Object sizeObj = tableModel.getValueAt(i, 0);
                    Object piecesObj = tableModel.getValueAt(i, 1);
                    String sizeText = sizeObj != null ? sizeObj.toString().trim() : "";
                    String piecesText = piecesObj != null ? piecesObj.toString().trim() : "";
                    if (!sizeText.isEmpty() && !piecesText.isEmpty()) {
                        try {
                            Double.parseDouble(sizeText);
                            Integer.parseInt(piecesText);
                            hasValidRow = true;
                            break;
                        } catch (NumberFormatException ignored) {}
                    }
                }
                if (!hasValidRow) {
                    JOptionPane.showMessageDialog(this, "Please add at least one valid Size and Pieces entry.");
                    return;
                }

                double totalFeet = 0;
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    Object sizeObj = tableModel.getValueAt(i, 0);
                    Object piecesObj = tableModel.getValueAt(i, 1);
                    if (sizeObj != null && piecesObj != null) {
                        String sizeText = sizeObj.toString().trim();
                        String piecesText = piecesObj.toString().trim();
                        if (!sizeText.isEmpty() && !piecesText.isEmpty()) {
                            double size = Double.parseDouble(sizeText);
                            int qty = Integer.parseInt(piecesText);
                            totalFeet += size * qty;
                        }
                    }
                }

                double average = averageMap.getOrDefault(thicknessKey, 0.0);
                double weight = totalFeet * average;

                // Stock check
                double availableWeight = StockDAO.getAvailableCoilWeight(brand, thickness, colour);
                double remainingWeight = availableWeight - weight;
                if (availableWeight <= 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "No stock available for the selected\nBrand: " + brand +
                                    "\nThickness: " + thickness +
                                    "\nColour: " + colour,
                            "No Stock",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
                if (remainingWeight < 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            String.format(
                                    "Insufficient Coil Stock!\n\nBrand            : %s\nThickness        : %s\nColour           : %s\n\nAvailable Balance : %.2f Kg\nRequired Weight  : %.2f Kg\nRemaining After Production : %.2f Kg\nShortage         : %.2f Kg\n\nPlease add stock before creating this production order.",
                                    brand,
                                    thickness,
                                    colour,
                                    availableWeight,
                                    weight,
                                    remainingWeight,
                                    Math.abs(remainingWeight)
                            ),
                            "Stock Warning",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                java.util.List<String> sizes = new java.util.ArrayList<>();
                java.util.List<Integer> piecesList = new java.util.ArrayList<>();
                java.util.List<Double> feetList = new java.util.ArrayList<>();
                java.util.List<Double> weightList = new java.util.ArrayList<>();
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    Object sizeObj = tableModel.getValueAt(i, 0);
                    Object piecesObj = tableModel.getValueAt(i, 1);
                    String sizeText = sizeObj != null ? sizeObj.toString().trim() : "";
                    String piecesText = piecesObj != null ? piecesObj.toString().trim() : "";
                    if (!sizeText.isEmpty() && !piecesText.isEmpty()) {
                        try {
                            double size = Double.parseDouble(sizeText);
                            int pieces = Integer.parseInt(piecesText);
                            sizes.add(sizeText);
                            piecesList.add(pieces);
                            double runningFeet = size * pieces;
                            double approxWeight = runningFeet * average;
                            feetList.add(runningFeet);
                            weightList.add(approxWeight);
                        } catch (NumberFormatException ex) {
                            // skip invalid row
                        }
                    }
                }

                java.sql.Date dueDate = new java.sql.Date(((java.util.Date) dispatchDueDateField.getValue()).getTime());
                boolean saved = ProductionDAO.insertProduction(
                        partyName,
                        billNumber,
                        dueDate,
                        brand,
                        thickness,
                        colour,
                        totalFeet,
                        weight,
                        rate,
                        sizes,
                        piecesList,
                        feetList,
                        weightList
                );

                if (saved) {
                    Dashboard.refreshDashboard();
                    JOptionPane.showMessageDialog(this,
                            "Production added to Production Queue successfully!\nRunning Feet: " +
                                    String.format("%.2f", totalFeet) +
                                    "\nWeight: " + String.format("%.2f", weight) + " Kg");

                    partyNameField.setText("");
                    // Regenerate production number and date
                    billNumberField.setText(ProductionDAO.generateNextProductionNumber());
                    productionDateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    dispatchDueDateField.setValue(new java.util.Date());
                    brandCombo.setSelectedIndex(0);
                    thicknessCombo.setSelectedIndex(0);
                    colourCombo.setSelectedIndex(0);
                    rateField.setText("");

                    while (tableModel.getRowCount() > 0) {
                        tableModel.removeRow(0);
                    }
                    tableModel.addRow(new Object[]{"", "", "", "", "", ""});
                    calculateTotals.run();

                    totalFeetLabel.setText("Total Running Feet: 0");
                    estWeightLabel.setText("Estimated Weight: 0 Kg");
                    // Reset new pricing summary labels
                    totalApproxValueLabel.setText("Approx Value: ₹0.00");
                    totalTaxableValueLabel.setText("Taxable Value: ₹0.00");
                    grandTotalLabel.setText("Grand Total: ₹0.00");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to save production to queue. Check the console for SQL errors.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error saving production: " + ex.getMessage());
            }
        });

        // Ensure rateField is editable (fixes not being usable)
        SwingUtilities.invokeLater(() -> rateField.setEditable(true));
    }
}