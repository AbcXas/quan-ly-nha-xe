package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.LoaiXeController;
import com.nhaxe.model.GheXe;
import com.nhaxe.model.LoaiXe;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import java.util.ArrayList;
import java.util.List;

public class LoaiXePanel extends JPanel {

    private final LoaiXeController controller;
    private List<LoaiXe> currentList;
    private Integer selectedMaLoaiXe;

    private JTextField txtTimKiem;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JTextField txtTenLoaiXe;
    private JSpinner spnSoGhe;
    private JSpinner spnSoTang;
    private JSpinner spnSoHang;
    private JSpinner spnSoDay;
    private JCheckBox chkTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnSinhLaiGhe;
    private JButton btnXemGhe;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public LoaiXePanel() {
        this.controller = new LoaiXeController();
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

        JLabel lblTitle = new JLabel("QUẢN LÝ LOẠI XE & SƠ ĐỒ GHẾ MẪU");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtTimKiem = new JTextField(18);
        txtTimKiem.setPreferredSize(new Dimension(210, 32));
        txtTimKiem.setToolTipText("Tìm theo tên loại xe");

        btnTimKiem = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLai = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchPanel.add(new JLabel("Tìm kiếm:"));
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTimKiem);
        searchPanel.add(btnTaiLai);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Form Panel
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

        txtTenLoaiXe = new JTextField(20);
        txtTenLoaiXe.setPreferredSize(new Dimension(200, 30));

        spnSoGhe = new JSpinner(new SpinnerNumberModel(40, 1, 100, 1));
        spnSoGhe.setPreferredSize(new Dimension(90, 30));

        spnSoTang = new JSpinner(new SpinnerNumberModel(2, 1, 3, 1));
        spnSoTang.setPreferredSize(new Dimension(80, 30));

        spnSoHang = new JSpinner(new SpinnerNumberModel(7, 1, 20, 1));
        spnSoHang.setPreferredSize(new Dimension(80, 30));

        spnSoDay = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
        spnSoDay.setPreferredSize(new Dimension(80, 30));

        chkTrangThai = new JCheckBox("Đang hoạt động", true);
        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Tên loại xe (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        fieldsPanel.add(txtTenLoaiXe, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số ghế (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.25;
        fieldsPanel.add(spnSoGhe, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số tầng (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(spnSoTang, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số hàng (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        fieldsPanel.add(spnSoHang, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số dãy (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.25;
        fieldsPanel.add(spnSoDay, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(chkTrangThai, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        btnThem = createButton("Thêm mới (Tự sinh ghế)", new Color(46, 125, 50), Color.WHITE);
        btnCapNhat = createButton("Cập nhật", new Color(25, 103, 210), Color.WHITE);
        btnSinhLaiGhe = createButton("Sinh lại ghế mẫu", new Color(237, 108, 2), Color.WHITE);
        btnXemGhe = createButton("Xem DS ghế mẫu", new Color(90, 105, 125), Color.WHITE);
        btnXoa = createButton("Xóa", new Color(211, 47, 47), Color.WHITE);
        btnLamMoi = createButton("Làm mới", new Color(235, 240, 248), new Color(35, 45, 60));

        btnPanel.add(btnThem);
        btnPanel.add(btnCapNhat);
        btnPanel.add(btnSinhLaiGhe);
        btnPanel.add(btnXemGhe);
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
                new Object[]{"Mã loại xe", "Tên loại xe", "Số ghế", "Số tầng", "Số hàng", "Số dãy", "Trạng thái"},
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
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER
                },
                new int[]{85, 250, 85, 80, 80, 80, 120}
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
                loadTable();
            }
        });

        txtTimKiem.addActionListener(new ActionListener() {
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

        btnSinhLaiGhe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegenerateSeats();
            }
        });

        btnXemGhe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleViewSeats();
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
        ActionResult<List<LoaiXe>> result = controller.search(txtTimKiem.getText());
        if (!result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentList = result.getData();
        tableModel.setRowCount(0);
        for (LoaiXe lx : currentList) {
            tableModel.addRow(new Object[]{
                    lx.getMaLoaiXe(),
                    lx.getTenLoaiXe(),
                    lx.getSoGhe(),
                    lx.getSoTang(),
                    lx.getSoHang(),
                    lx.getSoDay(),
                    lx.isTrangThai() ? "Hoạt động" : "Ngừng dùng"
            });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        LoaiXe lx = currentList.get(row);
        selectedMaLoaiXe = lx.getMaLoaiXe();
        txtTenLoaiXe.setText(lx.getTenLoaiXe());
        spnSoGhe.setValue(lx.getSoGhe());
        spnSoTang.setValue(lx.getSoTang());
        spnSoHang.setValue(lx.getSoHang());
        spnSoDay.setValue(lx.getSoDay());
        chkTrangThai.setSelected(lx.isTrangThai());
    }

    private LoaiXe buildFromForm() {
        LoaiXe lx = new LoaiXe();
        if (selectedMaLoaiXe != null) {
            lx.setMaLoaiXe(selectedMaLoaiXe);
        }
        lx.setTenLoaiXe(txtTenLoaiXe.getText().trim());
        lx.setSoGhe((Integer) spnSoGhe.getValue());
        lx.setSoTang((Integer) spnSoTang.getValue());
        lx.setSoHang((Integer) spnSoHang.getValue());
        lx.setSoDay((Integer) spnSoDay.getValue());
        lx.setTrangThai(chkTrangThai.isSelected());
        return lx;
    }

    private void handleCreate() {
        LoaiXe lx = buildFromForm();
        ActionResult<LoaiXe> res = controller.create(lx);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedMaLoaiXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn loại xe trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LoaiXe lx = buildFromForm();
        ActionResult<LoaiXe> res = controller.update(lx);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleRegenerateSeats() {
        if (selectedMaLoaiXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn loại xe trong bảng.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Sinh lại danh sách ghế mẫu trong GHE_XE theo cấu hình hiện tại (nếu chưa có chuyến xe sử dụng)?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.regenerateSeats(selectedMaLoaiXe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleViewSeats() {
        if (selectedMaLoaiXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn loại xe trong bảng để xem danh sách ghế mẫu.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<List<GheXe>> res = controller.findSeatsByLoaiXe(selectedMaLoaiXe);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        List<GheXe> seats = res.getData();
        if (seats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Loại xe này chưa có ghế mẫu trong GHE_XE.",
                    "Thông tin ghế", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Tổng số ghế trong GHE_XE: " + seats.size() + "\n\n");
        for (int i = 0; i < seats.size(); i++) {
            GheXe g = seats.get(i);
            sb.append(g.getViTriGhe())
                    .append(" (T").append(g.getTang())
                    .append("-H").append(g.getHang())
                    .append("-D").append(g.getDay()).append(")");
            if (i < seats.size() - 1) {
                sb.append((i + 1) % 4 == 0 ? "\n" : "  |  ");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "Sơ đồ ghế mẫu - Loại xe #" + selectedMaLoaiXe, JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDelete() {
        if (selectedMaLoaiXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn loại xe trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa loại xe #" + selectedMaLoaiXe + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.delete(selectedMaLoaiXe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        selectedMaLoaiXe = null;
        txtTenLoaiXe.setText("");
        spnSoGhe.setValue(40);
        spnSoTang.setValue(2);
        spnSoHang.setValue(7);
        spnSoDay.setValue(3);
        chkTrangThai.setSelected(true);
        table.clearSelection();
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
