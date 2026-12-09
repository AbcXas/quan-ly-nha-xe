package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.ChuyenXeController;
import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.XeDAO;
import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.PhuXe;
import com.nhaxe.model.TaiXe;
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
import javax.swing.SpinnerDateModel;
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
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ChuyenXePanel extends JPanel {

    private static final String[] TRANG_THAI_CHUYEN = {
            "Chờ xuất bến", "Đang chạy", "Hoàn thành", "Đã hủy"
    };
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");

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

    private static class XeItem {
        private final XeDAO.XeInfo xeInfo;

        private XeItem(XeDAO.XeInfo xeInfo) {
            this.xeInfo = xeInfo;
        }

        public XeDAO.XeInfo getXeInfo() {
            return xeInfo;
        }

        public String getBienSoXe() {
            return xeInfo.getXe().getBienSoXe();
        }

        @Override
        public String toString() {
            return xeInfo.getXe().getBienSoXe() + " - " + xeInfo.getTenLoaiXe()
                    + " (" + xeInfo.getSoGhe() + " ghế) [" + xeInfo.getXe().getTrangThai() + "]";
        }
    }

    private static class TaiXeItem {
        private final TaiXe taiXe;

        private TaiXeItem(TaiXe taiXe) {
            this.taiXe = taiXe;
        }

        public TaiXe getTaiXe() {
            return taiXe;
        }

        @Override
        public String toString() {
            LocalDate hsd = taiXe.getNgayHetHanBangLai();
            boolean expired = hsd == null || hsd.isBefore(LocalDate.now());
            String hsdText = hsd != null ? hsd.format(DATE_FMT) : "N/A";
            return taiXe.getHoTen() + " (Hạng " + taiXe.getHangBangLai()
                    + " - HSD: " + hsdText + (expired ? " - HẾT HẠN" : "") + ")";
        }
    }

    private static class PhuXeItem {
        private final PhuXe phuXe;

        private PhuXeItem(PhuXe phuXe) {
            this.phuXe = phuXe;
        }

        public PhuXe getPhuXe() {
            return phuXe;
        }

        @Override
        public String toString() {
            if (phuXe == null) {
                return "-- Không phân công --";
            }
            return phuXe.getHoTen() + " [" + phuXe.getTrangThai() + "]";
        }
    }

    private final ChuyenXeController controller;
    private List<ChuyenXeDAO.ChuyenXeInfo> currentList;
    private Integer selectedMaChuyenXe;
    private boolean suppressingAutoFill;

    private JComboBox<TuyenFilterItem> cboFilterTuyen;
    private JComboBox<String> cboFilterTrangThai;
    private JTextField txtTuNgay;
    private JTextField txtDenNgay;
    private JTextField txtTimKiem;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JComboBox<TuyenDuong> cboTuyenDuong;
    private JComboBox<XeItem> cboXe;
    private JComboBox<TaiXeItem> cboTaiXe;
    private JComboBox<PhuXeItem> cboPhuXe;
    private JSpinner spnXuatBen;
    private JSpinner spnDuKienDen;
    private JTextField txtGiaVeThucTe;
    private JComboBox<String> cboTrangThai;

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    private DefaultTableModel tableModel;
    private JTable table;

    public ChuyenXePanel() {
        this.controller = new ChuyenXeController();
        this.currentList = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Top Title + Search Bar
        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("LẬP LỊCH & QUẢN LÝ CHUYẾN XE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        topPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchPanel.setOpaque(false);

        cboFilterTuyen = new JComboBox<>();
        cboFilterTuyen.setPreferredSize(new Dimension(190, 30));

        cboFilterTrangThai = new JComboBox<>();
        cboFilterTrangThai.setPreferredSize(new Dimension(130, 30));
        cboFilterTrangThai.addItem("Tất cả");
        for (String tt : TRANG_THAI_CHUYEN) {
            cboFilterTrangThai.addItem(tt);
        }

        txtTuNgay = new JTextField(8);
        txtTuNgay.setPreferredSize(new Dimension(95, 30));
        txtTuNgay.setToolTipText("Từ ngày (dd/MM/yyyy)");

        txtDenNgay = new JTextField(8);
        txtDenNgay.setPreferredSize(new Dimension(95, 30));
        txtDenNgay.setToolTipText("Đến ngày (dd/MM/yyyy)");

        txtTimKiem = new JTextField(14);
        txtTimKiem.setPreferredSize(new Dimension(160, 30));
        txtTimKiem.setToolTipText("Tìm theo biển số, tuyến, tài xế hoặc phụ xe");

        btnTimKiem = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLai = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));

        searchPanel.add(new JLabel("Tuyến:"));
        searchPanel.add(cboFilterTuyen);
        searchPanel.add(new JLabel("Từ ngày:"));
        searchPanel.add(txtTuNgay);
        searchPanel.add(new JLabel("Đến ngày:"));
        searchPanel.add(txtDenNgay);
        searchPanel.add(new JLabel("Trạng thái:"));
        searchPanel.add(cboFilterTrangThai);
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTimKiem);
        searchPanel.add(btnTaiLai);
        topPanel.add(searchPanel, BorderLayout.CENTER);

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

        cboXe = new JComboBox<>();
        cboXe.setPreferredSize(new Dimension(240, 30));

        cboTaiXe = new JComboBox<>();
        cboTaiXe.setPreferredSize(new Dimension(240, 30));

        cboPhuXe = new JComboBox<>();
        cboPhuXe.setPreferredSize(new Dimension(200, 30));

        spnXuatBen = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));
        spnXuatBen.setPreferredSize(new Dimension(170, 30));
        spnXuatBen.setEditor(new JSpinner.DateEditor(spnXuatBen, "dd/MM/yyyy HH:mm"));

        spnDuKienDen = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));
        spnDuKienDen.setPreferredSize(new Dimension(170, 30));
        spnDuKienDen.setEditor(new JSpinner.DateEditor(spnDuKienDen, "dd/MM/yyyy HH:mm"));

        txtGiaVeThucTe = new JTextField(14);
        txtGiaVeThucTe.setPreferredSize(new Dimension(150, 30));

        cboTrangThai = new JComboBox<>(TRANG_THAI_CHUYEN);
        cboTrangThai.setPreferredSize(new Dimension(150, 30));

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
        fieldsPanel.add(new JLabel("Xe (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(cboXe, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Tài xế (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(cboTaiXe, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Phụ xe:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(cboPhuXe, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Xuất bến (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(spnXuatBen, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Dự kiến đến (*):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.3;
        fieldsPanel.add(spnDuKienDen, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Giá vé thực tế (VNĐ) (*):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        fieldsPanel.add(txtGiaVeThucTe, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái (*):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.35;
        fieldsPanel.add(cboTrangThai, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        btnThem = createButton("Lập lịch & Sinh ghế", new Color(46, 125, 50), Color.WHITE);
        btnCapNhat = createButton("Cập nhật chuyến", new Color(25, 103, 210), Color.WHITE);
        btnXoa = createButton("Xóa chuyến", new Color(211, 47, 47), Color.WHITE);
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
                new Object[]{
                        "Mã chuyến", "Tuyến đường", "Biển số xe", "Loại xe",
                        "Tài xế", "Phụ xe", "Xuất bến", "Dự kiến đến",
                        "Giá vé", "Ghế trống", "Trạng thái"
                },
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
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER
                },
                new int[]{75, 155, 95, 120, 130, 115, 120, 120, 95, 75, 105}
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
                txtTuNgay.setText("");
                txtDenNgay.setText("");
                if (cboFilterTuyen.getItemCount() > 0) {
                    cboFilterTuyen.setSelectedIndex(0);
                }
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

        cboFilterTuyen.addActionListener(new ActionListener() {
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

        cboTuyenDuong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressingAutoFill && selectedMaChuyenXe == null) {
                    applyRouteDefaults();
                }
            }
        });

        spnXuatBen.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (!suppressingAutoFill && selectedMaChuyenXe == null) {
                    updateEstimatedArrivalFromRoute();
                }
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
        loadCombos();
        loadTable();
        if (selectedMaChuyenXe == null) {
            applyRouteDefaults();
        }
    }

    private void loadCombos() {
        suppressingAutoFill = true;
        try {
            TuyenDuong prevRoute = (TuyenDuong) cboTuyenDuong.getSelectedItem();
            TuyenFilterItem prevFilterRoute = (TuyenFilterItem) cboFilterTuyen.getSelectedItem();
            XeItem prevXe = (XeItem) cboXe.getSelectedItem();
            TaiXeItem prevTaiXe = (TaiXeItem) cboTaiXe.getSelectedItem();
            PhuXeItem prevPhuXe = (PhuXeItem) cboPhuXe.getSelectedItem();

            // Load Routes
            ActionResult<List<TuyenDuong>> routeRes = controller.loadAllRoutes();
            if (routeRes.isSuccess() && routeRes.getData() != null) {
                ActionListener[] filterListeners = cboFilterTuyen.getActionListeners();
                for (ActionListener l : filterListeners) {
                    cboFilterTuyen.removeActionListener(l);
                }

                cboTuyenDuong.removeAllItems();
                cboFilterTuyen.removeAllItems();
                cboFilterTuyen.addItem(new TuyenFilterItem(null, "Tất cả tuyến"));

                for (TuyenDuong td : routeRes.getData()) {
                    cboTuyenDuong.addItem(td);
                    cboFilterTuyen.addItem(new TuyenFilterItem(td.getMaTuyen(), td.toString()));
                }

                if (prevRoute != null) {
                    selectRouteById(prevRoute.getMaTuyen());
                }
                if (prevFilterRoute != null && prevFilterRoute.getMaTuyen() != null) {
                    for (int i = 0; i < cboFilterTuyen.getItemCount(); i++) {
                        if (prevFilterRoute.getMaTuyen().equals(cboFilterTuyen.getItemAt(i).getMaTuyen())) {
                            cboFilterTuyen.setSelectedIndex(i);
                            break;
                        }
                    }
                }
                for (ActionListener l : filterListeners) {
                    cboFilterTuyen.addActionListener(l);
                }
            }

            // Load Vehicles
            ActionResult<List<XeDAO.XeInfo>> xeRes = controller.loadAllVehicles();
            if (xeRes.isSuccess() && xeRes.getData() != null) {
                cboXe.removeAllItems();
                for (XeDAO.XeInfo info : xeRes.getData()) {
                    cboXe.addItem(new XeItem(info));
                }
                if (prevXe != null) {
                    selectVehicleByBienSo(prevXe.getBienSoXe());
                }
            }

            // Load Drivers
            ActionResult<List<TaiXe>> txRes = controller.loadAllDrivers();
            if (txRes.isSuccess() && txRes.getData() != null) {
                cboTaiXe.removeAllItems();
                for (TaiXe tx : txRes.getData()) {
                    cboTaiXe.addItem(new TaiXeItem(tx));
                }
                if (prevTaiXe != null) {
                    selectDriverById(prevTaiXe.getTaiXe().getMaTaiXe());
                }
            }

            // Load Assistant Drivers
            ActionResult<List<PhuXe>> pxRes = controller.loadAllAssistants();
            if (pxRes.isSuccess() && pxRes.getData() != null) {
                cboPhuXe.removeAllItems();
                cboPhuXe.addItem(new PhuXeItem(null));
                for (PhuXe px : pxRes.getData()) {
                    cboPhuXe.addItem(new PhuXeItem(px));
                }
                if (prevPhuXe != null && prevPhuXe.getPhuXe() != null) {
                    selectAssistantById(prevPhuXe.getPhuXe().getMaPhuXe());
                }
            }
        } finally {
            suppressingAutoFill = false;
        }
    }

    private void loadTable() {
        TuyenFilterItem filterTuyen = (TuyenFilterItem) cboFilterTuyen.getSelectedItem();
        Integer maTuyen = filterTuyen != null ? filterTuyen.getMaTuyen() : null;
        String trangThai = (String) cboFilterTrangThai.getSelectedItem();

        LocalDate tuNgay;
        LocalDate denNgay;
        try {
            tuNgay = parseOptionalDate(txtTuNgay.getText().trim(), "Từ ngày");
            denNgay = parseOptionalDate(txtDenNgay.getText().trim(), "Đến ngày");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi định dạng ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            JOptionPane.showMessageDialog(this, "'Đến ngày' phải lớn hơn hoặc bằng 'Từ ngày'.",
                    "Lỗi lọc ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> res =
                controller.search(maTuyen, tuNgay, denNgay, trangThai, txtTimKiem.getText());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentList = res.getData();
        tableModel.setRowCount(0);
        for (ChuyenXeDAO.ChuyenXeInfo info : currentList) {
            ChuyenXe cx = info.getChuyenXe();
            tableModel.addRow(new Object[]{
                    cx.getMaChuyenXe(),
                    info.getTenTuyen(),
                    cx.getBienSoXe(),
                    info.getTenLoaiXe(),
                    info.getHoTenTaiXe(),
                    info.getHoTenPhuXe() != null ? info.getHoTenPhuXe() : "-",
                    cx.getThoiGianXuatBen() != null ? cx.getThoiGianXuatBen().format(DT_FMT) : "",
                    cx.getThoiGianDuKienDen() != null ? cx.getThoiGianDuKienDen().format(DT_FMT) : "",
                    cx.getGiaVeThucTe() != null ? MONEY_FMT.format(cx.getGiaVeThucTe()) + " đ" : "0 đ",
                    info.getGheTrong() + "/" + info.getTongGhe(),
                    cx.getTrangThai()
            });
        }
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

    private void applyRouteDefaults() {
        TuyenDuong td = (TuyenDuong) cboTuyenDuong.getSelectedItem();
        if (td == null) {
            return;
        }
        if (td.getGiaVeNiemYet() != null) {
            txtGiaVeThucTe.setText(td.getGiaVeNiemYet().stripTrailingZeros().toPlainString());
        }
        updateEstimatedArrivalFromRoute();
    }

    private void updateEstimatedArrivalFromRoute() {
        TuyenDuong td = (TuyenDuong) cboTuyenDuong.getSelectedItem();
        if (td == null || td.getThoiGianDuKien() <= 0) {
            return;
        }
        Date start = (Date) spnXuatBen.getValue();
        if (start != null) {
            LocalDateTime xb = Instant.ofEpochMilli(start.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
            LocalDateTime den = xb.plusMinutes(td.getThoiGianDuKien());
            spnDuKienDen.setValue(Date.from(den.atZone(ZoneId.systemDefault()).toInstant()));
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        suppressingAutoFill = true;
        try {
            ChuyenXe cx = currentList.get(row).getChuyenXe();
            selectedMaChuyenXe = cx.getMaChuyenXe();

            selectRouteById(cx.getMaTuyen());
            selectVehicleByBienSo(cx.getBienSoXe());
            selectDriverById(cx.getMaTaiXe());
            selectAssistantById(cx.getMaPhuXe());

            if (cx.getThoiGianXuatBen() != null) {
                spnXuatBen.setValue(Date.from(cx.getThoiGianXuatBen().atZone(ZoneId.systemDefault()).toInstant()));
            }
            if (cx.getThoiGianDuKienDen() != null) {
                spnDuKienDen.setValue(Date.from(cx.getThoiGianDuKienDen().atZone(ZoneId.systemDefault()).toInstant()));
            }
            txtGiaVeThucTe.setText(cx.getGiaVeThucTe() != null
                    ? cx.getGiaVeThucTe().stripTrailingZeros().toPlainString() : "");
            cboTrangThai.setSelectedItem(cx.getTrangThai());
        } finally {
            suppressingAutoFill = false;
        }
    }

    private void selectRouteById(int maTuyen) {
        for (int i = 0; i < cboTuyenDuong.getItemCount(); i++) {
            if (cboTuyenDuong.getItemAt(i).getMaTuyen() == maTuyen) {
                cboTuyenDuong.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectVehicleByBienSo(String bienSoXe) {
        for (int i = 0; i < cboXe.getItemCount(); i++) {
            if (cboXe.getItemAt(i).getBienSoXe().equals(bienSoXe)) {
                cboXe.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectDriverById(int maTaiXe) {
        for (int i = 0; i < cboTaiXe.getItemCount(); i++) {
            if (cboTaiXe.getItemAt(i).getTaiXe().getMaTaiXe() == maTaiXe) {
                cboTaiXe.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectAssistantById(Integer maPhuXe) {
        if (maPhuXe == null) {
            if (cboPhuXe.getItemCount() > 0) {
                cboPhuXe.setSelectedIndex(0);
            }
            return;
        }
        for (int i = 0; i < cboPhuXe.getItemCount(); i++) {
            PhuXe px = cboPhuXe.getItemAt(i).getPhuXe();
            if (px != null && px.getMaPhuXe() == maPhuXe) {
                cboPhuXe.setSelectedIndex(i);
                return;
            }
        }
    }

    private ChuyenXe buildFromForm(boolean checkActiveRules) {
        try {
            spnXuatBen.commitEdit();
            spnDuKienDen.commitEdit();
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Thời gian phải theo đúng định dạng dd/MM/yyyy HH:mm.");
        }

        TuyenDuong td = (TuyenDuong) cboTuyenDuong.getSelectedItem();
        if (td == null) {
            throw new IllegalArgumentException("Vui lòng chọn tuyến đường.");
        }
        if (checkActiveRules && "Tạm dừng".equalsIgnoreCase(td.getTrangThai())) {
            throw new IllegalArgumentException("Tuyến đường '" + td.toString() + "' đang tạm dừng hoạt động.");
        }

        XeItem xeItem = (XeItem) cboXe.getSelectedItem();
        if (xeItem == null) {
            throw new IllegalArgumentException("Vui lòng chọn xe.");
        }
        String xeStatus = xeItem.getXeInfo().getXe().getTrangThai();
        if (checkActiveRules) {
            if ("Bảo trì".equalsIgnoreCase(xeStatus)) {
                throw new IllegalArgumentException(
                        "Không thể lập lịch: Xe " + xeItem.getBienSoXe() + " đang ở trạng thái 'Bảo trì'.");
            }
            if ("Ngừng hoạt động".equalsIgnoreCase(xeStatus)) {
                throw new IllegalArgumentException(
                        "Không thể lập lịch: Xe " + xeItem.getBienSoXe() + " đã ngừng hoạt động.");
            }
        }

        TaiXeItem taiXeItem = (TaiXeItem) cboTaiXe.getSelectedItem();
        if (taiXeItem == null) {
            throw new IllegalArgumentException("Vui lòng chọn tài xế.");
        }
        TaiXe tx = taiXeItem.getTaiXe();
        if (checkActiveRules) {
            if (tx.getNgayHetHanBangLai() == null || tx.getNgayHetHanBangLai().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Không thể lập lịch: Bằng lái của tài xế " + tx.getHoTen()
                                + " đã hết hạn (" + tx.getNgayHetHanBangLai() + ").");
            }
            if ("Nghỉ việc".equalsIgnoreCase(tx.getTrangThai()) || "Tạm nghỉ".equalsIgnoreCase(tx.getTrangThai())) {
                throw new IllegalArgumentException(
                        "Không thể lập lịch: Tài xế " + tx.getHoTen()
                                + " đang ở trạng thái '" + tx.getTrangThai() + "'.");
            }
        }

        PhuXeItem phuXeItem = (PhuXeItem) cboPhuXe.getSelectedItem();
        PhuXe px = phuXeItem != null ? phuXeItem.getPhuXe() : null;
        if (checkActiveRules && px != null
                && ("Nghỉ việc".equalsIgnoreCase(px.getTrangThai()) || "Tạm nghỉ".equalsIgnoreCase(px.getTrangThai()))) {
            throw new IllegalArgumentException(
                    "Không thể lập lịch: Phụ xe " + px.getHoTen()
                            + " đang ở trạng thái '" + px.getTrangThai() + "'.");
        }

        Date xbDate = (Date) spnXuatBen.getValue();
        Date denDate = (Date) spnDuKienDen.getValue();
        LocalDateTime xb = Instant.ofEpochMilli(xbDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime den = Instant.ofEpochMilli(denDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();

        String giaStr = txtGiaVeThucTe.getText().trim().replace(",", "");
        if (giaStr.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập giá vé thực tế.");
        }
        BigDecimal giaVe;
        try {
            giaVe = new BigDecimal(giaStr);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Giá vé thực tế phải là số hợp lệ.");
        }

        ChuyenXe cx = new ChuyenXe();
        if (selectedMaChuyenXe != null) {
            cx.setMaChuyenXe(selectedMaChuyenXe);
        }
        cx.setMaTuyen(td.getMaTuyen());
        cx.setBienSoXe(xeItem.getBienSoXe());
        cx.setMaTaiXe(tx.getMaTaiXe());
        cx.setMaPhuXe(px != null ? px.getMaPhuXe() : null);
        cx.setThoiGianXuatBen(xb);
        cx.setThoiGianDuKienDen(den);
        cx.setGiaVeThucTe(giaVe);
        cx.setTrangThai((String) cboTrangThai.getSelectedItem());
        return cx;
    }

    private void handleCreate() {
        ChuyenXe cx;
        try {
            cx = buildFromForm(true);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ràng buộc nghiệp vụ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<ChuyenXe> res = controller.create(cx);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể lập lịch", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedMaChuyenXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyến xe trong bảng để cập nhật.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String trangThai = (String) cboTrangThai.getSelectedItem();
        boolean checkActiveRules = !"Đã hủy".equalsIgnoreCase(trangThai);
        ChuyenXe cx;
        try {
            cx = buildFromForm(checkActiveRules);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ràng buộc nghiệp vụ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActionResult<ChuyenXe> res = controller.update(cx);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể cập nhật", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedMaChuyenXe == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyến xe trong bảng để xóa.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa chuyến xe #" + selectedMaChuyenXe + " (cùng toàn bộ ghế chưa bán của chuyến)?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ActionResult<Void> res = controller.delete(selectedMaChuyenXe);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        suppressingAutoFill = true;
        try {
            selectedMaChuyenXe = null;
            if (cboTuyenDuong.getItemCount() > 0) {
                cboTuyenDuong.setSelectedIndex(0);
            }
            if (cboXe.getItemCount() > 0) {
                cboXe.setSelectedIndex(0);
            }
            if (cboTaiXe.getItemCount() > 0) {
                cboTaiXe.setSelectedIndex(0);
            }
            if (cboPhuXe.getItemCount() > 0) {
                cboPhuXe.setSelectedIndex(0);
            }
            spnXuatBen.setValue(new Date());
            cboTrangThai.setSelectedIndex(0);
            table.clearSelection();
        } finally {
            suppressingAutoFill = false;
        }
        applyRouteDefaults();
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
