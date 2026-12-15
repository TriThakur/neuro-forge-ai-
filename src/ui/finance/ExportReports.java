package ui.finance;

import javax.swing.*;
import java.awt.*;

public class ExportReports extends JFrame {

    public ExportReports() {
        setTitle("Export Reports - MSI ERP");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15,15));
        getContentPane().setBackground(new Color(236,240,245));

        JLabel title = new JLabel("📄 Export Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setBorder(BorderFactory.createEmptyBorder(20,20,10,20));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2,3,20,20));
        grid.setBackground(new Color(236,240,245));
        grid.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        grid.add(createCard("📊 Dashboard Report","Complete dashboard summary"));
        grid.add(createCard("🏭 Production Report","Production history & analytics"));
        grid.add(createCard("🚚 Dispatch Report","Dispatch records"));
        grid.add(createCard("📦 Inventory Report","Current stock & coils"));
        grid.add(createCard("💰 Financial Report","Revenue, purchase & profit"));
        grid.add(createCard("👥 Customer Report","Customer orders & revenue"));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER,20,20));
        bottom.setBackground(new Color(236,240,245));

        bottom.add(new JButton("📄 Export PDF"));
        bottom.add(new JButton("📊 Export Excel"));
        bottom.add(new JButton("📑 Export CSV"));
        bottom.add(new JButton("🖨 Print"));

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        info.setText(
                "MSI ERP Report Center\n\n"
              + "• Dashboard Summary\n"
              + "• Inventory Details\n"
              + "• Financial Summary\n"
              + "• Production & Dispatch\n"
              + "• Customer Reports\n\n"
              + "PDF/Excel generation will be connected in the next step.");

        add(grid, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        add(new JScrollPane(info), BorderLayout.EAST);
    }

    private JPanel createCard(String title, String desc){
        JPanel panel=new JPanel();
        panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220)),
                BorderFactory.createEmptyBorder(20,20,20,20)));

        JLabel t=new JLabel(title);
        t.setFont(new Font("Segoe UI",Font.BOLD,18));
        JLabel d=new JLabel("<html><body style='width:180px'>"+desc+"</body></html>");
        d.setFont(new Font("Segoe UI",Font.PLAIN,14));

        panel.add(t);
        panel.add(Box.createVerticalStrut(10));
        panel.add(d);
        return panel;
    }
}
