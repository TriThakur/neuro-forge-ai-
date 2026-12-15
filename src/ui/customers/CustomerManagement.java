package ui.customers;

import dao.CustomerDAO;
import util.PDFExporter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerManagement extends JFrame {

    private JTable customerTable;
    private DefaultTableModel model;

    public CustomerManagement() {
        setTitle("Customer Management - MSI ERP");
        setSize(1450, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15,15));
        getContentPane().setBackground(new Color(236,240,245));

        JLabel title = new JLabel("👥 Customer Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setBorder(BorderFactory.createEmptyBorder(20,20,10,20));
        add(title, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,15,10));
        toolbar.setBackground(new Color(236,240,245));

        JTextField searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JButton addCustomer = new JButton("➕ Add Customer");
        JButton refresh = new JButton("🔄 Refresh");
        JButton export = new JButton("📄 Export");

        addCustomer.addActionListener(e -> {
            AddCustomerDialog dialog = new AddCustomerDialog(this);
            dialog.setVisible(true);

            model.setRowCount(0);
            CustomerDAO dao = new CustomerDAO();
            for (Object[] row : dao.getAllCustomers()) {
                model.addRow(new Object[]{
                        row[0],
                        row[1],
                        row[2],
                        "-",
                        "-",
                        "-",
                        row[4],
                        row[3]
                });
            }
        });

        refresh.addActionListener(e -> {
            model.setRowCount(0);
            model.addRow(new Object[]{"ABC Steels","36ABCDE1234A1Z5","9876543210",142,"₹84,50,000","₹2,40,000","Yesterday","🥇 Gold"});
            model.addRow(new Object[]{"Sai Roofing","36PQRSX4567B1Z8","9123456780",88,"₹42,80,000","₹80,000","2 Days Ago","🥈 Silver"});
            model.addRow(new Object[]{"Venkatesh Traders","36LMNOP7890C1Z2","9988776655",51,"₹18,60,000","₹0","Today","🥉 Bronze"});
        });

        export.addActionListener(e -> PDFExporter.exportReport("Customer_Report"));

        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(addCustomer);
        toolbar.add(refresh);
        toolbar.add(export);

        add(toolbar, BorderLayout.BEFORE_FIRST_LINE);

        String[] cols = {
                "Customer","GST No","Phone","Orders","Revenue","Pending","Last Order","Status"
        };

        model = new DefaultTableModel(cols,0);
        customerTable = new JTable(model);
        customerTable.setRowHeight(30);
        customerTable.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,14));



        CustomerDAO dao = new CustomerDAO();
        for (Object[] row : dao.getAllCustomers()) {
            model.addRow(new Object[]{
                    row[0],
                    row[1],
                    row[2],
                    "-",
                    "-",
                    "-",
                    row[4],
                    row[3]
            });
        }

        JScrollPane tableScroll = new JScrollPane(customerTable);

        JTextArea insights = new JTextArea();
        insights.setEditable(false);
        insights.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        insights.setText(
                "NeuroForge AI Customer Insights\n\n"
              + "• ABC Steels is your highest revenue customer.\n"
              + "• Sai Roofing has pending payments.\n"
              + "• Venkatesh Traders placed an order today.\n"
              + "• Consider offering loyalty discounts to Gold customers.");

        JScrollPane insightScroll = new JScrollPane(insights);
        insightScroll.setPreferredSize(new Dimension(320,180));
        insightScroll.setBorder(BorderFactory.createTitledBorder("Customer Insights"));

        add(tableScroll, BorderLayout.CENTER);
        add(insightScroll, BorderLayout.SOUTH);
    }
}
