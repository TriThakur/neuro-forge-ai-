package ui.production;

import ui.Dashboard;
import config.DatabaseConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductionPanel extends JPanel {

    private final JTable table;
    private final DefaultTableModel model;

    public ProductionPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 0, 15, 0));

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225,225,225),1,true),
            new EmptyBorder(20,20,20,20)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Today's Production Orders");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        actionPanel.setOpaque(false);

        JTextField searchField = new JTextField(18);
        searchField.setPreferredSize(new Dimension(220,34));

        JComboBox<String> filterBox = new JComboBox<>(new String[]{"All","Pending","Completed"});
        filterBox.setPreferredSize(new Dimension(130,34));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setPreferredSize(new Dimension(100,34));

        refreshButton.addActionListener(e -> {
            clearOrders();
            loadProductionData();
            Dashboard.refreshDashboard();
        });
        searchField.addActionListener(e -> JOptionPane.showMessageDialog(this,"Searching: "+searchField.getText()));

        actionPanel.add(searchField);
        actionPanel.add(filterBox);
        actionPanel.add(refreshButton);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        card.add(headerPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{"Party", "Brand", "Thickness", "Colour", "Running Ft", "Weight"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(220,235,255));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(235,235,235));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(new Color(32,48,64));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        loadProductionData();
    }

    private void loadProductionData() {
        clearOrders();

        try (java.sql.Connection con = DatabaseConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(
                     "SELECT party_name, brand, thickness, colour, running_feet, weight FROM production_history ORDER BY id DESC");
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("party_name"),
                        rs.getString("brand"),
                        rs.getString("thickness"),
                        rs.getString("colour"),
                        rs.getDouble("running_feet"),
                        rs.getDouble("weight")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void addOrder(Object... rowData) {
        model.addRow(rowData);
    }

    public void clearOrders() {
        model.setRowCount(0);
    }

    public JTable getTable() {
        return table;
    }
}
