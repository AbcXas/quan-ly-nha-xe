package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.ThongKeController;
import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.ThongKeDAO;
import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.model.TuyenDuong;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ThongKePanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");

    private static class RouteFilterItem {
        private final Integer maTuyen;
        private final String label;

        private RouteFilterItem(Integer maTuyen, String label) {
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

    private static class TripFilterItem {
        private final Integer maChuyenXe;
        private final String label;

        private TripFilterItem(Integer maChuyenXe, String label) {
            this.maChuyenXe = maChuyenXe;
            this.label = label;
        }

        public Integer getMaChuyenXe() {
            return maChuyenXe;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class RevenueBarChartPanel extends JPanel {

        private List<ThongKeDAO.ThongKeTuyen> data = new ArrayList<>();

        private RevenueBarChartPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        }

        public void setChartData(List<ThongKeDAO.ThongKeTuyen> data) {
            this.data = data != null ? data : new ArrayList<ThongKeDAO.ThongKeTuyen>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();

                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2.setColor(new Color(21, 56, 112));
                String title = "BIỂU ĐỒ DOANH THU THỰC NHẬN THEO TUYẾN";
                FontMetrics titleFm = g2.getFontMetrics();
                int titleX = Math.max(12, (width - titleFm.stringWidth(title)) / 2);
                g2.drawString(title, titleX, 26);

                if (data.isEmpty()) {
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    g2.setColor(new Color(120, 130, 145));
                    String emptyMsg = "Chưa có dữ liệu doanh thu để vẽ biểu đồ.";
                    FontMetrics emptyFm = g2.getFontMetrics();
                    g2.drawString(emptyMsg, Math.max(12, (width - emptyFm.stringWidth(emptyMsg)) / 2), height / 2);
                    return;
                }

                int leftPad = 72;
                int rightPad = 20;
                int topPad = 46;
                int bottomPad = 68;
                int plotWidth = Math.max(60, width - leftPad - rightPad);
                int plotHeight = Math.max(60, height - topPad - bottomPad);

                double maxPos = 0.0;
                double maxNeg = 0.0;
                for (ThongKeDAO.ThongKeTuyen item : data) {
                    double val = item.getDoanhThuThucNhan() != null
                            ? item.getDoanhThuThucNhan().doubleValue()
                            : 0.0;
                    if (val > maxPos) {
                        maxPos = val;
                    }
                    if (val < maxNeg) {
                        maxNeg = val;
                    }
                }
                double range = maxPos - maxNeg;
                if (range <= 0.0) {
                    maxPos = 100000.0;
                    maxNeg = 0.0;
                    range = 100000.0;
                }

                int zeroY = topPad + (int) Math.round((maxPos / range) * plotHeight);

                // Grid lines & Y-axis labels
                int gridCount = 4;
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics axisFm = g2.getFontMetrics();
                for (int i = 0; i <= gridCount; i++) {
                    double ratio = (double) i / gridCount;
                    int y = topPad + (int) Math.round(ratio * plotHeight);
                    double tickVal = maxPos - ratio * range;

                    g2.setColor(new Color(230, 236, 245));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawLine(leftPad, y, leftPad + plotWidth, y);

                    String tickLabel = formatShortMoney(tickVal);
                    g2.setColor(new Color(95, 108, 125));
                    g2.drawString(tickLabel, leftPad - axisFm.stringWidth(tickLabel) - 8, y + 4);
                }

                // Axes
                g2.setColor(new Color(145, 158, 175));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(leftPad, topPad, leftPad, topPad + plotHeight);
                g2.drawLine(leftPad, zeroY, leftPad + plotWidth, zeroY);

                // Bars
                int count = data.size();
                double slotWidth = (double) plotWidth / count;
                int barWidth = (int) Math.max(18, Math.min(54, slotWidth * 0.56));

                for (int i = 0; i < count; i++) {
                    ThongKeDAO.ThongKeTuyen item = data.get(i);
                    double val = item.getDoanhThuThucNhan() != null
                            ? item.getDoanhThuThucNhan().doubleValue()
                            : 0.0;

                    int centerX = leftPad + (int) Math.round((i + 0.5) * slotWidth);
                    int barX = centerX - barWidth / 2;
                    int valY = topPad + (int) Math.round(((maxPos - val) / range) * plotHeight);
                    int barY = Math.min(valY, zeroY);
                    int barH = Math.max(2, Math.abs(zeroY - valY));

                    if (val >= 0) {
                        g2.setColor(new Color(25, 103, 210));
                    } else {
                        g2.setColor(new Color(211, 47, 47));
                    }
                    g2.fillRoundRect(barX, barY, barWidth, barH, 6, 6);

                    // Value label
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    FontMetrics valFm = g2.getFontMetrics();
                    String valLabel = formatShortMoney(val);
                    int valTextX = centerX - valFm.stringWidth(valLabel) / 2;
                    int valTextY = val >= 0 ? Math.max(topPad - 4, barY - 5) : Math.min(topPad + plotHeight + 12, barY + barH + 12);
                    g2.setColor(new Color(35, 45, 60));
                    g2.drawString(valLabel, valTextX, valTextY);

                    // Route label below X-axis (2 lines if contains "->")
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    FontMetrics lblFm = g2.getFontMetrics();
                    String routeLabel = item.getTenTuyen() != null ? item.getTenTuyen() : ("Tuyến #" + item.getMaTuyen());
                    int maxLabelWidth = Math.max(32, (int) Math.floor(slotWidth) - 6);
                    String[] parts = routeLabel.split(" -> ");
                    if (parts.length == 2) {
                        String line1 = fitText(parts[0], lblFm, maxLabelWidth);
                        String line2 = fitText("→ " + parts[1], lblFm, maxLabelWidth);
                        g2.setColor(new Color(60, 72, 90));
                        g2.drawString(line1, centerX - lblFm.stringWidth(line1) / 2, topPad + plotHeight + 18);
                        g2.drawString(line2, centerX - lblFm.stringWidth(line2) / 2, topPad + plotHeight + 34);
                    } else {
                        String line = fitText(routeLabel, lblFm, maxLabelWidth);
                        g2.setColor(new Color(60, 72, 90));
                        g2.drawString(line, centerX - lblFm.stringWidth(line) / 2, topPad + plotHeight + 20);
                    }
                }
            } finally {
                g2.dispose();
            }
        }

        private String formatShortMoney(double value) {
            double abs = Math.abs(value);
            String sign = value < 0 ? "-" : "";
            if (abs >= 1_000_000_000.0) {
                return sign + String.format("%.1f tỷ", abs / 1_000_000_000.0);
            }
            if (abs >= 1_000_000.0) {
                return sign + String.format("%.1ftr", abs / 1_000_000.0);
            }
            if (abs >= 1_000.0) {
                return sign + String.format("%.0fk", abs / 1_000.0);
            }
            return MONEY_FMT.format(Math.round(value));
        }

        private String fitText(String text, FontMetrics fm, int maxWidth) {
            if (text == null || fm.stringWidth(text) <= maxWidth) {
                return text != null ? text : "";
            }
            String ellipsis = "...";
            int len = text.length();
            while (len > 0 && fm.stringWidth(text.substring(0, len) + ellipsis) > maxWidth) {
                len--;
            }
            return len > 0 ? text.substring(0, len) + ellipsis : ellipsis;
        }
    }

    private final ThongKeController controller;
    private boolean suppressRouteFilter;
    private ThongKeDAO.ThongKeResult currentResult;

    private JTextField txtTuNgay;
    private JTextField txtDenNgay;
    private JComboBox<RouteFilterItem> cboTuyenDuong;
    private JComboBox<TripFilterItem> cboChuyenXe;
    private JComboBox<String> cboNhanVien;
    private JButton btnThongKe;
    private JButton btnDatLai;
    private JButton btnXuatCsv;

    private JLabel lblKpiVe;
    private JLabel lblKpiThu;
    private JLabel lblKpiHoan;
    private JLabel lblKpiThucNhan;

    private DefaultTableModel tableModel;
    private JTable table;
    private RevenueBarChartPanel chartPanel;

    public ThongKePanel() {
        this.controller = new ThongKeController();
        initComponents();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel northContainer = new JPanel(new BorderLayout(0, 10));
        northContainer.setOpaque(false);

        JLabel lblTitle = new JLabel("THỐNG KÊ DOANH THU & TÌNH HÌNH BÁN VÉ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(21, 56, 112));
        northContainer.add(lblTitle, BorderLayout.NORTH);

        // Filter Card
        JPanel filterCard = new JPanel(new GridBagLayout());
        filterCard.setBackground(new Color(248, 250, 253));
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTuNgay = new JTextField(10);
        txtTuNgay.setPreferredSize(new Dimension(105, 30));
        txtTuNgay.setText(LocalDate.now().withDayOfMonth(1).format(DATE_FMT));
        txtTuNgay.setToolTipText("Từ ngày (dd/MM/yyyy)");

        txtDenNgay = new JTextField(10);
        txtDenNgay.setPreferredSize(new Dimension(105, 30));
        txtDenNgay.setText(LocalDate.now().format(DATE_FMT));
        txtDenNgay.setToolTipText("Đến ngày (dd/MM/yyyy)");

        cboTuyenDuong = new JComboBox<>();
        cboTuyenDuong.setPreferredSize(new Dimension(200, 30));

        cboChuyenXe = new JComboBox<>();
        cboChuyenXe.setPreferredSize(new Dimension(210, 30));

        cboNhanVien = new JComboBox<>();
        cboNhanVien.setPreferredSize(new Dimension(145, 30));

        btnThongKe = createButton("Thống kê", new Color(25, 103, 210), Color.WHITE);
        btnDatLai = createButton("Đặt lại", new Color(235, 240, 248), new Color(35, 45, 60));
        btnXuatCsv = createButton("Xuất báo cáo CSV", new Color(46, 125, 50), Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Từ ngày:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        filterCard.add(txtTuNgay, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Đến ngày:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        filterCard.add(txtDenNgay, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Tuyến đường:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.6;
        filterCard.add(cboTuyenDuong, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Chuyến xe:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 0.45;
        filterCard.add(cboChuyenXe, gbc);

        gbc.gridx = 4;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        filterCard.add(new JLabel("Nhân viên bán:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.35;
        filterCard.add(cboNhanVien, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnThongKe);
        btnRow.add(btnDatLai);
        btnRow.add(btnXuatCsv);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.weightx = 1.0;
        filterCard.add(btnRow, gbc);

        northContainer.add(filterCard, BorderLayout.CENTER);

        // KPI Cards Row
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiPanel.setOpaque(false);

        lblKpiVe = new JLabel("0 bán / 0 đổi / 0 hủy");
        lblKpiThu = new JLabel("0 đ");
        lblKpiHoan = new JLabel("0 đ");
        lblKpiThucNhan = new JLabel("0 đ");

        kpiPanel.add(createKpiCard("VÉ BÁN / ĐỔI / HỦY", lblKpiVe, new Color(25, 103, 210), new Color(238, 244, 255)));
        kpiPanel.add(createKpiCard("TỔNG TIỀN THU", lblKpiThu, new Color(2, 119, 189), new Color(235, 247, 252)));
        kpiPanel.add(createKpiCard("TỔNG HOÀN TRẢ", lblKpiHoan, new Color(211, 47, 47), new Color(253, 239, 239)));
        kpiPanel.add(createKpiCard("DOANH THU THỰC NHẬN", lblKpiThucNhan, new Color(46, 125, 50), new Color(236, 248, 238)));

        northContainer.add(kpiPanel, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Center Split: Detailed Table (Left) + Bar Chart (Right)
        tableModel = new DefaultTableModel(
                new Object[]{
                        "Mã CX", "Tuyến đường", "Biển số", "Xuất bến",
                        "Vé bán", "Vé đổi", "Vé hủy", "Tổng thu", "Hoàn trả", "Thực nhận"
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
                        SwingConstants.CENTER,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT,
                        SwingConstants.RIGHT
                },
                new int[]{60, 150, 85, 110, 60, 55, 55, 100, 95, 105}
        );

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));

        chartPanel = new RevenueBarChartPanel();
        chartPanel.setPreferredSize(new Dimension(380, 0));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, chartPanel);
        splitPane.setResizeWeight(0.62);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);
    }

    private void bindEvents() {
        cboTuyenDuong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressRouteFilter) {
                    loadTripsFilter();
                }
            }
        });

        btnThongKe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStatistics();
            }
        });

        txtTuNgay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStatistics();
            }
        });

        txtDenNgay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStatistics();
            }
        });

        btnDatLai.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTuNgay.setText(LocalDate.now().withDayOfMonth(1).format(DATE_FMT));
                txtDenNgay.setText(LocalDate.now().format(DATE_FMT));
                if (cboTuyenDuong.getItemCount() > 0) {
                    cboTuyenDuong.setSelectedIndex(0);
                }
                if (cboChuyenXe.getItemCount() > 0) {
                    cboChuyenXe.setSelectedIndex(0);
                }
                if (cboNhanVien.getItemCount() > 0) {
                    cboNhanVien.setSelectedIndex(0);
                }
                refreshData();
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
        loadFilterCombos();
        loadStatistics();
    }

    private void loadFilterCombos() {
        RouteFilterItem prevRoute = (RouteFilterItem) cboTuyenDuong.getSelectedItem();
        Integer prevRouteId = prevRoute != null ? prevRoute.getMaTuyen() : null;
        String prevSeller = (String) cboNhanVien.getSelectedItem();

        suppressRouteFilter = true;
        try {
            cboTuyenDuong.removeAllItems();
            cboTuyenDuong.addItem(new RouteFilterItem(null, "Tất cả tuyến"));
            ActionResult<List<TuyenDuong>> routeRes = controller.loadRoutes();
            if (routeRes.isSuccess() && routeRes.getData() != null) {
                for (TuyenDuong td : routeRes.getData()) {
                    cboTuyenDuong.addItem(new RouteFilterItem(td.getMaTuyen(), td.toString()));
                }
            }
            if (prevRouteId != null) {
                for (int i = 0; i < cboTuyenDuong.getItemCount(); i++) {
                    if (prevRouteId.equals(cboTuyenDuong.getItemAt(i).getMaTuyen())) {
                        cboTuyenDuong.setSelectedIndex(i);
                        break;
                    }
                }
            }

            cboNhanVien.removeAllItems();
            cboNhanVien.addItem("Tất cả");
            ActionResult<List<TaiKhoan>> accRes = controller.loadAccounts();
            if (accRes.isSuccess() && accRes.getData() != null) {
                for (TaiKhoan tk : accRes.getData()) {
                    cboNhanVien.addItem(tk.getTenDangNhap());
                }
            }
            if (prevSeller != null) {
                cboNhanVien.setSelectedItem(prevSeller);
            }
        } finally {
            suppressRouteFilter = false;
        }

        loadTripsFilter();
    }

    private void loadTripsFilter() {
        RouteFilterItem routeItem = (RouteFilterItem) cboTuyenDuong.getSelectedItem();
        Integer maTuyen = routeItem != null ? routeItem.getMaTuyen() : null;
        TripFilterItem prevTrip = (TripFilterItem) cboChuyenXe.getSelectedItem();
        Integer prevTripId = prevTrip != null ? prevTrip.getMaChuyenXe() : null;

        cboChuyenXe.removeAllItems();
        cboChuyenXe.addItem(new TripFilterItem(null, "Tất cả chuyến"));
        ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> res = controller.loadTrips(maTuyen);
        if (res.isSuccess() && res.getData() != null) {
            for (ChuyenXeDAO.ChuyenXeInfo info : res.getData()) {
                ChuyenXe cx = info.getChuyenXe();
                String xb = cx.getThoiGianXuatBen() != null ? cx.getThoiGianXuatBen().format(DT_FMT) : "";
                cboChuyenXe.addItem(new TripFilterItem(
                        cx.getMaChuyenXe(),
                        "#" + cx.getMaChuyenXe() + " | " + info.getTenTuyen() + " (" + xb + ")"
                ));
            }
        }
        if (prevTripId != null) {
            for (int i = 0; i < cboChuyenXe.getItemCount(); i++) {
                if (prevTripId.equals(cboChuyenXe.getItemAt(i).getMaChuyenXe())) {
                    cboChuyenXe.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void loadStatistics() {
        LocalDate tuNgay;
        LocalDate denNgay;
        try {
            tuNgay = parseOptionalDate(txtTuNgay.getText().trim(), "Từ ngày");
            denNgay = parseOptionalDate(txtDenNgay.getText().trim(), "Đến ngày");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi định dạng ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }

        RouteFilterItem routeItem = (RouteFilterItem) cboTuyenDuong.getSelectedItem();
        Integer maTuyen = routeItem != null ? routeItem.getMaTuyen() : null;

        TripFilterItem tripItem = (TripFilterItem) cboChuyenXe.getSelectedItem();
        Integer maChuyen = tripItem != null ? tripItem.getMaChuyenXe() : null;

        String tenDangNhap = (String) cboNhanVien.getSelectedItem();

        ActionResult<ThongKeDAO.ThongKeResult> res =
                controller.getStatistics(tuNgay, denNgay, maTuyen, maChuyen, tenDangNhap);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        currentResult = res.getData();
        ThongKeDAO.ThongKeTongQuan tq = currentResult.getTongQuan();

        lblKpiVe.setText(tq.getSoVeDaBan() + " bán / " + tq.getSoVeDaDoi() + " đổi / " + tq.getSoVeDaHuy() + " hủy");
        lblKpiThu.setText(formatMoney(tq.getTongThu()) + " đ");
        lblKpiHoan.setText(formatMoney(tq.getTongHoanTra()) + " đ");
        lblKpiThucNhan.setText(formatMoney(tq.getDoanhThuThucNhan()) + " đ");

        tableModel.setRowCount(0);
        for (ThongKeDAO.ThongKeChiTiet row : currentResult.getChiTietTheoChuyen()) {
            tableModel.addRow(new Object[]{
                    row.getMaChuyenXe(),
                    row.getTenTuyen(),
                    row.getBienSoXe(),
                    row.getThoiGianXuatBen() != null ? row.getThoiGianXuatBen().format(DT_FMT) : "",
                    row.getSoVeDaBan(),
                    row.getSoVeDaDoi(),
                    row.getSoVeDaHuy(),
                    formatMoney(row.getTongThu()) + " đ",
                    formatMoney(row.getTongHoanTra()) + " đ",
                    formatMoney(row.getDoanhThuThucNhan()) + " đ"
            });
        }

        chartPanel.setChartData(currentResult.getTongHopTheoTuyen());
    }

    private void handleExportCsv() {
        if (currentResult == null || currentResult.getChiTietTheoChuyen().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Không có dữ liệu thống kê để xuất báo cáo CSV.",
                    "Danh sách trống", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất báo cáo thống kê doanh thu ra CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("bao_cao_doanh_thu_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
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
            writer.write('\uFEFF');
            writer.write("MaChuyenXe,TuyenDuong,BienSoXe,ThoiGianXuatBen,SoVeDaBan,SoVeDaDoi,SoVeDaHuy,TongThu,TongHoanTra,DoanhThuThucNhan");
            writer.newLine();

            for (ThongKeDAO.ThongKeChiTiet r : currentResult.getChiTietTheoChuyen()) {
                String xb = r.getThoiGianXuatBen() != null ? r.getThoiGianXuatBen().format(DT_FMT) : "";
                String line = r.getMaChuyenXe()
                        + "," + escapeCsv(r.getTenTuyen())
                        + "," + escapeCsv(r.getBienSoXe())
                        + "," + escapeCsv(xb)
                        + "," + r.getSoVeDaBan()
                        + "," + r.getSoVeDaDoi()
                        + "," + r.getSoVeDaHuy()
                        + "," + escapeCsv(r.getTongThu().stripTrailingZeros().toPlainString())
                        + "," + escapeCsv(r.getTongHoanTra().stripTrailingZeros().toPlainString())
                        + "," + escapeCsv(r.getDoanhThuThucNhan().stripTrailingZeros().toPlainString());
                writer.write(line);
                writer.newLine();
            }

            ThongKeDAO.ThongKeTongQuan tq = currentResult.getTongQuan();
            writer.write("TONG CONG,,," + escapeCsv(txtTuNgay.getText().trim() + " -> " + txtDenNgay.getText().trim())
                    + "," + tq.getSoVeDaBan()
                    + "," + tq.getSoVeDaDoi()
                    + "," + tq.getSoVeDaHuy()
                    + "," + escapeCsv(tq.getTongThu().stripTrailingZeros().toPlainString())
                    + "," + escapeCsv(tq.getTongHoanTra().stripTrailingZeros().toPlainString())
                    + "," + escapeCsv(tq.getDoanhThuThucNhan().stripTrailingZeros().toPlainString()));
            writer.newLine();

            JOptionPane.showMessageDialog(this,
                    "Xuất báo cáo doanh thu thành công:\n" + file.getAbsolutePath(),
                    "Xuất CSV thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi ghi file CSV: " + ex.getMessage(),
                    "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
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

    private String formatMoney(BigDecimal amount) {
        return amount != null ? MONEY_FMT.format(amount) : "0";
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

    private JPanel createKpiCard(String caption, JLabel valueLabel, Color accent, Color bg) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                )
        ));

        JLabel lblCap = new JLabel(caption);
        lblCap.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCap.setForeground(new Color(90, 104, 122));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        valueLabel.setForeground(accent);

        card.add(lblCap, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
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
