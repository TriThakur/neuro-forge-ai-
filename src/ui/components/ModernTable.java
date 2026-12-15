package ui.components;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class ModernTable extends JTable {

    public ModernTable() {
        setRowHeight(36);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setGridColor(new Color(235, 238, 242));
        setSelectionBackground(new Color(59, 130, 246));
        setSelectionForeground(Color.WHITE);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setFillsViewportHeight(true);
        setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = getTableHeader();
        header.setPreferredSize(new Dimension(0, 42));
        header.setBackground(new Color(17, 24, 39));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        setDefaultRenderer(Object.class, centerRenderer);

        setDefaultEditor(Object.class, null);
    }
}
