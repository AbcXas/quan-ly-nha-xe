package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.NhanVienTaiKhoanController;
import com.nhaxe.dao.TaiKhoanDAO;
import com.nhaxe.model.NhanVien;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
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

public class NhanVienTaiKhoanPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] CHUC_VU_SUGGESTIONS = {
            "Nhân viên bán vé", "Quản lý", "Điều hành", "Kế toán", "Chăm sóc khách hàng"
    };
    private static final String[] VAI_TRO_OPTIONS = {"STAFF", "ADMIN"};

    private static class NhanVienComboItem {
        private final NhanVien nv;

        private NhanVienComboItem(NhanVien nv) {
            this.nv = nv;
        }

        public NhanVien getNhanVien() {
            return nv;
        }

        @Override
        public String toString() {
            if (nv == null) {
                return "-- Không có nhân viên khả dụng --";
            }
            return "#" + nv.getMaNhanVien() + " - " + nv.getHoTen() + " (" + nv.getChucVu() + ")";
        }
    }

    private final NhanVienTaiKhoanController controller;
    private JTabbedPane tabbedPane;

    // Tab 1: Quản lý Nhân viên
    private List<NhanVien> currentEmployees;
    private Integer selectedMaNhanVien;
    private JTextField txtTimNv;
    private JComboBox<String> cboFilterTrangThaiNv;
    private JButton btnTimNv;
    private JButton btnTaiLaiNv;

    private JTextField txtMaNv;
    private JTextField txtHoTenNv;
    private JTextField txtSdtNv;
    private JTextField txtDiaChiNv;
    private JTextField txtNgayVaoLam;
    private JComboBox<String> cboChucVu;
    private JCheckBox chkTrangThaiNv;
    private JButton btnThemNv;
    private JButton btnCapNhatNv;
    private JButton btnXoaNv;
    private JButton btnLamMoiNv;

    private DefaultTableModel nvTableModel;
    private JTable nvTable;

    // Tab 2: Quản lý Tài khoản & Phân quyền
    private List<TaiKhoanDAO.TaiKhoanInfo> currentAccounts;
    private TaiKhoanDAO.TaiKhoanInfo selectedAccountInfo;
    private JTextField txtTimTk;
    private JComboBox<String> cboFilterVaiTro;
    private JComboBox<String> cboFilterTrangThaiTk;
    private JButton btnTimTk;
    private JButton btnTaiLaiTk;

    private JComboBox<NhanVienComboItem> cboNhanVienChuaCoTk;
    private JTextField txtTenDangNhapMoi;
    private JPasswordField txtMatKhauMoi;
    private JComboBox<String> cboVaiTroTao;
    private JButton btnTaoTaiKhoan;

    private JLabel lblSelectedTk;
    private JComboBox<String> cboVaiTroSua;
    private JButton btnDoiVaiTro;
    private JButton btnDatLaiMatKhau;
    private JButton btnKhoaMoKhoa;

    private DefaultTableModel tkTableModel;
    private JTable tkTable;

    public NhanVienTaiKhoanPanel() {
        this.controller = new NhanVienTaiKhoanController();
        this.currentEmployees = new ArrayList<>();
        this.currentAccounts = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel("QUẢN LÝ NHÂN VIÊN & TÀI KHOẢN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        add(lblTitle, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Quản lý Nhân viên", createNhanVienTab());
        tabbedPane.addTab("Quản lý Tài khoản & Phân quyền", createTaiKhoanTab());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createNhanVienTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        JPanel northContainer = new JPanel(new BorderLayout(0, 8));
        northContainer.setOpaque(false);

        // Filter bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);

        txtTimNv = new JTextField(18);
        txtTimNv.setPreferredSize(new Dimension(210, 30));
        txtTimNv.setToolTipText("Tìm theo họ tên, SĐT, địa chỉ hoặc chức vụ");

        cboFilterTrangThaiNv = new JComboBox<>(new String[]{"Tất cả", "Đang làm việc", "Ngừng làm việc"});
        cboFilterTrangThaiNv.setPreferredSize(new Dimension(145, 30));

        btnTimNv = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLaiNv = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchBar.add(new JLabel("Từ khóa:"));
        searchBar.add(txtTimNv);
        searchBar.add(new JLabel("Trạng thái:"));
        searchBar.add(cboFilterTrangThaiNv);
        searchBar.add(btnTimNv);
        searchBar.add(btnTaiLaiNv);
        northContainer.add(searchBar, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = new JPanel(new BorderLayout(0, 8));
        formCard.setBackground(new Color(248, 250, 253));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaNv = new JTextField(8);
        txtMaNv.setEditable(false);
        txtMaNv.setPreferredSize(new Dimension(90, 28));

        txtHoTenNv = new JTextField(18);
        txtHoTenNv.setPreferredSize(new Dimension(190, 28));

        txtSdtNv = new JTextField(14);
        txtSdtNv.setPreferredSize(new Dimension(145, 28));

        txtDiaChiNv = new JTextField(20);
        txtDiaChiNv.setPreferredSize(new Dimension(210, 28));

        txtNgayVaoLam = new JTextField(10);
        txtNgayVaoLam.setPreferredSize(new Dimension(120, 28));
        txtNgayVaoLam.setText(LocalDate.now().format(DATE_FMT));
        txtNgayVaoLam.setToolTipText("Định dạng dd/MM/yyyy (có thể để trống)");

        cboChucVu = new JComboBox<>(CHUC_VU_SUGGESTIONS);
        cboChucVu.setEditable(true);
        cboChucVu.setPreferredSize(new Dimension(170, 28));

        chkTrangThaiNv = new JCheckBox("Đang làm việc", true);
        chkTrangThaiNv.setOpaque(false);
        chkTrangThaiNv.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Mã NV:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        fieldsPanel.add(txtMaNv, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Họ và tên (*):"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.45;
        fieldsPanel.add(txtHoTenNv, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số điện thoại:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtSdtNv, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Chức vụ (*):"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.35;
        fieldsPanel.add(cboChucVu, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Ngày vào làm:"), gbc);
        gbc.gridx = 4;
        gbc.weightx = 0.25;
        fieldsPanel.add(txtNgayVaoLam, gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.25;
        fieldsPanel.add(chkTrangThaiNv, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 5;
        gbc.weightx = 1.0;
        fieldsPanel.add(txtDiaChiNv, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        btnThemNv = createButton("Thêm mới", new Color(46, 125, 50), Color.WHITE);
        btnCapNhatNv = createButton("Cập nhật", new Color(25, 103, 210), Color.WHITE);
        btnXoaNv = createButton("Xóa", new Color(211, 47, 47), Color.WHITE);
        btnLamMoiNv = createButton("Làm mới", new Color(235, 240, 248), new Color(35, 45, 60));

        btnPanel.add(btnThemNv);
        btnPanel.add(btnCapNhatNv);
        btnPanel.add(btnXoaNv);
        btnPanel.add(btnLamMoiNv);
        formCard.add(btnPanel, BorderLayout.SOUTH);

        northContainer.add(formCard, BorderLayout.CENTER);
        tab.add(northContainer, BorderLayout.NORTH);

        // Table
        nvTableModel = new DefaultTableModel(
                new Object[]{"Mã NV", "Họ và tên", "Số điện thoại", "Địa chỉ", "Ngày vào làm", "Chức vụ", "Trạng thái"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        nvTable = new JTable(nvTableModel);
        nvTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                nvTable,
                new int[]{
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER
                },
                new int[]{70, 185, 115, 230, 105, 145, 120}
        );

        JScrollPane scrollPane = new JScrollPane(nvTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        tab.add(scrollPane, BorderLayout.CENTER);
        return tab;
    }

    private JPanel createTaiKhoanTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        JPanel northContainer = new JPanel(new BorderLayout(0, 8));
        northContainer.setOpaque(false);

        // Filter bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);

        txtTimTk = new JTextField(16);
        txtTimTk.setPreferredSize(new Dimension(185, 30));
        txtTimTk.setToolTipText("Tìm theo tên đăng nhập, họ tên nhân viên hoặc chức vụ");

        cboFilterVaiTro = new JComboBox<>(new String[]{"Tất cả", "ADMIN", "STAFF"});
        cboFilterVaiTro.setPreferredSize(new Dimension(105, 30));

        cboFilterTrangThaiTk = new JComboBox<>(new String[]{"Tất cả", "Hoạt động", "Đang khóa"});
        cboFilterTrangThaiTk.setPreferredSize(new Dimension(120, 30));

        btnTimTk = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLaiTk = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchBar.add(new JLabel("Từ khóa:"));
        searchBar.add(txtTimTk);
        searchBar.add(new JLabel("Vai trò:"));
        searchBar.add(cboFilterVaiTro);
        searchBar.add(new JLabel("Trạng thái:"));
        searchBar.add(cboFilterTrangThaiTk);
        searchBar.add(btnTimTk);
        searchBar.add(btnTaiLaiTk);
        northContainer.add(searchBar, BorderLayout.NORTH);

        // Create account card
        JPanel createCard = new JPanel(new BorderLayout(0, 8));
        createCard.setBackground(new Color(248, 250, 253));
        createCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblCreateTitle = new JLabel("CẤP TÀI KHOẢN MỚI CHO NHÂN VIÊN");
        lblCreateTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCreateTitle.setForeground(new Color(21, 56, 112));
        createCard.add(lblCreateTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboNhanVienChuaCoTk = new JComboBox<>();
        cboNhanVienChuaCoTk.setPreferredSize(new Dimension(240, 30));

        txtTenDangNhapMoi = new JTextField(14);
        txtTenDangNhapMoi.setPreferredSize(new Dimension(150, 30));

        txtMatKhauMoi = new JPasswordField(14);
        txtMatKhauMoi.setPreferredSize(new Dimension(150, 30));
        txtMatKhauMoi.setToolTipText("Tối thiểu 6 ký tự");

        cboVaiTroTao = new JComboBox<>(VAI_TRO_OPTIONS);
        cboVaiTroTao.setPreferredSize(new Dimension(100, 30));

        btnTaoTaiKhoan = createButton("Tạo tài khoản", new Color(46, 125, 50), Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Nhân viên (*):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.45;
        fieldsPanel.add(cboNhanVienChuaCoTk, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Tên đăng nhập (*):"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.3;
        fieldsPanel.add(txtTenDangNhapMoi, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Vai trò (*):"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.25;
        fieldsPanel.add(cboVaiTroTao, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Mật khẩu (*):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.45;
        fieldsPanel.add(txtMatKhauMoi, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 4;
        gbc.weightx = 0.55;
        JPanel createBtnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        createBtnWrap.setOpaque(false);
        createBtnWrap.add(btnTaoTaiKhoan);
        fieldsPanel.add(createBtnWrap, gbc);

        createCard.add(fieldsPanel, BorderLayout.CENTER);
        northContainer.add(createCard, BorderLayout.CENTER);
        tab.add(northContainer, BorderLayout.NORTH);

        // Table
        tkTableModel = new DefaultTableModel(
                new Object[]{"Tên đăng nhập", "Mã NV", "Họ tên nhân viên", "Chức vụ", "Vai trò", "Trạng thái", "Số lần sai"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tkTable = new JTable(tkTableModel);
        tkTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                tkTable,
                new int[]{
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{140, 70, 200, 150, 90, 120, 90}
        );

        JScrollPane scrollPane = new JScrollPane(tkTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        tab.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar for selected account
        JPanel actionCard = new JPanel(new BorderLayout(10, 0));
        actionCard.setBackground(new Color(248, 250, 253));
        actionCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        lblSelectedTk = new JLabel("Chọn một tài khoản trong bảng để phân quyền, đặt lại mật khẩu hoặc khóa/mở khóa.");
        lblSelectedTk.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSelectedTk.setForeground(new Color(55, 70, 90));

        JPanel manageBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        manageBtns.setOpaque(false);

        cboVaiTroSua = new JComboBox<>(VAI_TRO_OPTIONS);
        cboVaiTroSua.setPreferredSize(new Dimension(95, 32));
        btnDoiVaiTro = createButton("Đổi vai trò", new Color(25, 103, 210), Color.WHITE);
        btnDatLaiMatKhau = createButton("Đặt lại mật khẩu", new Color(237, 108, 2), Color.WHITE);
        btnKhoaMoKhoa = createButton("Khóa / Mở khóa", new Color(211, 47, 47), Color.WHITE);

        btnDoiVaiTro.setEnabled(false);
        btnDatLaiMatKhau.setEnabled(false);
        btnKhoaMoKhoa.setEnabled(false);

        manageBtns.add(new JLabel("Vai trò:"));
        manageBtns.add(cboVaiTroSua);
        manageBtns.add(btnDoiVaiTro);
        manageBtns.add(btnDatLaiMatKhau);
        manageBtns.add(btnKhoaMoKhoa);

        actionCard.add(lblSelectedTk, BorderLayout.CENTER);
        actionCard.add(manageBtns, BorderLayout.EAST);
        tab.add(actionCard, BorderLayout.SOUTH);
        return tab;
    }

    private void bindEvents() {
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                refreshData();
            }
        });

        // Tab 1 events
        btnTimNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadEmployees();
            }
        });

        txtTimNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadEmployees();
            }
        });

        cboFilterTrangThaiNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadEmployees();
            }
        });

        btnTaiLaiNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimNv.setText("");
                cboFilterTrangThaiNv.setSelectedIndex(0);
                clearEmployeeForm();
                loadEmployees();
            }
        });

        btnThemNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCreateEmployee();
            }
        });

        btnCapNhatNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdateEmployee();
            }
        });

        btnXoaNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeleteEmployee();
            }
        });

        btnLamMoiNv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearEmployeeForm();
            }
        });

        nvTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillEmployeeFromSelection();
                }
            }
        });

        // Tab 2 events
        btnTimTk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAccounts();
            }
        });

        txtTimTk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAccounts();
            }
        });

        cboFilterVaiTro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAccounts();
            }
        });

        cboFilterTrangThaiTk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAccounts();
            }
        });

        btnTaiLaiTk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimTk.setText("");
                cboFilterVaiTro.setSelectedIndex(0);
                cboFilterTrangThaiTk.setSelectedIndex(0);
                refreshAccountTab();
            }
        });

        btnTaoTaiKhoan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCreateAccount();
            }
        });

        tkTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateSelectedAccountActions();
                }
            }
        });

        btnDoiVaiTro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdateRole();
            }
        });

        btnDatLaiMatKhau.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleResetPassword();
            }
        });

        btnKhoaMoKhoa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleToggleLock();
            }
        });
    }

    public void refreshData() {
        if (tabbedPane.getSelectedIndex() == 0) {
            loadEmployees();
        } else {
            refreshAccountTab();
        }
    }

    private void loadEmployees() {
        Boolean trangThai = null;
        int idx = cboFilterTrangThaiNv.getSelectedIndex();
        if (idx == 1) {
            trangThai = Boolean.TRUE;
        } else if (idx == 2) {
            trangThai = Boolean.FALSE;
        }

        ActionResult<List<NhanVien>> res = controller.searchEmployees(txtTimNv.getText(), trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentEmployees = res.getData();
        nvTableModel.setRowCount(0);
        for (NhanVien nv : currentEmployees) {
            nvTableModel.addRow(new Object[]{
                    nv.getMaNhanVien(),
                    nv.getHoTen(),
                    nv.getSoDienThoai() != null ? nv.getSoDienThoai() : "",
                    nv.getDiaChi() != null ? nv.getDiaChi() : "",
                    nv.getNgayVaoLam() != null ? nv.getNgayVaoLam().format(DATE_FMT) : "",
                    nv.getChucVu(),
                    nv.isTrangThai() ? "Đang làm việc" : "Ngừng làm việc"
            });
        }
    }

    private void fillEmployeeFromSelection() {
        int row = nvTable.getSelectedRow();
        if (row < 0 || row >= currentEmployees.size()) {
            return;
        }
        NhanVien nv = currentEmployees.get(row);
        selectedMaNhanVien = nv.getMaNhanVien();
        txtMaNv.setText(String.valueOf(nv.getMaNhanVien()));
        txtHoTenNv.setText(nv.getHoTen());
        txtSdtNv.setText(nv.getSoDienThoai() != null ? nv.getSoDienThoai() : "");
        txtDiaChiNv.setText(nv.getDiaChi() != null ? nv.getDiaChi() : "");
        txtNgayVaoLam.setText(nv.getNgayVaoLam() != null ? nv.getNgayVaoLam().format(DATE_FMT) : "");
        cboChucVu.setSelectedItem(nv.getChucVu());
        chkTrangThaiNv.setSelected(nv.isTrangThai());
    }

    private NhanVien buildEmployeeFromForm() {
        LocalDate ngayVaoLam = null;
        String dateText = txtNgayVaoLam.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                ngayVaoLam = LocalDate.parse(dateText, DATE_FMT);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Ngày vào làm phải theo định dạng dd/MM/yyyy.");
            }
        }

        Object chucVuObj = cboChucVu.getEditor().getItem();
        if (chucVuObj == null) {
            chucVuObj = cboChucVu.getSelectedItem();
        }
        String chucVu = chucVuObj != null ? chucVuObj.toString().trim() : "";

        NhanVien nv = new NhanVien();
        if (selectedMaNhanVien != null) {
            nv.setMaNhanVien(selectedMaNhanVien);
        }
        nv.setHoTen(txtHoTenNv.getText().trim());
        nv.setSoDienThoai(txtSdtNv.getText().trim());
        nv.setDiaChi(txtDiaChiNv.getText().trim());
        nv.setNgayVaoLam(ngayVaoLam);
        nv.setChucVu(chucVu);
        nv.setTrangThai(chkTrangThaiNv.isSelected());
        return nv;
    }

    private void handleCreateEmployee() {
        NhanVien nv;
        try {
            nv = buildEmployeeFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<NhanVien> res = controller.createEmployee(nv);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearEmployeeForm();
            loadEmployees();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdateEmployee() {
        if (selectedMaNhanVien == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        NhanVien nv;
        try {
            nv = buildEmployeeFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<NhanVien> res = controller.updateEmployee(nv);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadEmployees();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteEmployee() {
        if (selectedMaNhanVien == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa nhân viên #" + selectedMaNhanVien + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.deleteEmployee(selectedMaNhanVien);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearEmployeeForm();
            loadEmployees();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearEmployeeForm() {
        selectedMaNhanVien = null;
        txtMaNv.setText("");
        txtHoTenNv.setText("");
        txtSdtNv.setText("");
        txtDiaChiNv.setText("");
        txtNgayVaoLam.setText(LocalDate.now().format(DATE_FMT));
        cboChucVu.setSelectedIndex(0);
        chkTrangThaiNv.setSelected(true);
        nvTable.clearSelection();
        txtHoTenNv.requestFocusInWindow();
    }

    private void refreshAccountTab() {
        loadEmployeesWithoutAccountCombo();
        loadAccounts();
    }

    private void loadEmployeesWithoutAccountCombo() {
        cboNhanVienChuaCoTk.removeAllItems();
        ActionResult<List<NhanVien>> res = controller.loadEmployeesWithoutAccount();
        if (!res.isSuccess() || res.getData() == null || res.getData().isEmpty()) {
            cboNhanVienChuaCoTk.addItem(new NhanVienComboItem(null));
            btnTaoTaiKhoan.setEnabled(false);
            return;
        }
        for (NhanVien nv : res.getData()) {
            cboNhanVienChuaCoTk.addItem(new NhanVienComboItem(nv));
        }
        btnTaoTaiKhoan.setEnabled(true);
    }

    private void loadAccounts() {
        String vaiTro = (String) cboFilterVaiTro.getSelectedItem();
        Boolean trangThai = null;
        int idx = cboFilterTrangThaiTk.getSelectedIndex();
        if (idx == 1) {
            trangThai = Boolean.TRUE;
        } else if (idx == 2) {
            trangThai = Boolean.FALSE;
        }

        ActionResult<List<TaiKhoanDAO.TaiKhoanInfo>> res =
                controller.searchAccounts(txtTimTk.getText(), vaiTro, trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentAccounts = res.getData();
        tkTableModel.setRowCount(0);
        for (TaiKhoanDAO.TaiKhoanInfo info : currentAccounts) {
            TaiKhoan tk = info.getTaiKhoan();
            tkTableModel.addRow(new Object[]{
                    tk.getTenDangNhap(),
                    tk.getMaNhanVien(),
                    info.getHoTenNhanVien(),
                    info.getChucVu(),
                    tk.getVaiTro(),
                    tk.isTrangThai() ? "Hoạt động" : "Đang khóa",
                    tk.getSoLanDangNhapSai()
            });
        }
        updateSelectedAccountActions();
    }

    private void updateSelectedAccountActions() {
        int row = tkTable.getSelectedRow();
        if (row < 0 || row >= currentAccounts.size()) {
            selectedAccountInfo = null;
            lblSelectedTk.setText("Chọn một tài khoản trong bảng để phân quyền, đặt lại mật khẩu hoặc khóa/mở khóa.");
            btnDoiVaiTro.setEnabled(false);
            btnDatLaiMatKhau.setEnabled(false);
            btnKhoaMoKhoa.setEnabled(false);
            btnKhoaMoKhoa.setText("Khóa / Mở khóa");
            return;
        }

        selectedAccountInfo = currentAccounts.get(row);
        TaiKhoan tk = selectedAccountInfo.getTaiKhoan();
        lblSelectedTk.setText("Đang chọn: " + tk.getTenDangNhap()
                + " (" + selectedAccountInfo.getHoTenNhanVien()
                + " - " + tk.getVaiTro()
                + " | " + (tk.isTrangThai() ? "Hoạt động" : "Đang khóa") + ")");
        cboVaiTroSua.setSelectedItem(tk.getVaiTro());
        btnDoiVaiTro.setEnabled(true);
        btnDatLaiMatKhau.setEnabled(true);
        btnKhoaMoKhoa.setEnabled(true);
        if (tk.isTrangThai()) {
            btnKhoaMoKhoa.setText("Khóa tài khoản");
            btnKhoaMoKhoa.setBackground(new Color(211, 47, 47));
        } else {
            btnKhoaMoKhoa.setText("Mở khóa tài khoản");
            btnKhoaMoKhoa.setBackground(new Color(46, 125, 50));
        }
    }

    private void handleCreateAccount() {
        NhanVienComboItem item = (NhanVienComboItem) cboNhanVienChuaCoTk.getSelectedItem();
        if (item == null || item.getNhanVien() == null) {
            JOptionPane.showMessageDialog(this,
                    "Không có nhân viên đang làm việc nào chưa có tài khoản.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int maNhanVien = item.getNhanVien().getMaNhanVien();
        String username = txtTenDangNhapMoi.getText().trim();
        String password = new String(txtMatKhauMoi.getPassword());
        String role = (String) cboVaiTroTao.getSelectedItem();

        ActionResult<TaiKhoan> res = controller.createAccount(maNhanVien, username, password, role);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            txtTenDangNhapMoi.setText("");
            txtMatKhauMoi.setText("");
            refreshAccountTab();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể tạo tài khoản", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdateRole() {
        if (selectedAccountInfo == null) {
            return;
        }
        TaiKhoan tk = selectedAccountInfo.getTaiKhoan();
        String newRole = (String) cboVaiTroSua.getSelectedItem();
        if (newRole != null && newRole.equalsIgnoreCase(tk.getVaiTro())) {
            JOptionPane.showMessageDialog(this,
                    "Tài khoản '" + tk.getTenDangNhap() + "' đang có vai trò " + newRole + ".",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Đổi vai trò tài khoản '" + tk.getTenDangNhap() + "' từ "
                        + tk.getVaiTro() + " sang " + newRole + "?",
                "Xác nhận đổi vai trò", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ActionResult<Void> res = controller.updateRole(tk.getTenDangNhap(), newRole);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadAccounts();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleResetPassword() {
        if (selectedAccountInfo == null) {
            return;
        }
        TaiKhoan tk = selectedAccountInfo.getTaiKhoan();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPasswordField txtPass1 = new JPasswordField(18);
        JPasswordField txtPass2 = new JPasswordField(18);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Mật khẩu mới (>= 6 ký tự):"), gbc);
        gbc.gridx = 1;
        panel.add(txtPass1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Nhập lại mật khẩu mới:"), gbc);
        gbc.gridx = 1;
        panel.add(txtPass2, gbc);

        int option = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Đặt lại mật khẩu - " + tk.getTenDangNhap(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String p1 = new String(txtPass1.getPassword());
        String p2 = new String(txtPass2.getPassword());
        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp.",
                    "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ActionResult<Void> res = controller.resetPassword(tk.getTenDangNhap(), p1);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleToggleLock() {
        if (selectedAccountInfo == null) {
            return;
        }
        TaiKhoan tk = selectedAccountInfo.getTaiKhoan();
        boolean lock = tk.isTrangThai();
        String msg = lock
                ? "Bạn có chắc chắn muốn KHÓA tài khoản '" + tk.getTenDangNhap() + "'?"
                : "Mở khóa tài khoản '" + tk.getTenDangNhap() + "' và đặt lại số lần đăng nhập sai = 0?";

        int confirm = JOptionPane.showConfirmDialog(this, msg,
                lock ? "Xác nhận khóa tài khoản" : "Xác nhận mở khóa",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ActionResult<Void> res = controller.setAccountLocked(tk.getTenDangNhap(), lock);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadAccounts();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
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
