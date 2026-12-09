package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.LoaiXeController;
import com.nhaxe.controller.XeController;
import com.nhaxe.dao.XeDAO;
import com.nhaxe.model.LoaiXe;
import com.nhaxe.model.Xe;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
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
import java.util.ArrayList;
import java.util.List;

public class XePanel extends JPanel {

    private static final String[] TRANG_THAI_XE = {
            "Sẵn sàng", "Đang chạy", "Bảo trì", "Ngừng hoạt động"
    };

    private final XeController xeController;
    private final LoaiXeController loaiXeController;
    private List<XeDAO.XeInfo> currentList;
    private String selectedBienSo;

    private JTextField txtTimKiem;
    private JComboBox<String> cboFilterTrangThai;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JTextField txtBienSoXe;
    private JComboBox<LoaiXe> cboLoaiXe;
    private JTextField txtHangXe;
    private JTextField txtNamSanXuat;
    private JComboBox<String> cboTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public XePanel() {
        this.xeController = new XeController();
        this.loaiXeController = new LoaiXeController();
        this.currentList = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Top bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ DANH MỤC XE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtTimKiem = new JTextField(16);
        txtTimKiem.setPreferredSize(new Dimension(190, 32));
        txtTimKiem.setToolTipText("Tìm theo biển số, hãng xe hoặc loại xe");

        cboFilterTrangThai = new JComboBox<>();
        cboFilterTrangThai.setPreferredSize(new Dimension(145, 32));
        cboFilterTrangThai.addItem("Tất cả");
        for (String tt : TRANG_THAI_XE) {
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

        txtBienSoXe = new JTextField(16);
        txtBienSoXe.setPreferredSize(new Dimension(180, 30));

        cboLoaiXe = new JComboBox<>();
        cboLoaiXe.setPreferredSize(new Dimension(210, 30));

        txtHangXe = new JTextField(16);
        txtHangXe.setPreferredSize(new Dimension(180, 30));

        txtNamSanXuat = new JTextField(10);
        txtNamSanXuat.setPreferredSize(new Dimension(120, 30));

        cboTrangThai = new JComboBox<>(TRANG_THAI_XE);
        cboTrangThai.setPreferredSize(new Dimension(160, 30));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Biển số xe (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtBienSoXe, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Loại xe (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(cboLoaiXe, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(cboTrangThai, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Hãng xe:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtHangXe, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Năm sản xuất:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtNamSanXuat, gbc);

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
                new Object[]{"Biển số xe", "Loại xe", "Số ghế", "Hãng xe", "Năm SX", "Trạng thái"},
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
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{120, 220, 85, 160, 85, 130}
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
                refreshData();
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
        loadLoaiXeCombo();
        loadTable();
    }

    private void loadLoaiXeCombo() {
        LoaiXe previous = (LoaiXe) cboLoaiXe.getSelectedItem();
        cboLoaiXe.removeAllItems();
        ActionResult<List<LoaiXe>> res = loaiXeController.search("");
        if (res.isSuccess() && res.getData() != null) {
            for (LoaiXe lx : res.getData()) {
                cboLoaiXe.addItem(lx);
            }
            if (previous != null) {
                selectLoaiXeById(previous.getMaLoaiXe());
            }
        }
    }

    private void loadTable() {
        String trangThai = (String) cboFilterTrangThai.getSelectedItem();
        ActionResult<List<XeDAO.XeInfo>> res = xeController.search(txtTimKiem.getText(), trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentList = res.getData();
        tableModel.setRowCount(0);
        for (XeDAO.XeInfo info : currentList) {
            Xe x = info.getXe();
            tableModel.addRow(new Object[]{
                    x.getBienSoXe(),
                    info.getTenLoaiXe(),
                    info.getSoGhe(),
                    x.getHangXe() != null ? x.getHangXe() : "",
                    x.getNamSanXuat() != null ? x.getNamSanXuat() : "",
                    x.getTrangThai()
            });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Xe xe = currentList.get(row).getXe();
        selectedBienSo = xe.getBienSoXe();
        txtBienSoXe.setText(xe.getBienSoXe());
        txtBienSoXe.setEditable(false);
        selectLoaiXeById(xe.getMaLoaiXe());
        txtHangXe.setText(xe.getHangXe() != null ? xe.getHangXe() : "");
        txtNamSanXuat.setText(xe.getNamSanXuat() != null ? String.valueOf(xe.getNamSanXuat()) : "");
        cboTrangThai.setSelectedItem(xe.getTrangThai());
    }

    private void selectLoaiXeById(int maLoaiXe) {
        for (int i = 0; i < cboLoaiXe.getItemCount(); i++) {
            LoaiXe lx = cboLoaiXe.getItemAt(i);
            if (lx.getMaLoaiXe() == maLoaiXe) {
                cboLoaiXe.setSelectedIndex(i);
                return;
            }
        }
    }

    private Xe buildFromForm() {
        Xe xe = new Xe();
        xe.setBienSoXe(txtBienSoXe.getText().trim().toUpperCase());
        LoaiXe lx = (LoaiXe) cboLoaiXe.getSelectedItem();
        xe.setMaLoaiXe(lx != null ? lx.getMaLoaiXe() : 0);
        xe.setHangXe(txtHangXe.getText().trim());

        String namText = txtNamSanXuat.getText().trim();
        if (!namText.isEmpty()) {
            try {
                xe.setNamSanXuat(Integer.parseInt(namText));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Năm sản xuất phải là số nguyên hợp lệ.");
            }
        } else {
            xe.setNamSanXuat(null);
        }
        xe.setTrangThai((String) cboTrangThai.getSelectedItem());
        return xe;
    }

    private void handleCreate() {
        if (selectedBienSo != null) {
            JOptionPane.showMessageDialog(this,
                    "Đang chọn xe có sẵn. Vui lòng nhấn 'Làm mới' trước khi thêm xe mới.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Xe xe;
        try {
            xe = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<Xe> res = xeController.create(xe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedBienSo == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn xe trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Xe xe;
        try {
            xe = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<Xe> res = xeController.update(xe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedBienSo == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn xe trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa xe biển số '" + selectedBienSo + "'?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = xeController.delete(selectedBienSo);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        selectedBienSo = null;
        txtBienSoXe.setText("");
        txtBienSoXe.setEditable(true);
        if (cboLoaiXe.getItemCount() > 0) {
            cboLoaiXe.setSelectedIndex(0);
        }
        txtHangXe.setText("");
        txtNamSanXuat.setText("");
        cboTrangThai.setSelectedIndex(0);
        table.clearSelection();
        txtBienSoXe.requestFocusInWindow();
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
