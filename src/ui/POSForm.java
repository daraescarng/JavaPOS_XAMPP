
package ui;

import dao.ProductDAO;
import dao.SaleDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import model.CartItem;
import model.Product;
import util.ReceiptUtil;

public class POSForm extends JFrame {

    private final int userId;
    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final List<CartItem> cart = new ArrayList<>();

    private JTextField txtSearch, txtQty, txtDiscount,
            txtTax, txtPayment;

    private JLabel lblSubtotal, lblGrandTotal, lblChange;
    private JLabel lblCartCount, lblStatus;

    private JTable tblProducts, tblCart;
    private DefaultTableModel productModel, cartModel;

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

    public POSForm(int userId) {

        this.userId = userId;

        initComponents();
        loadProducts("");
        updateTotals();
    }

    private void initComponents() {

        setTitle("JavaPOS | Arcade Checkout Station");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 700));

        JPanel mainPanel = new JPanel(
            new BorderLayout(15, 15)
        );

        mainPanel.setBackground(DARK);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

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
            "CHECKOUT STATION",
            30, CYAN, Font.BOLD
        ));

      

        JPanel sessionPanel = new JPanel();
        sessionPanel.setOpaque(false);
        sessionPanel.setLayout(
            new BoxLayout(sessionPanel, BoxLayout.Y_AXIS)
        );

        sessionPanel.add(createLabel(
            "\u25CF SESSION ACTIVE",
            13, GREEN, Font.BOLD
        ));

        sessionPanel.add(Box.createVerticalStrut(5));

        sessionPanel.add(createLabel(
            "CASHIER ID: " + userId,
            12, MUTED, Font.PLAIN
        ));

        sessionPanel.add(Box.createVerticalStrut(8));

        JButton btnBack = createButton(
            "< BACK TO DASHBOARD", CARD, NEON
        );

        sessionPanel.add(btnBack);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(sessionPanel, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel content = new JPanel(
            new BorderLayout(15, 15)
        );

        content.setOpaque(false);

        JPanel shoppingArea = new JPanel(
            new GridLayout(2, 1, 12, 12)
        );

        shoppingArea.setOpaque(false);

        // PRODUCT SELECTION PANEL
        JPanel productPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        productPanel.setBackground(PANEL);
        productPanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        JPanel productTop = new JPanel();
        productTop.setOpaque(false);
        productTop.setLayout(
            new BoxLayout(productTop, BoxLayout.Y_AXIS)
        );

        productTop.add(createLabel(
            "01 PRODUCT SELECTION",
            16, NEON, Font.BOLD
        ));

        productTop.add(Box.createVerticalStrut(10));

        JPanel searchPanel = new JPanel(
            new BorderLayout(8, 8)
        );

        searchPanel.setOpaque(false);

        txtSearch = createField("");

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

        productTop.add(searchPanel);

        productPanel.add(productTop, BorderLayout.NORTH);

        // PRODUCT TABLE
        productModel = new DefaultTableModel(
            new String[]{
                "ID", "BARCODE", "PRODUCT",
                "PRICE", "STOCK", "STATUS"
            }, 0
        ) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {

                if (c == 0 || c == 4) {
                    return Integer.class;
                }

                if (c == 3) {
                    return Double.class;
                }

                return String.class;
            }
        };

        tblProducts = new JTable(productModel);

        styleTable(tblProducts);

        // HIDE INTERNAL PRODUCT ID
        tblProducts.removeColumn(
            tblProducts.getColumnModel().getColumn(0)
        );

        tblProducts.getColumnModel()
            .getColumn(1).setPreferredWidth(150);

        tblProducts.getColumnModel()
            .getColumn(4).setPreferredWidth(120);

        tblProducts.getColumnModel()
            .getColumn(2).setCellRenderer(moneyRenderer());

        // COLORED STOCK STATUS TEXT ONLY
        tblProducts.getColumnModel()
            .getColumn(4)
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

                    setBackground(selected ? PURPLE : CARD);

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

        productPanel.add(
            createScrollPane(tblProducts),
            BorderLayout.CENTER
        );

        // ADD TO CART PANEL
        JPanel addPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        addPanel.setOpaque(false);

        txtQty = createField("1");
        txtQty.setPreferredSize(new Dimension(65, 38));

        JButton btnAddToCart = createButton(
            "+ ADD TO CART", PURPLE, Color.WHITE
        );

        addPanel.add(createLabel(
            "QUANTITY:", 12, MUTED, Font.BOLD
        ));

        addPanel.add(txtQty);
        addPanel.add(btnAddToCart);

        productPanel.add(addPanel, BorderLayout.SOUTH);

        shoppingArea.add(productPanel);

        // SHOPPING CART PANEL
        JPanel cartPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        cartPanel.setBackground(PANEL);
        cartPanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);

        cartHeader.add(createLabel(
            "02 SHOPPING CART",
            16, NEON, Font.BOLD
        ), BorderLayout.WEST);

        lblCartCount = createLabel(
            "0 ITEM(S)", 12, CYAN, Font.BOLD
        );

        cartHeader.add(lblCartCount, BorderLayout.EAST);

        cartPanel.add(cartHeader, BorderLayout.NORTH);

        cartModel = new DefaultTableModel(
            new String[]{
                "PRODUCT", "PRICE", "QTY", "LINE TOTAL"
            }, 0
        ) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {

                if (c == 1 || c == 3) {
                    return Double.class;
                }

                if (c == 2) {
                    return Integer.class;
                }

                return String.class;
            }
        };

        tblCart = new JTable(cartModel);
        styleTable(tblCart);

        tblCart.getColumnModel()
            .getColumn(0).setPreferredWidth(180);

        tblCart.getColumnModel()
            .getColumn(1).setCellRenderer(moneyRenderer());

        tblCart.getColumnModel()
            .getColumn(3).setCellRenderer(moneyRenderer());

        cartPanel.add(
            createScrollPane(tblCart),
            BorderLayout.CENTER
        );

        JPanel cartButtons = new JPanel(
            new GridLayout(1, 2, 10, 0)
        );

        cartButtons.setOpaque(false);

        JButton btnRemove = createButton(
            "REMOVE ITEM",
            new Color(65, 22, 40), RED
        );

        JButton btnClearCart = createButton(
            "CLEAR CART", CARD, YELLOW
        );

        cartButtons.add(btnRemove);
        cartButtons.add(btnClearCart);

        cartPanel.add(cartButtons, BorderLayout.SOUTH);

        shoppingArea.add(cartPanel);

        content.add(shoppingArea, BorderLayout.CENTER);

        // PAYMENT SUMMARY PANEL
        JPanel paymentPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        paymentPanel.setBackground(PANEL);
        paymentPanel.setPreferredSize(
            new Dimension(325, 0)
        );

        paymentPanel.setBorder(
            new EmptyBorder(18, 18, 18, 18)
        );

        JPanel paymentContent = new JPanel();
        paymentContent.setOpaque(false);
        paymentContent.setLayout(
            new BoxLayout(paymentContent, BoxLayout.Y_AXIS)
        );

        JLabel paymentTitle = createLabel(
            "03 PAYMENT SUMMARY",
            16, NEON, Font.BOLD
        );

        paymentTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        paymentContent.add(paymentTitle);
        paymentContent.add(Box.createVerticalStrut(20));

        lblSubtotal = createLabel(
            money(0), 18, Color.WHITE, Font.BOLD
        );

        JPanel subtotalRow = new JPanel(new BorderLayout());
        subtotalRow.setOpaque(false);

        subtotalRow.add(createLabel(
            "SUBTOTAL", 13, MUTED, Font.BOLD
        ), BorderLayout.WEST);

        subtotalRow.add(lblSubtotal, BorderLayout.EAST);

        subtotalRow.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 35)
        );

        subtotalRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        paymentContent.add(subtotalRow);
        paymentContent.add(Box.createVerticalStrut(12));

        txtDiscount = createField("0.00");
        txtTax = createField("0.00");
        txtPayment = createField("0.00");

        addField(
            paymentContent, "DISCOUNT (PHP)", txtDiscount
        );

        addField(
            paymentContent, "TAX (PHP)", txtTax
        );

        // GRAND TOTAL DISPLAY
        lblGrandTotal = createLabel(
            money(0), 34, CYAN, Font.BOLD
        );

        JPanel totalCard = createTotalCard(
            "GRAND TOTAL", lblGrandTotal, CYAN
        );

        paymentContent.add(totalCard);
        paymentContent.add(Box.createVerticalStrut(15));

        addField(
            paymentContent, "CASH PAYMENT (PHP)", txtPayment
        );

        // CHANGE DISPLAY
        lblChange = createLabel(
            money(0), 28, GREEN, Font.BOLD
        );

        JPanel changeCard = createTotalCard(
            "CHANGE", lblChange, GREEN
        );

        paymentContent.add(changeCard);
        paymentContent.add(Box.createVerticalGlue());
        paymentContent.add(Box.createVerticalStrut(15));

        JButton btnCheckout = createButton(
            "CHECKOUT  >", PURPLE, Color.WHITE
        );

        btnCheckout.setFont(
            new Font("Consolas", Font.BOLD, 18)
        );

        btnCheckout.setPreferredSize(
            new Dimension(280, 55)
        );

        btnCheckout.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 55)
        );

        btnCheckout.setAlignmentX(Component.LEFT_ALIGNMENT);

        paymentContent.add(btnCheckout);

        paymentPanel.add(paymentContent, BorderLayout.CENTER);

        content.add(paymentPanel, BorderLayout.EAST);

        mainPanel.add(content, BorderLayout.CENTER);

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        footer.add(createLabel(
            "Project by Dara San E. Arong",
            12, NEON, Font.PLAIN
        ), BorderLayout.WEST);

        lblStatus = createLabel(
            "\u25CF READY FOR TRANSACTION",
            12, GREEN, Font.BOLD
        );

        footer.add(lblStatus, BorderLayout.EAST);

        mainPanel.add(footer, BorderLayout.SOUTH);

        // BUTTON ACTIONS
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

        btnAddToCart.addActionListener(e -> addToCart());

        txtQty.addActionListener(e -> addToCart());

        btnRemove.addActionListener(e -> removeFromCart());

        btnClearCart.addActionListener(e -> clearCart());

        btnCheckout.addActionListener(e -> checkout());

        btnBack.addActionListener(e -> closePOS());

        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                java.awt.event.WindowEvent e
            ) {
                closePOS();
            }
        });

        // DOUBLE CLICK PRODUCT TO ADD TO CART
        tblProducts.addMouseListener(
            new java.awt.event.MouseAdapter() {

                @Override
                public void mouseClicked(
                    java.awt.event.MouseEvent e
                ) {

                    if (e.getClickCount() == 2
                            && tblProducts.rowAtPoint(
                                e.getPoint()) >= 0) {

                        addToCart();
                    }
                }
            }
        );

        // LIVE PAYMENT CALCULATIONS
        DocumentListener liveCalc = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                updateTotals();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateTotals();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateTotals();
            }
        };

        txtDiscount.getDocument()
            .addDocumentListener(liveCalc);

        txtTax.getDocument()
            .addDocumentListener(liveCalc);

        txtPayment.getDocument()
            .addDocumentListener(liveCalc);

        setContentPane(mainPanel);
        setLocationRelativeTo(null);
    }

    // LOAD AVAILABLE PRODUCTS
    private void loadProducts(String search) {

        try {

            List<Product> products = productDAO.findAll(search);

            productModel.setRowCount(0);

            for (Product p : products) {

                String status;

                if (p.getStock() <= 0) {
                    status = "OUT OF STOCK";

                } else if (p.getStock() <= 5) {
                    status = "LOW STOCK";

                } else {
                    status = "IN STOCK";
                }

                productModel.addRow(new Object[]{
                    p.getProductId(),
                    p.getBarcode(),
                    p.getProductName(),
                    p.getPrice(),
                    p.getStock(),
                    status
                });
            }

            lblStatus.setText(
                "\u25CF READY FOR TRANSACTION"
            );

            lblStatus.setForeground(GREEN);

        } catch (SQLException ex) {

            productModel.setRowCount(0);

            lblStatus.setText("\u25CF DATABASE ERROR");
            lblStatus.setForeground(RED);

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ADD PRODUCT TO CART
    private void addToCart() {

        int selectedRow = tblProducts.getSelectedRow();

        if (selectedRow < 0) {

            JOptionPane.showMessageDialog(
                this, "Please select a product."
            );

            return;
        }

        int row = tblProducts.convertRowIndexToModel(
            selectedRow
        );

        try {

            int qty = Integer.parseInt(
                txtQty.getText().trim()
            );

            int stock = (int) productModel.getValueAt(row, 4);

            if (qty <= 0 || qty > stock) {

                JOptionPane.showMessageDialog(
                    this,
                    "Invalid quantity or insufficient stock."
                );

                return;
            }

            int id = (int) productModel.getValueAt(row, 0);

            String barcode =
                productModel.getValueAt(row, 1).toString();

            String name =
                productModel.getValueAt(row, 2).toString();

            double price =
                (double) productModel.getValueAt(row, 3);

            for (CartItem item : cart) {

                if (item.getProduct().getProductId() == id) {

                    if (qty > stock - item.getQuantity()) {

                        JOptionPane.showMessageDialog(
                            this, "Exceeds available stock."
                        );

                        return;
                    }

                    item.setQuantity(
                        item.getQuantity() + qty
                    );

                    refreshCart();
                    txtQty.setText("1");

                    lblStatus.setText(
                        "\u25CF ITEM QUANTITY UPDATED"
                    );

                    lblStatus.setForeground(GREEN);

                    return;
                }
            }

            cart.add(new CartItem(
                new Product(
                    id, barcode, name, "", price, stock
                ),
                qty
            ));

            refreshCart();

            txtQty.setText("1");

            lblStatus.setText("\u25CF ITEM ADDED TO CART");
            lblStatus.setForeground(GREEN);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Enter a valid quantity."
            );
        }
    }

    // REMOVE SELECTED ITEM
    private void removeFromCart() {

        int row = tblCart.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                this, "Select an item to remove."
            );

            return;
        }

        int modelRow = tblCart.convertRowIndexToModel(row);

        cart.remove(modelRow);
        refreshCart();

        lblStatus.setText("\u25CF ITEM REMOVED");
        lblStatus.setForeground(YELLOW);
    }

    // CLEAR ENTIRE CART
    private void clearCart() {

        if (cart.isEmpty()) {
            resetTransaction();
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Remove all items from the shopping cart?",
            "Clear Cart",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            resetTransaction();

            lblStatus.setText("\u25CF CART CLEARED");
            lblStatus.setForeground(YELLOW);
        }
    }

    // REFRESH SHOPPING CART
    private void refreshCart() {

        cartModel.setRowCount(0);

        int itemCount = 0;

        for (CartItem item : cart) {

            cartModel.addRow(new Object[]{
                item.getProduct().getProductName(),
                item.getProduct().getPrice(),
                item.getQuantity(),
                item.getLineTotal()
            });

            itemCount += item.getQuantity();
        }

        lblCartCount.setText(itemCount + " ITEM(S)");

        updateTotals();
    }

    // LIVE TOTAL CALCULATIONS
    private void updateTotals() {

        double subtotal = roundMoney(
            cart.stream()
                .mapToDouble(CartItem::getLineTotal)
                .sum()
        );

        double discount = parseDoubleSafe(
            txtDiscount.getText()
        );

        double tax = parseDoubleSafe(
            txtTax.getText()
        );

        double payment = parseDoubleSafe(
            txtPayment.getText()
        );

        double grandTotal = roundMoney(
            Math.max(0, subtotal - discount + tax)
        );

        double change = roundMoney(
            Math.max(0, payment - grandTotal)
        );

        lblSubtotal.setText(money(subtotal));
        lblGrandTotal.setText(money(grandTotal));
        lblChange.setText(money(change));

        if (payment < grandTotal) {
            lblChange.setForeground(YELLOW);
        } else {
            lblChange.setForeground(GREEN);
        }
    }

    // CHECKOUT TRANSACTION
    private void checkout() {

        if (cart.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Cart is empty."
            );

            return;
        }

        double subtotal = roundMoney(
            cart.stream()
                .mapToDouble(CartItem::getLineTotal)
                .sum()
        );

        double discount;
        double tax;
        double payment;

        try {

            discount = parseAmount(txtDiscount.getText());
            tax = parseAmount(txtTax.getText());
            payment = parseAmount(txtPayment.getText());

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Enter valid non-negative payment, discount and tax amounts.",
                "Invalid Amount",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (discount > subtotal) {

            JOptionPane.showMessageDialog(
                this, "Discount cannot exceed subtotal."
            );

            return;
        }

        double grandTotal = roundMoney(
            subtotal - discount + tax
        );

        if (payment < grandTotal) {

            JOptionPane.showMessageDialog(
                this,
                "Insufficient payment.\nAmount needed: "
                    + money(grandTotal - payment),
                "Payment Required",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        double change = roundMoney(payment - grandTotal);

        String receiptNo = ReceiptUtil.generateReceiptNo();

        try {

            saleDAO.recordSale(
                receiptNo,
                userId,
                cart,
                subtotal,
                discount,
                tax,
                grandTotal,
                payment,
                change
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Checkout error: " + ex.getMessage(),
                "Transaction Failed",
                JOptionPane.ERROR_MESSAGE
            );

            loadProducts(txtSearch.getText().trim());

            return;
        }

        // SALE SUCCESSFULLY RECORDED
        String receiptText;

        try {

            receiptText = ReceiptUtil.formatReceipt(
                receiptNo,
                userId,
                cart,
                subtotal,
                discount,
                tax,
                grandTotal,
                payment,
                change
            );

        } catch (RuntimeException ex) {

            resetTransaction();
            txtSearch.setText("");
            loadProducts("");

            JOptionPane.showMessageDialog(
                this,
                "Sale recorded successfully.\n"
                    + "Receipt display failed.\n"
                    + "Receipt number: " + receiptNo
            );

            return;
        }

        resetTransaction();

        txtSearch.setText("");
        loadProducts("");

        lblStatus.setText(
            "\u25CF TRANSACTION COMPLETED"
        );

        lblStatus.setForeground(GREEN);

        showReceipt(receiptText, grandTotal, change);
    }

    // ARCADE RECEIPT WINDOW
    private void showReceipt(
        String receiptText,
        double total,
        double change
    ) {

        JDialog receiptDialog = new JDialog(
            this, "JavaPOS | Mission Complete", true
        );

        receiptDialog.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
        );

        receiptDialog.setSize(480, 650);

        JPanel receiptPanel = new JPanel(
            new BorderLayout(15, 15)
        );

        receiptPanel.setBackground(DARK);
        receiptPanel.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        JPanel receiptHeader = new JPanel();
        receiptHeader.setOpaque(false);
        receiptHeader.setLayout(
            new BoxLayout(receiptHeader, BoxLayout.Y_AXIS)
        );

        JLabel success = createLabel(
            "\u2713 MISSION COMPLETE",
            25, GREEN, Font.BOLD
        );

        success.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = createLabel(
            "TRANSACTION SUCCESSFUL",
            13, NEON, Font.BOLD
        );

        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        receiptHeader.add(success);
        receiptHeader.add(Box.createVerticalStrut(5));
        receiptHeader.add(message);

        receiptPanel.add(receiptHeader, BorderLayout.NORTH);

        JTextArea area = new JTextArea(receiptText);

        area.setBackground(CARD);
        area.setForeground(Color.WHITE);
        area.setCaretColor(CYAN);

        area.setFont(
            new Font("Monospaced", Font.PLAIN, 13)
        );

        area.setEditable(false);
        area.setBorder(new EmptyBorder(15, 15, 15, 15));
        area.setCaretPosition(0);

        JScrollPane receiptScroll = new JScrollPane(area);

        receiptScroll.setBorder(
            BorderFactory.createLineBorder(NEON)
        );

        receiptPanel.add(
            receiptScroll, BorderLayout.CENTER
        );

        JPanel receiptBottom = new JPanel();
        receiptBottom.setOpaque(false);
        receiptBottom.setLayout(
            new BoxLayout(receiptBottom, BoxLayout.Y_AXIS)
        );

        JPanel receiptTotals = new JPanel(
            new GridLayout(1, 2, 10, 0)
        );

        receiptTotals.setOpaque(false);

        receiptTotals.add(createTotalCard(
            "TOTAL PAID FOR SALE",
            createLabel(money(total), 22, CYAN, Font.BOLD),
            CYAN
        ));

        receiptTotals.add(createTotalCard(
            "CHANGE",
            createLabel(money(change), 22, GREEN, Font.BOLD),
            GREEN
        ));

        receiptBottom.add(receiptTotals);
        receiptBottom.add(Box.createVerticalStrut(12));

        JButton btnDone = createButton(
            "NEXT TRANSACTION  >", PURPLE, Color.WHITE
        );

        btnDone.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        btnDone.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnDone.addActionListener(e ->
            receiptDialog.dispose()
        );

        receiptBottom.add(btnDone);

        receiptPanel.add(
            receiptBottom, BorderLayout.SOUTH
        );

        receiptDialog.setContentPane(receiptPanel);
        receiptDialog.setLocationRelativeTo(this);
        receiptDialog.setVisible(true);
    }

    // RESET TRANSACTION
    private void resetTransaction() {

        cart.clear();

        txtPayment.setText("0.00");
        txtDiscount.setText("0.00");
        txtTax.setText("0.00");
        txtQty.setText("1");

        refreshCart();
    }

    // RETURN TO DASHBOARD
    private void closePOS() {

        if (!cart.isEmpty()) {

            int answer = JOptionPane.showConfirmDialog(
                this,
                "There are items in your cart.\n"
                    + "Discard this transaction?",
                "Return to Dashboard",
                JOptionPane.YES_NO_OPTION
            );

            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        dispose();
    }

    // CURRENCY FORMAT
    private String money(double amount) {

        return String.format(
            Locale.US, "\u20B1%,.2f", amount
        );
    }

    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    // VALIDATE MONETARY INPUT
    private double parseAmount(String text) {

        if (text.trim().isEmpty()) {
            return 0.0;
        }

        double value = Double.parseDouble(text.trim());

        if (!Double.isFinite(value) || value < 0) {
            throw new NumberFormatException();
        }

        if (value > 999999999.99) {
            throw new NumberFormatException();
        }

        return roundMoney(value);
    }

    private double parseDoubleSafe(String text) {

        try {
            return parseAmount(text);

        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    // TABLE CURRENCY RENDERER
    private DefaultTableCellRenderer moneyRenderer() {

        return new DefaultTableCellRenderer() {

            @Override
            protected void setValue(Object value) {

                setHorizontalAlignment(SwingConstants.RIGHT);

                if (value instanceof Number) {

                    setText(money(
                        ((Number) value).doubleValue()
                    ));

                } else {
                    super.setValue(value);
                }
            }
        };
    }

    // DARK TABLE DESIGN
    private void styleTable(JTable table) {

        table.setBackground(CARD);
        table.setForeground(Color.WHITE);

        table.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        table.setRowHeight(35);

        table.setGridColor(new Color(45, 48, 75));
        table.setShowVerticalLines(false);

        table.setSelectionBackground(PURPLE);
        table.setSelectionForeground(Color.WHITE);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setFillsViewportHeight(true);

        table.getTableHeader().setBackground(PURPLE);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getTableHeader().setFont(
            new Font("Consolas", Font.BOLD, 12)
        );

        table.getTableHeader().setPreferredSize(
            new Dimension(0, 35)
        );

        table.getTableHeader().setReorderingAllowed(false);
    }

    private JScrollPane createScrollPane(JTable table) {

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scroll.getViewport().setBackground(CARD);

        return scroll;
    }

    // NEON TOTAL DISPLAY
    private JPanel createTotalCard(
        String title, JLabel value, Color accent
    ) {

        JPanel card = new JPanel(
            new BorderLayout(5, 5)
        );

        card.setBackground(DARK);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent),
                new EmptyBorder(12, 15, 12, 15)
            )
        );

        card.add(createLabel(
            title, 12, accent, Font.BOLD
        ), BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        card.setPreferredSize(
            new Dimension(280, 85)
        );

        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 85)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    // LABELED PAYMENT FIELD
    private void addField(
        JPanel panel, String title, JTextField field
    ) {

        JLabel label = createLabel(
            title, 12, MUTED, Font.BOLD
        );

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    // DARK INPUT FIELD
    private JTextField createField(String value) {

        JTextField field = new JTextField(value);

        field.setBackground(CARD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(CYAN);

        field.setSelectionColor(PURPLE);
        field.setSelectedTextColor(Color.WHITE);

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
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
            new Dimension(180, 38)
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

                Graphics2D g2 = (Graphics2D) g.create();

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
                Math.max(100, text.length() * 8 + 20),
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
