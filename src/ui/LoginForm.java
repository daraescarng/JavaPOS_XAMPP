
package ui;

import config.DBConnection;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import util.PasswordUtil;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;
    private JLabel lblMessage;

    // ARCADE COLOR PALETTE
    private final Color DARK = new Color(8, 11, 22);
    private final Color PANEL = new Color(17, 19, 43);
    private final Color FIELD = new Color(23, 27, 48);
    private final Color CYAN = new Color(34, 211, 238);
    private final Color PURPLE = new Color(124, 58, 237);
    private final Color NEON = new Color(192, 132, 252);
    private final Color MUTED = new Color(165, 180, 213);
    private final Color PINK = new Color(251, 113, 133);

    public LoginForm() {
        initComponents();
    }

    private void initComponents() {

        setTitle("JavaPOS | Arcade Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setResizable(false);

        JPanel container = new JPanel(new BorderLayout(25, 0));
        container.setBackground(DARK);
        container.setBorder(new EmptyBorder(25, 25, 25, 25));

        // LEFT ARCADE BRANDING PANEL
        JPanel leftPanel = new JPanel(new GridBagLayout()) {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                GradientPaint gradient = new GradientPaint(
                    0, 0, PANEL,
                    getWidth(), getHeight(),
                    new Color(35, 15, 65)
                );

                g2.setPaint(gradient);
                g2.fillRoundRect(
                    0, 0, getWidth() - 1,
                    getHeight() - 1, 25, 25
                );

                // RETRO GRID BACKGROUND
                g2.setColor(new Color(100, 65, 160, 45));

                for (int x = 0; x < getWidth(); x += 30) {
                    g2.drawLine(x, 0, x, getHeight());
                }

                for (int y = 0; y < getHeight(); y += 30) {
                    g2.drawLine(0, y, getWidth(), y);
                }

                g2.setColor(PURPLE);
                g2.setStroke(new BasicStroke(2));

                g2.drawRoundRect(
                    1, 1, getWidth() - 3,
                    getHeight() - 3, 25, 25
                );

                g2.dispose();
            }
        };

        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(390, 500));

        JPanel branding = new JPanel();
        branding.setOpaque(false);
        branding.setLayout(
            new BoxLayout(branding, BoxLayout.Y_AXIS)
        );

        // CUSTOM ARCADE ICON
        JPanel arcadeIcon = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int x = (getWidth() - 150) / 2;

                // MONITOR GLOW
                g2.setColor(new Color(124, 58, 237, 70));
                g2.fillRoundRect(x - 5, 5, 160, 105, 22, 22);

                // MONITOR FRAME
                g2.setColor(DARK);
                g2.fillRoundRect(x, 10, 150, 95, 18, 18);

                g2.setColor(NEON);
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(x, 10, 150, 95, 18, 18);

                // MONITOR SCREEN
                g2.setColor(FIELD);
                g2.fillRoundRect(x + 12, 22, 126, 65, 8, 8);

                g2.setColor(CYAN);
                g2.drawRoundRect(x + 12, 22, 126, 65, 8, 8);

                // GAME CONTROLLER DIRECTION
                g2.fillRoundRect(x + 28, 48, 34, 8, 3, 3);
                g2.fillRoundRect(x + 41, 35, 8, 34, 3, 3);

                // GAME BUTTONS
                g2.setColor(PINK);
                g2.fillOval(x + 100, 37, 13, 13);

                g2.setColor(NEON);
                g2.fillOval(x + 114, 53, 13, 13);

                // MONITOR STAND
                g2.setColor(NEON);
                g2.fillRoundRect(x + 65, 105, 20, 15, 4, 4);

                g2.setColor(CYAN);
                g2.fillRoundRect(x + 35, 120, 80, 5, 5, 5);

                g2.dispose();
            }
        };

        arcadeIcon.setOpaque(false);
        arcadeIcon.setPreferredSize(new Dimension(200, 145));
        arcadeIcon.setMaximumSize(new Dimension(200, 145));
        arcadeIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logo = centeredLabel(
            "J A V A P O S", 36, CYAN, Font.BOLD
        );

        JLabel edition = centeredLabel(
            "L O G  I N",
            13, NEON, Font.BOLD
        );

        JLabel subtitle = centeredLabel(
            "<html><center>Point of Sale &amp;<br>"
            + "Inventory Management System</center></html>",
            15, MUTED, Font.PLAIN
        );

        JLabel designer = centeredLabel(
            "Project by Dara San E. Arong",
            15, Color.WHITE, Font.BOLD
        );
        
        JLabel course = centeredLabel(
            "BSIT - 1",
            15, Color.WHITE, Font.PLAIN
        );

        branding.add(arcadeIcon);
        branding.add(Box.createVerticalStrut(12));
        branding.add(logo);
        branding.add(Box.createVerticalStrut(8));
        branding.add(edition);
        branding.add(Box.createVerticalStrut(22));
        branding.add(subtitle);
        branding.add(Box.createVerticalStrut(35));
        branding.add(Box.createVerticalStrut(10));
        branding.add(designer);
        branding.add(course);

        leftPanel.add(branding);

        // RIGHT LOGIN PANEL
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(DARK);
        rightPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

    

        JLabel welcome = new JLabel("WELCOME BACK");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(Color.WHITE);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(welcome, gbc);

        JLabel description = new JLabel(
            "Enter your credentials to continue."
        );

        description.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );
        description.setForeground(MUTED);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        rightPanel.add(description, gbc);

        // USERNAME
        JLabel usernameLabel = new JLabel("USERNAME");
        usernameLabel.setFont(
            new Font("Consolas", Font.BOLD, 14)
        );
        usernameLabel.setForeground(NEON);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(usernameLabel, gbc);

        txtUsername = new JTextField();
        styleField(txtUsername);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(txtUsername, gbc);

        // PASSWORD
        JLabel passwordLabel = new JLabel("PASSWORD");
        passwordLabel.setFont(
            new Font("Consolas", Font.BOLD, 14)
        );
        passwordLabel.setForeground(NEON);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(passwordLabel, gbc);

        txtPassword = new JPasswordField();
        styleField(txtPassword);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(txtPassword, gbc);

        // SHOW PASSWORD
        JCheckBox showPassword = new JCheckBox("Show password");

        showPassword.setOpaque(false);
        showPassword.setForeground(MUTED);
        showPassword.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );
        showPassword.setFocusPainted(false);

        char defaultEcho = txtPassword.getEchoChar();

        showPassword.addActionListener(e -> {
            txtPassword.setEchoChar(
                showPassword.isSelected() ? (char) 0 : defaultEcho
            );
        });

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(showPassword, gbc);

        // LOGIN MESSAGE
        lblMessage = new JLabel(" ");
        lblMessage.setForeground(PINK);
        lblMessage.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(lblMessage, gbc);

        // ARCADE LOGIN BUTTON
        btnLogin = createButton(
            "START SESSION  >",
            PURPLE, Color.WHITE, NEON
        );

        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 12, 0);
        rightPanel.add(btnLogin, gbc);

        // EXIT BUTTON
        btnExit = createButton(
            "EXIT GAME",
            FIELD, PINK,
            new Color(65, 70, 107)
        );

        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(btnExit, gbc);

        JLabel footer = new JLabel(
            "\u25CF  PLAYER LOGIN",
            SwingConstants.CENTER
        );

        footer.setForeground(CYAN);
        footer.setFont(new Font("Consolas", Font.PLAIN, 12));

        gbc.gridy = 11;
        gbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(footer, gbc);

        // BUTTON ACTIONS
        btnLogin.addActionListener(
            this::btnLoginActionPerformed
        );

        btnExit.addActionListener(
            this::btnExitActionPerformed
        );

        getRootPane().setDefaultButton(btnLogin);

        container.add(leftPanel, BorderLayout.WEST);
        container.add(rightPanel, BorderLayout.CENTER);

        setContentPane(container);
        setLocationRelativeTo(null);
    }

    // CENTERED BRANDING LABEL
    private JLabel centeredLabel(
        String text, int size, Color color, int style
    ) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    // NEON INPUT FIELD DESIGN
    private void styleField(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setPreferredSize(new Dimension(320, 45));
        field.setBackground(FIELD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(CYAN);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(65, 70, 107), 1
                ),
                new EmptyBorder(8, 14, 8, 14)
            )
        );

        field.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                field.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CYAN, 2),
                        new EmptyBorder(7, 13, 7, 13)
                    )
                );
            }

            @Override
            public void focusLost(FocusEvent e) {

                field.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                            new Color(65, 70, 107), 1
                        ),
                        new EmptyBorder(8, 14, 8, 14)
                    )
                );
            }
        });
    }

    // ROUNDED GAMING BUTTON WITH HOVER EFFECT
    private JButton createButton(
        String text,
        Color background,
        Color foreground,
        Color borderColor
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

                if (getModel().isPressed()) {
                    fill = background.darker();
                } else if (getModel().isRollover()) {
                    fill = background.brighter();
                }

                g2.setColor(fill);

                g2.fillRoundRect(
                    1, 1, getWidth() - 3,
                    getHeight() - 3, 14, 14
                );

                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.5f));

                g2.drawRoundRect(
                    1, 1, getWidth() - 3,
                    getHeight() - 3, 14, 14
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Consolas", Font.BOLD, 15));
        button.setForeground(foreground);
        button.setPreferredSize(new Dimension(320, 46));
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

    // ORIGINAL DATABASE LOGIN FUNCTION
    private void btnLoginActionPerformed(ActionEvent evt) {

        String username = txtUsername.getText().trim();

        String password = new String(
            txtPassword.getPassword()
        );

        if (username.isBlank() || password.isBlank()) {

            lblMessage.setText(
                "Please enter your username and password."
            );

            return;
        }

        String sql =
            "SELECT user_id, username, full_name, role "
            + "FROM users WHERE username=? "
            + "AND password_hash=? AND is_active=1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, PasswordUtil.sha256(password));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    MainForm main = new MainForm(
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("role")
                    );

                    main.setVisible(true);
                    dispose();

                } else {

                    lblMessage.setText(
                        "ACCESS DENIED: Invalid credentials."
                    );

                    txtPassword.setText("");
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void btnExitActionPerformed(ActionEvent evt) {
        System.exit(0);
    }
}
