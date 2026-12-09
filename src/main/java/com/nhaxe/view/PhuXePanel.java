package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.PhuXeController;
import com.nhaxe.model.PhuXe;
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

public class PhuXePanel extends JPanel {

    private static final String[] TRANG_THAI_PX = {"Đang làm", "Tạm nghỉ", "Nghỉ việc"};

    private final PhuXeController controller;
    private List<PhuXe> currentList;
    private Integer selectedMaPhuXe;

    private JTextField txtTimKiem;
    private JComboBox<String> cboFilterTrangThai;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JTextField txtHoTen;
    private JTextField txtSoCCCD;
    private JTextField txtSoDienThoai;
    private JComboBox<String> cboTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public PhuXePanel() {
        this.controller = new PhuXeController();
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

        JLabel lblTitle = new JLabel("QUẢN LÝ PHỤ XE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtTimKiem = new JTextField(16);
        txtTimKiem.setPreferredSize(new Dimension(190, 32));
        txtTimKiem.setToolTipText("Tìm theo họ tên, CCCD hoặc SĐT");

        cboFilterTrangThai = new JComboBox<>();
        cboFilterTrangThai.setPreferredSize(new Dimension(130, 32));
        cboFilterTrangThai.addItem("Tất cả");
        for (String tt : TRANG_THAI_PX) {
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
        txtHoTen.setPreferredSize(new Dimension(210, 30));

        txtSoCCCD = new JTextField(14);
        txtSoCCCD.setPreferredSize(new Dimension(170, 30));

        txtSoDienThoai = new JTextField(14);
        txtSoDienThoai.setPreferredSize(new Dimension(170, 30));

        cboTrangThai = new JComboBox<>(TRANG_THAI_PX);
        cboTrangThai.setPreferredSize(new Dimension(150, 30));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Họ và tên (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        fieldsPanel.add(txtHoTen, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số CCCD (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
        fieldsPanel.add(txtSoCCCD, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số điện thoại (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        fieldsPanel.add(txtSoDienThoai, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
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
                new Object[]{"Mã PX", "Họ tên", "Số CCCD", "Số điện thoại", "Trạng thái"},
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
                        SwingConstants.CENTER
                },
                new int[]{75, 240, 145, 135, 120}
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
        ActionResult<List<PhuXe>> res = controller.search(txtTimKiem.getText(), trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentList = res.getData();
        tableModel.setRowCount(0);
        for (PhuXe px : currentList) {
            tableModel.addRow(new Object[]{
                    px.getMaPhuXe(),
                    px.getHoTen(),
                    px.getSoCCCD(),
                    px.getSoDienThoai(),
                    px.getTrangThai()
            });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        PhuXe px = currentList.get(row);
        selectedMaPhuXe = px.getMaPhuXe();
        txtHoTen.setText(px.getHoTen());
        txtSoCCCD.setText(px.getSoCCCD());
        txtSoDienThoai.setText(px.getSoDienThoai());
        cboTrangThai.setSelectedItem(px.getTrangThai());
    }

    private PhuXe buildFromForm() {
        PhuXe px = new PhuXe();
        if (selectedMaPhuXe != null) {
            px.setMaPhuXe(selectedMaPhuXe);
        }
        px.setHoTen(txtHoTen.getText().trim());
        px.setSoCCCD(txtSoCCCD.getText().trim());
        px.setSoDienThoai(txtSoDienThoai.getText().trim());
        px.setTrangThai((String) cboTrangThai.getSelectedItem());
        return px;
    }

    private void handleCreate() {
        PhuXe px = buildFromForm();
        ActionResult<PhuXe> res = controller.create(px);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedMaPhuXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phụ xe trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        PhuXe px = buildFromForm();
        ActionResult<PhuXe> res = controller.update(px);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedMaPhuXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phụ xe trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa phụ xe #" + selectedMaPhuXe + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.delete(selectedMaPhuXe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        selectedMaPhuXe = null;
        txtHoTen.setText("");
        txtSoCCCD.setText("");
        txtSoDienThoai.setText("");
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
