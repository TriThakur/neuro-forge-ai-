package ui;

import ui.stock.AddStockForm;
import ui.customers.CustomerManagement;
import config.DatabaseConnection;
import ui.dispatch.DispatchForm;
import ui.dispatch.DispatchQueue;
import ui.dispatch.Dispatchhistory;
import ui.finance.ExportReports;
import ui.finance.FinancialDashboard;
import ui.stock.LowStockCenter;
import ui.production.ProductionForm;
import ui.production.ProductionPanel;
import ui.production.ProductionQueue;
import ui.production.Productionhistory;
import ui.components.RecentActivityPanel;
import ui.stock.SaleForm;
import ui.stock.ViewStock;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Dashboard extends JFrame {

    private static Dashboard instance;

    private String loggedInUser;

    private JButton bellButton;
    private JPopupMenu notificationMenu;

    private JLabel totalStockValue;
    private JLabel productionValue;
    private JLabel dispatchValue;
    private JLabel pendingDispatchValue;
    private JLabel reportsValue;
    private JLabel dailyDispatchTonnageValue;
    private JLabel monthlySalesValue;
    private JLabel monthlyPurchaseValue;
    private JLabel summaryStatusValue;
    private JLabel availableCoilsValue;
    private JLabel partialCoilsValue;
    private JLabel finishedCoilsValue;
    private JLabel lowStockValue;
    private JLabel vehiclesWaitingValue;
    // Inventory Summary fields
    private JLabel sealedCoilsValue;
    private JLabel looseCoilsValue;
    private JLabel sealedTonnageValue;
    private JLabel looseTonnageValue;
    // Dashboard v2 additional summary fields
    private JLabel overdueOrdersValue;
    private JLabel dueTodayValue;
    private JLabel dueIn2DaysValue;

    // --- Production Panel ---
    private ProductionPanel productionPanel;

    /**
     * Role-based Dashboard constructor.
     *
     * <b>NOTE:</b> Login.java should create the dashboard using:
     * 
     * <pre>
     * new Dashboard(username, role).setVisible(true);
     * </pre>
     *
     * Roles: ADMIN, OWNER, PRODUCTION, OPERATOR
     */
    public Dashboard(String username, String userRole) {
        this.loggedInUser = username;
        instance = this;
        setTitle("MSI Stock Management");
        setSize(1600, 950);
        setMinimumSize(new Dimension(1500, 900));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(236, 240, 245));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header panel with title and powered by label
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(17, 24, 39));
        headerPanel.setPreferredSize(new Dimension(1450, 90));
        headerPanel.setBorder(null);
        final int EXPANDED_WIDTH = 320;
        final int COLLAPSED_WIDTH = 72;
        final boolean[] sidebarCollapsed = {false};
        JLabel title = new JLabel("MSI Roofings Manufacturing ERP", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 35, 0, 10));

        // Hamburger menu button for sidebar
        JButton menuButton = new JButton("☰");
        menuButton.setFont(new Font("Segoe UI", Font.BOLD, 24));
        menuButton.setForeground(Color.WHITE);
        menuButton.setFocusPainted(false);
        menuButton.setBorderPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        rightHeaderPanel.setOpaque(false);
        rightHeaderPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 20));

        JLabel dateTimeLabel = new JLabel();
        dateTimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        dateTimeLabel.setForeground(Color.WHITE);
        dateTimeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        notificationMenu = new JPopupMenu();
        JMenuItem emptyItem = new JMenuItem("No new notifications");
        emptyItem.setEnabled(false);
        notificationMenu.add(emptyItem);

        bellButton = new JButton("🔔 0");
        bellButton.setFocusPainted(false);
        bellButton.setBorderPainted(false);
        bellButton.setContentAreaFilled(false);
        bellButton.setForeground(Color.WHITE);
        bellButton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        bellButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bellButton.addActionListener(e -> notificationMenu.show(bellButton, 0, bellButton.getHeight()));

        JLabel profileIcon = new JLabel("👤");
        profileIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel profileLabel = new JLabel(username);
        profileLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        profileLabel.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel(userRole.toUpperCase());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roleLabel.setForeground(new Color(200, 200, 200));

        JPanel profileInfo = new JPanel();
        profileInfo.setOpaque(false);
        profileInfo.setLayout(new BoxLayout(profileInfo, BoxLayout.Y_AXIS));
        profileInfo.add(profileLabel);
        profileInfo.add(roleLabel);

        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        profilePanel.setOpaque(false);
        profilePanel.add(profileIcon);
        profilePanel.add(profileInfo);

        JPopupMenu profileMenu = new JPopupMenu();
        JMenuItem myProfile = new JMenuItem("My Profile");
        JMenuItem changePassword = new JMenuItem("Change Password");
        JMenuItem settings = new JMenuItem("Settings");
        JMenuItem logout = new JMenuItem("Logout");
        profileMenu.add(myProfile);
        profileMenu.add(changePassword);
        profileMenu.add(settings);
        profileMenu.addSeparator();
        profileMenu.add(logout);
        logout.addActionListener(e -> {
            dispose();
            new Login().setVisible(true);
        });
        java.awt.event.MouseAdapter popupListener = new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (e.getButton() == java.awt.event.MouseEvent.BUTTON1)
                    profileMenu.show(profilePanel, 0, profilePanel.getHeight());
            }
        };
        profilePanel.addMouseListener(popupListener);
        profileIcon.addMouseListener(popupListener);

        rightHeaderPanel.add(dateTimeLabel);
        rightHeaderPanel.add(bellButton);
        rightHeaderPanel.add(profilePanel);

        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT,15,22));
        leftHeader.setOpaque(false);
        leftHeader.add(menuButton);
        leftHeader.add(title);
        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(rightHeaderPanel, BorderLayout.EAST);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm:ss a");

        Timer timer = new Timer(1000, e -> {
            dateTimeLabel.setText(LocalDate.now().format(dateFormatter) + "   " +
                    LocalTime.now().format(timeFormatter));
        });
        timer.start();

        // --- Sidebar (left) ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(17, 24, 39));
        sidebar.setPreferredSize(new Dimension(320, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(55, 65, 81)));

        // Sidebar Top: Logo, Title, Subtitle
        JPanel sidebarTop = new JPanel();
        sidebarTop.setOpaque(false);
        sidebarTop.setLayout(new BoxLayout(sidebarTop, BoxLayout.Y_AXIS));
        sidebarTop.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
        JLabel logoLabel = null;
        try {
            java.io.File logoFile = resolveAssetFile("msi_logo.png");
            if (logoFile != null) {
                ImageIcon icon = new ImageIcon(logoFile.getPath());
                Image img = icon.getImage().getScaledInstance(170, 170, Image.SCALE_SMOOTH);
                logoLabel = new JLabel(new ImageIcon(img));
                logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                sidebarTop.add(logoLabel);
                sidebarTop.add(Box.createVerticalStrut(20));
            }
        } catch (Exception ex) {
            // ignore if missing
        }
        JLabel sidebarTitle = new JLabel("MSI ROOFINGS");
        sidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        sidebarTitle.setForeground(Color.WHITE);
        sidebarTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sidebarSubtitle = new JLabel("ERP SYSTEM");
        sidebarSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sidebarSubtitle.setForeground(new Color(148, 163, 184));
        sidebarSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarTop.add(sidebarTitle);
        sidebarTop.add(Box.createVerticalStrut(3));
        sidebarTop.add(sidebarSubtitle);
        sidebarTop.add(Box.createVerticalStrut(20));
        sidebar.add(sidebarTop, BorderLayout.NORTH);

        // Sidebar Buttons
        JButton addBtn = new JButton("📦  Add Stock");
        JButton productionBtn = new JButton("🏭  Production");
        JButton productionQueueBtn = new JButton("⏳  Production Queue");
        JButton productionhistoryBtn = new JButton("📈  Production History");
        JButton dispatchQueueBtn = new JButton("🚛  Dispatch Queue");
        JButton dispatchBtn = new JButton("🚚  Dispatch");
        JButton saleBtn = new JButton("🧵  Dispatch & sale");
        JButton financialBtn = new JButton("💰  Financial Dashboard");
        JButton customerBtn = new JButton("👥  Customer Management");
        JButton lowStockBtn = new JButton("⚠️  Low Stock Center");
        JButton reportsBtn = new JButton("📄  Export Reports");
        JButton dispatchhistoryBtn = new JButton("📋  Dispatch History");
        JButton viewBtn = new JButton("📊  View Stock");
        JButton[] buttons = {
            addBtn,
            customerBtn,
            productionBtn,
            productionQueueBtn,
            productionhistoryBtn,
            dispatchQueueBtn,
            dispatchBtn,
            saleBtn,
            financialBtn,
            dispatchhistoryBtn,
            viewBtn,
            lowStockBtn,
            reportsBtn
        };

        JPanel sidebarButtonPanel = new JPanel();
        sidebarButtonPanel.setLayout(new BoxLayout(sidebarButtonPanel, BoxLayout.Y_AXIS));
        sidebarButtonPanel.setOpaque(false);
        sidebarButtonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        Font btnFont = new Font("Segoe UI", Font.BOLD, 17);
        for (int i = 0; i < buttons.length; i++) {
            JButton button = buttons[i];
            button.setFont(btnFont);
            button.setBackground(new Color(17, 24, 39));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 22));
            button.setRolloverEnabled(true);
            button.setMargin(new Insets(0, 28, 0, 18));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setVerticalAlignment(SwingConstants.CENTER);
            button.setBorderPainted(false);
            button.setOpaque(true);
            button.setMaximumSize(new Dimension(270, 60));
            button.setPreferredSize(new Dimension(270, 60));
            sidebarButtonPanel.add(button);
            if (i != buttons.length - 1) {
                sidebarButtonPanel.add(Box.createVerticalStrut(10));
            }
        }
        sidebar.add(sidebarButtonPanel, BorderLayout.CENTER);
        JLabel[] sideTexts = {sidebarTitle, sidebarSubtitle};

        // Role-based sidebar visibility
        // Roles: ADMIN, OWNER, PRODUCTION, OPERATOR
        boolean fullAccess = userRole.equalsIgnoreCase("ADMIN") || userRole.equalsIgnoreCase("OWNER");
        if (!fullAccess) {
            // Hide: addBtn, productionhistoryBtn, dispatchBtn, saleBtn, dispatchhistoryBtn,
            // viewBtn
            addBtn.setVisible(false);
            productionhistoryBtn.setVisible(false);
            dispatchBtn.setVisible(false);
            saleBtn.setVisible(false);
            dispatchhistoryBtn.setVisible(false);
            viewBtn.setVisible(false);
        }
        // Only show Production, Production Queue, Dispatch Queue for
        // PRODUCTION/OPERATOR
        // (No need to hide these, they are always shown)

        // --- Center (right) ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(236, 240, 245));

        // --- MAIN DASHBOARD PANEL ---
        JPanel dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBackground(new Color(236, 240, 245));
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Initialize dashboard value labels BEFORE building the UI
        if (totalStockValue == null) {
            totalStockValue = new JLabel("0");
            productionValue = new JLabel("0");
            dispatchValue = new JLabel("0");
            pendingDispatchValue = new JLabel("0");
            reportsValue = new JLabel("Online");
            dailyDispatchTonnageValue = new JLabel("0 Ton");
            monthlySalesValue = new JLabel("₹0.00");
            monthlyPurchaseValue = new JLabel("₹0.00");
            summaryStatusValue = new JLabel("Online");
            availableCoilsValue = new JLabel("0");
            partialCoilsValue = new JLabel("0");
            finishedCoilsValue = new JLabel("0");
            lowStockValue = new JLabel("0");
            vehiclesWaitingValue = new JLabel("0");
            sealedCoilsValue = new JLabel("0");
            looseCoilsValue = new JLabel("0");
            sealedTonnageValue = new JLabel("0 Ton");
            looseTonnageValue = new JLabel("0 Ton");
            // Dashboard v2 additions
            overdueOrdersValue = new JLabel("0");
            dueTodayValue = new JLabel("0");
            dueIn2DaysValue = new JLabel("0");
        }

        // --- HERO PANEL (Premium ERP Banner Redesign) ---
        JPanel heroPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                Color c1 = new Color(22, 36, 71);
                Color c2 = new Color(9, 18, 37);
                GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, w, h, 32, 32);
                // Draw thin translucent white border
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(2.0f));
                g2d.drawRoundRect(1, 1, w - 3, h - 3, 28, 28);
            }
        };
        heroPanel.setLayout(new BorderLayout());
        // The banner needs enough vertical room for the title, subtitle, and
        // action buttons. At 170px the BoxLayout clipped the buttons.
        heroPanel.setPreferredSize(new Dimension(0, 250));
        heroPanel.setOpaque(false);
        heroPanel.setBorder(BorderFactory.createEmptyBorder(22, 35, 22, 35));

        // --- HERO LEFT: Title, Subtitle, Buttons (65%) ---
        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));
        heroLeft.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JLabel welcomeLabel = new JLabel("Welcome Back, " + username);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subWelcomeLabel = new JLabel("Manufacturing Intelligence Dashboard");
        subWelcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subWelcomeLabel.setForeground(new Color(180, 185, 200));
        subWelcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subSubWelcomeLabel = new JLabel("Live ERP Monitoring • Production • Dispatch • Inventory • Analytics");
        subSubWelcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subSubWelcomeLabel.setForeground(new Color(210, 210, 210));
        subSubWelcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        heroLeft.add(welcomeLabel);
        heroLeft.add(Box.createVerticalStrut(5));
        heroLeft.add(subWelcomeLabel);
        heroLeft.add(subSubWelcomeLabel);
        heroLeft.add(Box.createVerticalStrut(18));

        JPanel heroButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        heroButtons.setOpaque(false);
        heroButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroButtons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JButton heroAddStockBtn = new JButton("➕  Add Stock");
        JButton heroProductionBtn = new JButton("🏭  Production");
        JButton heroDispatchBtn = new JButton("🚚  Dispatch");
        JButton heroViewStockBtn = new JButton("📊  View Stock");
        JButton heroResetBtn = null;
        boolean showReset = userRole.equalsIgnoreCase("ADMIN") || userRole.equalsIgnoreCase("OWNER");
        JButton[] heroBtns;
        if (showReset) {
            heroResetBtn = new JButton("🗑  Reset DB");
            heroBtns = new JButton[] { heroAddStockBtn, heroProductionBtn, heroDispatchBtn, heroViewStockBtn, heroResetBtn };
        } else {
            heroBtns = new JButton[] { heroAddStockBtn, heroProductionBtn, heroDispatchBtn, heroViewStockBtn };
        }
        Font heroBtnFont = new Font("Segoe UI", Font.BOLD, 18);
        Color heroBtnColor = new Color(37, 99, 235);
        for (JButton btn : heroBtns) {
            btn.setFont(heroBtnFont);
            // Red for Reset DB, blue for others
            if (btn == heroResetBtn) {
                btn.setBackground(new Color(220, 38, 38));
            } else {
                btn.setBackground(heroBtnColor);
            }
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            // Disable default Swing content area and opacity
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBorderPainted(false);
            btn.setMargin(new Insets(0, 18, 0, 18));
            btn.setPreferredSize(new Dimension(190, 54));
            btn.setMaximumSize(new Dimension(190, 54));
            btn.setMinimumSize(new Dimension(190, 54));
            btn.setBorder(BorderFactory.createEmptyBorder(8,22,8,22));

            btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                public void update(Graphics g, JComponent c) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

                    g2.setColor(btn.getBackground());
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 40, 40);

                    g2.setColor(new Color(255,255,255,45));
                    g2.drawRoundRect(0, 0, c.getWidth()-1, c.getHeight()-1, 40, 40);

                    g2.dispose();
                    super.paint(g, c);
                }
            });
            // Subtle hover effect: brighten background on mouseEntered, restore on mouseExited
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                private Color origBg = btn.getBackground();
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    btn.setBackground(brighten(origBg, 0.11f));
                    btn.repaint();
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    btn.setBackground(origBg);
                    btn.repaint();
                }
            });
        }
        heroButtons.add(heroAddStockBtn);
        heroButtons.add(heroProductionBtn);
        heroButtons.add(heroDispatchBtn);
        heroButtons.add(heroViewStockBtn);
        if (showReset) {
            heroButtons.add(heroResetBtn);
        }
        heroLeft.add(heroButtons);

        // --- HERO RIGHT: Banner Image (optional) ---
        JLabel bannerImageLabel;
        try {
            java.io.File bannerFile = resolveAssetFile("hero_bg.png");
            if (bannerFile != null) {
                ImageIcon icon = new ImageIcon(bannerFile.getPath());
                Image img = icon.getImage().getScaledInstance(360, 170, Image.SCALE_SMOOTH);
                bannerImageLabel = new JLabel(new ImageIcon(img));
            } else {
                bannerImageLabel = new JLabel();
            }
        } catch (Exception ex) {
            bannerImageLabel = new JLabel();
        }
        bannerImageLabel.setOpaque(false);
        bannerImageLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        // Compose two-column layout for heroPanel
        JPanel heroMain = new JPanel(new BorderLayout());
        heroMain.setOpaque(false);
        heroMain.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        // Left (65%)
        heroMain.add(heroLeft, BorderLayout.CENTER);
        // Right (banner image)
        JPanel imageWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        imageWrap.setOpaque(false);
        imageWrap.setPreferredSize(new Dimension(400, 1));
        imageWrap.add(bannerImageLabel);
        heroMain.add(imageWrap, BorderLayout.EAST);
        heroPanel.add(heroMain, BorderLayout.CENTER);

        // --- INVENTORY SUMMARY CARD ---
        JPanel inventorySummaryCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            }
        };
        inventorySummaryCard.setLayout(new BorderLayout());
        inventorySummaryCard.setOpaque(false);
        inventorySummaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(240, 240, 240), 1, true),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)));
        JLabel invTitle = new JLabel("INVENTORY SUMMARY");
        invTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        invTitle.setForeground(new Color(36, 99, 235));
        invTitle.setBorder(BorderFactory.createEmptyBorder(0, 2, 8, 0));
        inventorySummaryCard.add(invTitle, BorderLayout.NORTH);
        JPanel inventoryGrid = new JPanel(new GridLayout(1, 6, 10, 0));
        inventoryGrid.setOpaque(false);
        // Use class fields for sealed/loose tonnage and coils
        inventoryGrid.add(createSummaryCard("Total Coils", availableCoilsValue, "📦"));
        inventoryGrid.add(createSummaryCard("Sealed Coils", sealedCoilsValue, "🔒"));
        inventoryGrid.add(createSummaryCard("Loose Coils", looseCoilsValue, "♻️"));
        inventoryGrid.add(createSummaryCard("Total Tonnage", totalStockValue, "⚖️"));
        inventoryGrid.add(createSummaryCard("Sealed Tonnage", sealedTonnageValue, "🔒"));
        inventoryGrid.add(createSummaryCard("Loose Tonnage", looseTonnageValue, "♻️"));
        inventorySummaryCard.add(inventoryGrid, BorderLayout.CENTER);

        // --- LIVE OPERATIONS CARD ---
        JPanel liveOpsCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            }
        };
        liveOpsCard.setLayout(new BorderLayout());
        liveOpsCard.setOpaque(false);
        liveOpsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(240, 240, 240), 1, true),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)));
        JLabel opsTitle = new JLabel("LIVE OPERATIONS");
        opsTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        opsTitle.setForeground(new Color(36, 99, 235));
        opsTitle.setBorder(BorderFactory.createEmptyBorder(0, 2, 8, 0));
        liveOpsCard.add(opsTitle, BorderLayout.NORTH);
        JPanel liveOpsGrid = new JPanel(new GridLayout(2, 4, 20, 20));
        liveOpsGrid.setOpaque(false);
        liveOpsGrid.add(createSummaryCard("Today's Production", productionValue, "🏭"));
        liveOpsGrid.add(createSummaryCard("Today's Dispatch", dispatchValue, "🚚"));
        liveOpsGrid.add(createSummaryCard("Pending Dispatch", pendingDispatchValue, "⏳"));
        liveOpsGrid.add(createSummaryCard("Vehicles Waiting", vehiclesWaitingValue, "🚛"));
        // New v2 summary cards:
        liveOpsGrid.add(createSummaryCard("Overdue Orders", overdueOrdersValue, "🔴"));
        liveOpsGrid.add(createSummaryCard("Due Today", dueTodayValue, "🟠"));
        liveOpsGrid.add(createSummaryCard("Due In 2 Days", dueIn2DaysValue, "🟡"));
        liveOpsGrid.add(createSummaryCard("System Status", reportsValue, "🟢"));
        liveOpsCard.add(liveOpsGrid, BorderLayout.CENTER);

        // --- Main Dashboard Vertical Stack ---
        JPanel dashboardMain = new JPanel();
        dashboardMain.setOpaque(false);
        dashboardMain.setLayout(new BoxLayout(dashboardMain, BoxLayout.Y_AXIS));
        dashboardMain.setAlignmentX(Component.LEFT_ALIGNMENT);
        dashboardMain.setAlignmentY(Component.TOP_ALIGNMENT);
        dashboardMain.add(inventorySummaryCard);
        dashboardMain.add(Box.createVerticalStrut(8));
        dashboardMain.add(liveOpsCard);
        dashboardMain.add(Box.createVerticalStrut(8));
        productionPanel = new ProductionPanel();
        productionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, productionPanel.getPreferredSize().height));
        dashboardMain.add(productionPanel);
        dashboardMain.add(Box.createVerticalStrut(8));
        RecentActivityPanel recentPanel = new RecentActivityPanel();
        dashboardMain.add(recentPanel);

        // --- Compose Dashboard Content ---
        JPanel dashboardContent = new JPanel();
        dashboardContent.setOpaque(false);
        dashboardContent.setLayout(new BorderLayout());
        dashboardContent.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));
        
        dashboardContent.add(heroPanel, BorderLayout.NORTH);
        dashboardContent.add(dashboardMain, BorderLayout.CENTER);

        JScrollPane dashboardScroll = new JScrollPane(dashboardContent);
        dashboardScroll.setBorder(null);
        dashboardScroll.getViewport().setBackground(new Color(236, 240, 245));
        dashboardScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        dashboardScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        dashboardScroll.getVerticalScrollBar().setUnitIncrement(20);
        dashboardScroll.getHorizontalScrollBar().setUnitIncrement(20);
        
        
        
        dashboardPanel.add(dashboardScroll, BorderLayout.CENTER);
        centerPanel.add(dashboardPanel, BorderLayout.CENTER);

        // --- Split Pane Layout ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, centerPanel);
        splitPane.setDividerLocation(EXPANDED_WIDTH-20);
        splitPane.setDividerSize(2);
        splitPane.setEnabled(false);
        splitPane.setBorder(null);
        add(headerPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        // Sidebar collapsible logic
        menuButton.addActionListener(e -> {
            sidebarCollapsed[0] = !sidebarCollapsed[0];
            boolean collapsed = sidebarCollapsed[0];
            int width = collapsed ? COLLAPSED_WIDTH : EXPANDED_WIDTH;
            sidebar.setPreferredSize(new Dimension(width, 0));
            sidebar.setMinimumSize(new Dimension(width, 0));
            sidebar.setMaximumSize(new Dimension(width, Integer.MAX_VALUE));
            sidebarTop.setVisible(!collapsed);
            // For each sidebar button, set text and alignment
            String[] fullTexts = {
                "📦  Add Stock",
                "👥  Customer Management",
                "🏭  Production",
                "⏳  Production Queue",
                "📈  Production History",
                "🚛  Dispatch Queue",
                "🚚  Dispatch",
                "🧵  Dispatch & sale",
                "💰  Financial Dashboard",
                "📋  Dispatch History",
                "📊  View Stock",
                "⚠️  Low Stock Center",
                "📄  Export Reports"
            };
            for (int i = 0; i < buttons.length; i++) {
                JButton btn = buttons[i];
                if (collapsed) {
                    String txt = fullTexts[i];
                    int idx = txt.indexOf("  ");
                    String icon = idx > 0 ? txt.substring(0, idx) : txt;
                    btn.setText(icon);
                    btn.setHorizontalAlignment(SwingConstants.CENTER);
                    btn.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
                    btn.setPreferredSize(new Dimension(52, 52));
                    btn.setMaximumSize(new Dimension(60, 60));
                } else {
                    btn.setText(fullTexts[i]);
                    btn.setHorizontalAlignment(SwingConstants.LEFT);
                    btn.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 22));
                    btn.setPreferredSize(new Dimension(270, 60));
                    btn.setMaximumSize(new Dimension(270, 60));
                }
            }
            // Hide sidebar button panel padding when collapsed
            sidebarButtonPanel.setBorder(BorderFactory.createEmptyBorder(collapsed ? 8 : 20, 0, collapsed ? 8 : 20, 0));
            // Hide sidebar texts (title/subtitle) when collapsed
            for (JLabel l : sideTexts) l.setVisible(!collapsed);
            // Update sidebar and split pane
            sidebar.revalidate();
            sidebar.repaint();
            splitPane.setDividerLocation(width-20);
            splitPane.revalidate();
            splitPane.repaint();
        });

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setBackground(new Color(17, 24, 39));
        footer.setPreferredSize(new Dimension(footer.getPreferredSize().width, 38));
        JLabel footerLabel = new JLabel("Powered by NeuroForge AI • Manufacturing Intelligence Platform");
        footerLabel.setForeground(Color.WHITE);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        footer.add(footerLabel);
        add(footer, BorderLayout.SOUTH);

        // Attach ActionListeners (preserve logic)
        addBtn.addActionListener(e -> new AddStockForm().setVisible(true));
        productionBtn.addActionListener(e -> new ProductionForm().setVisible(true));
        productionQueueBtn.addActionListener(e -> new ProductionQueue().setVisible(true));
        productionhistoryBtn.addActionListener(e -> new Productionhistory().setVisible(true));
        dispatchQueueBtn.addActionListener(e -> new DispatchQueue().setVisible(true));
        dispatchBtn.addActionListener(e -> new DispatchForm().setVisible(true));
        saleBtn.addActionListener(e -> new SaleForm().setVisible(true));
        financialBtn.addActionListener(e -> new FinancialDashboard().setVisible(true));
        customerBtn.addActionListener(e -> new CustomerManagement().setVisible(true));
        lowStockBtn.addActionListener(e -> new LowStockCenter().setVisible(true));
        reportsBtn.addActionListener(e -> new ExportReports().setVisible(true));
        dispatchhistoryBtn.addActionListener(e -> new Dispatchhistory().setVisible(true));
        viewBtn.addActionListener(e -> new ViewStock().setVisible(true));

        // Attach Hero Quick Action listeners (preserve logic)
        heroAddStockBtn.addActionListener(e -> new AddStockForm().setVisible(true));
        heroProductionBtn.addActionListener(e -> new ProductionForm().setVisible(true));
        heroDispatchBtn.addActionListener(e -> new DispatchForm().setVisible(true));
        heroViewStockBtn.addActionListener(e -> new ViewStock().setVisible(true));
        if (heroResetBtn != null) {
            heroResetBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Reset the database?\n\nThis will permanently delete all Stock, Production, Dispatch and Queue data.",
                    "Confirm Reset Database",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    Connection conn = null;
                    Statement stmt = null;
                    try {
                        conn = DatabaseConnection.getConnection();
                        conn.setAutoCommit(false);
                        stmt = conn.createStatement();
                        stmt.execute("SET FOREIGN_KEY_CHECKS=0;");
                        // Improved truncate order to handle dependent items first
                        stmt.execute("TRUNCATE TABLE production_queue_items;");
                        stmt.execute("TRUNCATE TABLE dispatch_queue_items;");
                        stmt.execute("TRUNCATE TABLE production_history_items;");
                        stmt.execute("TRUNCATE TABLE dispatch_history_items;");
                        stmt.execute("TRUNCATE TABLE stock;");
                        stmt.execute("TRUNCATE TABLE production_history;");
                        stmt.execute("TRUNCATE TABLE production_queue;");
                        stmt.execute("TRUNCATE TABLE dispatch_history;");
                        stmt.execute("TRUNCATE TABLE dispatch_queue;");
                        stmt.execute("SET FOREIGN_KEY_CHECKS=1;");
                        conn.commit();
                        Dashboard.refreshDashboard();
                        JOptionPane.showMessageDialog(this, "Database reset successfully.");
                    } catch (Exception ex) {
                        try {
                            if (stmt != null) stmt.execute("SET FOREIGN_KEY_CHECKS=1;");
                        } catch (Exception ignore) {}
                        JOptionPane.showMessageDialog(this, "Error resetting database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        ex.printStackTrace();
                        try {
                            if (conn != null) conn.rollback();
                        } catch (Exception ignore) {}
                    } finally {
                        try { if (stmt != null) stmt.close(); } catch (Exception ignore) {}
                        try { if (conn != null) conn.setAutoCommit(true); } catch (Exception ignore) {}
                    }
                }
            });
        }

        loadDashboardStatistics();
        Timer dashboardRefreshTimer = new Timer(3000, e -> loadDashboardStatistics());
        dashboardRefreshTimer.start();
    }

    /**
     * Default constructor: ADMIN access.
     * (For legacy code. Prefer new Dashboard(username, userRole) for role-based
     * access.)
     */
    public Dashboard() {
        this("Administrator", "ADMIN");
    }

    private JPanel createInfoCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(255, 255, 255));
        card.setPreferredSize(new Dimension(280, 180));
        card.setMaximumSize(new Dimension(280, 180));
        card.setMinimumSize(new Dimension(280, 180));
        // Set compound border with line and padding
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225,230,240),1,true),
                BorderFactory.createEmptyBorder(20,20,20,20)
        ));

        // Emoji icon mapping
        String emoji = "";
        switch (title) {
            case "Total Stock":
                emoji = "📦";
                break;
            case "Today's Production":
                emoji = "🏭";
                break;
            case "Today's Dispatch":
                emoji = "🚚";
                break;
            case "Pending Dispatch":
                emoji = "⏳";
                break;
            case "Vehicles Waiting":
                emoji = "🚛";
                break;
            case "System Status":
                emoji = "🟢";
                break;
            case "Available Coils":
                emoji = "🧵";
                break;
            case "Partially Used":
                emoji = "♻️";
                break;
            case "Finished Coils":
                emoji = "✅";
                break;
            case "Low Stock Alert":
                emoji = "⚠️";
                break;
            default:
                emoji = "ℹ️";
        }
        JLabel iconLabel = new JLabel(emoji);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(new Color(50, 65, 85));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        valueLabel.setForeground(new Color(15, 23, 42));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(valueLabel);

        card.add(Box.createVerticalGlue());

        // --- Make KPI card clickable and interactive ---
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            Color origBg = card.getBackground();

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(239,246,255));
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(59,130,246), 1, true),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
                card.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(origBg);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(225,230,240),1,true),
                        BorderFactory.createEmptyBorder(20,20,20,20)
                ));
                card.repaint();
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                switch (title) {
                    case "Total Stock":
                    case "Available Coils":
                    case "Partially Used":
                    case "Finished Coils":
                    case "Low Stock Alert":
                        new ViewStock().setVisible(true);
                        break;
                    case "Today's Production":
                        new Productionhistory().setVisible(true);
                        break;
                    case "Today's Dispatch":
                        new Dispatchhistory().setVisible(true);
                        break;
                    case "Pending Dispatch":
                        new DispatchQueue().setVisible(true);
                        break;
                    case "Vehicles Waiting":
                        new DispatchQueue().setVisible(true);
                        break;
                    case "System Status":
                        JOptionPane.showMessageDialog(card, "System is Online");
                        break;
                    default:
                        // do nothing
                }
            }
        });

        return card;
    }

    private void loadDashboardStatistics() {
        // Ensure this runs on the EDT for UI reliability
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::loadDashboardStatistics);
            return;
        }
        totalStockValue.setText("Loading...");
        productionValue.setText("Loading...");
        dispatchValue.setText("Loading...");
        pendingDispatchValue.setText("Loading...");
        reportsValue.setText("Loading...");
        vehiclesWaitingValue.setText("Loading...");
        // Set loading for inventory summary fields
        if (sealedCoilsValue != null) sealedCoilsValue.setText("Loading...");
        if (looseCoilsValue != null) looseCoilsValue.setText("Loading...");
        if (sealedTonnageValue != null) sealedTonnageValue.setText("Loading...");
        if (looseTonnageValue != null) looseTonnageValue.setText("Loading...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Query for vehicles waiting in dispatch_queue
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM dispatch_queue WHERE status='Waiting' OR status='waiting'");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    vehiclesWaitingValue.setText(String.valueOf(rs.getInt(1)));
                } else {
                    vehiclesWaitingValue.setText("0");
                }
            } catch (Exception ex) {
                vehiclesWaitingValue.setText("0");
                ex.printStackTrace();
            }
            int stockCount = 0;
            int productionCount = 0;
            int dispatchCount = 0;
            int pendingDispatchCount = 0;
            // Query for stock count
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM stock");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stockCount = rs.getInt(1);
                }
            }
            // Query for sealed coils count
            try (PreparedStatement ps = conn
                    .prepareStatement("SELECT COUNT(*) FROM stock WHERE coil_status='SEALED COIL'");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    sealedCoilsValue.setText(String.valueOf(rs.getInt(1)));
            }
            // Query for loose coils count (not sealed)
            try (PreparedStatement ps = conn
                    .prepareStatement("SELECT COUNT(*) FROM stock WHERE coil_status<>'SEALED COIL'");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    looseCoilsValue.setText(String.valueOf(rs.getInt(1)));
            }
            // Query for sealed tonnage
            try (PreparedStatement ps = conn
                    .prepareStatement("SELECT IFNULL(SUM(balance_weight),0) FROM stock WHERE coil_status='SEALED COIL'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double sealedKg = rs.getDouble(1);
                    sealedTonnageValue.setText(String.format("%.2f Ton", sealedKg / 1000.0));
                }
            }
            // Query for loose tonnage (not sealed)
            try (PreparedStatement ps = conn
                    .prepareStatement("SELECT IFNULL(SUM(balance_weight),0) FROM stock WHERE coil_status<>'SEALED COIL'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double looseKg = rs.getDouble(1);
                    looseTonnageValue.setText(String.format("%.2f Ton", looseKg / 1000.0));
                }
            }
            // Set total coils to stockCount (not just sealed)
            availableCoilsValue.setText(String.valueOf(stockCount));

            try (PreparedStatement ps = conn
                    .prepareStatement("SELECT COUNT(*) FROM stock WHERE coil_status='PARTIALLY USED'");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    partialCoilsValue.setText(String.valueOf(rs.getInt(1)));
            }

            try (PreparedStatement ps = conn
                    .prepareStatement("SELECT COUNT(*) FROM stock WHERE coil_status='FINISHED COIL'");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    finishedCoilsValue.setText(String.valueOf(rs.getInt(1)));
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM stock WHERE balance_weight < 500");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    lowStockValue.setText(String.valueOf(rs.getInt(1)));
            }
            // Query for total stock weight (kg)
            double totalStockKg = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT IFNULL(SUM(balance_weight),0) FROM stock");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalStockKg = rs.getDouble(1);
                }
            }

            // Query for today's production count
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM production_history WHERE production_date >= CURDATE() AND production_date < DATE_ADD(CURDATE(), INTERVAL 1 DAY)");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    productionCount = rs.getInt(1);
                }
            }
            // Query for today's dispatch count
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM dispatch_history WHERE dispatch_date >= CURDATE() AND dispatch_date < DATE_ADD(CURDATE(), INTERVAL 1 DAY)");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dispatchCount = rs.getInt(1);
                }
            }
            // Query for pending dispatch count (productions not yet dispatched)
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) " +
                            "FROM production_history p " +
                            "LEFT JOIN dispatch_history d " +
                            "ON p.id = d.production_id " +
                            "WHERE d.production_id IS NULL");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    pendingDispatchCount = rs.getInt(1);
                }
            }
            totalStockValue.setText(String.format("%.2f Ton", totalStockKg / 1000.0));
            productionValue.setText(String.valueOf(productionCount));
            dispatchValue.setText(String.valueOf(dispatchCount));
            pendingDispatchValue.setText(String.valueOf(pendingDispatchCount));
            reportsValue.setText("Online");
            notificationMenu.removeAll();
            int notify = 0;
            int low = Integer.parseInt(lowStockValue.getText().replaceAll("\\D", "0"));
            int pending = Integer.parseInt(pendingDispatchValue.getText().replaceAll("\\D", "0"));
            int waiting = Integer.parseInt(vehiclesWaitingValue.getText().replaceAll("\\D", "0"));
            // --- New overdue/due notifications ---
            int overdueOrders = 0;
            int dueTodayOrders = 0;
            int dueIn2DaysOrders = 0;
            // Overdue: dispatch_due_date < CURDATE() and status != COMPLETED
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM production_queue WHERE dispatch_due_date < CURDATE() AND status <> 'COMPLETED'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) overdueOrders = rs.getInt(1);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            // Due today: dispatch_due_date = CURDATE() and status != COMPLETED
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM production_queue WHERE dispatch_due_date = CURDATE() AND status <> 'COMPLETED'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) dueTodayOrders = rs.getInt(1);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            // Due in 2 days: dispatch_due_date between CURDATE() and DATE_ADD(CURDATE(), INTERVAL 2 DAY) and status != COMPLETED
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM production_queue WHERE dispatch_due_date > CURDATE() AND dispatch_due_date <= DATE_ADD(CURDATE(), INTERVAL 2 DAY) AND status <> 'COMPLETED'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) dueIn2DaysOrders = rs.getInt(1);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            // Set new summary card values
            overdueOrdersValue.setText(String.valueOf(overdueOrders));
            dueTodayValue.setText(String.valueOf(dueTodayOrders));
            dueIn2DaysValue.setText(String.valueOf(dueIn2DaysOrders));
            // Add notifications for new queries
            if (overdueOrders > 0) {
                notificationMenu.add(new JMenuItem("🔴 Overdue Orders : " + overdueOrders));
                notify++;
            }
            if (dueTodayOrders > 0) {
                notificationMenu.add(new JMenuItem("🟠 Due Today : " + dueTodayOrders));
                notify++;
            }
            if (dueIn2DaysOrders > 0) {
                notificationMenu.add(new JMenuItem("🟡 Due In 2 Days : " + dueIn2DaysOrders));
                notify++;
            }
            // Existing notifications
            if (low > 0) {
                notificationMenu.add(new JMenuItem("⚠ Low Stock : " + low));
                notify++;
            }
            if (pending > 0) {
                notificationMenu.add(new JMenuItem("🚚 Pending Dispatch : " + pending));
                notify++;
            }
            if (waiting > 0) {
                notificationMenu.add(new JMenuItem("🚛 Vehicles Waiting : " + waiting));
                notify++;
            }
            if (notify == 0) {
                JMenuItem m = new JMenuItem("No new notifications");
                m.setEnabled(false);
                notificationMenu.add(m);
            }
            bellButton.setText("🔔 " + notify);

            // Query today's dispatch tonnage
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT IFNULL(SUM(weight),0) FROM dispatch_history WHERE dispatch_date >= CURDATE() AND dispatch_date < DATE_ADD(CURDATE(), INTERVAL 1 DAY)");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dailyDispatchTonnageValue.setText(String.format("%.2f Ton", rs.getDouble(1) / 1000.0));
                }
            }

            double totalSales = 0;
            double totalPurchase = 0;

            // Query total sales (try total_amount first, fallback to weight*rate)
            boolean gotTotalSales = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT IFNULL(SUM(total_amount),0) FROM dispatch_history");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalSales = rs.getDouble(1);
                    gotTotalSales = true;
                }
            } catch (Exception ex) {
                System.out.println("Error querying total sales (total_amount):");
                ex.printStackTrace();
            }
            if (!gotTotalSales) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT IFNULL(SUM(weight * rate),0) FROM dispatch_history");
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalSales = rs.getDouble(1);
                    }
                } catch (Exception ex) {
                    System.out.println("Error querying total sales (weight*rate):");
                    ex.printStackTrace();
                }
            }

            // Query total purchase (try total_amount first, fallback to weight*rate)
            boolean gotTotalPurchase = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT IFNULL(SUM(total_amount),0) FROM stock");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalPurchase = rs.getDouble(1);
                    gotTotalPurchase = true;
                }
            } catch (Exception ex) {
                System.out.println("Error querying total purchase (total_amount):");
                ex.printStackTrace();
            }
            if (!gotTotalPurchase) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT IFNULL(SUM(weight * rate),0) FROM stock");
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalPurchase = rs.getDouble(1);
                    }
                } catch (Exception ex) {
                    System.out.println("Error querying total purchase (weight*rate):");
                    ex.printStackTrace();
                }
            }

            monthlySalesValue.setText(
                    String.format("Sales: ₹%,.2f    Purchase: ₹%,.2f", totalSales, totalPurchase));


        } catch (Exception ex) {
            ex.printStackTrace();
            reportsValue.setText("Offline");
            pendingDispatchValue.setText("0");
            dailyDispatchTonnageValue.setText("0 Ton");
            monthlySalesValue.setText("₹0 / ₹0");
            vehiclesWaitingValue.setText("0");
            if (sealedCoilsValue != null) sealedCoilsValue.setText("0");
            if (looseCoilsValue != null) looseCoilsValue.setText("0");
            if (sealedTonnageValue != null) sealedTonnageValue.setText("0 Ton");
            if (looseTonnageValue != null) looseTonnageValue.setText("0 Ton");
        }
    }

    public static void refreshDashboard() {
        if (instance != null) {
            SwingUtilities.invokeLater(() -> instance.loadDashboardStatistics());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }

    // --- Polished ERP summary card ---
    private JPanel createSummaryCard(String title, JLabel value, String icon) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 240), 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        card.setPreferredSize(new Dimension(170, 120));
        card.setMaximumSize(new Dimension(170, 120));
        card.setMinimumSize(new Dimension(170, 120));
        card.setOpaque(true);
        // Icon: use image if available, fallback to emoji string
        JLabel iconLabel;
        String imgFile = null;
        if (title.equals("Total Coils")) imgFile = "icon_stock.png";
        else if (title.equals("Sealed Coils")) imgFile = "icon_lock.png";
        else if (title.equals("Loose Coils")) imgFile = "icon_recycle.png";
        else if (title.equals("Total Tonnage")) imgFile = "icon_weight.png";
        else if (title.equals("Sealed Tonnage")) imgFile = "icon_lock.png";
        else if (title.equals("Loose Tonnage")) imgFile = "icon_recycle.png";
        else if (title.equals("Today's Production")) imgFile = "icon_factory.png";
        else if (title.equals("Today's Dispatch")) imgFile = "icon_dispatch.png";
        else if (title.equals("Pending Dispatch")) imgFile = "icon_pending.png";
        else if (title.equals("Vehicles Waiting")) imgFile = "icon_truck.png";
        ImageIcon iconImg = null;
        if (imgFile != null) {
            try {
                java.io.File img = resolveAssetFile(imgFile);
                if (img != null) {
                    ImageIcon base = new ImageIcon(img.getPath());
                    Image scaled = base.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                    iconImg = new ImageIcon(scaled);
                }
            } catch (Exception ex) {
                iconImg = null;
            }
        }
        if (iconImg != null) {
            iconLabel = new JLabel(iconImg);
        } else {
            iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        }
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(5));
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        // Value
        value.setFont(new Font("Segoe UI", Font.BOLD, 22));
        value.setForeground(new Color(36, 99, 235));
        value.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(value);
        card.add(Box.createVerticalGlue());
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Add hover effect for summary card
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            Color origBg = card.getBackground();
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(248,250,252));
                card.repaint();
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(origBg);
                card.repaint();
            }
        });
        return card;
    }
    // Utility: brighten a color by a factor (0.0-1.0)
    private static Color brighten(Color color, float factor) {
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();
        int i = (int)(1.0/(1.0-factor));
        if ( r == 0 && g == 0 && b == 0 ) {
            return new Color(i, i, i, a);
        }
        if ( r > 0 && r < i ) r = i;
        if ( g > 0 && g < i ) g = i;
        if ( b > 0 && b < i ) b = i;
        return new Color(
            Math.min((int)(r/(1.0-factor)),255),
            Math.min((int)(g/(1.0-factor)),255),
            Math.min((int)(b/(1.0-factor)),255),
            a
        );
    }

    private static java.io.File resolveAssetFile(String fileName) {
        String[] candidates = {
            "assets/icons/" + fileName,
            "assets/" + fileName,
            fileName
        };
        for (String path : candidates) {
            java.io.File f = new java.io.File(path);
            if (f.exists() && f.isFile()) {
                return f;
            }
        }
        return null;
    }
}
