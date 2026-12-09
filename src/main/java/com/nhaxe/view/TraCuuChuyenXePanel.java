package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.TraCuuChuyenXeController;
import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.TuyenDuong;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TraCuuChuyenXePanel extends JPanel {

    public interface TripSelectionListener {
        void onBookTripRequested(int maChuyenXe);
    }

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");
    private static final String[] TRANG_THAI_FILTER = {
            "Tất cả", "Chờ xuất bến", "Đang chạy", "Hoàn thành", "Đã hủy"
    };

    private final TraCuuChuyenXeController controller;
    private final TripSelectionListener tripSelectionListener;
    private List<ChuyenXeDAO.ChuyenXeInfo> currentList;

    private JTextField txtMaChuyen;
    private JComboBox<String> cboDiemDi;
    private JComboBox<String> cboDiemDen;
    private JTextField txtNgayKhoiHanh;
    private JComboBox<String> cboTrangThai;
    private JButton btnTimKiem;
    private JButton btnTaiLai;

    private JLabel lblSelectedInfo;
    private JButton btnChuyenBanVe;

    private DefaultTableModel tableModel;
    private JTable table;

    public TraCuuChuyenXePanel() {
        this(null);
    }

    public TraCuuChuyenXePanel(TripSelectionListener tripSelectionListener) {
        this.controller = new TraCuuChuyenXeController();
        this.tripSelectionListener = tripSelectionListener;
        this.currentList = new ArrayList<>();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Top Title + Filter Card
        JPanel northContainer = new JPanel(new BorderLayout(0, 10));
        northContainer.setOpaque(false);

        JLabel lblTitle = new JLabel("TRA CỨU CHUYẾN XE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        northContainer.add(lblTitle, BorderLayout.NORTH);

        JPanel filterCard = new JPanel(new BorderLayout(0, 8));
        filterCard.setBackground(new Color(248, 250, 253));
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaChuyen = new JTextField(8);
        txtMaChuyen.setPreferredSize(new Dimension(110, 30));
        txtMaChuyen.setToolTipText("Nhập mã chuyến xe (VD: 1)");

        cboDiemDi = new JComboBox<>();
        cboDiemDi.setEditable(true);
        cboDiemDi.setPreferredSize(new Dimension(180, 30));

        cboDiemDen = new JComboBox<>();
        cboDiemDen.setEditable(true);
        cboDiemDen.setPreferredSize(new Dimension(180, 30));

        txtNgayKhoiHanh = new JTextField(10);
        txtNgayKhoiHanh.setPreferredSize(new Dimension(125, 30));
        txtNgayKhoiHanh.setToolTipText("Định dạng dd/MM/yyyy (để trống nếu xem mọi ngày)");

        cboTrangThai = new JComboBox<>(TRANG_THAI_FILTER);
        cboTrangThai.setPreferredSize(new Dimension(145, 30));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Mã chuyến:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.2;
        fieldsPanel.add(txtMaChuyen, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Điểm đi:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.4;
        fieldsPanel.add(cboDiemDi, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Điểm đến:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.4;
        fieldsPanel.add(cboDiemDen, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Ngày khởi hành (dd/MM/yyyy):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.2;
        fieldsPanel.add(txtNgayKhoiHanh, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Trạng thái:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.4;
        fieldsPanel.add(cboTrangThai, gbc);

        JPanel filterBtnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBtnGroup.setOpaque(false);
        btnTimKiem = createButton("Tìm kiếm", new Color(25, 103, 210), Color.WHITE);
        btnTaiLai = createButton("Tải lại", new Color(235, 240, 248), new Color(35, 45, 60));
        filterBtnGroup.add(btnTimKiem);
        filterBtnGroup.add(btnTaiLai);

        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        fieldsPanel.add(filterBtnGroup, gbc);

        filterCard.add(fieldsPanel, BorderLayout.CENTER);
        northContainer.add(filterCard, BorderLayout.CENTER);
        add(northContainer, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new Object[]{
                        "Mã chuyến", "Tuyến đường", "Biển số xe", "Loại xe",
                        "Xuất bến", "Dự kiến đến", "Giá vé", "Ghế trống", "Trạng thái"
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
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER
                },
                new int[]{80, 185, 100, 130, 125, 125, 100, 90, 110}
        );

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel bottomBar = new JPanel(new BorderLayout(10, 0));
        bottomBar.setBackground(new Color(248, 250, 253));
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        lblSelectedInfo = new JLabel("Chọn một chuyến xe trong bảng để xem chi tiết hoặc chuyển sang bán vé.");
        lblSelectedInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSelectedInfo.setForeground(new Color(65, 78, 96));

        btnChuyenBanVe = createButton("Bán vé cho chuyến đang chọn", new Color(46, 125, 50), Color.WHITE);
        btnChuyenBanVe.setEnabled(false);

        bottomBar.add(lblSelectedInfo, BorderLayout.CENTER);
        bottomBar.add(btnChuyenBanVe, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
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
                txtMaChuyen.setText("");
                cboDiemDi.setSelectedItem("");
                cboDiemDen.setSelectedItem("");
                txtNgayKhoiHanh.setText("");
                cboTrangThai.setSelectedIndex(0);
                refreshData();
            }
        });

        txtMaChuyen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        txtNgayKhoiHanh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        cboTrangThai.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateSelectedInfo();
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    handleNavigateToBook();
                }
            }
        });

        btnChuyenBanVe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleNavigateToBook();
            }
        });
    }

    public void refreshData() {
        loadRouteSuggestions();
        loadTable();
    }

    private void loadRouteSuggestions() {
        String prevDi = getComboText(cboDiemDi);
        String prevDen = getComboText(cboDiemDen);

        ActionResult<List<TuyenDuong>> res = controller.loadAllRoutes();
        if (!res.isSuccess() || res.getData() == null) {
            return;
        }

        Set<String> diemDiSet = new LinkedHashSet<>();
        Set<String> diemDenSet = new LinkedHashSet<>();
        for (TuyenDuong td : res.getData()) {
            if (td.getDiemDi() != null && !td.getDiemDi().trim().isEmpty()) {
                diemDiSet.add(td.getDiemDi().trim());
            }
            if (td.getDiemDen() != null && !td.getDiemDen().trim().isEmpty()) {
                diemDenSet.add(td.getDiemDen().trim());
            }
        }

        cboDiemDi.removeAllItems();
        cboDiemDi.addItem("");
        for (String s : diemDiSet) {
            cboDiemDi.addItem(s);
        }
        cboDiemDi.setSelectedItem(prevDi);

        cboDiemDen.removeAllItems();
        cboDiemDen.addItem("");
        for (String s : diemDenSet) {
            cboDiemDen.addItem(s);
        }
        cboDiemDen.setSelectedItem(prevDen);
    }

    private void loadTable() {
        LocalDate ngay = null;
        String dateText = txtNgayKhoiHanh.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                ngay = LocalDate.parse(dateText, DATE_FMT);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ngày khởi hành phải theo định dạng dd/MM/yyyy.",
                        "Lỗi định dạng ngày", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String maChuyen = txtMaChuyen.getText().trim();
        String diemDi = getComboText(cboDiemDi);
        String diemDen = getComboText(cboDiemDen);
        String trangThai = (String) cboTrangThai.getSelectedItem();

        ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> res =
                controller.search(maChuyen, diemDi, diemDen, ngay, trangThai);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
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
                    cx.getThoiGianXuatBen() != null ? cx.getThoiGianXuatBen().format(DT_FMT) : "",
                    cx.getThoiGianDuKienDen() != null ? cx.getThoiGianDuKienDen().format(DT_FMT) : "",
                    cx.getGiaVeThucTe() != null ? MONEY_FMT.format(cx.getGiaVeThucTe()) + " đ" : "0 đ",
                    info.getGheTrong() + "/" + info.getTongGhe(),
                    cx.getTrangThai()
            });
        }
        updateSelectedInfo();
    }

    private void updateSelectedInfo() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            lblSelectedInfo.setText("Chọn một chuyến xe trong bảng để xem chi tiết hoặc chuyển sang bán vé.");
            btnChuyenBanVe.setEnabled(false);
            return;
        }

        ChuyenXeDAO.ChuyenXeInfo info = currentList.get(row);
        ChuyenXe cx = info.getChuyenXe();
        String timeStr = cx.getThoiGianXuatBen() != null ? cx.getThoiGianXuatBen().format(DT_FMT) : "";
        String priceStr = cx.getGiaVeThucTe() != null ? MONEY_FMT.format(cx.getGiaVeThucTe()) + " đ" : "0 đ";
        lblSelectedInfo.setText("Chuyến #" + cx.getMaChuyenXe()
                + " | " + info.getTenTuyen()
                + " | Xuất bến: " + timeStr
                + " | Giá: " + priceStr
                + " | Ghế trống: " + info.getGheTrong() + "/" + info.getTongGhe()
                + " | Trạng thái: " + cx.getTrangThai());
        btnChuyenBanVe.setEnabled(true);
    }

    private void handleNavigateToBook() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một chuyến xe trong bảng.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ChuyenXeDAO.ChuyenXeInfo info = currentList.get(row);
        ChuyenXe cx = info.getChuyenXe();
        if (!"Chờ xuất bến".equalsIgnoreCase(cx.getTrangThai())) {
            JOptionPane.showMessageDialog(this,
                    "Chỉ có thể bán vé cho chuyến xe ở trạng thái 'Chờ xuất bến' (Chuyến #"
                            + cx.getMaChuyenXe() + " đang '" + cx.getTrangThai() + "').",
                    "Không thể bán vé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (info.getGheTrong() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Chuyến xe #" + cx.getMaChuyenXe() + " hiện đã hết ghế trống.",
                    "Hết chỗ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tripSelectionListener != null) {
            tripSelectionListener.onBookTripRequested(cx.getMaChuyenXe());
        }
    }

    private String getComboText(JComboBox<String> combo) {
        Object item = combo.getEditor().getItem();
        if (item == null) {
            item = combo.getSelectedItem();
        }
        return item != null ? item.toString().trim() : "";
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 18, 32));
        return btn;
    }
}
