package ui.stock;

import ui.Dashboard;
import model.Stock;
import dao.StockDAO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;

public class SaleForm extends JFrame {

    private JTextField coilWeightField;
    private JComboBox<String> coilSelectionCombo;
    private JButton searchButton;

    // Used internally for stock updates; not displayed in the UI.
    private String selectedPartyName = "";

    private JTextField partyNameField; // This is now customer name (editable)
    private JTextField sellingRateField;
    private JTextField weighBridgeWeightField;
    private JTextField purchaseRateField;
    private JTextField brandField;
    private JTextField thicknessField;
    private JTextField colourField;
    private JTextField originalWeightField;
    private JTextField currentBalanceField;
    private JTextField coilStatusField;
    private JTextField totalAmountField;

    private JTextField weightToDispatchField;
    private JTextField remainingBalanceField;

    private JButton saveButton;

    private double originalWeight = 0.0;
    private double currentBalance = 0.0;

    private List<Stock> matchingStocks = new ArrayList<>();

    public SaleForm() {
        setTitle("Dispatch and Sale");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 247, 250));

        // Fonts
        Font headerFont = new Font("Segoe UI", Font.BOLD, 24);
        Font subHeaderFont = new Font("Segoe UI", Font.BOLD, 18);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font textFieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 15);

        // Borders
        Border cardBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20));
        Border sectionBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                        "Coil Information",
                        0, 0, subHeaderFont, new Color(18, 52, 86)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // === Content Pane ===
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(245, 247, 250));
        setContentPane(content);

        // === Header ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 52, 86));
        headerPanel.setPreferredSize(new Dimension(10, 70));
        JLabel leftHeader = new JLabel("MSI ROOFINGS ERP");
        leftHeader.setFont(headerFont);
        leftHeader.setForeground(Color.WHITE);
        leftHeader.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));
        JLabel rightHeader = new JLabel("Dispatch / Sale");
        rightHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        rightHeader.setForeground(Color.WHITE);
        rightHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 30));
        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        content.add(headerPanel, BorderLayout.NORTH);

        // === Main Panel (Center) ===
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(mainPanel, BorderLayout.CENTER);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 10);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.weightx = 0.5;

        // ==== LEFT COLUMN ====
        JPanel leftColumn = new JPanel(new GridBagLayout());
        leftColumn.setBackground(Color.WHITE);
        leftColumn.setBorder(cardBorder);
        GridBagConstraints lc = new GridBagConstraints();
        lc.insets = new Insets(0, 0, 0, 0);
        lc.fill = GridBagConstraints.HORIZONTAL;
        lc.weightx = 1.0;
        lc.gridx = 0;
        lc.gridy = 0;
        lc.gridwidth = 2;
        lc.anchor = GridBagConstraints.WEST;
        JLabel leftTitle = new JLabel("Search Coil");
        leftTitle.setFont(subHeaderFont);
        leftTitle.setForeground(new Color(18, 52, 86));
        leftColumn.add(leftTitle, lc);

        // Coil Weight + Search Button
        lc.gridy++;
        lc.insets = new Insets(22, 0, 0, 0);
        lc.gridwidth = 1;
        lc.anchor = GridBagConstraints.WEST;
        lc.gridx = 0;
        lc.weightx = 0.35;
        JLabel coilWeightLabel = new JLabel("Coil No / Weight:");
        coilWeightLabel.setFont(labelFont);
        leftColumn.add(coilWeightLabel, lc);

        lc.gridx = 1;
        lc.weightx = 0.65;
        JPanel coilWeightPanel = new JPanel(new BorderLayout(10, 0));
        coilWeightPanel.setOpaque(false);
        coilWeightField = new JTextField();
        coilWeightField.setFont(textFieldFont);
        coilWeightField.setPreferredSize(new Dimension(130, 34));
        coilWeightField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilWeightPanel.add(coilWeightField, BorderLayout.CENTER);
        searchButton = new JButton("Search");
        searchButton.setFont(buttonFont);
        searchButton.setBackground(new Color(25, 118, 210));
        searchButton.setForeground(Color.RED);
        searchButton.setFocusPainted(false);
        searchButton.setPreferredSize(new Dimension(110, 34));
        searchButton.setEnabled(false);
        coilWeightPanel.add(searchButton, BorderLayout.EAST);
        leftColumn.add(coilWeightPanel, lc);

        // Enable/disable Search button based on field content
        coilWeightField.getDocument().addDocumentListener(new DocumentListener() {
            private void updateButton() {
                String text = coilWeightField.getText();
                searchButton.setEnabled(text != null && !text.trim().isEmpty());
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                updateButton();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateButton();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateButton();
            }
        });
        coilWeightField.addActionListener(e -> searchCoils());

        // Matching Coil Combo
        lc.gridx = 0;
        lc.gridy++;
        lc.insets = new Insets(20, 0, 0, 0);
        lc.gridwidth = 1;
        lc.weightx = 0.35;
        JLabel matchingCoilsLabel = new JLabel("Matching Coil:");
        matchingCoilsLabel.setFont(labelFont);
        leftColumn.add(matchingCoilsLabel, lc);
        lc.gridx = 1;
        lc.weightx = 0.65;
        coilSelectionCombo = new JComboBox<>();
        coilSelectionCombo.setEnabled(false);
        coilSelectionCombo.setFont(textFieldFont);
        coilSelectionCombo.setPreferredSize(new Dimension(250, 34));
        coilSelectionCombo.setBackground(Color.WHITE);
        coilSelectionCombo.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        leftColumn.add(coilSelectionCombo, lc);

        // "Coil Information" Section (bordered)
        lc.gridx = 0;
        lc.gridy++;
        lc.gridwidth = 2;
        lc.weighty = 1;
        lc.insets = new Insets(24, 0, 0, 0);
        JPanel coilInfoSection = new JPanel(new GridBagLayout());
        coilInfoSection.setOpaque(true);
        coilInfoSection.setBackground(Color.WHITE);
        coilInfoSection.setBorder(sectionBorder);
        GridBagConstraints cic = new GridBagConstraints();
        cic.insets = new Insets(7, 7, 7, 7);
        cic.anchor = GridBagConstraints.WEST;
        cic.fill = GridBagConstraints.HORIZONTAL;
        cic.weighty = 0;
        cic.weightx = 0.4;
        cic.gridx = 0;
        cic.gridy = 0;
        JLabel brandLabel = new JLabel("Brand:");
        brandLabel.setFont(labelFont);
        coilInfoSection.add(brandLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        brandField = new JTextField();
        brandField.setFont(textFieldFont);
        brandField.setColumns(16);
        brandField.setPreferredSize(null);
        brandField.setMinimumSize(new Dimension(180, 34));
        brandField.setEditable(false);
        brandField.setBackground(new Color(245, 247, 250));
        brandField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(brandField, cic);

        cic.gridx = 0;
        cic.gridy++;
        cic.weightx = 0.4;
        JLabel thicknessLabel = new JLabel("Thickness:");
        thicknessLabel.setFont(labelFont);
        coilInfoSection.add(thicknessLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        thicknessField = new JTextField();
        thicknessField.setFont(textFieldFont);
        thicknessField.setColumns(16);
        thicknessField.setPreferredSize(null);
        thicknessField.setMinimumSize(new Dimension(180, 34));
        thicknessField.setEditable(false);
        thicknessField.setBackground(new Color(245, 247, 250));
        thicknessField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(thicknessField, cic);

        cic.gridx = 0;
        cic.gridy++;
        cic.weightx = 0.4;
        JLabel colourLabel = new JLabel("Colour:");
        colourLabel.setFont(labelFont);
        coilInfoSection.add(colourLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        colourField = new JTextField();
        colourField.setFont(textFieldFont);
        colourField.setColumns(16);
        colourField.setPreferredSize(null);
        colourField.setMinimumSize(new Dimension(180, 34));
        colourField.setEditable(false);
        colourField.setBackground(new Color(245, 247, 250));
        colourField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(colourField, cic);

        cic.gridx = 0;
        cic.gridy++;
        cic.weightx = 0.4;
        JLabel originalWeightLabel = new JLabel("Original Weight:");
        originalWeightLabel.setFont(labelFont);
        coilInfoSection.add(originalWeightLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        originalWeightField = new JTextField();
        originalWeightField.setFont(textFieldFont);
        originalWeightField.setColumns(16);
        originalWeightField.setPreferredSize(null);
        originalWeightField.setMinimumSize(new Dimension(180, 34));
        originalWeightField.setEditable(false);
        originalWeightField.setBackground(new Color(245, 247, 250));
        originalWeightField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(originalWeightField, cic);

        cic.gridx = 0;
        cic.gridy++;
        cic.weightx = 0.4;
        JLabel currentBalanceLabel = new JLabel("Current Balance:");
        currentBalanceLabel.setFont(labelFont);
        coilInfoSection.add(currentBalanceLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        currentBalanceField = new JTextField();
        currentBalanceField.setFont(textFieldFont);
        currentBalanceField.setColumns(16);
        currentBalanceField.setPreferredSize(null);
        currentBalanceField.setMinimumSize(new Dimension(180, 34));
        currentBalanceField.setEditable(false);
        currentBalanceField.setBackground(new Color(245, 247, 250));
        currentBalanceField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(currentBalanceField, cic);

        // Purchase Rate (non-editable, after Current Balance, before Coil Status)
        cic.gridx = 0;
        cic.gridy++;
        cic.weightx = 0.4;
        JLabel purchaseRateLabel = new JLabel("Purchase Rate (₹/kg):");
        purchaseRateLabel.setFont(labelFont);
        coilInfoSection.add(purchaseRateLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        purchaseRateField = new JTextField();
        purchaseRateField.setFont(textFieldFont);
        purchaseRateField.setColumns(16);
        purchaseRateField.setPreferredSize(null);
        purchaseRateField.setMinimumSize(new Dimension(180, 34));
        purchaseRateField.setEditable(false);
        purchaseRateField.setBackground(new Color(245, 247, 250));
        purchaseRateField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(purchaseRateField, cic);

        cic.gridx = 0;
        cic.gridy++;
        cic.weightx = 0.4;
        JLabel coilStatusLabel = new JLabel("Coil Status:");
        coilStatusLabel.setFont(labelFont);
        coilInfoSection.add(coilStatusLabel, cic);
        cic.gridx = 1;
        cic.weightx = 0.6;
        coilStatusField = new JTextField();
        coilStatusField.setFont(textFieldFont);
        coilStatusField.setColumns(16);
        coilStatusField.setPreferredSize(null);
        coilStatusField.setMinimumSize(new Dimension(180, 34));
        coilStatusField.setEditable(false);
        coilStatusField.setBackground(new Color(245, 247, 250));
        coilStatusField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        coilInfoSection.add(coilStatusField, cic);

        leftColumn.add(coilInfoSection, lc);

        // ==== RIGHT COLUMN ====
        JPanel rightColumn = new JPanel(new GridBagLayout());
        rightColumn.setBackground(Color.WHITE);
        rightColumn.setBorder(cardBorder);
        GridBagConstraints rc = new GridBagConstraints();
        rc.insets = new Insets(0, 0, 0, 0);
        rc.fill = GridBagConstraints.HORIZONTAL;
        rc.anchor = GridBagConstraints.WEST;
        rc.ipadx = 220;
        rc.weightx = 1.0;
        rc.gridx = 0;
        rc.gridy = 0;
        rc.gridwidth = 2;
        rc.anchor = GridBagConstraints.WEST;
        JLabel rightTitle = new JLabel("Customer Dispatch");
        rightTitle.setFont(subHeaderFont);
        rightTitle.setForeground(new Color(18, 52, 86));
        rightColumn.add(rightTitle, rc);

        // Party Name (Customer)
        rc.gridy++;
        rc.insets = new Insets(22, 0, 0, 0);
        rc.gridwidth = 1;
        rc.gridx = 0;
        rc.weightx = 0.35;
        JLabel partyNameLabel = new JLabel("Customer Name:");
        partyNameLabel.setFont(labelFont);
        rightColumn.add(partyNameLabel, rc);
        rc.gridx = 1;
        rc.weightx = 0.65;
        partyNameField = new JTextField();
        partyNameField.setFont(textFieldFont);
        partyNameField.setPreferredSize(new Dimension(250, 34));
        partyNameField.setEditable(true);
        partyNameField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        partyNameField.setColumns(18);
        partyNameField.setMinimumSize(new Dimension(220, 34));
        partyNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rightColumn.add(partyNameField, rc);

        // Selling Rate (₹/kg)
        rc.gridx = 0;
        rc.gridy++;
        rc.insets = new Insets(20, 0, 0, 0);
        rc.weightx = 0.35;
        JLabel sellingRateLabel = new JLabel("Selling Rate (₹/kg):");
        sellingRateLabel.setFont(labelFont);
        rightColumn.add(sellingRateLabel, rc);
        rc.gridx = 1;
        rc.weightx = 0.65;
        sellingRateField = new JTextField();
        sellingRateField.setFont(textFieldFont);
        sellingRateField.setPreferredSize(new Dimension(250, 34));
        sellingRateField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        sellingRateField.setColumns(18);
        sellingRateField.setMinimumSize(new Dimension(220, 34));
        sellingRateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rightColumn.add(sellingRateField, rc);

        // Total Amount (+18% GST)
        rc.gridx = 0;
        rc.gridy++;
        rc.insets = new Insets(20, 0, 0, 0);
        rc.weightx = 0.35;
        JLabel totalAmountLabel = new JLabel("Total Amount (+18% GST):");
        totalAmountLabel.setFont(labelFont);
        rightColumn.add(totalAmountLabel, rc);

        rc.gridx = 1;
        rc.weightx = 0.65;
        totalAmountField = new JTextField();
        totalAmountField.setFont(textFieldFont);
        totalAmountField.setPreferredSize(new Dimension(250, 34));
        totalAmountField.setEditable(false);
        totalAmountField.setBackground(new Color(245, 247, 250));
        totalAmountField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        totalAmountField.setColumns(18);
        totalAmountField.setMinimumSize(new Dimension(220, 34));
        totalAmountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rightColumn.add(totalAmountField, rc);

        // Weigh Bridge Weight (kg)
        rc.gridx = 0;
        rc.gridy++;
        rc.insets = new Insets(20, 0, 0, 0);
        rc.weightx = 0.35;
        JLabel weighBridgeLabel = new JLabel("Weigh Bridge Weight (kg):");
        weighBridgeLabel.setFont(labelFont);
        rightColumn.add(weighBridgeLabel, rc);
        rc.gridx = 1;
        rc.weightx = 0.65;
        weighBridgeWeightField = new JTextField();
        weighBridgeWeightField.setFont(textFieldFont);
        weighBridgeWeightField.setPreferredSize(new Dimension(250, 34));
        weighBridgeWeightField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        weighBridgeWeightField.setColumns(18);
        weighBridgeWeightField.setMinimumSize(new Dimension(220, 34));
        weighBridgeWeightField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rightColumn.add(weighBridgeWeightField, rc);

        // Dispatch Weight (was "Weight to Dispatch")
        rc.gridx = 0;
        rc.gridy++;
        rc.insets = new Insets(20, 0, 0, 0);
        rc.weightx = 0.35;
        JLabel weightToDispatchLabel = new JLabel("Dispatch Weight (kg):");
        weightToDispatchLabel.setFont(labelFont);
        rightColumn.add(weightToDispatchLabel, rc);
        rc.gridx = 1;
        rc.weightx = 0.65;
        weightToDispatchField = new JTextField();
        weightToDispatchField.setFont(textFieldFont);
        weightToDispatchField.setPreferredSize(new Dimension(250, 34));
        weightToDispatchField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        weightToDispatchField.setColumns(18);
        weightToDispatchField.setMinimumSize(new Dimension(220, 34));
        weightToDispatchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rightColumn.add(weightToDispatchField, rc);

        DocumentListener totalListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateTotalAmount();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateTotalAmount();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateTotalAmount();
            }
        };

        weightToDispatchField.getDocument().addDocumentListener(totalListener);
        sellingRateField.getDocument().addDocumentListener(totalListener);

        // Remaining Balance
        rc.gridx = 0;
        rc.gridy++;
        rc.insets = new Insets(20, 0, 0, 0);
        rc.weightx = 0.35;
        JLabel remainingBalanceLabel = new JLabel("Remaining Balance:");
        remainingBalanceLabel.setFont(labelFont);
        rightColumn.add(remainingBalanceLabel, rc);
        rc.gridx = 1;
        rc.weightx = 0.65;
        remainingBalanceField = new JTextField();
        remainingBalanceField.setFont(textFieldFont);
        remainingBalanceField.setPreferredSize(new Dimension(250, 34));
        remainingBalanceField.setEditable(false);
        remainingBalanceField.setBackground(new Color(245, 247, 250));
        remainingBalanceField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        remainingBalanceField.setColumns(18);
        remainingBalanceField.setMinimumSize(new Dimension(220, 34));
        remainingBalanceField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rightColumn.add(remainingBalanceField, rc);

        // Save Button (large, green, centered at bottom)
        rc.gridx = 0;
        rc.gridy++;
        rc.gridwidth = 2;
        rc.weighty = 1;
        rc.insets = new Insets(40, 0, 0, 0);
        rc.anchor = GridBagConstraints.SOUTH;
        JPanel saveBtnPanel = new JPanel(new GridBagLayout());
        saveBtnPanel.setOpaque(false);
        saveButton = new JButton("SAVE DISPATCH") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(46, 125, 50));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        saveButton.setForeground(Color.WHITE);
        saveButton.setContentAreaFilled(false);
        saveButton.setBorderPainted(false);
        saveButton.setOpaque(false);
        saveButton.setFocusPainted(false);
        saveButton.setPreferredSize(new Dimension(260, 48));
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 17));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtnPanel.add(saveButton);
        rightColumn.add(saveBtnPanel, rc);

        // Add columns to mainPanel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.65;
        mainPanel.add(leftColumn, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        mainPanel.add(rightColumn, gbc);

        // Listeners (business logic unchanged)
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchCoils();
            }
        });
        coilSelectionCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = coilSelectionCombo.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < matchingStocks.size()) {
                    populateFieldsFromStock(matchingStocks.get(selectedIndex));
                }
            }
        });
        weightToDispatchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                updateRemainingBalance();
            }

            public void removeUpdate(DocumentEvent e) {
                updateRemainingBalance();
            }

            public void insertUpdate(DocumentEvent e) {
                updateRemainingBalance();
            }
        });
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveDispatch();
            }
        });
    }

    private void searchCoils() {
        String searchValue = coilWeightField.getText().trim();
        if (searchValue.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Coil Number or Weight.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Stock> coils = StockDAO.searchCoils(searchValue);

        coilSelectionCombo.removeAllItems();
        matchingStocks.clear();

        if (coils == null || coils.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No matching coil found.",
                    "Not Found",
                    JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            coilSelectionCombo.setEnabled(false);
            return;
        }

        for (Stock stock : coils) {
            if (stock.getCoilNo() == null || stock.getCoilNo().trim().isEmpty()) {
                stock.setCoilNo(String.valueOf(stock.getId()));
            }
            String item = String.format("%s | %s | %s | %s | Balance: %.2f kg",
                    stock.getCoilNo(),
                    stock.getBrand(),
                    stock.getThickness(),
                    stock.getColour(),
                    stock.getBalanceWeight());
            coilSelectionCombo.addItem(item);
            matchingStocks.add(stock);
        }

        coilSelectionCombo.setEnabled(true);
        coilSelectionCombo.setSelectedIndex(0);
    }

    private void populateFieldsFromStock(Stock stock) {
        selectedPartyName = stock.getPartyName(); // Supplier (used for stock update)
        // Do NOT set partyNameField to supplier; leave as customer name for user entry.
        brandField.setText(stock.getBrand());
        thicknessField.setText(stock.getThickness());
        colourField.setText(stock.getColour());
        originalWeight = stock.getOriginalWeight();
        currentBalance = stock.getBalanceWeight();

        originalWeightField.setText(String.format("%.2f", originalWeight));
        currentBalanceField.setText(String.format("%.2f", currentBalance));
        // Set purchase rate
        purchaseRateField.setText(String.format("%.2f", stock.getRate()));

        String status;
        if (currentBalance == originalWeight) {
            status = "SEALED COIL";
        } else if (currentBalance > 0 && currentBalance < originalWeight) {
            status = "LOOSE COIL";
        } else if (currentBalance == 0) {
            status = "CONSUMED";
        } else {
            status = "UNKNOWN";
        }
        coilStatusField.setText(status);

        weightToDispatchField.setText("");
        remainingBalanceField.setText(String.format("%.2f", currentBalance));
        sellingRateField.setText("");
        weighBridgeWeightField.setText("");
        totalAmountField.setText("");
    }

    private void updateRemainingBalance() {
        String dispatchText = weightToDispatchField.getText().trim();
        if (dispatchText.isEmpty()) {
            remainingBalanceField.setText(String.format("%.2f", currentBalance));
            updateTotalAmount();
            return;
        }
        double dispatchWeight = 0.0;
        try {
            dispatchWeight = Double.parseDouble(dispatchText);
            if (dispatchWeight < 0) {
                JOptionPane.showMessageDialog(this, "Dispatch weight cannot be negative.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                weightToDispatchField.setText("");
                remainingBalanceField.setText(String.format("%.2f", currentBalance));
                updateTotalAmount();
                return;
            }
            if (dispatchWeight > currentBalance) {
                JOptionPane.showMessageDialog(this, "Dispatch weight cannot exceed current balance.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                weightToDispatchField.setText("");
                remainingBalanceField.setText(String.format("%.2f", currentBalance));
                updateTotalAmount();
                return;
            }
        } catch (NumberFormatException e) {
            // Not a valid number
            remainingBalanceField.setText(String.format("%.2f", currentBalance));
            updateTotalAmount();
            return;
        }

        double remaining = currentBalance - dispatchWeight;
        remainingBalanceField.setText(String.format("%.2f", remaining));
        updateTotalAmount();
    }

    private void updateTotalAmount() {

        try {

            double weight = Double.parseDouble(weightToDispatchField.getText().trim());
            double rate = Double.parseDouble(sellingRateField.getText().trim());

            double subtotal = weight * rate;
            double gst = subtotal * 0.18;
            double total = subtotal + gst;

            totalAmountField.setText(String.format("₹ %.2f", total));

        } catch (Exception e) {
            totalAmountField.setText("");
        }
    }

    private void saveDispatch() {
        String coilWeight = coilWeightField.getText().trim();
        if (coilWeight.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Coil Weight.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Removed parsing of searchWeight as Double.parseDouble(coilWeight)
        String coilWeightText = weightToDispatchField.getText().trim();
        if (coilWeightText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Dispatch Weight.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        double dispatchWeight;
        try {
            dispatchWeight = Double.parseDouble(coilWeightText);
            if (dispatchWeight < 0) {
                JOptionPane.showMessageDialog(this, "Dispatch weight cannot be negative.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (dispatchWeight > currentBalance) {
                JOptionPane.showMessageDialog(this, "Dispatch weight cannot exceed current balance.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid dispatch weight.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Customer name validation
        if (partyNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Customer Name.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Selling rate validation
        double sellingRate;
        try {
            sellingRate = Double.parseDouble(sellingRateField.getText().trim());
            if (sellingRate <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid Selling Rate.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double remaining = currentBalance - dispatchWeight;

        // 3. Store total amount before clearing fields
        String totalAmount = totalAmountField.getText();

        // Insert weigh bridge and total amount parsing/validation here
        if (weighBridgeWeightField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Weigh Bridge Weight.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double weighBridgeWeight;
        try {
            weighBridgeWeight = Double.parseDouble(weighBridgeWeightField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid Weigh Bridge Weight.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalAmountValue;
        try {
            totalAmountValue = Double.parseDouble(totalAmount.replace("₹", "").trim());
        } catch (Exception ex) {
            totalAmountValue = 0.0;
        }

        // Determine new status
        String newStatus;
        if (remaining == originalWeight) {
            newStatus = "SEALED COIL";
        } else if (remaining > 0 && remaining < originalWeight) {
            newStatus = "LOOSE COIL";
        } else if (remaining == 0) {
            newStatus = "CONSUMED";
        } else {
            newStatus = "UNKNOWN";
        }

        // Insert validation for coil selection and get selected coilNo
        if (coilSelectionCombo.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a coil first.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selectedCoilNo = matchingStocks.get(coilSelectionCombo.getSelectedIndex()).getCoilNo();
        System.out.println("Selected Coil No = " + selectedCoilNo);

        boolean updated = StockDAO.updateCoilBalance(selectedCoilNo, remaining, newStatus);

        if (!updated) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update coil balance.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Insert sale history after successful update
        Stock stock = new Stock();
        // Use selectedPartyName for supplier (internal, for stock update only)
        // Save customer name (from partyNameField) for sale history
        String customerName = partyNameField.getText().trim();
        stock.setPartyName(customerName);
        stock.setBrand(brandField.getText().trim());
        stock.setThickness(thicknessField.getText().trim());
        stock.setColour(colourField.getText().trim());
        // TODO: Sale history should also store: customer name, selling rate, weigh
        // bridge weight, and total sale amount.
        boolean inserted = StockDAO.insertSaleHistory(
                stock,
                dispatchWeight,
                remaining,
                newStatus,
                sellingRate,
                weighBridgeWeight,
                totalAmountValue);
        if (!inserted) {
            JOptionPane.showMessageDialog(this,
                    "Stock updated but Sale History could not be saved.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
        }

        Dashboard.refreshDashboard();
        // Update UI fields
        currentBalance = remaining;
        currentBalanceField.setText(String.format("%.2f", currentBalance));
        coilStatusField.setText(newStatus);
        remainingBalanceField.setText(String.format("%.2f", remaining));

        // 4. Move field clearing after success dialog
        // Show success dialog
        String message = String.format(
                "Dispatch saved successfully.\n\nCustomer : %s\nDispatch Weight : %.2f KG\nBalance Weight : %.2f KG\nTotal Amount : %s\nCoil Status : %s",
                partyNameField.getText().trim(), dispatchWeight, remaining, totalAmount, newStatus);
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);

        // Now clear fields
        weightToDispatchField.setText("");
        sellingRateField.setText("");
        weighBridgeWeightField.setText("");
        totalAmountField.setText("");
    }

    private void clearFields() {
        partyNameField.setText("");
        brandField.setText("");
        thicknessField.setText("");
        colourField.setText("");
        originalWeightField.setText("");
        currentBalanceField.setText("");
        coilStatusField.setText("");
        weightToDispatchField.setText("");
        remainingBalanceField.setText("");
        sellingRateField.setText("");
        weighBridgeWeightField.setText("");
        purchaseRateField.setText("");
        totalAmountField.setText("");
        originalWeight = 0.0;
        currentBalance = 0.0;
        selectedPartyName = "";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SaleForm form = new SaleForm();
            form.setVisible(true);
        });
    }
}
