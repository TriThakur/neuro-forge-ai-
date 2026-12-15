package ui.stock;

import config.DatabaseConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ViewStock extends JFrame {

    private JTable sealedTable;
    private DefaultTableModel sealedModel;

    private JTable looseTable;
    private DefaultTableModel looseModel;

    private JTextField partyNameSearchField;
    private JComboBox<String> brandComboBox;
    private JComboBox<String> thicknessComboBox;
    private JComboBox<String> colourComboBox;
    private JButton refreshButton;

    private JLabel totalCoilsLabel;
    private JLabel totalSealedCoilsLabel;
    private JLabel totalSealedTonnageLabel;
    private JLabel totalTonnageLabel;

    // Helper class to track row type and expansion state
    private static class RowMeta {
        boolean isParent;
        boolean expanded;
        String thickness;
        String brand;
        String colour;
        RowMeta(boolean isParent, boolean expanded, String thickness, String brand, String colour) {
            this.isParent = isParent;
            this.expanded = expanded;
            this.thickness = thickness;
            this.brand = brand;
            this.colour = colour;
        }
    }
    // These lists keep track of row metadata for each table
    private final List<RowMeta> sealedRowMetaList = new ArrayList<>();
    private final List<RowMeta> looseRowMetaList = new ArrayList<>();

    /**
     * Loads stock data from the database, applying filters and classifying into Sealed or Loose.
     * Grouped rows are expandable/collapsible.
     */
    private void loadStockWithFilters() {
        sealedModel.setRowCount(0);
        looseModel.setRowCount(0);
        sealedRowMetaList.clear();
        looseRowMetaList.clear();

        int totalCoils = 0;
        int totalSealedCoils = 0;
        double totalSealedWeight = 0.0;
        double totalTonnage = 0.0;

        String partyNameFilter = partyNameSearchField.getText().trim();
        String brandFilter = (String) brandComboBox.getSelectedItem();
        String thicknessFilter = (String) thicknessComboBox.getSelectedItem();
        String colourFilter = (String) colourComboBox.getSelectedItem();

        try {
            Connection con = DatabaseConnection.getConnection();
            // Only include coils that are still in stock (balance_weight > 0)
            StringBuilder sqlBuilder = new StringBuilder(
                    "SELECT thickness, brand, colour, COUNT(*) AS available_coils, " +
                    "SUM(balance_weight) AS total_balance_weight, " +
                    "SUM(original_weight) AS total_original_weight, " +
                    "GROUP_CONCAT(DISTINCT DATE_FORMAT(date, '%Y-%m-%d') ORDER BY date SEPARATOR ', ') AS entry_dates " +
                    "FROM stock WHERE 1=1 AND balance_weight > 0");

            if (!partyNameFilter.isEmpty()) {
                sqlBuilder.append(" AND party_name LIKE ?");
            }
            if (brandFilter != null && !brandFilter.equals("All")) {
                sqlBuilder.append(" AND brand = ?");
            }
            if (thicknessFilter != null && !thicknessFilter.equals("All")) {
                sqlBuilder.append(" AND thickness = ?");
            }
            if (colourFilter != null && !colourFilter.equals("All")) {
                sqlBuilder.append(" AND colour = ?");
            }

            sqlBuilder.append(" GROUP BY thickness, brand, colour ORDER BY thickness, brand, colour");

            PreparedStatement ps = con.prepareStatement(sqlBuilder.toString());

            int paramIndex = 1;
            if (!partyNameFilter.isEmpty()) {
                ps.setString(paramIndex++, "%" + partyNameFilter + "%");
            }
            if (brandFilter != null && !brandFilter.equals("All")) {
                ps.setString(paramIndex++, brandFilter);
            }
            if (thicknessFilter != null && !thicknessFilter.equals("All")) {
                ps.setString(paramIndex++, thicknessFilter);
            }
            if (colourFilter != null && !colourFilter.equals("All")) {
                ps.setString(paramIndex++, colourFilter);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String thickness = rs.getString("thickness");
                String brand = rs.getString("brand");
                String colour = rs.getString("colour");
                int availableCoils = rs.getInt("available_coils");
                double totalBalance = rs.getDouble("total_balance_weight");
                double totalOriginal = rs.getDouble("total_original_weight");
                String entryDates = rs.getString("entry_dates");

                Object[] row = new Object[]{
                        "\u25B6 " + thickness, // ▶
                        brand,
                        colour,
                        availableCoils,
                        String.format("%.2f", totalBalance),
                        entryDates
                };

                totalCoils += availableCoils;
                totalTonnage += totalBalance;

                if (Math.abs(totalOriginal - totalBalance) < 0.0001) {
                    // Sealed Coil
                    sealedModel.addRow(row);
                    sealedRowMetaList.add(new RowMeta(true, false, thickness, brand, colour));
                    totalSealedCoils += availableCoils;
                    totalSealedWeight += totalBalance;
                } else if (totalBalance > 0 && totalBalance < totalOriginal) {
                    // Loose Coil
                    looseModel.addRow(row);
                    looseRowMetaList.add(new RowMeta(true, false, thickness, brand, colour));
                }
                // Ignore groups where totalBalance <= 0 (should be filtered out by WHERE clause)
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        totalCoilsLabel.setText("Total Coils: " + totalCoils);
        totalSealedCoilsLabel.setText("Total Sealed Coils: " + totalSealedCoils);
        totalSealedTonnageLabel.setText(String.format("Total Sealed Tonnage (Kg): %.2f", totalSealedWeight));
        totalTonnageLabel.setText(String.format("Total Tonnage (Kg): %.2f", totalTonnage));
    }

    private void initFilterPanel() {
        JPanel filterPanel = new JPanel();
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        filterPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 15);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel partyNameLabel = new JLabel("Party Name:");
        partyNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        partyNameSearchField = new JTextField(12);
        partyNameSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel brandLabel = new JLabel("Brand:");
        brandLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        brandComboBox = new JComboBox<>();
        brandComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        brandComboBox.addItem("All");

        JLabel thicknessLabel = new JLabel("Thickness:");
        thicknessLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        thicknessComboBox = new JComboBox<>();
        thicknessComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        thicknessComboBox.addItem("All");

        JLabel colourLabel = new JLabel("Colour:");
        colourLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        colourComboBox = new JComboBox<>();
        colourComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        colourComboBox.addItem("All");

        refreshButton = new JButton("🔄 Refresh Stock");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.setBackground(new Color(20, 52, 87));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        // Layout components in filter panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        filterPanel.add(partyNameLabel, gbc);
        gbc.gridx = 1;
        filterPanel.add(partyNameSearchField, gbc);

        gbc.gridx = 2;
        filterPanel.add(brandLabel, gbc);
        gbc.gridx = 3;
        filterPanel.add(brandComboBox, gbc);

        gbc.gridx = 4;
        filterPanel.add(thicknessLabel, gbc);
        gbc.gridx = 5;
        filterPanel.add(thicknessComboBox, gbc);

        gbc.gridx = 6;
        filterPanel.add(colourLabel, gbc);
        gbc.gridx = 7;
        filterPanel.add(colourComboBox, gbc);

        gbc.gridx = 8;
        filterPanel.add(refreshButton, gbc);

        add(filterPanel, BorderLayout.NORTH);

        // Populate brand, thickness, colour combo boxes from database
        populateFilterComboBoxes();

        // Add action listener for refresh button to reload stock and apply filters
        refreshButton.addActionListener(e -> loadStockWithFilters());
    }

    private void populateFilterComboBoxes() {
        try {
            Connection con = DatabaseConnection.getConnection();

            // Brand
            PreparedStatement psBrand = con.prepareStatement("SELECT DISTINCT brand FROM stock ORDER BY brand");
            ResultSet rsBrand = psBrand.executeQuery();
            while (rsBrand.next()) {
                brandComboBox.addItem(rsBrand.getString("brand"));
            }
            rsBrand.close();
            psBrand.close();

            // Thickness
            PreparedStatement psThickness = con.prepareStatement("SELECT DISTINCT thickness FROM stock ORDER BY thickness");
            ResultSet rsThickness = psThickness.executeQuery();
            while (rsThickness.next()) {
                thicknessComboBox.addItem(rsThickness.getString("thickness"));
            }
            rsThickness.close();
            psThickness.close();

            // Colour
            PreparedStatement psColour = con.prepareStatement("SELECT DISTINCT colour FROM stock ORDER BY colour");
            ResultSet rsColour = psColour.executeQuery();
            while (rsColour.next()) {
                colourComboBox.addItem(rsColour.getString("colour"));
            }
            rsColour.close();
            psColour.close();

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading filter data: " + e.getMessage());
        }
    }

    private void initSummaryPanel() {
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 40, 10));
        summaryPanel.setBorder(new EmptyBorder(10, 15, 15, 15));
        summaryPanel.setBackground(Color.WHITE);

        totalCoilsLabel = new JLabel("Total Coils: 0");
        totalCoilsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        totalSealedCoilsLabel = new JLabel("Total Sealed Coils: 0");
        totalSealedCoilsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        totalSealedTonnageLabel = new JLabel("Total Sealed Tonnage (Kg): 0.00");
        totalSealedTonnageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        totalTonnageLabel = new JLabel("Total Tonnage (Kg): 0.00");
        totalTonnageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        summaryPanel.add(totalCoilsLabel);
        summaryPanel.add(totalSealedCoilsLabel);
        summaryPanel.add(totalSealedTonnageLabel);
        summaryPanel.add(totalTonnageLabel);

        add(summaryPanel, BorderLayout.SOUTH);
    }

    private void initHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 52, 87));
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel leftTitle = new JLabel("MSI ROOFINGS ERP");
        leftTitle.setForeground(Color.WHITE);
        leftTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel rightTitle = new JLabel("View Stock");
        rightTitle.setForeground(Color.WHITE);
        rightTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        headerPanel.add(leftTitle, BorderLayout.WEST);
        headerPanel.add(rightTitle, BorderLayout.EAST);

        add(headerPanel, BorderLayout.PAGE_START);
    }

    // Helper: fetches all coils for a group (thickness, brand, colour)
    private List<Object[]> fetchCoilDetails(String thickness, String brand, String colour) {
        List<Object[]> details = new ArrayList<>();
        try {
            Connection con = DatabaseConnection.getConnection();
            String sql =
                "SELECT id, coil_no, party_name, balance_weight, original_weight, date " +
                "FROM stock " +
                "WHERE thickness=? AND brand=? AND colour=? AND balance_weight > 0 " +
                "ORDER BY date, id";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, thickness);
            ps.setString(2, brand);
            ps.setString(3, colour);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String coilNum = rs.getString("coil_no");
                if (coilNum == null || coilNum.isBlank()) {
                    coilNum = "Coil #" + rs.getInt("id");
                }
                String party = rs.getString("party_name");
                double balWeight = rs.getDouble("balance_weight");
                double originalWeight = rs.getDouble("original_weight");
                String date = rs.getString("date");
                // Coil details: fill in all relevant columns
                Object[] detailRow = new Object[] {
                    "    \u2022 " + coilNum,
                    party,
                    thickness + " | " + brand + " | " + colour,
                    "1",
                    String.format("Bal: %.2f kg / Org: %.2f kg", balWeight, originalWeight),
                    date
                };
                details.add(detailRow);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading coil details: " + e.getMessage());
        }
        return details;
    }

    private void toggleRow(JTable table, DefaultTableModel model, List<RowMeta> metaList, int row) {
        if (row < 0 || row >= metaList.size()) return;
        RowMeta meta = metaList.get(row);
        if (!meta.isParent) return;
        if (!meta.expanded) {
            // Expand: change ▶ to ▼, insert detail rows
            Object val = model.getValueAt(row, 0);
            if (val instanceof String && ((String)val).startsWith("\u25B6")) {
                model.setValueAt("\u25BC" + ((String)val).substring(1), row, 0); // ▼
            }
            meta.expanded = true;
            List<Object[]> details = fetchCoilDetails(meta.thickness, meta.brand, meta.colour);
            int insertPos = row + 1;
            for (int i = 0; i < details.size(); ++i) {
                model.insertRow(insertPos + i, details.get(i));
                metaList.add(insertPos + i, new RowMeta(false, false, meta.thickness, meta.brand, meta.colour));
            }
        } else {
            // Collapse: remove detail rows, change ▼ to ▶
            Object val = model.getValueAt(row, 0);
            if (val instanceof String && ((String)val).startsWith("\u25BC")) {
                model.setValueAt("\u25B6" + ((String)val).substring(1), row, 0); // ▶
            }
            meta.expanded = false;
            // Remove all immediately following detail rows
            int removeIdx = row + 1;
            while (removeIdx < metaList.size() && !metaList.get(removeIdx).isParent) {
                model.removeRow(removeIdx);
                metaList.remove(removeIdx);
            }
        }
    }

    private void addExpandCollapseListener(JTable table, DefaultTableModel model, List<RowMeta> metaList) {
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col != 0) return;
                if (row >= metaList.size()) return;
                RowMeta meta = metaList.get(row);
                if (!meta.isParent) return;
                toggleRow(table, model, metaList, row);
            }
        });
    }

    private void initTablesPanel() {
        JPanel tablesPanel = new JPanel();
        tablesPanel.setLayout(new GridLayout(2, 1, 0, 15));
        tablesPanel.setBackground(Color.WHITE);
        tablesPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        // SEALED COILS panel
        JPanel sealedPanel = new JPanel(new BorderLayout());
        sealedPanel.setBackground(Color.WHITE);
        JLabel sealedLabel = new JLabel("SEALED COILS");
        sealedLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sealedLabel.setForeground(new Color(20, 52, 87));
        sealedLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        sealedPanel.add(sealedLabel, BorderLayout.NORTH);

        String[] columns = {
                "Thickness",
                "Brand",
                "Colour",
                "Available Coils",
                "Total Balance Weight",
                "Entry Dates"
        };

        sealedModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sealedTable = new JTable(sealedModel);
        sealedTable.setRowHeight(32);
        sealedTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sealedTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sealedTable.setGridColor(new Color(220, 220, 220));

        sealedTable.getTableHeader().setBackground(new Color(20, 52, 87));
        sealedTable.getTableHeader().setForeground(Color.WHITE);
        sealedTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        sealedTable.getTableHeader().setReorderingAllowed(false);

        sealedTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color evenColor = Color.WHITE;
            private final Color oddColor = new Color(245, 245, 245);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(new Color(59, 130, 246));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? evenColor : oddColor);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        JScrollPane sealedScrollPane = new JScrollPane(sealedTable);
        sealedScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        sealedPanel.add(sealedScrollPane, BorderLayout.CENTER);

        // LOOSE COILS panel
        JPanel loosePanel = new JPanel(new BorderLayout());
        loosePanel.setBackground(Color.WHITE);
        JLabel looseLabel = new JLabel("LOOSE COILS");
        looseLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        looseLabel.setForeground(new Color(20, 52, 87));
        looseLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        loosePanel.add(looseLabel, BorderLayout.NORTH);

        looseModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        looseTable = new JTable(looseModel);
        looseTable.setRowHeight(32);
        looseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        looseTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        looseTable.setGridColor(new Color(220, 220, 220));

        looseTable.getTableHeader().setBackground(new Color(20, 52, 87));
        looseTable.getTableHeader().setForeground(Color.WHITE);
        looseTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        looseTable.getTableHeader().setReorderingAllowed(false);

        looseTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color evenColor = Color.WHITE;
            private final Color oddColor = new Color(245, 245, 245);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(new Color(59, 130, 246));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? evenColor : oddColor);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        JScrollPane looseScrollPane = new JScrollPane(looseTable);
        looseScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        loosePanel.add(looseScrollPane, BorderLayout.CENTER);

        tablesPanel.add(sealedPanel);
        tablesPanel.add(loosePanel);

        add(tablesPanel, BorderLayout.CENTER);

        // Add expand/collapse listeners for both tables
        addExpandCollapseListener(sealedTable, sealedModel, sealedRowMetaList);
        addExpandCollapseListener(looseTable, looseModel, looseRowMetaList);
    }

    public ViewStock() {
        setTitle("View Stock");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        initHeaderPanel();
        initFilterPanel();
        initTablesPanel();
        initSummaryPanel();

        loadStockWithFilters();
    }
}
