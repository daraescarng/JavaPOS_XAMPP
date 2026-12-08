
package ui;

import dao.SaleDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class SalesReportForm extends JFrame {

    private final SaleDAO saleDAO = new SaleDAO();

    private JTextField txtDate;
    private JTable tblSales;
    private DefaultTableModel tableModel;

    private JLabel lblTotalSales;
    private JLabel lblTransactions;
    private JLabel lblAverageSale;
    private JLabel lblDiscounts;
    private JLabel lblTax;
    private JLabel lblStatus;
    private JLabel lblReportDate;
    private JLabel lblRecordCount;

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

    public SalesReportForm() {

        initComponents();
        loadReport(txtDate.getText().trim());
    }

    private void initComponents() {

        setTitle("JavaPOS | Arcade Sales Analytics");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 650));

        JPanel mainPanel = new JPanel(
            new BorderLayout(18, 18)
        );

        mainPanel.setBackground(DARK);
        mainPanel.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        // TOP HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);

        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

      

        titlePanel.add(Box.createVerticalStrut(5));

        titlePanel.add(createLabel(
            "SALES ANALYTICS",
            30, CYAN, Font.BOLD
        ));

       

        JPanel accessPanel = new JPanel();
        accessPanel.setOpaque(false);

        accessPanel.setLayout(
            new BoxLayout(accessPanel, BoxLayout.Y_AXIS)
        );

        accessPanel.add(createLabel(
            "\u25CF ANALYTICS MODULE",
            13, GREEN, Font.BOLD
        ));

        accessPanel.add(Box.createVerticalStrut(10));

        JButton btnBack = createButton(
            "< BACK TO DASHBOARD", CARD, NEON
        );

        btnBack.addActionListener(e -> dispose());

        accessPanel.add(btnBack);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(accessPanel, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel content = new JPanel(
            new BorderLayout(15, 15)
        );

        content.setOpaque(false);

        JPanel upperPanel = new JPanel();

        upperPanel.setOpaque(false);

        upperPanel.setLayout(
            new BoxLayout(upperPanel, BoxLayout.Y_AXIS)
        );

        // SALES STATISTICS
        JPanel statsPanel = new JPanel(
            new GridLayout(1, 3, 15, 0)
        );

        statsPanel.setOpaque(false);

        statsPanel.setPreferredSize(
            new Dimension(1000, 110)
        );

        lblTotalSales = createLabel(
            money(0), 30, GREEN, Font.BOLD
        );

        lblTransactions = createLabel(
            "00", 30, CYAN, Font.BOLD
        );

        lblAverageSale = createLabel(
            money(0), 30, NEON, Font.BOLD
        );

        statsPanel.add(createCard(
            "01 / TOTAL REVENUE",
            lblTotalSales, GREEN
        ));

        statsPanel.add(createCard(
            "02 / TRANSACTIONS",
            lblTransactions, CYAN
        ));

        statsPanel.add(createCard(
            "03 / AVERAGE SALE",
            lblAverageSale, NEON
        ));

        upperPanel.add(statsPanel);
        upperPanel.add(Box.createVerticalStrut(15));

        // DATE FILTER PANEL
        JPanel filterPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        filterPanel.setBackground(PANEL);

        filterPanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        filterPanel.add(createLabel(
            "FILTER TRANSACTIONS",
            15, NEON, Font.BOLD
        ), BorderLayout.NORTH);

        JPanel filterControls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        filterControls.setOpaque(false);

        txtDate = createField(
            LocalDate.now().toString()
        );

        txtDate.setToolTipText(
            "Enter date in YYYY-MM-DD format"
        );

        JButton btnFilter = createButton(
            "GENERATE REPORT", PURPLE, Color.WHITE
        );

        JButton btnToday = createButton(
            "TODAY", CARD, GREEN
        );

        JButton btnRefresh = createButton(
            "REFRESH", CARD, CYAN
        );

        filterControls.add(createLabel(
            "DATE (YYYY-MM-DD):",
            12, MUTED, Font.BOLD
        ));

        filterControls.add(txtDate);
        filterControls.add(btnFilter);
        filterControls.add(btnToday);
        filterControls.add(btnRefresh);

        filterPanel.add(
            filterControls, BorderLayout.CENTER
        );

        upperPanel.add(filterPanel);

        content.add(upperPanel, BorderLayout.NORTH);

        // TRANSACTION HISTORY PANEL
        JPanel historyPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        historyPanel.setBackground(PANEL);

        historyPanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        JPanel historyHeader = new JPanel(
            new BorderLayout()
        );

        historyHeader.setOpaque(false);

        JPanel historyTitle = new JPanel();
        historyTitle.setOpaque(false);

        historyTitle.setLayout(
            new BoxLayout(historyTitle, BoxLayout.Y_AXIS)
        );

        historyTitle.add(createLabel(
            "TRANSACTION HISTORY",
            16, NEON, Font.BOLD
        ));

        historyTitle.add(Box.createVerticalStrut(5));

        lblReportDate = createLabel(
            "REPORT DATE: --",
            12, MUTED, Font.PLAIN
        );

        historyTitle.add(lblReportDate);

        lblRecordCount = createLabel(
            "00 RECORD(S)",
            12, CYAN, Font.BOLD
        );

        historyHeader.add(
            historyTitle, BorderLayout.WEST
        );

        historyHeader.add(
            lblRecordCount, BorderLayout.EAST
        );

        historyPanel.add(
            historyHeader, BorderLayout.NORTH
        );

        // SALES TABLE
        tableModel = new DefaultTableModel(
            new String[]{
                "RECEIPT NO.",
                "CASHIER",
                "SUBTOTAL",
                "DISCOUNT",
                "TAX",
                "GRAND TOTAL",
                "DATE / TIME"
            }, 0
        ) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {

                if (c >= 2 && c <= 5) {
                    return Double.class;
                }

                if (c == 6) {
                    return java.sql.Timestamp.class;
                }

                return String.class;
            }
        };

        tblSales = new JTable(tableModel);

        tblSales.setBackground(CARD);
        tblSales.setForeground(Color.WHITE);

        tblSales.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        tblSales.setRowHeight(40);

        tblSales.setGridColor(
            new Color(45, 48, 75)
        );

        tblSales.setShowVerticalLines(false);

        tblSales.setSelectionBackground(PURPLE);
        tblSales.setSelectionForeground(Color.WHITE);

        tblSales.setFillsViewportHeight(true);
        tblSales.setAutoCreateRowSorter(true);

        tblSales.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblSales.getTableHeader().setBackground(PURPLE);
        tblSales.getTableHeader().setForeground(Color.WHITE);

        tblSales.getTableHeader().setFont(
            new Font("Consolas", Font.BOLD, 12)
        );

        tblSales.getTableHeader().setPreferredSize(
            new Dimension(0, 38)
        );

        tblSales.getTableHeader()
            .setReorderingAllowed(false);

        // COLUMN WIDTHS
        int[] widths = {
            190, 175, 100, 90, 85, 120, 165
        };

        for (int i = 0; i < widths.length; i++) {

            tblSales.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        // COLORED CURRENCY TEXT
        tblSales.getColumnModel()
            .getColumn(2)
            .setCellRenderer(
                moneyRenderer(Color.WHITE)
            );

        tblSales.getColumnModel()
            .getColumn(3)
            .setCellRenderer(
                moneyRenderer(YELLOW)
            );

        tblSales.getColumnModel()
            .getColumn(4)
            .setCellRenderer(
                moneyRenderer(CYAN)
            );

        tblSales.getColumnModel()
            .getColumn(5)
            .setCellRenderer(
                moneyRenderer(GREEN)
            );

        // NEON RECEIPT NUMBER
        tblSales.getColumnModel()
            .getColumn(0)
            .setCellRenderer(
                new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focus,
                    int row,
                    int column
                ) {

                    super.getTableCellRendererComponent(
                        table, value, selected,
                        focus, row, column
                    );

                    setForeground(CYAN);

                    setBackground(
                        selected ? PURPLE : CARD
                    );

                    setFont(new Font(
                        "Consolas", Font.PLAIN, 12
                    ));

                    return this;
                }
            });

        // DATE AND TIME FORMAT
        tblSales.getColumnModel()
            .getColumn(6)
            .setCellRenderer(
                new DefaultTableCellRenderer() {

                @Override
                protected void setValue(Object value) {

                    if (value instanceof java.sql.Timestamp) {

                        java.sql.Timestamp timestamp =
                            (java.sql.Timestamp) value;

                        setText(
                            timestamp.toLocalDateTime()
                                .format(
                                    java.time.format
                                        .DateTimeFormatter
                                        .ofPattern(
                                            "yyyy-MM-dd HH:mm:ss"
                                        )
                                )
                        );

                    } else {
                        super.setValue(value);
                    }
                }
            });

        JScrollPane scrollPane = new JScrollPane(tblSales);

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scrollPane.getViewport().setBackground(CARD);

        historyPanel.add(
            scrollPane, BorderLayout.CENTER
        );

        content.add(historyPanel, BorderLayout.CENTER);

        // ADDITIONAL STATISTICS
        JPanel bottomStats = new JPanel(
            new GridLayout(1, 2, 15, 0)
        );

        bottomStats.setOpaque(false);

        bottomStats.setPreferredSize(
            new Dimension(1000, 100)
        );

        lblDiscounts = createLabel(
            money(0), 28, YELLOW, Font.BOLD
        );

        lblTax = createLabel(
            money(0), 28, CYAN, Font.BOLD
        );

        bottomStats.add(createCard(
            "04 / TOTAL DISCOUNTS",
            lblDiscounts, YELLOW
        ));

        bottomStats.add(createCard(
            "05 / TOTAL TAX",
            lblTax, CYAN
        ));

        content.add(bottomStats, BorderLayout.SOUTH);

        mainPanel.add(content, BorderLayout.CENTER);

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());

        footer.setOpaque(false);

        footer.add(createLabel(
            "Project by Dara San E. Arong",
            12, NEON, Font.PLAIN
        ), BorderLayout.WEST);

        lblStatus = createLabel(
            "LOADING REPORT...",
            12, YELLOW, Font.BOLD
        );

        footer.add(lblStatus, BorderLayout.EAST);

        mainPanel.add(footer, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        btnFilter.addActionListener(e ->
            loadReport(txtDate.getText().trim())
        );

        txtDate.addActionListener(e ->
            loadReport(txtDate.getText().trim())
        );

        btnToday.addActionListener(e -> {

            txtDate.setText(
                LocalDate.now().toString()
            );

            loadReport(txtDate.getText().trim());
        });

        btnRefresh.addActionListener(e ->
            loadReport(txtDate.getText().trim())
        );

        setContentPane(mainPanel);
        setLocationRelativeTo(null);
    }

    // LOAD SALES REPORT FROM DATABASE
    private void loadReport(String dateStr) {

        // VALIDATE DATE
        try {

            LocalDate date = LocalDate.parse(dateStr);

            dateStr = date.toString();

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid date.\n"
                    + "Required format: YYYY-MM-DD",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            List<Object[]> rows =
                saleDAO.getSalesByDate(dateStr);

            tableModel.setRowCount(0);

            double totalSales = 0;
            double totalDiscounts = 0;
            double totalTax = 0;

            for (Object[] row : rows) {

                tableModel.addRow(row);

                totalDiscounts +=
                    ((Number) row[3]).doubleValue();

                totalTax +=
                    ((Number) row[4]).doubleValue();

                totalSales +=
                    ((Number) row[5]).doubleValue();
            }

            int transactions = rows.size();

            double averageSale = transactions == 0
                ? 0
                : totalSales / transactions;

            // UPDATE STATISTICS
            lblTotalSales.setText(
                money(totalSales)
            );

            lblTransactions.setText(
                String.format("%02d", transactions)
            );

            lblAverageSale.setText(
                money(averageSale)
            );

            lblDiscounts.setText(
                money(totalDiscounts)
            );

            lblTax.setText(
                money(totalTax)
            );

            lblReportDate.setText(
                "REPORT DATE: " + dateStr
            );

            lblRecordCount.setText(
                String.format(
                    "%02d RECORD(S)", transactions
                )
            );

            if (rows.isEmpty()) {

                lblStatus.setText(
                    "\u25CF NO SALES FOR SELECTED DATE"
                );

                lblStatus.setForeground(YELLOW);

            } else {

                lblStatus.setText(
                    "\u25CF REPORT GENERATED SUCCESSFULLY"
                );

                lblStatus.setForeground(GREEN);
            }

        } catch (SQLException ex) {

            tableModel.setRowCount(0);

            lblTotalSales.setText("--");
            lblTransactions.setText("--");
            lblAverageSale.setText("--");
            lblDiscounts.setText("--");
            lblTax.setText("--");

            lblRecordCount.setText("-- RECORD(S)");

            lblReportDate.setText(
                "REPORT DATE: " + dateStr
            );

            lblStatus.setText(
                "\u25CF DATABASE ERROR"
            );

            lblStatus.setForeground(RED);

            JOptionPane.showMessageDialog(
                this,
                "Error loading report: "
                    + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CURRENCY FORMAT
    private String money(double amount) {

        return String.format(
            Locale.US,
            "\u20B1%,.2f",
            amount
        );
    }

    // COLORED MONEY TEXT WITHOUT BACKGROUND
    private DefaultTableCellRenderer moneyRenderer(
        Color textColor
    ) {

        return new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focus,
                int row,
                int column
            ) {

                super.getTableCellRendererComponent(
                    table, value, selected,
                    focus, row, column
                );

                setHorizontalAlignment(
                    SwingConstants.RIGHT
                );

                setForeground(textColor);

                setBackground(
                    selected ? PURPLE : CARD
                );

                setFont(new Font(
                    "Segoe UI", Font.BOLD, 13
                ));

                if (value instanceof Number) {

                    setText(money(
                        ((Number) value).doubleValue()
                    ));
                }

                return this;
            }
        };
    }

    // NEON STATISTICS CARD
    private JPanel createCard(
        String title, JLabel value, Color accent
    ) {

        JPanel card = new JPanel(
            new BorderLayout(5, 5)
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 =
                    (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setPaint(new GradientPaint(
                    0, 0, CARD,
                    getWidth(), getHeight(), PANEL
                ));

                g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    18, 18
                );

                g2.setColor(accent);

                g2.setStroke(new BasicStroke(1.5f));

                g2.drawRoundRect(
                    1, 1,
                    getWidth() - 3,
                    getHeight() - 3,
                    18, 18
                );

                g2.fillRoundRect(
                    1, 15, 5,
                    getHeight() - 30,
                    4, 4
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);

        card.setBorder(
            new EmptyBorder(15, 22, 15, 15)
        );

        card.add(createLabel(
            title, 12, MUTED, Font.BOLD
        ), BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // DARK DATE INPUT FIELD
    private JTextField createField(String value) {

        JTextField field = new JTextField(value);

        field.setBackground(CARD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(CYAN);

        field.setSelectionColor(PURPLE);
        field.setSelectedTextColor(Color.WHITE);

        field.setFont(
            new Font("Consolas", Font.PLAIN, 14)
        );

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(65, 70, 99)
                ),
                new EmptyBorder(8, 10, 8, 10)
            )
        );

        field.setPreferredSize(
            new Dimension(155, 40)
        );

        field.addFocusListener(
            new java.awt.event.FocusAdapter() {

                @Override
                public void focusGained(
                    java.awt.event.FocusEvent e
                ) {

                    field.setBorder(
                        BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(CYAN),
                            new EmptyBorder(8, 10, 8, 10)
                        )
                    );
                }

                @Override
                public void focusLost(
                    java.awt.event.FocusEvent e
                ) {

                    field.setBorder(
                        BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                new Color(65, 70, 99)
                            ),
                            new EmptyBorder(8, 10, 8, 10)
                        )
                    );
                }
            }
        );

        return field;
    }

    // ARCADE LABEL
    private JLabel createLabel(
        String text, int size, Color color, int style
    ) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", style, size)
        );

        label.setForeground(color);

        return label;
    }

    // ROUNDED ARCADE BUTTON
    private JButton createButton(
        String text, Color background, Color foreground
    ) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 =
                    (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color fill = background;

                if (!isEnabled()) {

                    fill = CARD.darker();

                } else if (getModel().isPressed()) {

                    fill = background.darker();

                } else if (getModel().isRollover()) {

                    fill = background.brighter();
                }

                g2.setColor(fill);

                g2.fillRoundRect(
                    1, 1,
                    getWidth() - 3,
                    getHeight() - 3,
                    14, 14
                );

                g2.setColor(
                    isEnabled() ? foreground : MUTED
                );

                g2.drawRoundRect(
                    1, 1,
                    getWidth() - 3,
                    getHeight() - 3,
                    14, 14
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(
            new Font("Consolas", Font.BOLD, 12)
        );

        button.setForeground(foreground);

        button.setPreferredSize(
            new Dimension(
                Math.max(
                    100, text.length() * 8 + 20
                ),
                40
            )
        );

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
}
