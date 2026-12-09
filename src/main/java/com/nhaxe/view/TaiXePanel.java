package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.TaiXeController;
import com.nhaxe.model.TaiXe;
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
import javax.swing.SpinnerDateModel;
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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class TaiXePanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] TRANG_THAI_TX = {"Đang làm", "Tạm nghỉ", "Nghỉ việc"};
    private static final String[] HANG_BANG_LAI = {"D", "E", "FC", "C", "B2"};

    private final TaiXeController controller;
    private List<TaiXe> currentList;
    private Integer selectedMaTaiXe;

    private JTextField txtTimKiem;
    private JComboBox<String> cboFilterTrangThai;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JTextField txtHoTen;
    private JTextField txtSoCCCD;
    private JComboBox<String> cboHangBangLai;
    private JTextField txtSoDienThoai;
    private JSpinner spnNgayHetHan;
    private JComboBox<String> cboTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public TaiXePanel() {
        this.controller = new TaiXeController();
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

        JLabel lblTitle = new JLabel("QUẢN LÝ TÀI XẾ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtTimKiem = new JTextField(16);
        txtTimKiem.setPreferredSize(new Dimension(190, 32));
        txtTimKiem.setToolTipText("Tìm theo họ tên, CCCD, SĐT hoặc hạng bằng");

        cboFilterTrangThai = new JComboBox<>();
        cboFilterTrangThai.setPreferredSize(new Dimension(130, 32));
        cboFilterTrangThai.addItem("Tất cả");
        for (String tt : TRANG_THAI_TX) {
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

        txtHoTen = new JTextField(18);
        txtHoTen.setPreferredSize(new Dimension(200, 30));

        txtSoCCCD = new JTextField(14);
        txtSoCCCD.setPreferredSize(new Dimension(160, 30));

        cboHangBangLai = new JComboBox<>(HANG_BANG_LAI);
        cboHangBangLai.setEditable(true);
        cboHangBangLai.setPreferredSize(new Dimension(110, 30));

        txtSoDienThoai = new JTextField(14);
        txtSoDienThoai.setPreferredSize(new Dimension(160, 30));

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        spnNgayHetHan = new JSpinner(dateModel);
        spnNgayHetHan.setPreferredSize(new Dimension(150, 30));
        spnNgayHetHan.setEditor(new JSpinner.DateEditor(spnNgayHetHan, "dd/MM/yyyy"));

        cboTrangThai = new JComboBox<>(TRANG_THAI_TX);
        cboTrangThai.setPreferredSize(new Dimension(140, 30));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Họ và tên (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtHoTen, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số CCCD (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtSoCCCD, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Hạng bằng lái (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(cboHangBangLai, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số điện thoại (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtSoDienThoai, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Hết hạn bằng lái (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(spnNgayHetHan, gbc);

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
                new Object[]{"Mã TX", "Họ tên", "Số CCCD", "Hạng bằng", "Số điện thoại", "Hết hạn bằng lái", "Hiệu lực", "Trạng thái"},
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
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{70, 185, 120, 90, 115, 130, 95, 110}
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
        ActionResult<List<TaiXe>> res = controller.search(txtTimKiem.getText(), trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentList = res.getData();
        tableModel.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (TaiXe tx : currentList) {
            boolean expired = tx.getNgayHetHanBangLai() != null && tx.getNgayHetHanBangLai().isBefore(today);
            tableModel.addRow(new Object[]{
                    tx.getMaTaiXe(),
                    tx.getHoTen(),
                    tx.getSoCCCD(),
                    tx.getHangBangLai(),
                    tx.getSoDienThoai(),
                    tx.getNgayHetHanBangLai() != null ? tx.getNgayHetHanBangLai().format(DATE_FMT) : "",
                    expired ? "Hết hạn" : "Còn hạn",
                    tx.getTrangThai()
            });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        TaiXe tx = currentList.get(row);
        selectedMaTaiXe = tx.getMaTaiXe();
        txtHoTen.setText(tx.getHoTen());
        txtSoCCCD.setText(tx.getSoCCCD());
        cboHangBangLai.setSelectedItem(tx.getHangBangLai());
        txtSoDienThoai.setText(tx.getSoDienThoai());
        if (tx.getNgayHetHanBangLai() != null) {
            Date date = Date.from(tx.getNgayHetHanBangLai().atStartOfDay(ZoneId.systemDefault()).toInstant());
            spnNgayHetHan.setValue(date);
        }
        cboTrangThai.setSelectedItem(tx.getTrangThai());
    }

    private TaiXe buildFromForm() {
        try {
            spnNgayHetHan.commitEdit();
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Ngày hết hạn bằng lái không đúng định dạng dd/MM/yyyy.");
        }

        TaiXe tx = new TaiXe();
        if (selectedMaTaiXe != null) {
            tx.setMaTaiXe(selectedMaTaiXe);
        }
        tx.setHoTen(txtHoTen.getText().trim());
        tx.setSoCCCD(txtSoCCCD.getText().trim());
        Object hangVal = cboHangBangLai.getEditor().getItem();
        String hang = hangVal != null ? hangVal.toString().trim().toUpperCase() : "";
        tx.setHangBangLai(hang);
        tx.setSoDienThoai(txtSoDienThoai.getText().trim());

        Date date = (Date) spnNgayHetHan.getValue();
        LocalDate localDate = Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        tx.setNgayHetHanBangLai(localDate);
        tx.setTrangThai((String) cboTrangThai.getSelectedItem());
        return tx;
    }

    private void handleCreate() {
        TaiXe tx;
        try {
            tx = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<TaiXe> res = controller.create(tx);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedMaTaiXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tài xế trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TaiXe tx;
        try {
            tx = buildFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<TaiXe> res = controller.update(tx);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedMaTaiXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tài xế trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa tài xế #" + selectedMaTaiXe + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.delete(selectedMaTaiXe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        selectedMaTaiXe = null;
        txtHoTen.setText("");
        txtSoCCCD.setText("");
        cboHangBangLai.setSelectedIndex(0);
        txtSoDienThoai.setText("");
        spnNgayHetHan.setValue(new Date());
        cboTrangThai.setSelectedIndex(0);
        table.clearSelection();
        txtHoTen.requestFocusInWindow();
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
