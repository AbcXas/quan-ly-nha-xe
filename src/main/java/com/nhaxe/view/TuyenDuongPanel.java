package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.TuyenDuongController;
import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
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
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class TuyenDuongPanel extends JPanel {

    private static final String[] TRANG_THAI_TUYEN = {"Hoạt động", "Tạm dừng"};
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");
    private static final DecimalFormat DIST_FMT = new DecimalFormat("#,##0.##");

    private final TuyenDuongController controller;
    private List<TuyenDuong> currentList;
    private Integer selectedMaTuyen;

    private JTextField txtTimKiem;
    private JComboBox<String> cboFilterTrangThai;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JTextField txtDiemDi;
    private JTextField txtDiemDen;
    private JTextField txtQuangDuong;
    private JSpinner spnThoiGianDuKien;
    private JTextField txtGiaVeNiemYet;
    private JComboBox<String> cboTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public TuyenDuongPanel() {
        this.controller = new TuyenDuongController();
        this.currentList = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Top Search Bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ TUYẾN ĐƯỜNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtTimKiem = new JTextField(16);
        txtTimKiem.setPreferredSize(new Dimension(190, 32));
        txtTimKiem.setToolTipText("Tìm theo điểm đi hoặc điểm đến");

        cboFilterTrangThai = new JComboBox<>();
        cboFilterTrangThai.setPreferredSize(new Dimension(135, 32));
        cboFilterTrangThai.addItem("Tất cả");
        for (String tt : TRANG_THAI_TUYEN) {
            cboFilterTrangThai.addItem(tt);
        }

        btnTimKiem = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLai = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtTimKiem);
        searchPanel.add(new JLabel("Trạng thái:"));
        searchPanel.add(cboFilterTrangThai);
        searchPanel.add(btnTimKiem);
        searchPanel.add(btnTaiLai);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Form Card
        JPanel formCard = new JPanel(new BorderLayout(0, 10));
        formCard.setBackground(new Color(248, 250, 253));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtDiemDi = new JTextField(18);
        txtDiemDi.setPreferredSize(new Dimension(190, 30));

        txtDiemDen = new JTextField(18);
        txtDiemDen.setPreferredSize(new Dimension(190, 30));

        txtQuangDuong = new JTextField(12);
        txtQuangDuong.setPreferredSize(new Dimension(130, 30));

        spnThoiGianDuKien = new JSpinner(new SpinnerNumberModel(120, 1, 10080, 15));
        spnThoiGianDuKien.setPreferredSize(new Dimension(120, 30));

        txtGiaVeNiemYet = new JTextField(14);
        txtGiaVeNiemYet.setPreferredSize(new Dimension(160, 30));

        cboTrangThai = new JComboBox<>(TRANG_THAI_TUYEN);
        cboTrangThai.setPreferredSize(new Dimension(140, 30));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Điểm đi (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtDiemDi, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Điểm đến (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtDiemDen, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Quãng đường (km):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(txtQuangDuong, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Thời gian dự kiến (phút) (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(spnThoiGianDuKien, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Giá vé niêm yết (VNĐ) (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtGiaVeNiemYet, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(cboTrangThai, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        btnThem = createButton("Thêm mới", new Color(46, 125, 50), Color.WHITE);
        btnCapNhat = createButton("Cập nhật", new Color(25, 103, 210), Color.WHITE);
        btnXoa = createButton("Xóa", new Color(211, 47, 47), Color.WHITE);
        btnLamMoi = createButton("Làm mới", new Color(235, 240, 248), new Color(35, 45, 60));

        btnPanel.add(btnThem);
        btnPanel.add(btnCapNhat);
        btnPanel.add(btnXoa);
        btnPanel.add(btnLamMoi);
        formCard.add(btnPanel, BorderLayout.SOUTH);

        JPanel northContainer = new JPanel(new BorderLayout(0, 10));
        northContainer.setOpaque(false);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(formCard, BorderLayout.CENTER);
        add(northContainer, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new Object[]{"Mã tuyến", "Điểm đi", "Điểm đến", "Quãng đường (km)", "Thời gian (phút)", "Giá vé niêm yết", "Trạng thái"},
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
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER
                },
                new int[]{75, 175, 175, 130, 120, 130, 110}
        );

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void bindEvents() {
        btnTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        btnTaiLai.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimKiem.setText("");
                cboFilterTrangThai.setSelectedIndex(0);
                loadTable();
            }
        });

        txtTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        cboFilterTrangThai.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        btnThem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCreate();
            }
        });

        btnCapNhat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdate();
            }
        });

        btnXoa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDelete();
            }
        });

        btnLamMoi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillFormFromSelection();
                }
            }
        });
    }

    public void refreshData() {
        loadTable();
    }

    private void loadTable() {
        String trangThai = (String) cboFilterTrangThai.getSelectedItem();
        ActionResult<List<TuyenDuong>> res = controller.search(txtTimKiem.getText(), trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentList = res.getData();
        tableModel.setRowCount(0);
        for (TuyenDuong td : currentList) {
            tableModel.addRow(new Object[]{
                    td.getMaTuyen(),
                    td.getDiemDi(),
                    td.getDiemDen(),
                    td.getQuangDuong() != null ? DIST_FMT.format(td.getQuangDuong()) : "",
                    td.getThoiGianDuKien(),
                    td.getGiaVeNiemYet() != null ? MONEY_FMT.format(td.getGiaVeNiemYet()) + " đ" : "0 đ",
                    td.getTrangThai()
            });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        TuyenDuong td = currentList.get(row);
        selectedMaTuyen = td.getMaTuyen();
        txtDiemDi.setText(td.getDiemDi());
        txtDiemDen.setText(td.getDiemDen());
        txtQuangDuong.setText(td.getQuangDuong() != null ? td.getQuangDuong().stripTrailingZeros().toPlainString() : "");
        spnThoiGianDuKien.setValue(td.getThoiGianDuKien() > 0 ? td.getThoiGianDuKien() : 1);
        txtGiaVeNiemYet.setText(td.getGiaVeNiemYet() != null ? td.getGiaVeNiemYet().stripTrailingZeros().toPlainString() : "");
        cboTrangThai.setSelectedItem(td.getTrangThai());
    }

    private TuyenDuong buildFromForm() {
        try {
            spnThoiGianDuKien.commitEdit();
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Thời gian dự kiến phải là số nguyên hợp lệ.");
        }

        TuyenDuong td = new TuyenDuong();
        if (selectedMaTuyen != null) {
            td.setMaTuyen(selectedMaTuyen);
        }
        td.setDiemDi(txtDiemDi.getText().trim());
        td.setDiemDen(txtDiemDen.getText().trim());

        String quangDuongStr = txtQuangDuong.getText().trim().replace(",", "");
        if (!quangDuongStr.isEmpty()) {
            try {
                td.setQuangDuong(new BigDecimal(quangDuongStr));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Quãng đường phải là số hợp lệ.");
            }
        } else {
            td.setQuangDuong(null);
        }

        td.setThoiGianDuKien((Integer) spnThoiGianDuKien.getValue());

        String giaStr = txtGiaVeNiemYet.getText().trim().replace(",", "");
        if (giaStr.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập giá vé niêm yết.");
        }
        try {
            td.setGiaVeNiemYet(new BigDecimal(giaStr));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Giá vé niêm yết phải là số hợp lệ.");
        }

        td.setTrangThai((String) cboTrangThai.getSelectedItem());
        return td;
    }

    private void handleCreate() {
        TuyenDuong td;
        try {
            td = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<TuyenDuong> res = controller.create(td);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedMaTuyen == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tuyến đường trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TuyenDuong td;
        try {
            td = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<TuyenDuong> res = controller.update(td);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedMaTuyen == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tuyến đường trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa tuyến đường #" + selectedMaTuyen + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.delete(selectedMaTuyen);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        selectedMaTuyen = null;
        txtDiemDi.setText("");
        txtDiemDen.setText("");
        txtQuangDuong.setText("");
        spnThoiGianDuKien.setValue(120);
        txtGiaVeNiemYet.setText("");
        cboTrangThai.setSelectedIndex(0);
        table.clearSelection();
        txtDiemDi.requestFocusInWindow();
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
