package com.mailserver.client;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.mailserver.dao.UserDAO;
import com.mailserver.model.User;

public class RegisterGUI extends JFrame {

        private JTextField usernameField;
        private JTextField emailField;
        private JPasswordField passwordField;
        private JPasswordField confirmPasswordField;

        public RegisterGUI() {

                setTitle("Create Account");
                setSize(500, 560);
                setMinimumSize(new Dimension(460, 520));
                setLocationRelativeTo(null);
                setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                JPanel mainPanel = new JPanel();
                mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
                mainPanel.setBackground(new Color(246, 248, 252));
                mainPanel.setBorder(
                                BorderFactory.createEmptyBorder(
                                                34, 48, 34, 48));

                JLabel title = new JLabel("Create your account");
                title.setFont(
                                new Font("Segoe UI", Font.BOLD, 24));
                title.setAlignmentX(Component.CENTER_ALIGNMENT);
                title.setForeground(new Color(32, 33, 36));

                mainPanel.add(title);
                mainPanel.add(Box.createVerticalStrut(30));

                // Username
                mainPanel.add(fieldLabel("Username"));

                usernameField = new JTextField();
                usernameField.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 40));
                styleField(usernameField);

                mainPanel.add(usernameField);
                mainPanel.add(Box.createVerticalStrut(15));

                // Email
                mainPanel.add(fieldLabel("Email"));

                emailField = new JTextField();
                emailField.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 40));
                styleField(emailField);

                mainPanel.add(emailField);
                mainPanel.add(Box.createVerticalStrut(15));

                // Password
                mainPanel.add(fieldLabel("Password"));

                passwordField = new JPasswordField();
                passwordField.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 40));
                styleField(passwordField);

                mainPanel.add(passwordField);
                mainPanel.add(Box.createVerticalStrut(15));

                // Confirm password
                mainPanel.add(fieldLabel("Confirm Password"));

                confirmPasswordField = new JPasswordField();
                confirmPasswordField.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 40));
                styleField(confirmPasswordField);

                mainPanel.add(confirmPasswordField);
                mainPanel.add(Box.createVerticalStrut(25));

                // Register button
                JButton registerButton = new JButton("CREATE ACCOUNT");

                registerButton.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                registerButton.setPreferredSize(
                                new Dimension(200, 45));
                stylePrimaryButton(registerButton);

                mainPanel.add(registerButton);

                mainPanel.add(Box.createVerticalStrut(15));

                // Back
                JButton backButton = new JButton("BACK TO LOGIN");

                backButton.setAlignmentX(
                                Component.CENTER_ALIGNMENT);
                backButton.setForeground(new Color(11, 87, 208));
                backButton.setFocusPainted(false);
                backButton.setContentAreaFilled(false);
                backButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));

                mainPanel.add(backButton);

                registerButton.addActionListener(
                                e -> register());

                backButton.addActionListener(e -> {

                        dispose();

                        new MailClientGUI()
                                        .setVisible(true);
                });

                add(mainPanel);
        }

        private JLabel fieldLabel(String text) {
                JLabel label = new JLabel(text);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                label.setForeground(new Color(95, 99, 104));
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                return label;
        }

        private void styleField(JTextField field) {
                field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                field.setForeground(new Color(32, 33, 36));
                field.setBackground(java.awt.Color.WHITE);
                field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                                javax.swing.BorderFactory.createLineBorder(new Color(218, 220, 224)),
                                javax.swing.BorderFactory.createEmptyBorder(8, 11, 8, 11)));
        }

        private void stylePrimaryButton(JButton button) {
                button.setFont(new Font("Segoe UI", Font.BOLD, 13));
                button.setForeground(java.awt.Color.WHITE);
                button.setBackground(new Color(11, 87, 208));
                button.setOpaque(true);
                button.setBorderPainted(false);
                button.setFocusPainted(false);
                button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }

        private void register() {

                String username = usernameField.getText().trim();

                String email = emailField.getText().trim();

                String password = new String(
                                passwordField.getPassword());

                String confirmPassword = new String(
                                confirmPasswordField
                                                .getPassword());

                // ==============================
                // VALIDATE
                // ==============================

                if (username.isEmpty()
                                || email.isEmpty()
                                || password.isEmpty()
                                || confirmPassword.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Vui lòng nhập đầy đủ thông tin.");

                        return;
                }

                if (!email.contains("@")) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Email không hợp lệ.");

                        return;
                }

                if (!password.equals(confirmPassword)) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Mật khẩu xác nhận không khớp.");

                        return;
                }

                if (password.length() < 6) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Mật khẩu phải có ít nhất 6 ký tự.");

                        return;
                }

                // ==============================
                // CREATE USER
                // ==============================

                User user = new User();

                user.setUsername(username);
                user.setEmail(email);
                user.setPassword(password);

                UserDAO userDAO = new UserDAO();

                boolean success = userDAO.register(user);

                if (success) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Tạo tài khoản thành công!");

                        dispose();

                        new MailClientGUI()
                                        .setVisible(true);

                } else {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Không thể tạo tài khoản.\n"
                                                        + "Username hoặc email có thể đã tồn tại.",
                                        "Đăng ký thất bại",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        public static void main(String[] args) {

                SwingUtilities.invokeLater(() -> {

                        new RegisterGUI()
                                        .setVisible(true);
                });
        }
}
