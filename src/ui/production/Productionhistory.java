package ui.production;

import config.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Productionhistory extends JFrame {

    // Removed JTable and DefaultTableModel, replaced with JPanel for grouped view
    // private JTable table;
    // private DefaultTableModel model;
    private JPanel historyPanel;

    private void loadHistory() {
        historyPanel.removeAll();

        try {
            Connection con = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM production_history ORDER BY production_date DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int productionId = rs.getInt("id");
                String partyName = rs.getString("party_name");
                String brand = rs.getString("brand");
                String thickness = rs.getString("thickness");
                String colour = rs.getString("colour");
                double runningFeet = rs.getDouble("running_feet");
                double weight = rs.getDouble("weight");

                JPanel cardPanel = new JPanel();
                cardPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(8, 8, 8, 8),
                        BorderFactory.createLineBorder(new Color(200, 200, 200), 1)
                ));
                cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
                cardPanel.setBackground(Color.WHITE);

                // Info labels
                JLabel partyLabel = new JLabel("Party      : " + partyName);
                JLabel brandLabel = new JLabel("Brand      : " + brand);
                JLabel thicknessLabel = new JLabel("Thickness  : " + thickness);
                JLabel colourLabel = new JLabel("Colour     : " + colour);
                JLabel avgWeightLabel = new JLabel(String.format("Avg Weight : %.2f/%.2f", weight, runningFeet));

                Font mono = new Font("Monospaced", Font.PLAIN, 14);
                partyLabel.setFont(mono);
                brandLabel.setFont(mono);
                thicknessLabel.setFont(mono);
                colourLabel.setFont(mono);
                avgWeightLabel.setFont(mono);

                cardPanel.add(partyLabel);
                cardPanel.add(brandLabel);
                cardPanel.add(thicknessLabel);
                cardPanel.add(colourLabel);
                cardPanel.add(avgWeightLabel);

                cardPanel.add(Box.createVerticalStrut(6));
                JSeparator sep = new JSeparator();
                sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                cardPanel.add(sep);
                cardPanel.add(Box.createVerticalStrut(6));

                // Load production_items for this productionId
                String itemSql = "SELECT size, pieces, running_feet, approx_weight FROM production_items WHERE production_id=?";
                PreparedStatement itemPs = con.prepareStatement(itemSql);
                itemPs.setInt(1, productionId);
                ResultSet itemRs = itemPs.executeQuery();

                boolean hasRows = false;
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                int totalPieces = 0;
                double totalFeet = 0.0;
                double totalWeight = 0.0;
                while (itemRs.next()) {
                    hasRows = true;
                    String size = itemRs.getString("size");
                    int pieces = itemRs.getInt("pieces");
                    double feet = itemRs.getDouble("running_feet");
                    double w = itemRs.getDouble("approx_weight");
                    rows.add(new Object[]{size, pieces, feet, w});
                    totalPieces += pieces;
                    totalFeet += feet;
                    totalWeight += w;
                }
                if (hasRows) {
                    String[] colNames = {"Size", "Pieces", "Feet", "Weight"};
                    Object[][] tableData = new Object[rows.size()][4];
                    for (int i = 0; i < rows.size(); ++i) {
                        tableData[i] = rows.get(i);
                    }
                    DefaultTableModel tm = new DefaultTableModel(tableData, colNames) {
                        @Override
                        public boolean isCellEditable(int row, int column) { return false; }
                    };
                    JTable itemTable = new JTable(tm);
                    itemTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    itemTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
                    itemTable.setRowHeight(22);
                    itemTable.setEnabled(false);
                    itemTable.setShowGrid(true);
                    itemTable.setGridColor(new Color(220,220,220));
                    itemTable.setPreferredScrollableViewportSize(new Dimension(600, Math.min(150, 24 * (rows.size()+1))));
                    JScrollPane tableScroll = new JScrollPane(itemTable);
                    tableScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
                    tableScroll.setBorder(BorderFactory.createEmptyBorder());
                    cardPanel.add(tableScroll);

                    // TOTAL row
                    JPanel totalPanel = new JPanel();
                    totalPanel.setLayout(new BoxLayout(totalPanel, BoxLayout.X_AXIS));
                    totalPanel.setBackground(Color.WHITE);
                    JLabel totalLabel = new JLabel(String.format(
                        "TOTAL: Pieces=%d   Feet=%.2f   Weight=%.2f", totalPieces, totalFeet, totalWeight
                    ));
                    totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    totalPanel.add(Box.createHorizontalGlue());
                    totalPanel.add(totalLabel);
                    totalPanel.add(Box.createHorizontalGlue());
                    cardPanel.add(Box.createVerticalStrut(6));
                    cardPanel.add(totalPanel);
                } else {
                    JLabel noDetails = new JLabel("No size details available for this production order.");
                    noDetails.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    cardPanel.add(noDetails);
                }
                itemRs.close();
                itemPs.close();

                cardPanel.add(Box.createVerticalStrut(10));
                historyPanel.add(cardPanel);
                historyPanel.add(Box.createVerticalStrut(15));
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    public Productionhistory() {
        setTitle("Production History");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Grouped history panel
        historyPanel = new JPanel();
        historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
        historyPanel.setBackground(new Color(245, 247, 250));
        JScrollPane scrollPane = new JScrollPane(historyPanel);

        JButton refreshButton = new JButton("🔄 Refresh Production History");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadHistory();

        refreshButton.addActionListener(e -> loadHistory());
    }
}
