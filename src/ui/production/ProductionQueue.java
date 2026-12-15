package ui.production;

import config.DatabaseConnection;
import dao.ProductionQueueDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ProductionQueue extends JFrame {

    public ProductionQueue() {
        setTitle("Production Queue");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("Production Queue");
        JLabel filterLabel = new JLabel("Status Filter:");
        String[] statuses = {"All", "STARTED", "UNDER_PROCESS", "COMPLETED"};
        JComboBox<String> statusComboBox = new JComboBox<>(statuses);
        JButton refreshButton = new JButton("Refresh");

        topPanel.add(titleLabel);
        topPanel.add(filterLabel);
        topPanel.add(statusComboBox);
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Card-based queue panel
        JPanel queuePanel = new JPanel();
        queuePanel.setLayout(new BoxLayout(queuePanel, BoxLayout.Y_AXIS));
        queuePanel.setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(queuePanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Load queue as cards
        loadQueue(queuePanel, statusComboBox);

        refreshButton.addActionListener(e -> loadQueue(queuePanel, statusComboBox));
        statusComboBox.addActionListener(e -> loadQueue(queuePanel, statusComboBox));

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel infoLabel = new JLabel("Use the action button on each production card to update status.");
        bottomPanel.add(infoLabel);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Card-based queue loader
    private void loadQueue(JPanel queuePanel, JComboBox<String> statusComboBox) {
        queuePanel.removeAll();
        boolean foundAny = false;
        try (Connection conn = DatabaseConnection.getConnection()) {
            ResultSet rs = ProductionQueueDAO.getQueue(conn, (String) statusComboBox.getSelectedItem());
            while (rs.next()) {
                foundAny = true;
                int id = rs.getInt("id");
                String party = rs.getString("party_name");
                String brand = rs.getString("brand");
                String thickness = rs.getString("thickness");
                String colour = rs.getString("colour");
                String status = rs.getString("status");
                double avgWeight = rs.getDouble("weight");

                // Read new date columns
                final java.sql.Date[] productionDateHolder = new java.sql.Date[1];
                final java.sql.Date[] dispatchDueDateHolder = new java.sql.Date[1];
                try {
                    productionDateHolder[0] = rs.getDate("production_date");
                    dispatchDueDateHolder[0] = rs.getDate("dispatch_due_date");
                } catch (Exception ignore) {}
                final java.sql.Date productionDate = productionDateHolder[0];
                final java.sql.Date dispatchDueDate = dispatchDueDateHolder[0];

                // Compute due message and color
                String dueMessage = "No Due Date";
                Color dueColor = new Color(80,80,80);
                if (dispatchDueDate != null) {
                    long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(
                            java.time.LocalDate.now(),
                            dispatchDueDate.toLocalDate());

                    if (daysLeft < 0) {
                        dueMessage = "OVERDUE by " + Math.abs(daysLeft) + " day(s)";
                        dueColor = Color.RED;
                    } else if (daysLeft == 0) {
                        dueMessage = "Dispatch Due Today";
                        dueColor = new Color(255,140,0);
                    } else if (daysLeft <= 2) {
                        dueMessage = "Only " + daysLeft + " day(s) left";
                        dueColor = new Color(255,140,0);
                    } else {
                        dueMessage = daysLeft + " day(s) remaining";
                        dueColor = new Color(0,140,0);
                    }
                }

                JPanel card = new JPanel();
                card.setLayout(new BorderLayout());
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(10, 10, 10, 10),
                        BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true)
                ));
                card.setBackground(Color.WHITE);

                // Top info panel
                JPanel infoPanel = new JPanel();
                infoPanel.setLayout(new GridLayout(3, 3, 10, 2));
                infoPanel.setOpaque(false);
                infoPanel.add(makeBoldLabel("Party: " + party));
                infoPanel.add(makeBoldLabel("Brand: " + brand));
                infoPanel.add(makeBoldLabel("Thickness: " + thickness));
                infoPanel.add(makeLabel("Colour: " + colour));
                infoPanel.add(makeLabel("Status: " + status));
                infoPanel.add(makeLabel("Avg Weight: " + String.format("%.2f", avgWeight)));
                // Add new date/due fields
                if (productionDate != null)
                    infoPanel.add(makeLabel("Production Date: " + productionDate));
                else
                    infoPanel.add(makeLabel("Production Date: -"));

                if (dispatchDueDate != null)
                    infoPanel.add(makeLabel("Dispatch Due: " + dispatchDueDate));
                else
                    infoPanel.add(makeLabel("Dispatch Due: -"));

                JLabel dueLabel = makeBoldLabel(dueMessage);
                dueLabel.setForeground(dueColor);
                infoPanel.add(dueLabel);
                card.add(infoPanel, BorderLayout.NORTH);

                // Separator
                JSeparator sep = new JSeparator();
                sep.setForeground(new Color(180, 180, 180));
                card.add(sep, BorderLayout.CENTER);

                // Size details table
                JPanel tablePanel = new JPanel(new BorderLayout());
                tablePanel.setOpaque(false);
                String[] colNames = {"Size", "Pieces", "Feet", "Weight"};
                DefaultTableModel sizeModel = new DefaultTableModel(colNames, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) { return false; }
                };
                int totalPieces = 0;
                double totalFeet = 0.0;
                double totalWeight = 0.0;
                try (ResultSet sizeRs = ProductionQueueDAO.getQueueSizes(conn, id)) {
                    while (sizeRs.next()) {
                        String size = sizeRs.getString("size");
                        int pcs = sizeRs.getInt("pieces");
                        double feet = sizeRs.getDouble("feet");
                        double weight = sizeRs.getDouble("weight");
                        sizeModel.addRow(new Object[]{size, pcs, String.format("%.2f", feet), String.format("%.2f", weight)});
                        totalPieces += pcs;
                        totalFeet += feet;
                        totalWeight += weight;
                    }
                } catch (Exception ex2) {
                    ex2.printStackTrace();
                }
                // TOTAL row
                sizeModel.addRow(new Object[]{
                        "<html><b>TOTAL</b></html>",
                        "<html><b>" + totalPieces + "</b></html>",
                        "<html><b>" + String.format("%.2f", totalFeet) + "</b></html>",
                        "<html><b>" + String.format("%.2f", totalWeight) + "</b></html>"
                });
                JTable sizeTable = new JTable(sizeModel);
                sizeTable.setRowHeight(24);
                sizeTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                sizeTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
                sizeTable.setEnabled(false);
                sizeTable.setBackground(Color.WHITE);
                sizeTable.setShowGrid(true);
                sizeTable.setGridColor(new Color(230, 230, 230));
                sizeTable.setSelectionBackground(Color.WHITE);
                sizeTable.setSelectionForeground(Color.BLACK);
                sizeTable.setFocusable(false);
                sizeTable.setRowSelectionAllowed(false);
                sizeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        if (row == table.getRowCount() - 1) {
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                            c.setBackground(new Color(245,245,220));
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                        return c;
                    }
                });
                JScrollPane tableScroll = new JScrollPane(sizeTable);
                tableScroll.setPreferredSize(new Dimension(800, 110));
                tablePanel.add(tableScroll, BorderLayout.CENTER);
                card.add(tablePanel, BorderLayout.SOUTH);

                // Bottom action button panel
                JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                actionPanel.setOpaque(false);
                JButton actionButton = new JButton();
                if ("STARTED".equals(status)) {
                    actionButton.setText("\u25B6 Start Production");
                    actionButton.setEnabled(true);
                } else if ("UNDER_PROCESS".equals(status)) {
                    actionButton.setText("\u2714 Complete Production");
                    actionButton.setEnabled(true);
                } else if ("COMPLETED".equals(status)) {
                    actionButton.setText("Completed");
                    actionButton.setEnabled(false);
                } else {
                    actionButton.setText("Unknown Status");
                    actionButton.setEnabled(false);
                }
                // Action button logic
                actionButton.addActionListener(evt -> {
                    String currentStatus = status;
                    String nextStatus = null;
                    String actionText = null;
                    if ("STARTED".equals(currentStatus)) {
                        nextStatus = "UNDER_PROCESS";
                        actionText = "Start Production";
                    } else if ("UNDER_PROCESS".equals(currentStatus)) {
                        nextStatus = "COMPLETED";
                        actionText = "Complete Production";
                    }
                    if (nextStatus != null) {
                        int option = JOptionPane.showConfirmDialog(
                                ProductionQueue.this,
                                actionText + "?\n\nCurrent Status : " + currentStatus +
                                        "\nNew Status : " + nextStatus,
                                "Production Status",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE
                        );
                        if (option == JOptionPane.YES_OPTION) {
                            // Due-date notification
                            if (dispatchDueDate != null) {
                                long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(
                                        java.time.LocalDate.now(),
                                        dispatchDueDate.toLocalDate());
                                if (daysLeft <= 0) {
                                    JOptionPane.showMessageDialog(
                                            ProductionQueue.this,
                                            "⚠ This order is due today or overdue. Please complete dispatch as soon as possible.",
                                            "Priority Order",
                                            JOptionPane.WARNING_MESSAGE
                                    );
                                }
                            }
                            boolean updated = ProductionQueueDAO.updateStatus(id, nextStatus);
                            if (updated) {
                                JOptionPane.showMessageDialog(ProductionQueue.this, "Production moved to " + nextStatus + ".");
                                loadQueue(queuePanel, statusComboBox);
                            } else {
                                JOptionPane.showMessageDialog(ProductionQueue.this, "Status update failed.");
                            }
                        }
                    }
                });
                actionPanel.add(actionButton);
                card.add(actionPanel, BorderLayout.EAST);

                // Space between cards
                JPanel wrapper = new JPanel(new BorderLayout());
                wrapper.setOpaque(false);
                wrapper.add(card, BorderLayout.CENTER);
                wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
                queuePanel.add(wrapper);
            }
            if (!foundAny) {
                JLabel noLabel = new JLabel("No records found in production_queue.");
                noLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                noLabel.setForeground(Color.GRAY);
                JPanel noPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
                noPanel.setOpaque(false);
                noPanel.add(noLabel);
                queuePanel.add(Box.createVerticalStrut(30));
                queuePanel.add(noPanel);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Queue Load Error:\n" + ex.getClass().getSimpleName() + "\n" + ex.getMessage());
        }
        queuePanel.revalidate();
        queuePanel.repaint();
    }

    // Utility: bold label
    private JLabel makeBoldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return lbl;
    }
    // Utility: normal label
    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProductionQueue frame = new ProductionQueue();
            frame.setVisible(true);
        });
    }
}
