package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.KhachHangController;
import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.VeXeDAO;
import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.KhachHang;
import com.nhaxe.model.VeXe;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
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
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class KhachHangPanel extends JPanel {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");

    private static class TripComboItem {
        private final ChuyenXeDAO.ChuyenXeInfo info;

        private TripComboItem(ChuyenXeDAO.ChuyenXeInfo info) {
            this.info = info;
        }

        public ChuyenXeDAO.ChuyenXeInfo getInfo() {
            return info;
        }

        public int getMaChuyenXe() {
            return info.getChuyenXe().getMaChuyenXe();
        }

        @Override
        public String toString() {
            ChuyenXe cx = info.getChuyenXe();
            String timeStr = cx.getThoiGianXuatBen() != null ? cx.getThoiGianXuatBen().format(DT_FMT) : "";
            return "#" + cx.getMaChuyenXe() + " | " + info.getTenTuyen()
                    + " | " + timeStr + " | " + cx.getBienSoXe()
                    + " [" + cx.getTrangThai() + "]";
        }
    }

    private static class SortOptionItem {
        private final String label;
        private final String code;

        private SortOptionItem(String label, String code) {
            this.label = label;
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final KhachHangController controller;
    private JTabbedPane tabbedPane;

    // Tab 1: Tra cứu khách hàng
    private List<KhachHang> currentCustomers;
    private Integer selectedMaKhachHang;
    private JTextField txtTimKhach;
    private JButton btnTimKhach;
    private JButton btnTaiLaiKhach;

    private JTextField txtMaKhach;
    private JTextField txtHoTen;
    private JTextField txtSoDienThoai;
    private JTextField txtEmail;
    private JTextField txtDiaChi;
    private JButton btnThemKhach;
    private JButton btnCapNhatKhach;
    private JButton btnLamMoiKhach;

    private DefaultTableModel customerTableModel;
    private JTable customerTable;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;
    private JLabel lblHistoryHeader;

    // Tab 2: Danh sách hành khách theo chuyến
    private boolean suppressPassengerCombo;
    private JComboBox<TripComboItem> cboChuyenXe;
    private JComboBox<SortOptionItem> cboSapXep;
    private JButton btnXemDanhSach;
    private JButton btnXuatCsv;
    private JLabel lblTongHanhKhach;
    private DefaultTableModel passengerTableModel;
    private JTable passengerTable;
    private List<VeXeDAO.VeXeInfo> currentPassengers;

    public KhachHangPanel() {
        this.controller = new KhachHangController();
        this.currentCustomers = new ArrayList<>();
        this.currentPassengers = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel("KHÁCH HÀNG & DANH SÁCH HÀNH KHÁCH");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        add(lblTitle, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Tra cứu khách hàng", createCustomerTab());
        tabbedPane.addTab("Danh sách hành khách theo chuyến", createPassengerTab());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createCustomerTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        JPanel northContainer = new JPanel(new BorderLayout(0, 8));
        northContainer.setOpaque(false);

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);

        txtTimKhach = new JTextField(22);
        txtTimKhach.setPreferredSize(new Dimension(240, 30));
        txtTimKhach.setToolTipText("Tìm theo họ tên hoặc số điện thoại khách hàng");
        btnTimKhach = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLaiKhach = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchBar.add(new JLabel("Từ khóa (Họ tên / SĐT):"));
        searchBar.add(txtTimKhach);
        searchBar.add(btnTimKhach);
        searchBar.add(btnTaiLaiKhach);
        northContainer.add(searchBar, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = new JPanel(new BorderLayout(0, 8));
        formCard.setBackground(new Color(248, 250, 253));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaKhach = new JTextField(8);
        txtMaKhach.setEditable(false);
        txtMaKhach.setPreferredSize(new Dimension(90, 28));

        txtHoTen = new JTextField(18);
        txtHoTen.setPreferredSize(new Dimension(190, 28));

        txtSoDienThoai = new JTextField(14);
        txtSoDienThoai.setPreferredSize(new Dimension(150, 28));

        txtEmail = new JTextField(18);
        txtEmail.setPreferredSize(new Dimension(190, 28));

        txtDiaChi = new JTextField(24);
        txtDiaChi.setPreferredSize(new Dimension(260, 28));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Mã KH:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        fieldsPanel.add(txtMaKhach, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Họ và tên (*):"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.4;
        fieldsPanel.add(txtHoTen, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Số điện thoại (*):"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.4;
        fieldsPanel.add(txtSoDienThoai, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        fieldsPanel.add(txtEmail, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.6;
        fieldsPanel.add(txtDiaChi, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        btnThemKhach = createButton("Thêm mới", new Color(46, 125, 50), Color.WHITE);
        btnCapNhatKhach = createButton("Cập nhật", new Color(25, 103, 210), Color.WHITE);
        btnLamMoiKhach = createButton("Làm mới", new Color(235, 240, 248), new Color(35, 45, 60));
        btnPanel.add(btnThemKhach);
        btnPanel.add(btnCapNhatKhach);
        btnPanel.add(btnLamMoiKhach);
        formCard.add(btnPanel, BorderLayout.SOUTH);

        northContainer.add(formCard, BorderLayout.CENTER);
        tab.add(northContainer, BorderLayout.NORTH);

        // Split Pane: Customers Table (Top) + Ticket History Table (Bottom)
        customerTableModel = new DefaultTableModel(
                new Object[]{"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(customerTableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                customerTable,
                new int[]{
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.LEFT
                },
                new int[]{70, 200, 120, 180, 260}
        );

        JScrollPane custScroll = new JScrollPane(customerTable);
        custScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));

        JPanel historyPanel = new JPanel(new BorderLayout(0, 6));
        historyPanel.setBackground(Color.WHITE);
        lblHistoryHeader = new JLabel("LỊCH SỬ VÉ ĐÃ MUA (Chọn khách hàng ở bảng trên để xem)");
        lblHistoryHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblHistoryHeader.setForeground(new Color(21, 56, 112));
        historyPanel.add(lblHistoryHeader, BorderLayout.NORTH);

        historyTableModel = new DefaultTableModel(
                new Object[]{
                        "Mã vé", "Chuyến", "Tuyến đường", "Xuất bến", "Ghế",
                        "Điểm đón", "Điểm trả", "Giá vé", "Thời điểm đặt", "Trạng thái vé"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                historyTable,
                new int[]{
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{65, 65, 165, 115, 60, 125, 125, 90, 115, 95}
        );

        JScrollPane histScroll = new JScrollPane(historyTable);
        histScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        historyPanel.add(histScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, custScroll, historyPanel);
        splitPane.setResizeWeight(0.5);
        splitPane.setDividerLocation(210);
        splitPane.setBorder(null);
        tab.add(splitPane, BorderLayout.CENTER);
        return tab;
    }

    private JPanel createPassengerTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        JPanel filterCard = new JPanel(new BorderLayout(0, 6));
        filterCard.setBackground(new Color(248, 250, 253));
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row1.setOpaque(false);

        cboChuyenXe = new JComboBox<>();
        cboChuyenXe.setPreferredSize(new Dimension(440, 32));

        cboSapXep = new JComboBox<>();
        cboSapXep.setPreferredSize(new Dimension(180, 32));
        cboSapXep.addItem(new SortOptionItem("Vị trí ghế", VeXeDAO.SORT_VI_TRI_GHE));
        cboSapXep.addItem(new SortOptionItem("Thứ tự điểm đón", VeXeDAO.SORT_DIEM_DON));
        cboSapXep.addItem(new SortOptionItem("Thứ tự điểm trả", VeXeDAO.SORT_DIEM_TRA));
        cboSapXep.addItem(new SortOptionItem("Mã vé (Mặc định)", VeXeDAO.SORT_MA_VE));

        btnXemDanhSach = createButton("Xem danh sách", new Color(25, 103, 210), Color.WHITE);
        btnXuatCsv = createButton("Xuất file CSV", new Color(46, 125, 50), Color.WHITE);

        row1.add(new JLabel("Chuyến xe:"));
        row1.add(cboChuyenXe);
        row1.add(new JLabel("Sắp xếp:"));
        row1.add(cboSapXep);
        row1.add(btnXemDanhSach);
        row1.add(btnXuatCsv);

        lblTongHanhKhach = new JLabel("Chọn chuyến xe để xem danh sách hành khách (chỉ hiển thị vé 'Đã bán').");
        lblTongHanhKhach.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTongHanhKhach.setForeground(new Color(55, 70, 90));
        lblTongHanhKhach.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        filterCard.add(row1, BorderLayout.CENTER);
        filterCard.add(lblTongHanhKhach, BorderLayout.SOUTH);
        tab.add(filterCard, BorderLayout.NORTH);

        passengerTableModel = new DefaultTableModel(
                new Object[]{
                        "STT", "Mã vé", "Ghế", "Họ tên hành khách", "Số điện thoại",
                        "Điểm đón", "Điểm trả", "Giá vé", "Thời điểm đặt", "Nhân viên bán"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        passengerTable = new JTable(passengerTableModel);
        passengerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                passengerTable,
                new int[]{
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{50, 70, 65, 180, 110, 150, 150, 95, 120, 105}
        );

        JScrollPane scrollPane = new JScrollPane(passengerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        tab.add(scrollPane, BorderLayout.CENTER);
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
        btnTimKhach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCustomers();
            }
        });

        txtTimKhach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCustomers();
            }
        });

        btnTaiLaiKhach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimKhach.setText("");
                clearCustomerForm();
                loadCustomers();
            }
        });

        btnThemKhach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCreateCustomer();
            }
        });

        btnCapNhatKhach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdateCustomer();
            }
        });

        btnLamMoiKhach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCustomerForm();
            }
        });

        customerTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillCustomerFromSelection();
                }
            }
        });

        // Tab 2 events
        cboChuyenXe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressPassengerCombo) {
                    loadPassengers();
                }
            }
        });

        cboSapXep.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressPassengerCombo) {
                    loadPassengers();
                }
            }
        });

        btnXemDanhSach.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadPassengers();
            }
        });

        btnXuatCsv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleExportCsv();
            }
        });
    }

    public void refreshData() {
        if (tabbedPane.getSelectedIndex() == 0) {
            loadCustomers();
        } else {
            loadTripsComboAndPassengers();
        }
    }

    private void loadCustomers() {
        ActionResult<List<KhachHang>> res = controller.searchCustomers(txtTimKhach.getText());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentCustomers = res.getData();
        customerTableModel.setRowCount(0);
        for (KhachHang kh : currentCustomers) {
            customerTableModel.addRow(new Object[]{
                    kh.getMaKhachHang(),
                    kh.getHoTen(),
                    kh.getSoDienThoai(),
                    kh.getEmail() != null ? kh.getEmail() : "",
                    kh.getDiaChi() != null ? kh.getDiaChi() : ""
            });
        }
        if (selectedMaKhachHang != null) {
            loadTicketHistoryForCustomer(selectedMaKhachHang);
        } else {
            historyTableModel.setRowCount(0);
            lblHistoryHeader.setText("LỊCH SỬ VÉ ĐÃ MUA (Chọn khách hàng ở bảng trên để xem)");
        }
    }

    private void fillCustomerFromSelection() {
        int row = customerTable.getSelectedRow();
        if (row < 0 || row >= currentCustomers.size()) {
            return;
        }
        KhachHang kh = currentCustomers.get(row);
        selectedMaKhachHang = kh.getMaKhachHang();
        txtMaKhach.setText(String.valueOf(kh.getMaKhachHang()));
        txtHoTen.setText(kh.getHoTen());
        txtSoDienThoai.setText(kh.getSoDienThoai());
        txtEmail.setText(kh.getEmail() != null ? kh.getEmail() : "");
        txtDiaChi.setText(kh.getDiaChi() != null ? kh.getDiaChi() : "");

        lblHistoryHeader.setText("LỊCH SỬ VÉ ĐÃ MUA - KH #" + kh.getMaKhachHang()
                + ": " + kh.getHoTen() + " (" + kh.getSoDienThoai() + ")");
        loadTicketHistoryForCustomer(kh.getMaKhachHang());
    }

    private void loadTicketHistoryForCustomer(int maKhachHang) {
        ActionResult<List<VeXeDAO.VeXeInfo>> res = controller.getCustomerTicketHistory(maKhachHang);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        historyTableModel.setRowCount(0);
        for (VeXeDAO.VeXeInfo info : res.getData()) {
            VeXe vx = info.getVeXe();
            historyTableModel.addRow(new Object[]{
                    vx.getMaVe(),
                    info.getMaChuyenXe(),
                    info.getTenTuyen(),
                    info.getThoiGianXuatBen() != null ? info.getThoiGianXuatBen().format(DT_FMT) : "",
                    info.getViTriGhe(),
                    info.getTenDiemDon() != null ? info.getTenDiemDon() : "Tại bến",
                    info.getTenDiemTra() != null ? info.getTenDiemTra() : "Tại bến",
                    vx.getGiaVe() != null ? MONEY_FMT.format(vx.getGiaVe()) + " đ" : "0 đ",
                    vx.getThoiDiemDat() != null ? vx.getThoiDiemDat().format(DT_FMT) : "",
                    vx.getTrangThaiVe()
            });
        }
    }

    private KhachHang buildCustomerFromForm() {
        KhachHang kh = new KhachHang();
        if (selectedMaKhachHang != null) {
            kh.setMaKhachHang(selectedMaKhachHang);
        }
        kh.setHoTen(txtHoTen.getText().trim());
        kh.setSoDienThoai(txtSoDienThoai.getText().trim());
        kh.setEmail(txtEmail.getText().trim());
        kh.setDiaChi(txtDiaChi.getText().trim());
        return kh;
    }

    private void handleCreateCustomer() {
        KhachHang kh = buildCustomerFromForm();
        ActionResult<KhachHang> res = controller.createCustomer(kh);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearCustomerForm();
            loadCustomers();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdateCustomer() {
        if (selectedMaKhachHang == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        KhachHang kh = buildCustomerFromForm();
        ActionResult<KhachHang> res = controller.updateCustomer(kh);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadCustomers();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearCustomerForm() {
        selectedMaKhachHang = null;
        txtMaKhach.setText("");
        txtHoTen.setText("");
        txtSoDienThoai.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        customerTable.clearSelection();
        historyTableModel.setRowCount(0);
        lblHistoryHeader.setText("LỊCH SỬ VÉ ĐÃ MUA (Chọn khách hàng ở bảng trên để xem)");
        txtHoTen.requestFocusInWindow();
    }

    private void loadTripsComboAndPassengers() {
        TripComboItem prevItem = (TripComboItem) cboChuyenXe.getSelectedItem();
        Integer prevId = prevItem != null ? prevItem.getMaChuyenXe() : null;

        ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> res = controller.loadAllTrips();
        if (!res.isSuccess() || res.getData() == null) {
            return;
        }

        suppressPassengerCombo = true;
        try {
            cboChuyenXe.removeAllItems();
            int selectIdx = -1;
            List<ChuyenXeDAO.ChuyenXeInfo> trips = res.getData();
            for (int i = 0; i < trips.size(); i++) {
                ChuyenXeDAO.ChuyenXeInfo info = trips.get(i);
                cboChuyenXe.addItem(new TripComboItem(info));
                if (prevId != null && info.getChuyenXe().getMaChuyenXe() == prevId) {
                    selectIdx = i;
                }
            }
            if (selectIdx >= 0) {
                cboChuyenXe.setSelectedIndex(selectIdx);
            } else if (cboChuyenXe.getItemCount() > 0) {
                cboChuyenXe.setSelectedIndex(0);
            }
        } finally {
            suppressPassengerCombo = false;
        }

        loadPassengers();
    }

    private void loadPassengers() {
        TripComboItem tripItem = (TripComboItem) cboChuyenXe.getSelectedItem();
        if (tripItem == null) {
            currentPassengers = new ArrayList<>();
            passengerTableModel.setRowCount(0);
            lblTongHanhKhach.setText("Chưa có chuyến xe nào trong hệ thống.");
            return;
        }

        SortOptionItem sortItem = (SortOptionItem) cboSapXep.getSelectedItem();
        String sortBy = sortItem != null ? sortItem.getCode() : VeXeDAO.SORT_VI_TRI_GHE;

        ActionResult<List<VeXeDAO.VeXeInfo>> res =
                controller.getPassengersByTrip(tripItem.getMaChuyenXe(), sortBy);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentPassengers = res.getData();
        passengerTableModel.setRowCount(0);
        for (int i = 0; i < currentPassengers.size(); i++) {
            VeXeDAO.VeXeInfo info = currentPassengers.get(i);
            VeXe vx = info.getVeXe();
            String donText = info.getTenDiemDon() != null
                    ? (info.getThuTuDiemDon() != null ? info.getThuTuDiemDon() + ". " : "") + info.getTenDiemDon()
                    : "Tại bến";
            String traText = info.getTenDiemTra() != null
                    ? (info.getThuTuDiemTra() != null ? info.getThuTuDiemTra() + ". " : "") + info.getTenDiemTra()
                    : "Tại bến";
            passengerTableModel.addRow(new Object[]{
                    i + 1,
                    vx.getMaVe(),
                    info.getViTriGhe(),
                    info.getHoTenKhachHang(),
                    info.getSoDienThoai(),
                    donText,
                    traText,
                    vx.getGiaVe() != null ? MONEY_FMT.format(vx.getGiaVe()) + " đ" : "0 đ",
                    vx.getThoiDiemDat() != null ? vx.getThoiDiemDat().format(DT_FMT) : "",
                    vx.getTenDangNhap()
            });
        }

        lblTongHanhKhach.setText("Chuyến #" + tripItem.getMaChuyenXe()
                + " (" + tripItem.getInfo().getTenTuyen() + ")"
                + "  |  Tổng hành khách (vé Đã bán): " + currentPassengers.size()
                + "/" + tripItem.getInfo().getTongGhe());
    }

    private void handleExportCsv() {
        TripComboItem tripItem = (TripComboItem) cboChuyenXe.getSelectedItem();
        if (tripItem == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyến xe để xuất danh sách.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (currentPassengers == null || currentPassengers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Chuyến xe #" + tripItem.getMaChuyenXe() + " chưa có hành khách (vé 'Đã bán') để xuất CSV.",
                    "Danh sách trống", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất danh sách hành khách ra file CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("hanh_khach_chuyen_" + tripItem.getMaChuyenXe() + ".csv"));

        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(this,
                    "File '" + file.getName() + "' đã tồn tại. Bạn có muốn ghi đè?",
                    "Xác nhận ghi đè", JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Ghi BOM UTF-8 để Excel hiển thị đúng tiếng Việt có dấu
            writer.write('\uFEFF');
            writer.write("STT,MaVe,ViTriGhe,HoTenHanhKhach,SoDienThoai,DiemDon,DiemTra,GiaVe,ThoiDiemDat,NhanVienBan");
            writer.newLine();

            for (int i = 0; i < currentPassengers.size(); i++) {
                VeXeDAO.VeXeInfo info = currentPassengers.get(i);
                VeXe vx = info.getVeXe();
                String donText = info.getTenDiemDon() != null ? info.getTenDiemDon() : "Tại bến";
                String traText = info.getTenDiemTra() != null ? info.getTenDiemTra() : "Tại bến";
                String giaStr = vx.getGiaVe() != null ? vx.getGiaVe().stripTrailingZeros().toPlainString() : "0";
                String thoiDiemStr = vx.getThoiDiemDat() != null ? vx.getThoiDiemDat().format(DT_FMT) : "";

                String line = (i + 1)
                        + "," + vx.getMaVe()
                        + "," + escapeCsv(info.getViTriGhe())
                        + "," + escapeCsv(info.getHoTenKhachHang())
                        + "," + escapeCsv(info.getSoDienThoai())
                        + "," + escapeCsv(donText)
                        + "," + escapeCsv(traText)
                        + "," + escapeCsv(giaStr)
                        + "," + escapeCsv(thoiDiemStr)
                        + "," + escapeCsv(vx.getTenDangNhap());
                writer.write(line);
                writer.newLine();
            }

            JOptionPane.showMessageDialog(this,
                    "Xuất thành công " + currentPassengers.size() + " hành khách ra file:\n"
                            + file.getAbsolutePath(),
                    "Xuất CSV thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi ghi file CSV: " + ex.getMessage(),
                    "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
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
