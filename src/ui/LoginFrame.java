package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import enums.Role;
import model.Admin;
import model.User;
import model.Waiter;
import service.AuthService;
import util.ClockThread;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private RoundedButton btnLogin;

    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Restaurant Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        // ---------- BACKGROUND ----------
        BackgroundPanel background = new BackgroundPanel("/images/login_bg.jpg");
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        // ---------- CENTER PANEL ----------
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        // ---------- TITLE ----------
        JLabel lblTitle = new JLabel("Restaurant Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);

        GridBagConstraints gbcTitle = new GridBagConstraints();
        gbcTitle.gridx = 0;
        gbcTitle.gridy = 0;
        gbcTitle.gridwidth = 2;
        gbcTitle.insets = new Insets(10, 10, 10, 10);
        gbcTitle.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(lblTitle, gbcTitle);

        // ---------- USERNAME ----------
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(Color.WHITE);

        GridBagConstraints gbcUserLabel = new GridBagConstraints();
        gbcUserLabel.gridx = 0;
        gbcUserLabel.gridy = 1;
        gbcUserLabel.insets = new Insets(10, 10, 10, 10);
        gbcUserLabel.anchor = GridBagConstraints.EAST;
        centerPanel.add(lblUser, gbcUserLabel);

        txtUsername = new JTextField(16);
        styleField(txtUsername);

        GridBagConstraints gbcUserField = new GridBagConstraints();
        gbcUserField.gridx = 1;
        gbcUserField.gridy = 1;
        gbcUserField.insets = new Insets(10, 10, 10, 10);
        gbcUserField.fill = GridBagConstraints.HORIZONTAL;
        gbcUserField.weightx = 1.0;
        centerPanel.add(txtUsername, gbcUserField);

        // ---------- PASSWORD ----------
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(Color.WHITE);

        GridBagConstraints gbcPassLabel = new GridBagConstraints();
        gbcPassLabel.gridx = 0;
        gbcPassLabel.gridy = 2;
        gbcPassLabel.insets = new Insets(10, 10, 10, 10);
        gbcPassLabel.anchor = GridBagConstraints.EAST;
        centerPanel.add(lblPass, gbcPassLabel);

        txtPassword = new JPasswordField(16);
        styleField(txtPassword);

        GridBagConstraints gbcPassField = new GridBagConstraints();
        gbcPassField.gridx = 1;
        gbcPassField.gridy = 2;
        gbcPassField.insets = new Insets(10, 10, 10, 10);
        gbcPassField.fill = GridBagConstraints.HORIZONTAL;
        gbcPassField.weightx = 1.0;
        centerPanel.add(txtPassword, gbcPassField);

        // ---------- ROUNDED LOGIN BUTTON ----------
        btnLogin = new RoundedButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(new Color(0, 120, 215));
        btnLogin.setEnabled(false); // 🔒 disabled initially
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btnLogin.isEnabled())
                    btnLogin.setBackground(new Color(30, 144, 255));
            }
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(new Color(0, 120, 215));
            }
        });

        btnLogin.addActionListener(e -> doLogin());

        GridBagConstraints gbcButton = new GridBagConstraints();
        gbcButton.gridx = 0;
        gbcButton.gridy = 3;
        gbcButton.gridwidth = 2;
        gbcButton.insets = new Insets(20, 10, 10, 10);
        gbcButton.fill = GridBagConstraints.HORIZONTAL;
        gbcButton.weightx = 1.0;
        centerPanel.add(btnLogin, gbcButton);

        // ---------- ENABLE BUTTON WHEN FIELDS FILLED ----------
        DocumentListener validator = new DocumentListener() {
            private void check() {
                btnLogin.setEnabled(
                        !txtUsername.getText().trim().isEmpty()
                                && txtPassword.getPassword().length > 0
                );
            }
            public void insertUpdate(DocumentEvent e) { check(); }
            public void removeUpdate(DocumentEvent e) { check(); }
            public void changedUpdate(DocumentEvent e) { check(); }
        };

        txtUsername.getDocument().addDocumentListener(validator);
        txtPassword.getDocument().addDocumentListener(validator);

        // ---------- ADD CENTER PANEL ----------
        GridBagConstraints gbcCenter = new GridBagConstraints();
        gbcCenter.gridx = 0;
        gbcCenter.gridy = 0;
        gbcCenter.anchor = GridBagConstraints.CENTER;
        background.add(centerPanel, gbcCenter);

        // ---------- CLOCK ----------
        JLabel clockLabel = new JLabel();
        clockLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        clockLabel.setForeground(Color.WHITE);

        GridBagConstraints gbcClock = new GridBagConstraints();
        gbcClock.gridx = 0;
        gbcClock.gridy = 1;
        gbcClock.anchor = GridBagConstraints.SOUTHWEST;
        gbcClock.insets = new Insets(0, 10, 10, 0);
        background.add(clockLabel, gbcClock);

        new ClockThread(clockLabel).start();
    }

    // ---------- LOGIN LOGIC ----------
    private void doLogin() {
        User user = authService.login(
                txtUsername.getText().trim(),
                new String(txtPassword.getPassword())
        );

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid credentials!");
            return;
        }

        if (user.getRole() == Role.ADMIN) {
            new AdminFrame((Admin) user).setVisible(true);
        } else {
            new WaiterFrame((Waiter) user).setVisible(true);
        }

        dispose();
    }

    // ---------- FIELD STYLE ----------
    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(255, 255, 255, 190));
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    }

    // ---------- ROUNDED BUTTON ----------
    static class RoundedButton extends JButton {
        public RoundedButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isEnabled() ? getBackground() : Color.GRAY);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;

            g2.setColor(getForeground());
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    // ---------- BACKGROUND PANEL ----------
    static class BackgroundPanel extends JPanel {
        private Image image;

        public BackgroundPanel(String path) {
            URL url = getClass().getResource(path);
            if (url != null) {
                image = new ImageIcon(url).getImage();
            } else {
                System.err.println("❌ Image not found: " + path);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image != null) {
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}
