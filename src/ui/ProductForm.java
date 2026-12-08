
package ui;

import dao.ProductDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import model.Product;

public class ProductForm extends JFrame {

    private final ProductDAO productDAO = new ProductDAO();

    private JTextField txtSearch, txtBarcode, txtName,
            txtCategory, txtPrice, txtStock;

    private JTable tblProducts;
    private DefaultTableModel tableModel;

    private JLabel lblInStock, lblLowStock, lblOutOfStock,
            lblArchived, lblStatus, lblSelected, lblTableTitle;

    private JButton btnAdd, btnUpdate, btnDelete;
    private JButton btnActive, btnArchived;

    private int selectedProductId = -1;
    private boolean archivedView = false;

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

    public ProductForm() {
        initComponents();
        loadProducts("");
    }

    private void initComponents() {

        setTitle("JavaPOS | Arcade Inventory Control");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 700));

        JPanel mainPanel = new JPanel(
            new BorderLayout(18, 18)
        );

        mainPanel.setBackground(DARK);
        mainPanel.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        

        titlePanel.add(Box.createVerticalStrut(5));

        titlePanel.add(createLabel(
            "INVENTORY CONTROL",
            30, CYAN, Font.BOLD
        ));

        titlePanel.add(createLabel(
            "Manage your products and monitor stock levels.",
            13, MUTED, Font.PLAIN
        ));

        JPanel accessPanel = new JPanel();
        accessPanel.setOpaque(false);
        accessPanel.setLayout(
            new BoxLayout(accessPanel, BoxLayout.Y_AXIS)
        );

        accessPanel.add(createLabel(
            "\u25CF ADMIN ACCESS",
            13, GREEN, Font.BOLD
        ));

        accessPanel.add(Box.createVerticalStrut(10));

        JButton btnBack = createButton(
            "< BACK TO DASHBOARD", CARD, NEON
        );

        btnBack.setPreferredSize(new Dimension(190, 42));
        btnBack.addActionListener(e -> dispose());

        accessPanel.add(btnBack);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(accessPanel, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // INVENTORY AREA
        JPanel inventoryArea = new JPanel(
            new BorderLayout(15, 15)
        );

        inventoryArea.setOpaque(false);

        JPanel upperPanel = new JPanel();
        upperPanel.setOpaque(false);
        upperPanel.setLayout(
            new BoxLayout(upperPanel, BoxLayout.Y_AXIS)
        );

        // FOUR STATISTICS CARDS
        JPanel statsPanel = new JPanel(
            new GridLayout(1, 4, 10, 0)
        );

        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(
            new Dimension(700, 100)
        );

        lblInStock = createLabel(
            "--", 30, GREEN, Font.BOLD
        );

        lblLowStock = createLabel(
            "--", 30, YELLOW, Font.BOLD
        );

        lblOutOfStock = createLabel(
            "--", 30, RED, Font.BOLD
        );

        lblArchived = createLabel(
            "--", 30, NEON, Font.BOLD
        );

        statsPanel.add(createCard(
            "01 / IN STOCK", lblInStock, GREEN
        ));

        statsPanel.add(createCard(
            "02 / LOW STOCK", lblLowStock, YELLOW
        ));

        statsPanel.add(createCard(
            "03 / OUT OF STOCK", lblOutOfStock, RED
        ));

        statsPanel.add(createCard(
            "04 / ARCHIVED", lblArchived, NEON
        ));

        upperPanel.add(statsPanel);
        upperPanel.add(Box.createVerticalStrut(15));

        // ACTIVE AND ARCHIVED BUTTONS
        JPanel viewPanel = new JPanel(
            new GridLayout(1, 2, 10, 0)
        );

        viewPanel.setOpaque(false);

        btnActive = createButton(
            "ACTIVE PRODUCTS", PURPLE, CYAN
        );

        btnArchived = createButton(
            "ARCHIVED PRODUCTS", CARD, NEON
        );

        viewPanel.add(btnActive);
        viewPanel.add(btnArchived);

        upperPanel.add(viewPanel);
        upperPanel.add(Box.createVerticalStrut(12));

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        searchPanel.setOpaque(false);

        txtSearch = createField();

        txtSearch.setToolTipText(
            "Search by barcode or product name"
        );

        JButton btnSearch = createButton(
            "SEARCH", PURPLE, Color.WHITE
        );

        JButton btnRefresh = createButton(
            "REFRESH", CARD, CYAN
        );

        JPanel searchButtons = new JPanel(
            new GridLayout(1, 2, 8, 0)
        );

        searchButtons.setOpaque(false);
        searchButtons.add(btnSearch);
        searchButtons.add(btnRefresh);

        searchPanel.add(createLabel(
            "SEARCH:", 12, CYAN, Font.BOLD
        ), BorderLayout.WEST);

        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        upperPanel.add(searchPanel);

        inventoryArea.add(
            upperPanel, BorderLayout.NORTH
        );

        // PRODUCT TABLE
        tableModel = new DefaultTableModel(
            new String[]{
                "ID", "BARCODE", "PRODUCT",
                "CATEGORY", "PRICE", "STOCK", "STATUS"
            }, 0
        ) {

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int col) {

                if (col == 0 || col == 5) {
                    return Integer.class;
                }

                if (col == 4) {
                    return Double.class;
                }

                return String.class;
            }
        };

        tblProducts = new JTable(tableModel);

        tblProducts.setBackground(CARD);
        tblProducts.setForeground(Color.WHITE);
        tblProducts.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        tblProducts.setRowHeight(40);
        tblProducts.setGridColor(
            new Color(45, 48, 75)
        );

        tblProducts.setShowVerticalLines(false);
        tblProducts.setSelectionBackground(PURPLE);
        tblProducts.setSelectionForeground(Color.WHITE);

        tblProducts.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblProducts.setAutoCreateRowSorter(true);
        tblProducts.setFillsViewportHeight(true);

        tblProducts.getTableHeader().setBackground(PURPLE);
        tblProducts.getTableHeader().setForeground(Color.WHITE);

        tblProducts.getTableHeader().setFont(
            new Font("Consolas", Font.BOLD, 12)
        );

        tblProducts.getTableHeader().setPreferredSize(
            new Dimension(0, 38)
        );

        tblProducts.getTableHeader()
            .setReorderingAllowed(false);

        // HIDE PRODUCT ID
        tblProducts.removeColumn(
            tblProducts.getColumnModel().getColumn(0)
        );

        int[] widths = {
            85, 150, 100, 85, 55, 125
        };

        for (int i = 0; i < widths.length; i++) {

            tblProducts.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        // PRICE FORMAT
        tblProducts.getColumnModel()
            .getColumn(3)
            .setCellRenderer(new DefaultTableCellRenderer() {

                @Override
                protected void setValue(Object value) {

                    setHorizontalAlignment(
                        SwingConstants.RIGHT
                    );

                    if (value instanceof Number) {

                        setText(String.format(
                            Locale.US,
                            "\u20B1%,.2f",
                            ((Number) value).doubleValue()
                        ));

                    } else {
                        super.setValue(value);
                    }
                }
            });

        // COLORED STATUS TEXT WITHOUT BACKGROUND
        tblProducts.getColumnModel()
            .getColumn(5)
            .setCellRenderer(new DefaultTableCellRenderer() {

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
                        SwingConstants.CENTER
                    );

                    setFont(new Font(
                        "Consolas", Font.BOLD, 12
                    ));

                    setBackground(
                        selected ? PURPLE : CARD
                    );

                    String status = String.valueOf(value);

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

        JScrollPane scrollPane = new JScrollPane(tblProducts);

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scrollPane.getViewport().setBackground(CARD);

        JPanel tablePanel = new JPanel(
            new BorderLayout(10, 10)
        );

        tablePanel.setBackground(PANEL);
        tablePanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        lblTableTitle = createLabel(
            "ACTIVE PRODUCT DATABASE",
            15, NEON, Font.BOLD
        );

        tablePanel.add(
            lblTableTitle, BorderLayout.NORTH
        );

        tablePanel.add(
            scrollPane, BorderLayout.CENTER
        );

        inventoryArea.add(
            tablePanel, BorderLayout.CENTER
        );

        mainPanel.add(
            inventoryArea, BorderLayout.CENTER
        );

        // PRODUCT INFORMATION FORM
        JPanel formPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        formPanel.setBackground(PANEL);
        formPanel.setPreferredSize(
            new Dimension(285, 0)
        );

        formPanel.setBorder(
            new EmptyBorder(18, 18, 18, 18)
        );

        JPanel formContent = new JPanel();
        formContent.setOpaque(false);

        formContent.setLayout(
            new BoxLayout(formContent, BoxLayout.Y_AXIS)
        );

        JLabel formTitle = createLabel(
            "PRODUCT INFORMATION",
            15, NEON, Font.BOLD
        );

        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        formContent.add(formTitle);
        formContent.add(Box.createVerticalStrut(10));

        lblSelected = createLabel(
            "NO PRODUCT SELECTED",
            11, MUTED, Font.BOLD
        );

        lblSelected.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        formContent.add(lblSelected);
        formContent.add(Box.createVerticalStrut(18));

        txtBarcode = createField();
        txtName = createField();
        txtCategory = createField();
        txtPrice = createField();
        txtStock = createField();

        addField(formContent, "BARCODE", txtBarcode);
        addField(formContent, "PRODUCT NAME", txtName);
        addField(formContent, "CATEGORY", txtCategory);
        addField(formContent, "PRICE (PHP)", txtPrice);
        addField(formContent, "STOCK QUANTITY", txtStock);

        // PRODUCT ACTION BUTTONS
        JPanel btnPanel = new JPanel(
            new GridLayout(2, 2, 10, 10)
        );

        btnPanel.setOpaque(false);

        btnAdd = createButton(
            "+ ADD", new Color(18, 53, 41), GREEN
        );

        btnUpdate = createButton(
            "UPDATE", new Color(22, 78, 99), CYAN
        );

        btnDelete = createButton(
            "ARCHIVE", new Color(65, 22, 40), RED
        );

        JButton btnClear = createButton(
            "CLEAR", CARD, NEON
        );

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        btnPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 100)
        );

        btnPanel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        formContent.add(Box.createVerticalStrut(5));
        formContent.add(btnPanel);
        formContent.add(Box.createVerticalGlue());

        JScrollPane formScroll = new JScrollPane(formContent);

        formScroll.setBorder(
            BorderFactory.createEmptyBorder()
        );

        formScroll.getViewport().setBackground(PANEL);
        formScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        formPanel.add(
            formScroll, BorderLayout.CENTER
        );

        mainPanel.add(
            formPanel, BorderLayout.EAST
        );

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        footer.add(createLabel(
            "Project by Dara San E. Arong",
            12, NEON, Font.PLAIN
        ), BorderLayout.WEST);

        lblStatus = createLabel(
            "LOADING INVENTORY...",
            12, YELLOW, Font.BOLD
        );

        footer.add(lblStatus, BorderLayout.EAST);

        mainPanel.add(footer, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        btnActive.addActionListener(e ->
            switchView(false)
        );

        btnArchived.addActionListener(e ->
            switchView(true)
        );

        btnSearch.addActionListener(e ->
            loadProducts(txtSearch.getText().trim())
        );

        txtSearch.addActionListener(e ->
            loadProducts(txtSearch.getText().trim())
        );

        btnRefresh.addActionListener(e -> {

            txtSearch.setText("");
            loadProducts("");
        });

        btnAdd.addActionListener(e ->
            saveProduct(false)
        );

        btnUpdate.addActionListener(e ->
            saveProduct(true)
        );

        btnDelete.addActionListener(e -> {

            if (archivedView) {

                restoreProduct();

            } else {

                archiveProduct();
            }
        });

        btnClear.addActionListener(e ->
            clearFields()
        );

        // SELECT PRODUCT FROM TABLE
        tblProducts.getSelectionModel()
            .addListSelectionListener(e -> {

                if (e.getValueIsAdjusting()) {
                    return;
                }

                int selectedRow =
                    tblProducts.getSelectedRow();

                if (selectedRow < 0) {

                    selectedProductId = -1;

                    lblSelected.setText(
                        "NO PRODUCT SELECTED"
                    );

                    lblSelected.setForeground(MUTED);

                    return;
                }

                int row = tblProducts
                    .convertRowIndexToModel(selectedRow);

                selectedProductId =
                    (int) tableModel.getValueAt(row, 0);

                txtBarcode.setText(
                    tableModel.getValueAt(row, 1).toString()
                );

                txtName.setText(
                    tableModel.getValueAt(row, 2).toString()
                );

                txtCategory.setText(
                    java.util.Objects.toString(
                        tableModel.getValueAt(row, 3), ""
                    )
                );

                txtPrice.setText(
                    tableModel.getValueAt(row, 4).toString()
                );

                txtStock.setText(
                    tableModel.getValueAt(row, 5).toString()
                );

                lblSelected.setText(
                    "SELECTED: #" + selectedProductId
                );

                lblSelected.setForeground(CYAN);
            });

        btnActive.setEnabled(false);

        setContentPane(mainPanel);
        setLocationRelativeTo(null);
    }

    // SWITCH BETWEEN ACTIVE AND ARCHIVED PRODUCTS
    private void switchView(boolean archived) {

        archivedView = archived;

        lblTableTitle.setText(
            archived
                ? "ARCHIVED PRODUCT DATABASE"
                : "ACTIVE PRODUCT DATABASE"
        );

        btnActive.setEnabled(archived);
        btnArchived.setEnabled(!archived);

        btnAdd.setEnabled(!archived);
        btnUpdate.setEnabled(!archived);

        btnDelete.setText(
            archived ? "RESTORE" : "ARCHIVE"
        );

        btnDelete.setForeground(
            archived ? GREEN : RED
        );

        for (JTextField field : new JTextField[]{
            txtBarcode, txtName, txtCategory,
            txtPrice, txtStock
        }) {

            field.setEditable(!archived);
        }

        txtSearch.setText("");
        loadProducts("");
    }

    // LOAD PRODUCTS FROM DATABASE
    private void loadProducts(String search) {

        try {

            List<Product> allActive =
                productDAO.findAll("");

            List<Product> allArchived =
                productDAO.findArchived("");

            List<Product> list;

            if (archivedView) {

                list = search.isEmpty()
                    ? allArchived
                    : productDAO.findArchived(search);

            } else {

                list = search.isEmpty()
                    ? allActive
                    : productDAO.findAll(search);
            }

            clearFields();
            tableModel.setRowCount(0);

            int inStock = 0;
            int lowStock = 0;
            int outOfStock = 0;

            // COUNT ACTIVE STOCK LEVELS
            for (Product p : allActive) {

                if (p.getStock() <= 0) {

                    outOfStock++;

                } else if (p.getStock() <= 5) {

                    lowStock++;

                } else {

                    inStock++;
                }
            }

            // DISPLAY PRODUCTS
            for (Product p : list) {

                tableModel.addRow(new Object[]{
                    p.getProductId(),
                    p.getBarcode(),
                    p.getProductName(),
                    p.getCategory(),
                    p.getPrice(),
                    p.getStock(),
                    archivedView
                        ? "ARCHIVED"
                        : getStockStatus(p.getStock())
                });
            }

            lblInStock.setText(
                String.format("%02d", inStock)
            );

            lblLowStock.setText(
                String.format("%02d", lowStock)
            );

            lblOutOfStock.setText(
                String.format("%02d", outOfStock)
            );

            lblArchived.setText(
                String.format("%02d", allArchived.size())
            );

            lblStatus.setText(
                "\u25CF " + list.size()
                    + (archivedView
                        ? " ARCHIVED PRODUCT(S)"
                        : " ACTIVE PRODUCT(S)")
                    + " DISPLAYED"
            );

            lblStatus.setForeground(
                archivedView ? NEON : GREEN
            );

        } catch (SQLException ex) {

            clearFields();
            tableModel.setRowCount(0);

            lblInStock.setText("--");
            lblLowStock.setText("--");
            lblOutOfStock.setText("--");
            lblArchived.setText("--");

            lblStatus.setText(
                "\u25CF DATABASE ERROR"
            );

            lblStatus.setForeground(RED);

            showDatabaseError(ex);
        }
    }

    // STOCK STATUS
    private String getStockStatus(int stock) {

        if (stock <= 0) {

            return "OUT OF STOCK";

        } else if (stock <= 5) {

            return "LOW STOCK";

        } else {

            return "IN STOCK";
        }
    }

    // ADD OR UPDATE PRODUCT
    private void saveProduct(boolean isUpdate) {

        if (archivedView) {
            return;
        }

        try {

            if (isUpdate && selectedProductId == -1) {

                JOptionPane.showMessageDialog(
                    this, "Select a product to update."
                );

                return;
            }

            String barcode =
                txtBarcode.getText().trim();

            String name =
                txtName.getText().trim();

            String category =
                txtCategory.getText().trim();

            if (barcode.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this, "Please enter a barcode."
                );

                return;
            }

            // CHECK IF BARCODE BELONGS TO ARCHIVED PRODUCT
            if (!isUpdate) {

                Product archivedProduct =
                    productDAO.findArchivedByBarcode(barcode);

                if (archivedProduct != null) {

                    offerRestore(archivedProduct);

                    return;
                }
            }

            if (name.isEmpty() || category.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please complete all product fields."
                );

                return;
            }

            double price = Double.parseDouble(
                txtPrice.getText().trim()
            );

            int stock = Integer.parseInt(
                txtStock.getText().trim()
            );

            if (!Double.isFinite(price)
                    || price < 0 || stock < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Price and stock must be valid non-negative numbers."
                );

                return;
            }

            Product p = new Product(
                selectedProductId,
                barcode,
                name,
                category,
                price,
                stock
            );

            if (isUpdate) {

                productDAO.update(p);

            } else {

                productDAO.insert(p);
            }

            clearFields();
            txtSearch.setText("");
            loadProducts("");

            JOptionPane.showMessageDialog(
                this,
                isUpdate
                    ? "Product updated successfully!"
                    : "Product added successfully!",
                "Mission Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Enter a valid price and whole-number stock quantity.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException ex) {

            if (ex.getErrorCode() == 1062) {

                JOptionPane.showMessageDialog(
                    this,
                    "This barcode already exists.\n"
                        + "Please use a unique barcode or check Archived Products.",
                    "Duplicate Barcode",
                    JOptionPane.WARNING_MESSAGE
                );

            } else {

                showDatabaseError(ex);
            }
        }
    }

    // OFFER TO RESTORE A DUPLICATE ARCHIVED BARCODE
    private void offerRestore(Product p)
            throws SQLException {

        String message =
            "This barcode belongs to an archived product.\n\n"
            + "Barcode: " + p.getBarcode() + "\n"
            + "Product: " + p.getProductName() + "\n"
            + "Category: " + p.getCategory() + "\n"
            + "Price: " + money(p.getPrice()) + "\n"
            + "Stock: " + p.getStock() + "\n\n"
            + "Would you like to restore this product?\n"
            + "Its original information will be preserved.";

        Object[] options = {
            "Restore Product", "Cancel"
        };

        int answer = JOptionPane.showOptionDialog(
            this,
            message,
            "Archived Product Found",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (answer == 0) {

            productDAO.restore(p.getProductId());

            switchView(false);

            JOptionPane.showMessageDialog(
                this,
                "Product restored successfully!",
                "Mission Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ARCHIVE PRODUCT
    private void archiveProduct() {

        if (archivedView || selectedProductId == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Select a product to archive."
            );

            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Archive " + getSelectedProductName() + "?\n\n"
                + "The product will be hidden from active inventory.\n"
                + "You can restore it anytime.",
            "Confirm Product Archive",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            productDAO.deactivate(selectedProductId);

            clearFields();
            txtSearch.setText("");
            loadProducts("");

            JOptionPane.showMessageDialog(
                this,
                "Product archived successfully!",
                "Mission Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException ex) {

            showDatabaseError(ex);
        }
    }

    // RESTORE ARCHIVED PRODUCT
    private void restoreProduct() {

        if (!archivedView || selectedProductId == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Select an archived product to restore."
            );

            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Restore " + getSelectedProductName()
                + " to active inventory?",
            "Confirm Product Restore",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            productDAO.restore(selectedProductId);

            clearFields();
            txtSearch.setText("");
            loadProducts("");

            JOptionPane.showMessageDialog(
                this,
                "Product restored successfully!\n"
                    + "You can now find it under Active Products.",
                "Mission Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException ex) {

            showDatabaseError(ex);
        }
    }

    // GET SELECTED PRODUCT NAME
    private String getSelectedProductName() {

        int selectedRow = tblProducts.getSelectedRow();

        if (selectedRow < 0) {
            return "selected product";
        }

        int row = tblProducts.convertRowIndexToModel(
            selectedRow
        );

        return String.valueOf(
            tableModel.getValueAt(row, 2)
        );
    }

    // CLEAR INPUT FIELDS
    private void clearFields() {

        selectedProductId = -1;

        txtBarcode.setText("");
        txtName.setText("");
        txtCategory.setText("");
        txtPrice.setText("");
        txtStock.setText("");

        tblProducts.clearSelection();

        lblSelected.setText(
            "NO PRODUCT SELECTED"
        );

        lblSelected.setForeground(MUTED);
    }

    // DATABASE ERROR MESSAGE
    private void showDatabaseError(SQLException ex) {

        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // CURRENCY FORMAT
    private String money(double amount) {

        return String.format(
            Locale.US, "\u20B1%,.2f", amount
        );
    }

    // LABELED INPUT FIELD
    private void addField(
        JPanel panel, String title, JTextField field
    ) {

        JLabel label = createLabel(
            title, 12, MUTED, Font.BOLD
        );

        label.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        field.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(14));
    }

    // DARK ARCADE INPUT FIELD
    private JTextField createField() {

        JTextField field = new JTextField();

        field.setBackground(CARD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(CYAN);

        field.setSelectionColor(PURPLE);
        field.setSelectedTextColor(Color.WHITE);

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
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
            new Dimension(200, 38)
        );

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 38)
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
                    Math.max(0, getHeight() - 30),
                    4, 4
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);

        card.setBorder(
            new EmptyBorder(12, 15, 12, 10)
        );

        card.add(createLabel(
            title, 11, MUTED, Font.BOLD
        ), BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        return card;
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

                boolean restoring =
                    "RESTORE".equals(getText());

                Color base = restoring
                    ? new Color(18, 53, 41)
                    : background;

                Color ink = restoring
                    ? GREEN
                    : foreground;

                Color fill = base;

                if (!isEnabled()) {

                    fill = CARD.darker();

                } else if (getModel().isPressed()) {

                    fill = base.darker();

                } else if (getModel().isRollover()) {

                    fill = base.brighter();
                }

                g2.setColor(fill);

                g2.fillRoundRect(
                    1, 1,
                    getWidth() - 3,
                    getHeight() - 3,
                    14, 14
                );

                g2.setColor(
                    isEnabled() ? ink : MUTED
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
            new Dimension(110, 42)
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
