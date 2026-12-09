package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.DiemDonTraController;
import com.nhaxe.controller.TuyenDuongController;
import com.nhaxe.dao.DiemDonTraDAO;
import com.nhaxe.model.DiemDonTra;
import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class DiemDonTraPanel extends JPanel {

    private static final String[] LOAI_DIEM = {"ĐÓN", "TRẢ", "CẢ HAI"};

    private static class TuyenFilterItem {
        private final Integer maTuyen;
        private final String label;

        private TuyenFilterItem(Integer maTuyen, String label) {
            this.maTuyen = maTuyen;
            this.label = label;
        }

        public Integer getMaTuyen() {
            return maTuyen;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final DiemDonTraController controller;
    private final TuyenDuongController tuyenDuongController;
    private List<DiemDonTraDAO.DiemDonTraInfo> currentList;
    private Integer selectedMaDiem;

    private JComboBox<TuyenFilterItem> cboFilterTuyen;
    private JComboBox<String> cboFilterLoaiDiem;
    private JTextField txtTimKiem;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JComboBox<TuyenDuong> cboTuyenDuong;
    private JTextField txtTenDiem;
    private JTextField txtDiaChi;
    private JSpinner spnThuTu;
    private JComboBox<String> cboLoaiDiem;
    private JCheckBox chkTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public DiemDonTraPanel() {
        this.controller = new DiemDonTraController();
        this.tuyenDuongController = new TuyenDuongController();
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

        JLabel lblTitle = new JLabel("QUẢN LÝ ĐIỂM ĐÓN / TRẢ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        cboFilterTuyen = new JComboBox<>();
        cboFilterTuyen.setPreferredSize(new Dimension(210, 32));

        cboFilterLoaiDiem = new JComboBox<>();
        cboFilterLoaiDiem.setPreferredSize(new Dimension(110, 32));
        cboFilterLoaiDiem.addItem("Tất cả");
        for (String ld : LOAI_DIEM) {
            cboFilterLoaiDiem.addItem(ld);
        }

        txtTimKiem = new JTextField(14);
        txtTimKiem.setPreferredSize(new Dimension(160, 32));
        txtTimKiem.setToolTipText("Tìm theo tên điểm, địa chỉ hoặc tuyến đường");

        btnTimKiem = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLai = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchPanel.add(new JLabel("Tuyến:"));
        searchPanel.add(cboFilterTuyen);
        searchPanel.add(new JLabel("Loại:"));
        searchPanel.add(cboFilterLoaiDiem);
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtTimKiem);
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

        cboTuyenDuong = new JComboBox<>();
        cboTuyenDuong.setPreferredSize(new Dimension(220, 30));

        txtTenDiem = new JTextField(18);
        txtTenDiem.setPreferredSize(new Dimension(200, 30));

        txtDiaChi = new JTextField(20);
        txtDiaChi.setPreferredSize(new Dimension(220, 30));

        spnThuTu = new JSpinner(new SpinnerNumberModel(1, 0, 500, 1));
        spnThuTu.setPreferredSize(new Dimension(100, 30));

        cboLoaiDiem = new JComboBox<>(LOAI_DIEM);
        cboLoaiDiem.setPreferredSize(new Dimension(120, 30));

        chkTrangThai = new JCheckBox("Đang sử dụng", true);
        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Tuyến đường (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(cboTuyenDuong, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Tên điểm (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtTenDiem, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Loại điểm (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(cboLoaiDiem, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Địa chỉ:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtDiaChi, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Thứ tự (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(spnThuTu, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(chkTrangThai, gbc);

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
                new Object[]{"Mã điểm", "Tuyến đường", "Tên điểm", "Địa chỉ", "Thứ tự", "Loại điểm", "Trạng thái"},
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
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{75, 190, 175, 220, 70, 95, 115}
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
                if (cboFilterTuyen.getItemCount() > 0) {
                    cboFilterTuyen.setSelectedIndex(0);
                }
                cboFilterLoaiDiem.setSelectedIndex(0);
                refreshData();
            }
        });

        txtTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        cboFilterTuyen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        cboFilterLoaiDiem.addActionListener(new ActionListener() {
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
        loadTuyenCombos();
        loadTable();
    }

    private void loadTuyenCombos() {
        TuyenDuong prevForm = (TuyenDuong) cboTuyenDuong.getSelectedItem();
        TuyenFilterItem prevFilter = (TuyenFilterItem) cboFilterTuyen.getSelectedItem();

        ActionResult<List<TuyenDuong>> res = tuyenDuongController.findAll();
        if (!res.isSuccess() || res.getData() == null) {
            return;
        }

        cboTuyenDuong.removeAllItems();
        // Tạm gỡ listener khi nạp lại filter combo để tránh loadTable() trùng lặp
        ActionListener[] filterListeners = cboFilterTuyen.getActionListeners();
        for (ActionListener l : filterListeners) {
            cboFilterTuyen.removeActionListener(l);
        }
        cboFilterTuyen.removeAllItems();
        cboFilterTuyen.addItem(new TuyenFilterItem(null, "Tất cả tuyến"));

        for (TuyenDuong td : res.getData()) {
            cboTuyenDuong.addItem(td);
            cboFilterTuyen.addItem(new TuyenFilterItem(td.getMaTuyen(), td.toString()));
        }

        if (prevForm != null) {
            selectTuyenFormById(prevForm.getMaTuyen());
        }
        if (prevFilter != null && prevFilter.getMaTuyen() != null) {
            for (int i = 0; i < cboFilterTuyen.getItemCount(); i++) {
                TuyenFilterItem item = cboFilterTuyen.getItemAt(i);
                if (prevFilter.getMaTuyen().equals(item.getMaTuyen())) {
                    cboFilterTuyen.setSelectedIndex(i);
                    break;
                }
            }
        }
        for (ActionListener l : filterListeners) {
            cboFilterTuyen.addActionListener(l);
        }
    }

    private void loadTable() {
        TuyenFilterItem filterTuyen = (TuyenFilterItem) cboFilterTuyen.getSelectedItem();
        Integer maTuyen = filterTuyen != null ? filterTuyen.getMaTuyen() : null;
        String loaiDiem = (String) cboFilterLoaiDiem.getSelectedItem();

        ActionResult<List<DiemDonTraDAO.DiemDonTraInfo>> res =
                controller.search(maTuyen, loaiDiem, txtTimKiem.getText());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentList = res.getData();
        tableModel.setRowCount(0);
        for (DiemDonTraDAO.DiemDonTraInfo info : currentList) {
            DiemDonTra d = info.getDiemDonTra();
            tableModel.addRow(new Object[]{
                    d.getMaDiem(),
                    info.getTenTuyen(),
                    d.getTenDiem(),
                    d.getDiaChi() != null ? d.getDiaChi() : "",
                    d.getThuTu(),
                    d.getLoaiDiem(),
                    d.isTrangThai() ? "Đang sử dụng" : "Ngừng sử dụng"
            });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        DiemDonTra d = currentList.get(row).getDiemDonTra();
        selectedMaDiem = d.getMaDiem();
        selectTuyenFormById(d.getMaTuyen());
        txtTenDiem.setText(d.getTenDiem());
        txtDiaChi.setText(d.getDiaChi() != null ? d.getDiaChi() : "");
        spnThuTu.setValue(d.getThuTu());
        cboLoaiDiem.setSelectedItem(d.getLoaiDiem());
        chkTrangThai.setSelected(d.isTrangThai());
    }

    private void selectTuyenFormById(int maTuyen) {
        for (int i = 0; i < cboTuyenDuong.getItemCount(); i++) {
            TuyenDuong td = cboTuyenDuong.getItemAt(i);
            if (td.getMaTuyen() == maTuyen) {
                cboTuyenDuong.setSelectedIndex(i);
                return;
            }
        }
    }

    private DiemDonTra buildFromForm() {
        try {
            spnThuTu.commitEdit();
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Thứ tự điểm đón/trả phải là số nguyên hợp lệ.");
        }

        DiemDonTra d = new DiemDonTra();
        if (selectedMaDiem != null) {
            d.setMaDiem(selectedMaDiem);
        }
        TuyenDuong td = (TuyenDuong) cboTuyenDuong.getSelectedItem();
        d.setMaTuyen(td != null ? td.getMaTuyen() : 0);
        d.setTenDiem(txtTenDiem.getText().trim());
        d.setDiaChi(txtDiaChi.getText().trim());
        d.setThuTu((Integer) spnThuTu.getValue());
        d.setLoaiDiem((String) cboLoaiDiem.getSelectedItem());
        d.setTrangThai(chkTrangThai.isSelected());
        return d;
    }

    private void handleCreate() {
        DiemDonTra d;
        try {
            d = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<DiemDonTra> res = controller.create(d);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedMaDiem == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn điểm đón/trả trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DiemDonTra d;
        try {
            d = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<DiemDonTra> res = controller.update(d);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedMaDiem == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn điểm đón/trả trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa điểm đón/trả #" + selectedMaDiem + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.delete(selectedMaDiem);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        selectedMaDiem = null;
        if (cboTuyenDuong.getItemCount() > 0) {
            cboTuyenDuong.setSelectedIndex(0);
        }
        txtTenDiem.setText("");
        txtDiaChi.setText("");
        spnThuTu.setValue(1);
        cboLoaiDiem.setSelectedIndex(0);
        chkTrangThai.setSelected(true);
        table.clearSelection();
        txtTenDiem.requestFocusInWindow();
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
