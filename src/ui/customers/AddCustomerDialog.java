package ui.customers;

import javax.swing.*;
import java.awt.*;

public class AddCustomerDialog extends JDialog {

    private JTextField nameField;
    private JTextField gstField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField cityField;
    private JTextField stateField;
    private JTextField pincodeField;
    private JTextArea addressArea;
    private JComboBox<String> typeBox;

    public AddCustomerDialog(Frame owner) {
        super(owner, "Add Customer", true);

        setSize(600, 700);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10,10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField();
        gstField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        cityField = new JTextField();
        stateField = new JTextField();
        pincodeField = new JTextField();
        addressArea = new JTextArea(4,20);
        typeBox = new JComboBox<>(new String[]{"Regular","Gold","Silver","Bronze"});

        int r = 0;
        addRow(form, gbc, r++, "Customer Name*", nameField);
        addRow(form, gbc, r++, "GST No", gstField);
        addRow(form, gbc, r++, "Phone", phoneField);
        addRow(form, gbc, r++, "Email", emailField);
        addRow(form, gbc, r++, "City", cityField);
        addRow(form, gbc, r++, "State", stateField);
        addRow(form, gbc, r++, "Pincode", pincodeField);

        gbc.gridx=0; gbc.gridy=r; form.add(new JLabel("Address"), gbc);
        gbc.gridx=1; form.add(new JScrollPane(addressArea), gbc); r++;

        gbc.gridx=0; gbc.gridy=r; form.add(new JLabel("Customer Type"), gbc);
        gbc.gridx=1; form.add(typeBox, gbc);

        JPanel buttons = new JPanel();
        JButton save = new JButton("💾 Save");
        JButton cancel = new JButton("Cancel");
        buttons.add(save);
        buttons.add(cancel);

        save.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer Name is required.");
                return;
            }
            JOptionPane.showMessageDialog(this,
                    "Customer form is ready. Database save will be connected next.");
            dispose();
        });

        cancel.addActionListener(e -> dispose());

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
}
