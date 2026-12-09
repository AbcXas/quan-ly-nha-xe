package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.NhatKyController;
import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class NhatKyHeThongPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DT_SEC_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final NhatKyController controller;
    private List<NhatKyHeThong> currentLogs;
    private boolean suppressCombos;

    private JComboBox<String> cboTaiKhoan;
    private JComboBox<String> cboHanhDong;
    private JComboBox<String> cboDoiTuong;
    private JTextField txtTuNgay;
    private JTextField txtDenNgay;
    private JTextField txtTuKhoa;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblTotalCount;
    private JTextArea txtChiTietNoiDung;

    public NhatKyHeThongPanel() {
        this.controller = new NhatKyController();
        this.currentLogs = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel northContainer = new JPanel(new BorderLayout(0, 10));
        northContainer.setOpaque(false);

        JLabel lblTitle = new JLabel("NHẬT KÝ HOẠT ĐỘNG HỆ THỐNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        northContainer.add(lblTitle, BorderLayout.NORTH);

        JPanel filterCard = new JPanel(new GridBagLayout());
        filterCard.setBackground(new Color(248, 250, 253));
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboTaiKhoan = new JComboBox<>(new String[]{"Tất cả"});
        cboTaiKhoan.setPreferredSize(new Dimension(150, 30));

        cboHanhDong = new JComboBox<>(new String[]{"Tất cả"});
        cboHanhDong.setPreferredSize(new Dimension(170, 30));

        cboDoiTuong = new JComboBox<>(new String[]{"Tất cả"});
        cboDoiTuong.setPreferredSize(new Dimension(150, 30));

        txtTuNgay = new JTextField(10);
        txtTuNgay.setPreferredSize(new Dimension(105, 30));
        txtTuNgay.setToolTipText("Từ ngày (dd/MM/yyyy)");

        txtDenNgay = new JTextField(10);
        txtDenNgay.setPreferredSize(new Dimension(105, 30));
        txtDenNgay.setToolTipText("Đến ngày (dd/MM/yyyy)");

        txtTuKhoa = new JTextField(18);
        txtTuKhoa.setPreferredSize(new Dimension(210, 30));
        txtTuKhoa.setToolTipText("Tìm từ khóa trong nội dung, mã đối tượng hoặc tài khoản");

        btnTimKiem = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLai = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Tài khoản:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.33;
        filterCard.add(cboTaiKhoan, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Hành động:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.34;
        filterCard.add(cboHanhDong, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Đối tượng:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.33;
        filterCard.add(cboDoiTuong, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Từ ngày:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        filterCard.add(txtTuNgay, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Đến ngày:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        filterCard.add(txtDenNgay, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Từ khóa:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.6;
        filterCard.add(txtTuKhoa, gbc);

        // Row 2
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnTimKiem);
        btnPanel.add(btnTaiLai);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.weightx = 1.0;
        filterCard.add(btnPanel, gbc);

        northContainer.add(filterCard, BorderLayout.CENTER);
        add(northContainer, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new Object[]{"Mã NK", "Thời điểm", "Tài khoản", "Hành động", "Đối tượng", "Mã đối tượng", "Nội dung"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                table,
                new int[]{
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT
                },
                new int[]{70, 140, 115, 150, 110, 95, 340}
        );

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        add(tableScroll, BorderLayout.CENTER);

        // Bottom Detail Preview Card
        JPanel southCard = new JPanel(new BorderLayout(0, 6));
        southCard.setBackground(new Color(248, 250, 253));
        southCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        lblTotalCount = new JLabel("Tổng số bản ghi: 0 (sắp xếp mới nhất lên đầu)");
        lblTotalCount.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTotalCount.setForeground(new Color(55, 70, 90));
        southCard.add(lblTotalCount, BorderLayout.NORTH);

        txtChiTietNoiDung = new JTextArea(3, 60);
        txtChiTietNoiDung.setEditable(false);
        txtChiTietNoiDung.setLineWrap(true);
        txtChiTietNoiDung.setWrapStyleWord(true);
        txtChiTietNoiDung.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtChiTietNoiDung.setBackground(Color.WHITE);
        txtChiTietNoiDung.setText("Chọn một dòng nhật ký trong bảng để xem toàn bộ nội dung chi tiết.");

        JScrollPane detailScroll = new JScrollPane(txtChiTietNoiDung);
        detailScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 240), 1));
        southCard.add(detailScroll, BorderLayout.CENTER);
        add(southCard, BorderLayout.SOUTH);
    }

    private void bindEvents() {
        btnTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadLogs();
            }
        });

        txtTuKhoa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadLogs();
            }
        });

        txtTuNgay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadLogs();
            }
        });

        txtDenNgay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadLogs();
            }
        });

        cboTaiKhoan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressCombos) {
                    loadLogs();
                }
            }
        });

        cboHanhDong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressCombos) {
                    loadLogs();
                }
            }
        });

        cboDoiTuong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressCombos) {
                    loadLogs();
                }
            }
        });

        btnTaiLai.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (cboTaiKhoan.getItemCount() > 0) {
                    cboTaiKhoan.setSelectedIndex(0);
                }
                if (cboHanhDong.getItemCount() > 0) {
                    cboHanhDong.setSelectedIndex(0);
                }
                if (cboDoiTuong.getItemCount() > 0) {
                    cboDoiTuong.setSelectedIndex(0);
                }
                txtTuNgay.setText("");
                txtDenNgay.setText("");
                txtTuKhoa.setText("");
                refreshData();
            }
        });

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillDetailFromSelection();
                }
            }
        });
    }

    public void refreshData() {
        loadFilterCombos();
        loadLogs();
    }

    private void loadFilterCombos() {
        String prevUser = (String) cboTaiKhoan.getSelectedItem();
        String prevAction = (String) cboHanhDong.getSelectedItem();
        String prevTarget = (String) cboDoiTuong.getSelectedItem();

        suppressCombos = true;
        try {
            populateCombo(cboTaiKhoan, controller.loadDistinctUsernames(), prevUser);
            populateCombo(cboHanhDong, controller.loadDistinctActions(), prevAction);
            populateCombo(cboDoiTuong, controller.loadDistinctTargets(), prevTarget);
        } finally {
            suppressCombos = false;
        }
    }

    private void populateCombo(JComboBox<String> combo, ActionResult<List<String>> res, String previous) {
        combo.removeAllItems();
        combo.addItem("Tất cả");
        if (res.isSuccess() && res.getData() != null) {
            for (String item : res.getData()) {
                combo.addItem(item);
            }
        }
        if (previous != null) {
            combo.setSelectedItem(previous);
        }
    }

    private void loadLogs() {
        LocalDate tuNgay;
        LocalDate denNgay;
        try {
            tuNgay = parseOptionalDate(txtTuNgay.getText().trim(), "Từ ngày");
            denNgay = parseOptionalDate(txtDenNgay.getText().trim(), "Đến ngày");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi định dạng ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String taiKhoan = (String) cboTaiKhoan.getSelectedItem();
        String hanhDong = (String) cboHanhDong.getSelectedItem();
        String doiTuong = (String) cboDoiTuong.getSelectedItem();

        ActionResult<List<NhatKyHeThong>> res = controller.search(
                taiKhoan, hanhDong, doiTuong, tuNgay, denNgay, txtTuKhoa.getText());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        currentLogs = res.getData();
        tableModel.setRowCount(0);
        for (NhatKyHeThong log : currentLogs) {
            tableModel.addRow(new Object[]{
                    log.getMaNhatKy(),
                    log.getThoiDiem() != null ? log.getThoiDiem().format(DT_SEC_FMT) : "",
                    log.getTenDangNhap() != null ? log.getTenDangNhap() : "(Hệ thống)",
                    log.getHanhDong(),
                    log.getDoiTuong() != null ? log.getDoiTuong() : "",
                    log.getMaDoiTuong() != null ? log.getMaDoiTuong() : "",
                    log.getNoiDung() != null ? log.getNoiDung() : ""
            });
        }
        lblTotalCount.setText("Tổng số bản ghi: " + currentLogs.size() + " (mới nhất lên đầu)");
        txtChiTietNoiDung.setText("Chọn một dòng nhật ký trong bảng để xem toàn bộ nội dung chi tiết.");
    }

    private void fillDetailFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentLogs.size()) {
            return;
        }
        NhatKyHeThong log = currentLogs.get(row);
        String timeStr = log.getThoiDiem() != null ? log.getThoiDiem().format(DT_SEC_FMT) : "";
        String userStr = log.getTenDangNhap() != null ? log.getTenDangNhap() : "(Hệ thống)";
        txtChiTietNoiDung.setText("[#" + log.getMaNhatKy() + " | " + timeStr
                + " | Tài khoản: " + userStr
                + " | Hành động: " + log.getHanhDong()
                + " | Đối tượng: " + (log.getDoiTuong() != null ? log.getDoiTuong() : "-")
                + " #" + (log.getMaDoiTuong() != null ? log.getMaDoiTuong() : "-") + "]\n"
                + (log.getNoiDung() != null ? log.getNoiDung() : ""));
        txtChiTietNoiDung.setCaretPosition(0);
    }

    private LocalDate parseOptionalDate(String text, String fieldName) {
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldName + " phải theo định dạng dd/MM/yyyy.");
        }
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 16, 32));
        return btn;
    }
}
