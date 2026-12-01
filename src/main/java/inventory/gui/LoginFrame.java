package inventory.gui;

import inventory.database.DBConnection;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame implements ActionListener {
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("Inventory Management System - Login");
        setSize(450, 330);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null); // Pure absolute layout
        getContentPane().setBackground(new Color(244, 246, 249));

        Font titleFont = new Font("Segoe UI", Font.BOLD, 20);
        Font subtitleFont = new Font("Segoe UI", Font.PLAIN, 12);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);

        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        );

        JPanel headerBanner = new JPanel();
        headerBanner.setLayout(null);
        headerBanner.setBounds(0, 0, 450, 70);
        headerBanner.setBackground(new Color(30, 58, 138));
        add(headerBanner);

        JLabel titleLabel = new JLabel("System Login");
        titleLabel.setBounds(160, 12, 200, 28);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.WHITE);
        headerBanner.add(titleLabel);

        JLabel subLabel = new JLabel("Inventory Management Portal");
        subLabel.setBounds(145, 40, 220, 20);
        subLabel.setFont(subtitleFont);
        subLabel.setForeground(new Color(191, 219, 254));
        headerBanner.add(subLabel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(55, 100, 100, 30);
        userLabel.setFont(labelFont);
        userLabel.setForeground(new Color(31, 41, 55));
        add(userLabel);

        userField = new JTextField("");
        userField.setBounds(155, 100, 220, 32);
        userField.setFont(fieldFont);
        userField.setBackground(Color.WHITE);
        userField.setBorder(fieldBorder);
        add(userField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(55, 150, 100, 30);
        passLabel.setFont(labelFont);
        passLabel.setForeground(new Color(31, 41, 55));
        add(passLabel);

        passField = new JPasswordField("");
        passField.setBounds(155, 150, 220, 32);
        passField.setFont(fieldFont);
        passField.setBackground(Color.WHITE);
        passField.setBorder(fieldBorder);
        add(passField);

        loginButton = new JButton("Sign In");
        loginButton.setBounds(155, 205, 220, 38);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(37, 99, 235));
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(this);
        add(loginButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new MainFrame().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credential!", "Access Denied", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}