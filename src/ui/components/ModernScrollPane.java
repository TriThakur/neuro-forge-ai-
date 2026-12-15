package ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ModernScrollPane extends JScrollPane {

    public ModernScrollPane(Component view) {
        super(view);

        setBorder(new EmptyBorder(0, 0, 0, 0));
        setViewportBorder(null);
        getViewport().setBackground(Color.WHITE);

        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_AS_NEEDED);
        setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_AS_NEEDED);

        getVerticalScrollBar().setUnitIncrement(16);
        getHorizontalScrollBar().setUnitIncrement(16);

        JScrollBar vertical = getVerticalScrollBar();
        vertical.setPreferredSize(new Dimension(10, 0));
        vertical.setBackground(new Color(245, 245, 245));

        JScrollBar horizontal = getHorizontalScrollBar();
        horizontal.setPreferredSize(new Dimension(0, 10));
        horizontal.setBackground(new Color(245, 245, 245));

        setOpaque(false);
        getViewport().setOpaque(true);
    }
}
