package ui.dispatch;

import config.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Dispatchhistory extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private void loadHistory() {
        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM dispatch_history ORDER BY dispatch_date DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getTimestamp("dispatch_date"),
                    rs.getString("vehicle_number"),
                    rs.getString("party_name"),
                    rs.getString("brand"),
                    rs.getString("thickness"),
                    rs.getString("colour"),
                    rs.getDouble("running_feet"),
                    rs.getDouble("weight")
                });
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public Dispatchhistory() {
        setTitle("Dispatch History");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {
            "ID",
            "Dispatch Date",
            "Vehicle No",
            "Party Name",
            "Brand",
            "Thickness",
            "Colour",
            "Running Feet",
            "Weight (Kg)"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(59,130,246));
        table.setGridColor(new Color(220,220,220));

        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshButton = new JButton("🔄 Refresh Dispatch History");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadHistory();

        refreshButton.addActionListener(e -> loadHistory());
    }
}
