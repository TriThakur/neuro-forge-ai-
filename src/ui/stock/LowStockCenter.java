package ui.stock;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LowStockCenter extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public LowStockCenter() {
        setTitle("Low Stock Center - MSI ERP");
        setSize(1350, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15,15));
        getContentPane().setBackground(new Color(236,240,245));

        JLabel title = new JLabel("⚠️ Low Stock Center");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(BorderFactory.createEmptyBorder(20,20,10,20));
        add(title, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,15,10));
        topPanel.setBackground(new Color(236,240,245));

        JButton refresh = new JButton("🔄 Refresh");
        JButton export = new JButton("📄 Export");
        JButton purchase = new JButton("🛒 Generate Purchase List");

        topPanel.add(refresh);
        topPanel.add(export);
        topPanel.add(purchase);

        String[] cols={"Brand","Thickness","Colour","Balance (KG)","Status","Recommendation"};
        model=new DefaultTableModel(cols,0);
        table=new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,14));

        model.addRow(new Object[]{"JSW","0.45","Blue","320","🔴 Critical","Buy 2 Tons"});
        model.addRow(new Object[]{"AMNS","0.50","Brick Red","470","🟠 Low","Buy 1 Ton"});
        model.addRow(new Object[]{"TATA","0.35","White","890","🟢 Safe","Monitor"});

        JScrollPane scroll=new JScrollPane(table);

        JTextArea aiBox=new JTextArea();
        aiBox.setEditable(false);
        aiBox.setFont(new Font("Segoe UI",Font.PLAIN,15));
        aiBox.setText(
                "NeuroForge AI Recommendation\n\n"
              + "• JSW 0.45 mm consumption is high.\n"
              + "• Recommended purchase: 2 Tons.\n"
              + "• AMNS stock may finish within 3 days.\n"
              + "• Review stock before next production cycle.");

        JScrollPane aiScroll=new JScrollPane(aiBox);
        aiScroll.setPreferredSize(new Dimension(300,180));
        aiScroll.setBorder(BorderFactory.createTitledBorder("AI Recommendation"));

        add(topPanel,BorderLayout.BEFORE_FIRST_LINE);
        add(scroll,BorderLayout.CENTER);
        add(aiScroll,BorderLayout.SOUTH);
    }
}
