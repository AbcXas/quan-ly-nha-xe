package com.nhaxe.view;

import com.nhaxe.controller.LoginController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {

    private final LoginController loginController;

    private JTextField txtTenDangNhap;
    private JPasswordField txtMatKhau;
    private JCheckBox chkHienMatKhau;
    private JLabel lblThongBao;
    private JButton btnDangNhap;
    private JButton btnThoat;
    private char defaultEchoChar;

    public LoginFrame() {
        this.loginController = new LoginController();
        initComponents();
        bindEvents();
    }

    private void initComponents() {
        setTitle("Đăng nhập - Quản lý Nhà xe");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(new Color(245, 247, 250));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ NHÀ XE", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(25, 65, 130));

        JLabel lblSubtitle = new JLabel("Đăng nhập để tiếp tục làm việc", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(100, 110, 125));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.CENTER);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235), 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblUsername = new JLabel("Tên đăng nhập");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(lblUsername, gbc);

        txtTenDangNhap = new JTextField();
        txtTenDangNhap.setPreferredSize(new Dimension(320, 36));
        txtTenDangNhap.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        formPanel.add(txtTenDangNhap, gbc);

        JLabel lblPassword = new JLabel("Mật khẩu");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(lblPassword, gbc);

        txtMatKhau = new JPasswordField();
        txtMatKhau.setPreferredSize(new Dimension(320, 36));
        txtMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        defaultEchoChar = txtMatKhau.getEchoChar();
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(txtMatKhau, gbc);

        chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.setOpaque(false);
        chkHienMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(chkHienMatKhau, gbc);

        lblThongBao = new JLabel(" ");
        lblThongBao.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblThongBao.setForeground(new Color(198, 40, 40));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 14, 0);
        formPanel.add(lblThongBao, gbc);

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);

        btnDangNhap = new JButton("Đăng nhập");
        btnDangNhap.setPreferredSize(new Dimension(155, 38));
        btnDangNhap.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDangNhap.setBackground(new Color(25, 103, 210));
        btnDangNhap.setForeground(Color.WHITE);
        btnDangNhap.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnThoat = new JButton("Thoát");
        btnThoat.setPreferredSize(new Dimension(155, 38));
        btnThoat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnThoat.setCursor(new Cursor(Cursor.HAND_CURSOR));

        GridBagConstraints btnGbc = new GridBagConstraints();
        btnGbc.fill = GridBagConstraints.HORIZONTAL;
        btnGbc.weightx = 0.5;
        btnGbc.gridx = 0;
        btnGbc.insets = new Insets(0, 0, 0, 6);
        buttonPanel.add(btnDangNhap, btnGbc);

        btnGbc.gridx = 1;
        btnGbc.insets = new Insets(0, 6, 0, 0);
        buttonPanel.add(btnThoat, btnGbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 0, 0);
        formPanel.add(buttonPanel, gbc);

        rootPanel.add(formPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);
        getRootPane().setDefaultButton(btnDangNhap);
        pack();
        setLocationRelativeTo(null);
    }

    private void bindEvents() {
        chkHienMatKhau.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (chkHienMatKhau.isSelected()) {
                    txtMatKhau.setEchoChar((char) 0);
                } else {
                    txtMatKhau.setEchoChar(defaultEchoChar);
                }
            }
        });

        btnDangNhap.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        btnThoat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void handleLogin() {
        String username = txtTenDangNhap.getText();
        String password = new String(txtMatKhau.getPassword());

        lblThongBao.setText(" ");
        btnDangNhap.setEnabled(false);

        LoginController.LoginResult result = loginController.authenticate(username, password);
        btnDangNhap.setEnabled(true);

        if (result.isSuccess()) {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
            dispose();
            return;
        }

        lblThongBao.setText("<html>" + result.getMessage() + "</html>");
        txtMatKhau.setText("");

        if (result.isAccountLocked()) {
            JOptionPane.showMessageDialog(
                    this,
                    result.getMessage(),
                    "Tài khoản bị khóa",
                    JOptionPane.WARNING_MESSAGE
            );
        } else {
            txtMatKhau.requestFocusInWindow();
        }
    }
}
