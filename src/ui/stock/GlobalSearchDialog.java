package ui.stock;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GlobalSearchDialog extends JDialog {

    private JTextField searchField;
    private JTable resultTable;
    private DefaultTableModel model;

    public GlobalSearchDialog(Frame owner) {
        super(owner, "Global Search", true);

        setSize(1000, 650);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10,10));
        getContentPane().setBackground(new Color(236,240,245));

        JPanel top = new JPanel(new BorderLayout(10,10));
        top.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        top.setBackground(new Color(236,240,245));

        JLabel title = new JLabel("🔍 Global Search");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchField.setPreferredSize(new Dimension(400,40));

        top.add(title, BorderLayout.NORTH);
        top.add(searchField, BorderLayout.CENTER);

        String[] columns = {"Module","Reference","Details","Status"};
        model = new DefaultTableModel(columns,0);
        resultTable = new JTable(model);
        resultTable.setRowHeight(30);
        resultTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        model.addRow(new Object[]{"Stock","JSW-001","Blue 0.45mm Coil","Available"});
        model.addRow(new Object[]{"Production","PO-1025","ABC Steels","Completed"});
        model.addRow(new Object[]{"Dispatch","INV-2201","Sai Roofing","Pending"});
        model.addRow(new Object[]{"Customer","ABC Steels","Regular Customer","Gold"});

        JTextArea help = new JTextArea();
        help.setEditable(false);
        help.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        help.setText(
                "Search across the ERP:\n\n"
              + "• Party Name\n"
              + "• Customer\n"
              + "• Vehicle Number\n"
              + "• Bill / Invoice\n"
              + "• Brand\n"
              + "• Thickness\n"
              + "• Colour\n"
              + "• Production\n"
              + "• Dispatch\n\n"
              + "Database search integration can be connected next.");

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);
        add(new JScrollPane(help), BorderLayout.EAST);
    }
}
