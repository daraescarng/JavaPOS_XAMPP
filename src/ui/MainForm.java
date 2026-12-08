
package ui;

import config.DBConnection;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class MainForm extends JFrame {

    private final int userId;
    private final String role;
    private final String fullName;

    private JLabel lblProducts;
    private JLabel lblSales;
    private JLabel lblLowStock;
    private JLabel lblOutOfStock;
    private JLabel lblStatus;

    private JButton btnProducts;
    private JButton btnNewSale;
    private JButton btnSalesReport;
    private JButton btnLogout;
    private JButton btnExit;

    private JTable inventoryTable;
    private DefaultTableModel inventoryModel;
    private Timer refreshTimer;

    // ARCADE COLOR PALETTE
    private final Color DARK = new Color(8, 11, 22);
    private final Color PANEL = new Color(17, 19, 43);
    private final Color CARD = new Color(23, 27, 48);
    private final Color CYAN = new Color(34, 211, 238);
    private final Color PURPLE = new Color(124, 58, 237);
    private final Color NEON = new Color(192, 132, 252);
    private final Color GREEN = new Color(74, 222, 128);
    private final Color YELLOW = new Color(250, 204, 21);
    private final Color RED = new Color(251, 113, 133);
    private final Color MUTED = new Color(165, 180, 213);

    public MainForm(int userId, String fullName, String role) {

        this.userId = userId;
        this.fullName = fullName;
        this.role = role;

        initComponents();
        refreshDashboard();

        // AUTOMATIC REFRESH EVERY 5 SECONDS
        refreshTimer = new Timer(5000, e -> refreshDashboard());
        refreshTimer.start();
    }

    private void initComponents() {

        setTitle("JavaPOS | Arcade Command Center");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(950, 650));

        JPanel mainPanel = new JPanel(new BorderLayout(18, 18));
        mainPanel.setBackground(DARK);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // TOP HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        brand.add(createLabel(
            "J A V A P O S", 30, CYAN, Font.BOLD
        ));

        brand.add(createLabel(
            "D A S H B O A R D",
            12, NEON, Font.BOLD
        ));

        JPanel userPanel = new JPanel();
        userPanel.setOpaque(false);
        userPanel.setLayout(
            new BoxLayout(userPanel, BoxLayout.Y_AXIS)
        );

        JLabel online = createLabel(
            "\u25CF SYSTEM ONLINE", 13, GREEN, Font.BOLD
        );

        JLabel user = createLabel(
            fullName + " | " + role,
            13, MUTED, Font.PLAIN
        );

        online.setAlignmentX(Component.RIGHT_ALIGNMENT);
        user.setAlignmentX(Component.RIGHT_ALIGNMENT);

        userPanel.add(online);
        userPanel.add(Box.createVerticalStrut(6));
        userPanel.add(user);

        header.add(brand, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(PANEL);
        sidebar.setPreferredSize(new Dimension(235, 600));
        sidebar.setBorder(new EmptyBorder(22, 15, 22, 15));

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

      

        sidebar.add(Box.createVerticalStrut(20));

        JButton btnDashboard = createButton(
            "01  DASHBOARD", PURPLE, Color.WHITE
        );

        btnProducts = createButton(
            "02  PRODUCTS", CARD, CYAN
        );

        btnNewSale = createButton(
            "03  NEW SALE", CARD, CYAN
        );

        btnSalesReport = createButton(
            "04  SALES REPORT", CARD, CYAN
        );

        btnLogout = createButton(
            "05  LOGOUT", CARD, YELLOW
        );

        btnExit = createButton(
            "06  EXIT", CARD, RED
        );

        JButton[] menuButtons = {
            btnDashboard,
            btnProducts,
            btnNewSale,
            btnSalesReport,
            btnLogout,
            btnExit
        };

        for (JButton button : menuButtons) {

            button.setAlignmentX(Component.LEFT_ALIGNMENT);

            button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48)
            );

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(12));
        }

        sidebar.add(Box.createVerticalGlue());

       

        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(createLabel(
            "<html>Project by<br>Dara San E. Arong</html>",
            12, NEON, Font.PLAIN
        ));

        mainPanel.add(sidebar, BorderLayout.WEST);

        // DASHBOARD CONTENT
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);

        JPanel upperPanel = new JPanel();
        upperPanel.setOpaque(false);
        upperPanel.setLayout(
            new BoxLayout(upperPanel, BoxLayout.Y_AXIS)
        );

        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setOpaque(false);

        JPanel welcomeText = new JPanel();
        welcomeText.setOpaque(false);
        welcomeText.setLayout(
            new BoxLayout(welcomeText, BoxLayout.Y_AXIS)
        );

        welcomeText.add(createLabel(
            "\u25CF " + role + " ACCESS",
            13, CYAN, Font.BOLD
        ));

        welcomeText.add(Box.createVerticalStrut(5));

        welcomeText.add(createLabel(
            "COMMAND CENTER",
            30, Color.WHITE, Font.BOLD
        ));

        welcomeText.add(Box.createVerticalStrut(5));

        welcomeText.add(createLabel(
            "Welcome back, " + fullName + "!",
            14, MUTED, Font.PLAIN
        ));

        JButton btnRefresh = createButton(
            "REFRESH", CARD, CYAN
        );

        btnRefresh.setPreferredSize(
            new Dimension(115, 40)
        );

        btnRefresh.addActionListener(e -> refreshDashboard());

        welcomePanel.add(welcomeText, BorderLayout.WEST);
        welcomePanel.add(btnRefresh, BorderLayout.EAST);

        upperPanel.add(welcomePanel);
        upperPanel.add(Box.createVerticalStrut(20));

        // STATISTICS CARDS
        JPanel stats = new JPanel(new GridLayout(2, 2, 15, 15));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(700, 210));

        lblProducts = createLabel("--", 32, CYAN, Font.BOLD);
        lblSales = createLabel("--", 32, GREEN, Font.BOLD);
        lblLowStock = createLabel("--", 32, YELLOW, Font.BOLD);
        lblOutOfStock = createLabel("--", 32, RED, Font.BOLD);

        stats.add(createCard(
            "01 / TOTAL PRODUCTS", lblProducts, CYAN
        ));

        stats.add(createCard(
            "02 / TOTAL SALES", lblSales, GREEN
        ));

        stats.add(createCard(
            "03 / LOW STOCK", lblLowStock, YELLOW
        ));

        stats.add(createCard(
            "04 / OUT OF STOCK", lblOutOfStock, RED
        ));

        upperPanel.add(stats);

        content.add(upperPanel, BorderLayout.NORTH);

        // INVENTORY STATUS PANEL
        JPanel inventoryPanel = new JPanel(new BorderLayout(10, 10));
        inventoryPanel.setBackground(PANEL);
        inventoryPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel inventoryHeader = new JPanel(new BorderLayout());
        inventoryHeader.setOpaque(false);

        inventoryHeader.add(createLabel(
            "LIVE INVENTORY STATUS",
            16, NEON, Font.BOLD
        ), BorderLayout.WEST);

        inventoryHeader.add(createLabel(
            "AUTO REFRESH: 5s",
            11, CYAN, Font.PLAIN
        ), BorderLayout.EAST);

        inventoryPanel.add(inventoryHeader, BorderLayout.NORTH);

        inventoryModel = new DefaultTableModel(
            new String[]{
                "BARCODE",
                "PRODUCT NAME",
                "STOCK",
                "STATUS"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 2 ? Integer.class : String.class;
            }
        };

        inventoryTable = new JTable(inventoryModel);

        inventoryTable.setBackground(CARD);
        inventoryTable.setForeground(Color.WHITE);
        inventoryTable.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        inventoryTable.setRowHeight(38);
        inventoryTable.setGridColor(new Color(45, 48, 75));
        inventoryTable.setShowVerticalLines(false);
        inventoryTable.setSelectionBackground(PURPLE);
        inventoryTable.setSelectionForeground(Color.WHITE);

        inventoryTable.getTableHeader().setBackground(PURPLE);
        inventoryTable.getTableHeader().setForeground(Color.WHITE);

        inventoryTable.getTableHeader().setFont(
            new Font("Consolas", Font.BOLD, 13)
        );

        inventoryTable.getTableHeader().setReorderingAllowed(false);
        inventoryTable.getTableHeader().setPreferredSize(
            new Dimension(0, 36)
        );

        // COLORED STOCK STATUS
        inventoryTable.getColumnModel()
            .getColumn(3)
            .setCellRenderer(new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
                ) {

                    super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column
                    );

                    setHorizontalAlignment(SwingConstants.CENTER);

                    setFont(new Font(
                        "Consolas", Font.BOLD, 13
                    ));

                    String status = String.valueOf(value);

                    setBackground(isSelected ? PURPLE : CARD);

                    if (status.equals("IN STOCK")) {
                     setForeground(GREEN);

                    } else if (status.equals("LOW STOCK")) {
                     setForeground(YELLOW);

                    } else {
                      setForeground(RED);
                    }

                    return this;
                }
            });

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CARD);

        inventoryPanel.add(scrollPane, BorderLayout.CENTER);

        content.add(inventoryPanel, BorderLayout.CENTER);

        // QUICK ACTION BUTTONS
        JPanel quickActions = new JPanel(new GridLayout(1, 2, 15, 0));
        quickActions.setOpaque(false);

        JButton quickSale = createButton(
            "START NEW SALE  >", PURPLE, Color.WHITE
        );

        JButton quickInventory = createButton(
            "VIEW INVENTORY  >",
            new Color(22, 78, 99), CYAN
        );

        quickActions.add(quickSale);
        quickActions.add(quickInventory);

        content.add(quickActions, BorderLayout.SOUTH);

        mainPanel.add(content, BorderLayout.CENTER);

        // BOTTOM STATUS BAR
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

    

        lblStatus = createLabel(
            "CONNECTING TO DATABASE...",
            12, YELLOW, Font.BOLD
        );

        footer.add(lblStatus, BorderLayout.EAST);

        mainPanel.add(footer, BorderLayout.SOUTH);

        // ROLE-BASED ACCESS
        boolean isAdmin = "ADMIN".equals(role);

        btnProducts.setEnabled(isAdmin);
        quickInventory.setEnabled(isAdmin);

        if (!isAdmin) {
            btnProducts.setText("02  PRODUCTS [LOCKED]");
            quickInventory.setText("INVENTORY [LOCKED]");
        }

        // BUTTON ACTIONS
        btnDashboard.addActionListener(e -> refreshDashboard());

        btnProducts.addActionListener(e -> openProducts());
        quickInventory.addActionListener(e -> openProducts());

        btnNewSale.addActionListener(e -> openSale());
        quickSale.addActionListener(e -> openSale());

        btnSalesReport.addActionListener(e ->
            new SalesReportForm().setVisible(true)
        );

        btnLogout.addActionListener(e -> logout());

        btnExit.addActionListener(e -> exitApplication());

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowActivated(WindowEvent e) {
                refreshDashboard();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (refreshTimer != null) {
                    refreshTimer.stop();
                }
            }
        });

        setContentPane(mainPanel);
        setLocationRelativeTo(null);
    }

    // LOAD ACTUAL DATABASE STATISTICS
    private void refreshDashboard() {

        String productSql =
            "SELECT barcode, product_name, stock " +
            "FROM products WHERE is_active=1 " +
            "ORDER BY product_name";

        String salesSql =
            "SELECT COALESCE(SUM(grand_total), 0) " +
            "FROM sales";

        int totalProducts = 0;
        int lowStock = 0;
        int outOfStock = 0;

        double totalSales = 0;

        java.util.List<Object[]> rows =
            new java.util.ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps =
                    con.prepareStatement(productSql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int stock = rs.getInt("stock");
                    String status;

                    totalProducts++;

                    if (stock <= 0) {

                        status = "OUT OF STOCK";
                        outOfStock++;

                    } else if (stock <= 5) {

                        status = "LOW STOCK";
                        lowStock++;

                    } else {

                        status = "IN STOCK";
                    }

                    rows.add(new Object[]{
                        rs.getString("barcode"),
                        rs.getString("product_name"),
                        stock,
                        status
                    });
                }
            }

            try (PreparedStatement ps =
                    con.prepareStatement(salesSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    totalSales = rs.getDouble(1);
                }
            }

            inventoryModel.setRowCount(0);

            for (Object[] row : rows) {
                inventoryModel.addRow(row);
            }

            lblProducts.setText(
                String.format("%02d", totalProducts)
            );

            lblSales.setText(
                String.format("\u20B1%,.2f", totalSales)
            );

            lblLowStock.setText(
                String.format("%02d", lowStock)
            );

            lblOutOfStock.setText(
                String.format("%02d", outOfStock)
            );

            lblStatus.setText("\u25CF SYSTEM READY");
            lblStatus.setForeground(GREEN);

        } catch (SQLException ex) {

            lblProducts.setText("--");
            lblSales.setText("--");
            lblLowStock.setText("--");
            lblOutOfStock.setText("--");

            inventoryModel.setRowCount(0);

            lblStatus.setText("\u25CF DATABASE ERROR");
            lblStatus.setForeground(RED);
            lblStatus.setToolTipText(ex.getMessage());
        }
    }

    // NEON STATISTIC CARDS
    private JPanel createCard(
        String title, JLabel value, Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 5)) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setPaint(new GradientPaint(
                    0, 0, CARD,
                    getWidth(), getHeight(), PANEL
                ));

                g2.fillRoundRect(
                    0, 0, getWidth() - 1,
                    getHeight() - 1, 18, 18
                );

                g2.setColor(accent);
                g2.setStroke(new BasicStroke(1.5f));

                g2.drawRoundRect(
                    1, 1, getWidth() - 3,
                    getHeight() - 3, 18, 18
                );

                g2.fillRoundRect(
                    1, 15, 5, getHeight() - 30, 4, 4
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setBorder(new EmptyBorder(15, 22, 15, 15));

        card.add(createLabel(
            title, 12, MUTED, Font.BOLD
        ), BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ARCADE LABEL
    private JLabel createLabel(
        String text, int size, Color color, int style
    ) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);

        return label;
    }

    // ROUNDED ARCADE BUTTONS
    private JButton createButton(
        String text, Color background, Color foreground
    ) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color fill = background;

                if (!isEnabled()) {
                    fill = new Color(30, 32, 45);
                } else if (getModel().isPressed()) {
                    fill = background.darker();
                } else if (getModel().isRollover()) {
                    fill = background.brighter();
                }

                g2.setColor(fill);

                g2.fillRoundRect(
                    1, 1, getWidth() - 3,
                    getHeight() - 3, 14, 14
                );

                g2.setColor(
                    isEnabled() ? foreground :
                    new Color(65, 70, 90)
                );

                g2.setStroke(new BasicStroke(1));

                g2.drawRoundRect(
                    1, 1, getWidth() - 3,
                    getHeight() - 3, 14, 14
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Consolas", Font.BOLD, 13));
        button.setForeground(foreground);
        button.setPreferredSize(new Dimension(205, 48));

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // OPEN PRODUCT MANAGEMENT
    private void openProducts() {

        if ("ADMIN".equals(role)) {
            new ProductForm().setVisible(true);
        }
    }

    // OPEN POINT OF SALE
    private void openSale() {

        new POSForm(userId).setVisible(true);
    }

    // LOGOUT
    private void logout() {

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to end your session?",
            "End Session",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            if (refreshTimer != null) {
                refreshTimer.stop();
            }

            dispose();
            new LoginForm().setVisible(true);
        }
    }

    // EXIT APPLICATION
    private void exitApplication() {

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to exit JavaPOS?",
            "Exit Arcade",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            if (refreshTimer != null) {
                refreshTimer.stop();
            }

            System.exit(0);
        }
    }
}
