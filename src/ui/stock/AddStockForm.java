package ui.stock;

import ui.Dashboard;
import model.Stock;
import dao.StockDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

// Custom button for dark backgrounds with white text and modern appearance (macOS Aqua-friendly)
class DarkButton extends JButton {
    public DarkButton(String text, Color bg) {
        super(text);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        putClientProperty("JButton.buttonType", "roundRect");
        this.bg = bg;
    }
    private final Color bg;
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
        super.paintComponent(g2);
        g2.dispose();
    }
}

public class AddStockForm extends JFrame {

    private JTextField dateField;
    private JTextField partyField;
    // Removed brandBox, thicknessBox, colourBox, billNumberField
    private JTextField vehicleNumberField;
    private JTable coilTable;
    private DefaultTableModel coilTableModel;
    private JLabel totalCoilsLabel;
    private JLabel totalTonnageLabel;
    private JLabel totalAmountLabel;
    private JLabel taxableValueLabel;
    private JLabel grandTotalLabel;

    public AddStockForm() {
        setTitle("Stock purchased");
        setSize(1250, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245,247,250));

        // Top details panel (simplified, single row)
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10,10,10,10),
            BorderFactory.createTitledBorder("Purchase Details")
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        detailsPanel.add(dateLabel, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dateField = new JTextField(10);
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        detailsPanel.add(dateField, gbc);
        gbc.gridx = 2; gbc.anchor = GridBagConstraints.EAST;
        JLabel partyLabel = new JLabel("Party Name:");
        partyLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        detailsPanel.add(partyLabel, gbc);
        gbc.gridx = 3; gbc.anchor = GridBagConstraints.WEST;
        partyField = new JTextField(12);
        partyField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsPanel.add(partyField, gbc);
        gbc.gridx = 4; gbc.anchor = GridBagConstraints.EAST;
        JLabel vehicleNumberLabel = new JLabel("Vehicle Number:");
        vehicleNumberLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        detailsPanel.add(vehicleNumberLabel, gbc);
        gbc.gridx = 5; gbc.anchor = GridBagConstraints.WEST;
        vehicleNumberField = new JTextField(12);
        vehicleNumberField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsPanel.add(vehicleNumberField, gbc);

        // Table for coil entries (new columns order)
        String[] columnNames = {
            "Coil No",
            "Thickness",
            "Colour",
            "Brand",
            "Coil Weight (Kg)",
            "Meters",
            "Rate (₹/Kg)",
            "Average",
            "Total Amount (₹)"
        };
        coilTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                // Coil No (0) is not editable; Thickness, Colour, Brand, Coil Weight, Meters, Rate are editable (1,2,3,4,5,6)
                return col >= 1 && col <= 6;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // Coil Weight, Meters, Rate, Average, Total Amount are Double; Coil No, Thickness, Colour, Brand are String
                if (columnIndex == 4 || columnIndex == 5 || columnIndex == 6 || columnIndex == 7 || columnIndex == 8)
                    return Double.class;
                return String.class;
            }
        };
        coilTable = new JTable(coilTableModel);
        coilTable.setFillsViewportHeight(true);
        // Modernize JTable appearance
        coilTable.setRowHeight(32);
        coilTable.getTableHeader().setPreferredSize(new Dimension(0,38));
        coilTable.setSelectionBackground(new Color(33,150,243));
        coilTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        coilTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        // Set preferred widths for new columns
        coilTable.getColumnModel().getColumn(0).setPreferredWidth(80);   // Coil No
        coilTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // Thickness
        coilTable.getColumnModel().getColumn(2).setPreferredWidth(100);  // Colour
        coilTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // Brand
        coilTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Coil Weight
        coilTable.getColumnModel().getColumn(5).setPreferredWidth(90);   // Meters
        coilTable.getColumnModel().getColumn(6).setPreferredWidth(90);   // Rate
        coilTable.getColumnModel().getColumn(7).setPreferredWidth(90);   // Average
        coilTable.getColumnModel().getColumn(8).setPreferredWidth(120);  // Total Amount

        // Set JComboBox editors for Thickness, Colour, Brand columns
        String[] thicknessOptions = {
            "1.50MM",
            "1.00MM",
            "0.90MM",
            "0.80MM",
            "0.60MM",
            "0.50MM",
            "0.45MM",
            "0.40MM",
            "0.35MM",
            "0.30MM",
            "0.25MM"
        };
        String[] colourOptions = {
            "B/R",
            "O/W",
            "M/G",
            "T/B",
            "Blue",
            "RAL7015",
            "RAL7024",
            "RAL2008",
            "BEIGE"
        };
        String[] brandOptions = {
            "JSW 150AZ",
            "TATA",
            "AM/NS",
            "JINDAL",
            "COLOURSHINE",
            "SEL TIGER",
            "JSW IND",
            "JSW PRAGATI"
        };
        JComboBox<String> thicknessCombo = new JComboBox<>(thicknessOptions);
        JComboBox<String> colourCombo = new JComboBox<>(colourOptions);
        JComboBox<String> brandCombo = new JComboBox<>(brandOptions);
        coilTable.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(thicknessCombo));
        coilTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(colourCombo));
        coilTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(brandCombo));

        JScrollPane tableScroll = new JScrollPane(coilTable);

        // Panel for add/remove buttons
        JPanel coilButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        coilButtonPanel.setBackground(new Color(245,247,250));
        JButton addCoilButton = new DarkButton("Add Coil", new Color(13,71,161));
        JButton removeCoilButton = new DarkButton("Remove Selected Coil", new Color(183,28,28));
        addCoilButton.setPreferredSize(new Dimension(180,40));
        removeCoilButton.setPreferredSize(new Dimension(260,40));
        coilButtonPanel.add(addCoilButton);
        coilButtonPanel.add(removeCoilButton);

        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryPanel.setBackground(new Color(245,247,250));
        totalCoilsLabel = new JLabel("Total Coils: 0");
        totalCoilsLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        totalTonnageLabel = new JLabel("Total Tonnage: 0.000 Ton");
        totalTonnageLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        totalAmountLabel = new JLabel("Total Amount: ₹0.00");
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        taxableValueLabel = new JLabel("Taxable Value (GST 18%): ₹0.00");
        taxableValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        grandTotalLabel = new JLabel("Grand Total: ₹0.00");
        grandTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        summaryPanel.add(totalCoilsLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(totalTonnageLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(totalAmountLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(taxableValueLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(grandTotalLabel);

        // Save button at the bottom
        JButton saveButton = new DarkButton("Save", new Color(27,94,32));
        saveButton.setPreferredSize(new Dimension(180,40));
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        savePanel.setBackground(new Color(245,247,250));
        savePanel.add(saveButton);

        // Main center panel holds table and coil buttons
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(new Color(245,247,250));
        centerPanel.add(tableScroll, BorderLayout.CENTER);
        centerPanel.add(coilButtonPanel, BorderLayout.NORTH);
        centerPanel.add(summaryPanel, BorderLayout.SOUTH);

        add(detailsPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(savePanel, BorderLayout.SOUTH);

        // Add Coil Button Action
        addCoilButton.addActionListener(e -> {
            // Coil No, Thickness, Colour, Brand, Coil Weight, Meters, Rate, Average, Total Amount
            coilTableModel.addRow(new Object[]{"COIL" + (coilTableModel.getRowCount() + 1), "", "", "", null, null, null, null, null});
            updateSummary();
        });

        // Remove Coil Button Action
        removeCoilButton.addActionListener(e -> {
            int sel = coilTable.getSelectedRow();
            if (sel != -1) {
                coilTableModel.removeRow(sel);
                updateSummary();
            }
        });

        // Listen for changes to Coil Weight, Rate, or Meters columns to recalculate Total Amount and Average
        coilTableModel.addTableModelListener(new TableModelListener() {
            public void tableChanged(TableModelEvent e) {
                if (e.getType() == TableModelEvent.UPDATE) {
                    int row = e.getFirstRow();
                    int col = e.getColumn();
                    // Coil Weight (4), Rate (6), Meters (5)
                    if (col == 4 || col == 6) {
                        recalculateAmount(row);
                        recalculateCoilAverage(row);
                        updateSummary();
                    } else if (col == 5) {
                        recalculateCoilAverage(row);
                        updateSummary();
                    }
                }
            }
        });

        // Save Button Action
        saveButton.addActionListener(e -> {
            try {
                String date = dateField.getText().trim();
                String party = partyField.getText().trim();
                String vehicleNumber = vehicleNumberField.getText().trim();

                int rows = coilTableModel.getRowCount();
                if (rows == 0) {
                    JOptionPane.showMessageDialog(this, "Please add at least one coil entry.");
                    return;
                }
                for (int i = 0; i < rows; i++) {
                    // Get attributes from each row
                    String coilNo = coilTableModel.getValueAt(i, 0) != null
                            ? coilTableModel.getValueAt(i, 0).toString().trim()
                            : "";
                    String thickness = coilTableModel.getValueAt(i, 1) != null ? coilTableModel.getValueAt(i, 1).toString() : "";
                    String colour = coilTableModel.getValueAt(i, 2) != null ? coilTableModel.getValueAt(i, 2).toString() : "";
                    String brand = coilTableModel.getValueAt(i, 3) != null ? coilTableModel.getValueAt(i, 3).toString() : "";
                    Double weight = null, meters = null, rate = null, average = null, totalAmount = null;
                    Object weightObj = coilTableModel.getValueAt(i, 4);
                    Object metersObj = coilTableModel.getValueAt(i, 5);
                    Object rateObj = coilTableModel.getValueAt(i, 6);
                    Object averageObj = coilTableModel.getValueAt(i, 7);
                    Object totalAmountObj = coilTableModel.getValueAt(i, 8);
                    if (weightObj instanceof Double) weight = (Double)weightObj;
                    else if (weightObj instanceof Number) weight = ((Number)weightObj).doubleValue();
                    else if (weightObj != null && !weightObj.toString().isEmpty()) weight = Double.parseDouble(weightObj.toString());
                    if (metersObj instanceof Double) meters = (Double)metersObj;
                    else if (metersObj instanceof Number) meters = ((Number)metersObj).doubleValue();
                    else if (metersObj != null && !metersObj.toString().isEmpty()) meters = Double.parseDouble(metersObj.toString());
                    if (rateObj instanceof Double) rate = (Double)rateObj;
                    else if (rateObj instanceof Number) rate = ((Number)rateObj).doubleValue();
                    else if (rateObj != null && !rateObj.toString().isEmpty()) rate = Double.parseDouble(rateObj.toString());
                    if (averageObj instanceof Double) average = (Double)averageObj;
                    else if (averageObj instanceof Number) average = ((Number)averageObj).doubleValue();
                    else if (averageObj != null && !averageObj.toString().isEmpty()) average = Double.parseDouble(averageObj.toString());
                    if (totalAmountObj instanceof Double) totalAmount = (Double)totalAmountObj;
                    else if (totalAmountObj instanceof Number) totalAmount = ((Number)totalAmountObj).doubleValue();
                    else if (totalAmountObj != null && !totalAmountObj.toString().isEmpty()) totalAmount = Double.parseDouble(totalAmountObj.toString());

                    if (rate == null || rate <= 0) {
                        JOptionPane.showMessageDialog(this,
                                "Please enter a valid Purchase Rate for every coil.");
                        return;
                    }

                    Stock stock = new Stock(
                        party,
                        brand,
                        thickness,
                        colour,
                        weight != null ? weight : 0.0,
                        date,
                        coilNo,
                        meters != null ? meters : 0.0,
                        average != null ? average : 0.0,
                        vehicleNumber,
                        rate != null ? rate : 0.0,
                        totalAmount != null ? totalAmount : 0.0
                    );
                    StockDAO.insertStock(stock);
                }
                Dashboard.refreshDashboard();
                JOptionPane.showMessageDialog(this, "Stock Added Successfully!");
                // Clear form
                partyField.setText("");
                vehicleNumberField.setText("");
                coilTableModel.setRowCount(0);
                updateSummary();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid details.");
            }
        });
    }

    private void recalculateCoilAverage(int row) {
        try {
            // Coil Weight: col 4, Meters: col 5, Average: col 7
            Object weightObj = coilTableModel.getValueAt(row, 4);
            Object meterObj = coilTableModel.getValueAt(row, 5);
            if (weightObj == null || meterObj == null) {
                coilTableModel.setValueAt(null, row, 7);
                return;
            }
            double weight = 0.0, meter = 0.0;
            if (weightObj instanceof Number) weight = ((Number)weightObj).doubleValue();
            else weight = Double.parseDouble(weightObj.toString());
            if (meterObj instanceof Number) meter = ((Number)meterObj).doubleValue();
            else meter = Double.parseDouble(meterObj.toString());
            if (meter == 0) {
                coilTableModel.setValueAt(null, row, 7);
                return;
            }
            double coilAvg = (weight / meter) * 0.305;
            coilTableModel.setValueAt(Math.round(coilAvg * 1000.0) / 1000.0, row, 7);
        } catch (Exception ex) {
            coilTableModel.setValueAt(null, row, 7);
        }
    }

    /**
     * Calculate Total Amount = Coil Weight × Rate, rounded to 2 decimals, and store in col 8.
     */
    private void recalculateAmount(int row) {
        try {
            Object weightObj = coilTableModel.getValueAt(row, 4);
            Object rateObj = coilTableModel.getValueAt(row, 6);
            if (weightObj == null || rateObj == null) {
                coilTableModel.setValueAt(null, row, 8);
                return;
            }
            double weight = 0.0, rate = 0.0;
            if (weightObj instanceof Number) weight = ((Number)weightObj).doubleValue();
            else weight = Double.parseDouble(weightObj.toString());
            if (rateObj instanceof Number) rate = ((Number)rateObj).doubleValue();
            else rate = Double.parseDouble(rateObj.toString());
            double totalAmount = weight * rate;
            coilTableModel.setValueAt(Math.round(totalAmount * 100.0) / 100.0, row, 8);
        } catch (Exception ex) {
            coilTableModel.setValueAt(null, row, 8);
        }
    }

    private void updateSummary() {
        int rows = coilTableModel.getRowCount();
        double sumWeight = 0.0;
        double sumAmount = 0.0;
        for (int i = 0; i < rows; i++) {
            Object weightObj = coilTableModel.getValueAt(i, 4);
            if (weightObj instanceof Number) {
                sumWeight += ((Number)weightObj).doubleValue();
            } else if (weightObj != null && !weightObj.toString().isEmpty()) {
                try {
                    sumWeight += Double.parseDouble(weightObj.toString());
                } catch (Exception ex) {}
            }
            Object amountObj = coilTableModel.getValueAt(i, 8);
            if (amountObj instanceof Number) {
                sumAmount += ((Number)amountObj).doubleValue();
            } else if (amountObj != null && !amountObj.toString().isEmpty()) {
                try {
                    sumAmount += Double.parseDouble(amountObj.toString());
                } catch (Exception ex) {}
            }
        }
        totalCoilsLabel.setText("Total Coils: " + rows);
        totalTonnageLabel.setText(String.format("Total Tonnage: %.3f Ton", sumWeight / 1000.0));
        totalAmountLabel.setText(String.format("Total Amount: ₹%.2f", sumAmount));
        double gst = sumAmount * 18.0 / 100.0;
        taxableValueLabel.setText(String.format("Taxable Value (GST 18%%): ₹%.2f", gst));
        grandTotalLabel.setText(String.format("Grand Total: ₹%.2f", sumAmount + gst));
    }
}