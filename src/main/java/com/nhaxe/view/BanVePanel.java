package com.nhaxe.view;

import com.nhaxe.controller.ActionResult;
import com.nhaxe.controller.BanVeController;
import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.GheChuyenXeDAO;
import com.nhaxe.dao.VeXeDAO;
import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.DiemDonTra;
import com.nhaxe.model.GheChuyenXe;
import com.nhaxe.model.KhachHang;
import com.nhaxe.model.VeXe;
import com.nhaxe.util.TableStyleUtil;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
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
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class BanVePanel extends JPanel {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");
    private static final String[] PHUONG_THUC_TT = {
            "Tiền mặt", "Chuyển khoản", "Thẻ", "Ví điện tử"
    };

    private static final Color COLOR_TRONG_BG = new Color(232, 245, 233);
    private static final Color COLOR_TRONG_BORDER = new Color(76, 175, 80);
    private static final Color COLOR_TRONG_FG = new Color(27, 94, 32);

    private static final Color COLOR_GIU_BG = new Color(255, 243, 224);
    private static final Color COLOR_GIU_BORDER = new Color(251, 140, 0);
    private static final Color COLOR_GIU_FG = new Color(230, 81, 0);

    private static final Color COLOR_CHON_BG = new Color(25, 103, 210);
    private static final Color COLOR_CHON_BORDER = new Color(13, 71, 161);

    private static final Color COLOR_BAN_BG = new Color(236, 239, 244);
    private static final Color COLOR_BAN_BORDER = new Color(189, 195, 199);
    private static final Color COLOR_BAN_FG = new Color(120, 130, 140);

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
            String giaStr = cx.getGiaVeThucTe() != null ? MONEY_FMT.format(cx.getGiaVeThucTe()) + " đ" : "0 đ";
            return "#" + cx.getMaChuyenXe() + " | " + info.getTenTuyen()
                    + " | " + timeStr + " | " + cx.getBienSoXe()
                    + " | " + giaStr + " (Trống " + info.getGheTrong() + "/" + info.getTongGhe() + ")";
        }
    }

    private static class DiemComboItem {
        private final DiemDonTra diem;
        private final String emptyLabel;

        private DiemComboItem(DiemDonTra diem, String emptyLabel) {
            this.diem = diem;
            this.emptyLabel = emptyLabel;
        }

        public Integer getMaDiem() {
            return diem != null ? diem.getMaDiem() : null;
        }

        @Override
        public String toString() {
            if (diem == null) {
                return emptyLabel;
            }
            return diem.getThuTu() + ". " + diem.getTenDiem() + " [" + diem.getLoaiDiem() + "]";
        }
    }

    private final BanVeController controller;
    private JTabbedPane tabbedPane;

    // Tab 1: Bán vé tại quầy
    private boolean suppressBanCombo;
    private JComboBox<TripComboItem> cboChuyenBan;
    private JButton btnTaiLaiBan;
    private JLabel lblTripInfoBan;
    private JPanel seatMapBanContainer;

    private JLabel lblGheChonBan;
    private JLabel lblGiaVeBan;
    private JTextField txtSdtBan;
    private JButton btnTimKhachBan;
    private JTextField txtHoTenBan;
    private JTextField txtEmailBan;
    private JTextField txtDiaChiBan;
    private JComboBox<DiemComboItem> cboDiemDonBan;
    private JComboBox<DiemComboItem> cboDiemTraBan;
    private JComboBox<String> cboPhuongThucBan;
    private JButton btnXacNhanBan;
    private JButton btnNhaGheBan;
    private JButton btnLamMoiBan;

    private Long heldMaGheChuyen;
    private LocalDateTime heldExpiry;
    private String heldViTriGhe;
    private Timer holdTimer;

    // Tab 2: Đổi / Hủy vé
    private boolean suppressDoiCombo;
    private JRadioButton rdoMaVe;
    private JRadioButton rdoSoDienThoai;
    private JTextField txtTimVe;
    private JButton btnTimVe;
    private JButton btnLamMoiTimVe;
    private DefaultTableModel ticketTableModel;
    private JTable ticketTable;
    private List<VeXeDAO.VeXeInfo> searchedTickets;
    private VeXeDAO.VeXeInfo selectedTicketInfo;

    private JTextArea txtChiTietVe;
    private JTextField txtLyDo;
    private JComboBox<String> cboPhuongThucXuLy;
    private JButton btnHuyVe;

    private JComboBox<TripComboItem> cboChuyenDoi;
    private JComboBox<DiemComboItem> cboDiemDonMoi;
    private JComboBox<DiemComboItem> cboDiemTraMoi;
    private JPanel seatMapDoiContainer;
    private JLabel lblGheMoiChon;
    private JLabel lblChenhLech;
    private JButton btnDoiVe;
    private Long selectedNewMaGheChuyen;
    private String selectedNewViTriGhe;

    public BanVePanel() {
        this.controller = new BanVeController();
        this.searchedTickets = new ArrayList<>();
        initComponents();
        initHoldTimer();
        bindEvents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblHeader = new JLabel("QUẢN LÝ BÁN / ĐỔI / HỦY VÉ");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setForeground(new Color(21, 56, 112));
        add(lblHeader, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Bán vé tại quầy", createBanVeTab());
        tabbedPane.addTab("Đổi / Hủy vé", createDoiHuyVeTab());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createBanVeTab() {
        JPanel tab = new JPanel(new BorderLayout(12, 10));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        // Top Trip Selection Bar
        JPanel topCard = new JPanel(new BorderLayout(8, 4));
        topCard.setBackground(new Color(248, 250, 253));
        topCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JPanel tripSelectRow = new JPanel(new BorderLayout(8, 0));
        tripSelectRow.setOpaque(false);

        JLabel lblChuyen = new JLabel("Chọn chuyến xe:");
        lblChuyen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cboChuyenBan = new JComboBox<>();
        cboChuyenBan.setPreferredSize(new Dimension(500, 32));
        btnTaiLaiBan = createButton("Làm mới sơ đồ", new Color(25, 103, 210), Color.WHITE);

        tripSelectRow.add(lblChuyen, BorderLayout.WEST);
        tripSelectRow.add(cboChuyenBan, BorderLayout.CENTER);
        tripSelectRow.add(btnTaiLaiBan, BorderLayout.EAST);

        lblTripInfoBan = new JLabel("Vui lòng chọn chuyến xe để hiển thị sơ đồ ghế.");
        lblTripInfoBan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTripInfoBan.setForeground(new Color(70, 82, 100));

        topCard.add(tripSelectRow, BorderLayout.NORTH);
        topCard.add(lblTripInfoBan, BorderLayout.SOUTH);
        tab.add(topCard, BorderLayout.NORTH);

        // Center: Seat Map + Legend
        JPanel seatCard = new JPanel(new BorderLayout(0, 8));
        seatCard.setBackground(Color.WHITE);
        seatCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel seatHeader = new JPanel(new BorderLayout(8, 4));
        seatHeader.setOpaque(false);
        JLabel lblSeatTitle = new JLabel("SƠ ĐỒ GHẾ CHUYẾN XE (Click ghế trống để giữ chỗ 3 phút)");
        lblSeatTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSeatTitle.setForeground(new Color(21, 56, 112));

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        legendPanel.setOpaque(false);
        legendPanel.add(createLegendItem("Trống", COLOR_TRONG_BG, COLOR_TRONG_BORDER));
        legendPanel.add(createLegendItem("Đang giữ", COLOR_GIU_BG, COLOR_GIU_BORDER));
        legendPanel.add(createLegendItem("Đang chọn (Bạn giữ)", COLOR_CHON_BG, COLOR_CHON_BORDER));
        legendPanel.add(createLegendItem("Đã bán", COLOR_BAN_BG, COLOR_BAN_BORDER));

        seatHeader.add(lblSeatTitle, BorderLayout.NORTH);
        seatHeader.add(legendPanel, BorderLayout.SOUTH);
        seatCard.add(seatHeader, BorderLayout.NORTH);

        seatMapBanContainer = new JPanel(new BorderLayout());
        seatMapBanContainer.setBackground(Color.WHITE);
        JScrollPane seatScroll = new JScrollPane(seatMapBanContainer);
        seatScroll.setBorder(BorderFactory.createLineBorder(new Color(235, 240, 246), 1));
        seatScroll.getVerticalScrollBar().setUnitIncrement(14);
        seatCard.add(seatScroll, BorderLayout.CENTER);

        tab.add(seatCard, BorderLayout.CENTER);

        // East: Customer & Payment Form
        JPanel formCard = new JPanel(new BorderLayout(0, 10));
        formCard.setBackground(new Color(248, 250, 253));
        formCard.setPreferredSize(new Dimension(430, 0));
        formCard.setMinimumSize(new Dimension(410, 0));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblFormTitle = new JLabel("THÔNG TIN VÉ & HÀNH KHÁCH");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFormTitle.setForeground(new Color(21, 56, 112));
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblGheChonBan = new JLabel("Chưa chọn ghế");
        lblGheChonBan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGheChonBan.setForeground(new Color(25, 103, 210));

        lblGiaVeBan = new JLabel("0 đ");
        lblGiaVeBan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblGiaVeBan.setForeground(new Color(198, 40, 40));

        txtSdtBan = new JTextField(10);
        txtSdtBan.setPreferredSize(new Dimension(115, 30));
        btnTimKhachBan = createButton("Tìm SĐT", new Color(25, 103, 210), Color.WHITE);

        JPanel sdtPanel = new JPanel(new BorderLayout(6, 0));
        sdtPanel.setOpaque(false);
        sdtPanel.add(txtSdtBan, BorderLayout.CENTER);
        sdtPanel.add(btnTimKhachBan, BorderLayout.EAST);

        txtHoTenBan = new JTextField(14);
        txtHoTenBan.setPreferredSize(new Dimension(165, 30));

        txtEmailBan = new JTextField(14);
        txtEmailBan.setPreferredSize(new Dimension(165, 30));

        txtDiaChiBan = new JTextField(14);
        txtDiaChiBan.setPreferredSize(new Dimension(165, 30));

        DiemComboItem diemPrototype = new DiemComboItem(null, "1234567890123456");

        cboDiemDonBan = new JComboBox<>();
        cboDiemDonBan.setPrototypeDisplayValue(diemPrototype);
        cboDiemDonBan.setPreferredSize(new Dimension(165, 30));

        cboDiemTraBan = new JComboBox<>();
        cboDiemTraBan.setPrototypeDisplayValue(diemPrototype);
        cboDiemTraBan.setPreferredSize(new Dimension(165, 30));

        cboPhuongThucBan = new JComboBox<>(PHUONG_THUC_TT);
        cboPhuongThucBan.setPreferredSize(new Dimension(165, 30));

        int r = 0;
        addFormRow(fieldsPanel, gbc, r++, "Ghế đang giữ:", lblGheChonBan);
        addFormRow(fieldsPanel, gbc, r++, "Giá vé:", lblGiaVeBan);
        addFormRow(fieldsPanel, gbc, r++, "Số điện thoại (*):", sdtPanel);
        addFormRow(fieldsPanel, gbc, r++, "Họ và tên (*):", txtHoTenBan);
        addFormRow(fieldsPanel, gbc, r++, "Email:", txtEmailBan);
        addFormRow(fieldsPanel, gbc, r++, "Địa chỉ:", txtDiaChiBan);
        addFormRow(fieldsPanel, gbc, r++, "Điểm đón:", cboDiemDonBan);
        addFormRow(fieldsPanel, gbc, r++, "Điểm trả:", cboDiemTraBan);
        addFormRow(fieldsPanel, gbc, r++, "Thanh toán (*):", cboPhuongThucBan);

        gbc.gridx = 0;
        gbc.gridy = r;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        JPanel formSpacer = new JPanel();
        formSpacer.setOpaque(false);
        fieldsPanel.add(formSpacer, gbc);

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formCard.add(formScroll, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnRow.setOpaque(false);
        btnXacNhanBan = createButton("Xác nhận bán vé", new Color(46, 125, 50), Color.WHITE);
        btnNhaGheBan = createButton("Nhả ghế", new Color(237, 108, 2), Color.WHITE);
        btnLamMoiBan = createButton("Làm mới", new Color(235, 240, 248), new Color(35, 45, 60));

        btnRow.add(btnXacNhanBan);
        btnRow.add(btnNhaGheBan);
        btnRow.add(btnLamMoiBan);
        formCard.add(btnRow, BorderLayout.SOUTH);

        tab.add(formCard, BorderLayout.EAST);
        return tab;
    }

    private JPanel createDoiHuyVeTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        // Top Search Bar + Ticket Table
        JPanel upperPanel = new JPanel(new BorderLayout(0, 8));
        upperPanel.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setBackground(new Color(248, 250, 253));
        searchBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        rdoMaVe = new JRadioButton("Theo Mã vé", true);
        rdoMaVe.setOpaque(false);
        rdoSoDienThoai = new JRadioButton("Theo SĐT khách");
        rdoSoDienThoai.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rdoMaVe);
        bg.add(rdoSoDienThoai);

        txtTimVe = new JTextField(16);
        txtTimVe.setPreferredSize(new Dimension(190, 30));
        txtTimVe.setToolTipText("Nhập mã vé hoặc số điện thoại khách hàng");

        btnTimVe = createButton("Tìm vé", new Color(25, 103, 210), Color.WHITE);
        btnLamMoiTimVe = createButton("Làm mới", new Color(235, 240, 248), new Color(35, 45, 60));

        searchBar.add(new JLabel("Tra cứu:"));
        searchBar.add(rdoMaVe);
        searchBar.add(rdoSoDienThoai);
        searchBar.add(txtTimVe);
        searchBar.add(btnTimVe);
        searchBar.add(btnLamMoiTimVe);
        upperPanel.add(searchBar, BorderLayout.NORTH);

        ticketTableModel = new DefaultTableModel(
                new Object[]{
                        "Mã vé", "Hành khách", "SĐT", "Chuyến", "Tuyến đường",
                        "Xuất bến", "Ghế", "Giá vé", "Trạng thái"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ticketTable = new JTable(ticketTableModel);
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyleUtil.applyStyle(
                ticketTable,
                new int[]{
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.LEFT,
                        SwingConstants.CENTER,
                        SwingConstants.CENTER,
                        SwingConstants.RIGHT,
                        SwingConstants.CENTER
                },
                new int[]{65, 160, 110, 65, 175, 120, 65, 95, 95}
        );

        JScrollPane ticketScroll = new JScrollPane(ticketTable);
        ticketScroll.setPreferredSize(new Dimension(0, 155));
        ticketScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 240), 1));
        upperPanel.add(ticketScroll, BorderLayout.CENTER);
        tab.add(upperPanel, BorderLayout.NORTH);

        // Lower Split: Left = Ticket Details & Cancel, Right = Exchange Trip/Seat
        JPanel lowerSplit = new JPanel(new GridLayout(1, 2, 12, 0));
        lowerSplit.setOpaque(false);

        // Left Card
        JPanel leftCard = new JPanel(new BorderLayout(0, 8));
        leftCard.setBackground(new Color(248, 250, 253));
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblLeftTitle = new JLabel("CHI TIẾT VÉ & THAO TÁC HỦY VÉ");
        lblLeftTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLeftTitle.setForeground(new Color(21, 56, 112));
        leftCard.add(lblLeftTitle, BorderLayout.NORTH);

        txtChiTietVe = new JTextArea("Vui lòng tìm và chọn một vé trong bảng phía trên.");
        txtChiTietVe.setEditable(false);
        txtChiTietVe.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtChiTietVe.setLineWrap(true);
        txtChiTietVe.setWrapStyleWord(true);
        txtChiTietVe.setBackground(Color.WHITE);
        txtChiTietVe.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane detailScroll = new JScrollPane(txtChiTietVe);
        detailScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 240), 1));
        leftCard.add(detailScroll, BorderLayout.CENTER);

        JPanel actionControlPanel = new JPanel(new GridBagLayout());
        actionControlPanel.setOpaque(false);
        GridBagConstraints lgbc = new GridBagConstraints();
        lgbc.insets = new Insets(4, 4, 4, 4);
        lgbc.fill = GridBagConstraints.HORIZONTAL;

        txtLyDo = new JTextField(20);
        txtLyDo.setPreferredSize(new Dimension(220, 30));
        txtLyDo.setToolTipText("Bắt buộc nhập lý do khi đổi hoặc hủy vé");

        cboPhuongThucXuLy = new JComboBox<>(PHUONG_THUC_TT);
        cboPhuongThucXuLy.setPreferredSize(new Dimension(180, 30));

        addFormRow(actionControlPanel, lgbc, 0, "Lý do đổi / hủy (*):", txtLyDo);
        addFormRow(actionControlPanel, lgbc, 1, "PT thu/hoàn tiền (*):", cboPhuongThucXuLy);

        JPanel cancelBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        cancelBtnRow.setOpaque(false);
        btnHuyVe = createButton("Xác nhận Hủy vé", new Color(211, 47, 47), Color.WHITE);
        cancelBtnRow.add(btnHuyVe);

        lgbc.gridx = 0;
        lgbc.gridy = 2;
        lgbc.gridwidth = 2;
        actionControlPanel.add(cancelBtnRow, lgbc);

        leftCard.add(actionControlPanel, BorderLayout.SOUTH);
        lowerSplit.add(leftCard);

        // Right Card: Exchange to new trip/seat
        JPanel rightCard = new JPanel(new BorderLayout(0, 8));
        rightCard.setBackground(new Color(248, 250, 253));
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblRightTitle = new JLabel("ĐỔI VÉ: CHỌN CHUYẾN & GHẾ MỚI");
        lblRightTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRightTitle.setForeground(new Color(21, 56, 112));

        JPanel rightTop = new JPanel(new GridBagLayout());
        rightTop.setOpaque(false);
        GridBagConstraints rgbc = new GridBagConstraints();
        rgbc.insets = new Insets(3, 4, 3, 4);
        rgbc.fill = GridBagConstraints.HORIZONTAL;

        cboChuyenDoi = new JComboBox<>();
        cboChuyenDoi.setPreferredSize(new Dimension(260, 28));
        cboDiemDonMoi = new JComboBox<>();
        cboDiemDonMoi.setPreferredSize(new Dimension(150, 28));
        cboDiemTraMoi = new JComboBox<>();
        cboDiemTraMoi.setPreferredSize(new Dimension(150, 28));

        rgbc.gridx = 0;
        rgbc.gridy = 0;
        rgbc.gridwidth = 4;
        rightTop.add(lblRightTitle, rgbc);

        rgbc.gridy = 1;
        rgbc.gridwidth = 1;
        rgbc.weightx = 0;
        rightTop.add(new JLabel("Chuyến mới:"), rgbc);

        rgbc.gridx = 1;
        rgbc.gridwidth = 3;
        rgbc.weightx = 1.0;
        rightTop.add(cboChuyenDoi, rgbc);

        rgbc.gridy = 2;
        rgbc.gridwidth = 1;
        rgbc.gridx = 0;
        rgbc.weightx = 0;
        rightTop.add(new JLabel("Đón mới:"), rgbc);

        rgbc.gridx = 1;
        rgbc.weightx = 0.5;
        rightTop.add(cboDiemDonMoi, rgbc);

        rgbc.gridx = 2;
        rgbc.weightx = 0;
        rightTop.add(new JLabel("Trả mới:"), rgbc);

        rgbc.gridx = 3;
        rgbc.weightx = 0.5;
        rightTop.add(cboDiemTraMoi, rgbc);

        rightCard.add(rightTop, BorderLayout.NORTH);

        seatMapDoiContainer = new JPanel(new BorderLayout());
        seatMapDoiContainer.setBackground(Color.WHITE);
        JScrollPane doiSeatScroll = new JScrollPane(seatMapDoiContainer);
        doiSeatScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 240), 1));
        doiSeatScroll.getVerticalScrollBar().setUnitIncrement(14);
        rightCard.add(doiSeatScroll, BorderLayout.CENTER);

        JPanel rightBottom = new JPanel(new BorderLayout(0, 6));
        rightBottom.setOpaque(false);

        lblGheMoiChon = new JLabel("Ghế mới: Chưa chọn");
        lblGheMoiChon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblGheMoiChon.setForeground(new Color(25, 103, 210));

        lblChenhLech = new JLabel("Chênh lệch giá vé: --");
        lblChenhLech.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblChenhLech.setForeground(new Color(55, 65, 81));

        JPanel summaryBox = new JPanel(new GridLayout(2, 1, 0, 2));
        summaryBox.setOpaque(false);
        summaryBox.add(lblGheMoiChon);
        summaryBox.add(lblChenhLech);

        btnDoiVe = createButton("Xác nhận Đổi vé", new Color(25, 103, 210), Color.WHITE);

        rightBottom.add(summaryBox, BorderLayout.CENTER);
        rightBottom.add(btnDoiVe, BorderLayout.EAST);
        rightCard.add(rightBottom, BorderLayout.SOUTH);

        lowerSplit.add(rightCard);
        tab.add(lowerSplit, BorderLayout.CENTER);
        return tab;
    }

    private void initHoldTimer() {
        holdTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (heldMaGheChuyen == null || heldExpiry == null) {
                    holdTimer.stop();
                    return;
                }
                LocalDateTime now = LocalDateTime.now();
                if (!now.isBefore(heldExpiry)) {
                    holdTimer.stop();
                    heldMaGheChuyen = null;
                    heldExpiry = null;
                    heldViTriGhe = null;
                    lblGheChonBan.setText("Chưa chọn ghế");
                    loadSeatMapOnlyBan();
                    JOptionPane.showMessageDialog(BanVePanel.this,
                            "Hết thời gian giữ ghế (3 phút). Ghế đã được tự động giải phóng về 'TRONG'.",
                            "Hết hạn giữ ghế", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long secondsLeft = Duration.between(now, heldExpiry).getSeconds();
                long mm = secondsLeft / 60;
                long ss = secondsLeft % 60;
                lblGheChonBan.setText("Ghế " + heldViTriGhe
                        + " (Giữ còn " + String.format("%02d:%02d", mm, ss) + ")");
            }
        });
    }

    private void bindEvents() {
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (tabbedPane.getSelectedIndex() == 0) {
                    refreshBanVeTab();
                } else {
                    releaseCurrentHoldIfAny();
                    refreshDoiVeTrips();
                }
            }
        });

        // Tab 1 events
        cboChuyenBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressBanCombo) {
                    releaseCurrentHoldIfAny();
                    loadSeatMapAndPointsBan();
                }
            }
        });

        btnTaiLaiBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshBanVeTab();
            }
        });

        btnTimKhachBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleFindCustomerByPhone();
            }
        });

        txtSdtBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleFindCustomerByPhone();
            }
        });

        btnXacNhanBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleBanVe();
            }
        });

        btnNhaGheBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                releaseCurrentHoldIfAny();
                loadSeatMapOnlyBan();
            }
        });

        btnLamMoiBan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                releaseCurrentHoldIfAny();
                clearBanForm();
                loadSeatMapOnlyBan();
            }
        });

        // Tab 2 events
        btnTimVe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchTickets();
            }
        });

        txtTimVe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchTickets();
            }
        });

        btnLamMoiTimVe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimVe.setText("");
                txtLyDo.setText("");
                searchedTickets.clear();
                ticketTableModel.setRowCount(0);
                selectedTicketInfo = null;
                selectedNewMaGheChuyen = null;
                selectedNewViTriGhe = null;
                txtChiTietVe.setText("Vui lòng tìm và chọn một vé trong bảng phía trên.");
                refreshDoiVeTrips();
                updatePriceDifferenceLabel();
            }
        });

        ticketTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillSelectedTicketDetails();
                }
            }
        });

        cboChuyenDoi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!suppressDoiCombo) {
                    selectedNewMaGheChuyen = null;
                    selectedNewViTriGhe = null;
                    lblGheMoiChon.setText("Ghế mới: Chưa chọn");
                    loadDoiVeSeatMapAndPoints();
                    updatePriceDifferenceLabel();
                }
            }
        });

        btnHuyVe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleHuyVe();
            }
        });

        btnDoiVe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDoiVe();
            }
        });
    }

    public void refreshData() {
        if (tabbedPane.getSelectedIndex() == 0) {
            refreshBanVeTab();
        } else {
            refreshDoiVeTrips();
        }
    }

    public void selectTripForBooking(int maChuyenXe) {
        tabbedPane.setSelectedIndex(0);
        releaseCurrentHoldIfAny();
        loadSellableTripsIntoCombo(cboChuyenBan, true, maChuyenXe);
        loadSeatMapAndPointsBan();
    }

    public void releaseCurrentHoldIfAny() {
        if (holdTimer != null && holdTimer.isRunning()) {
            holdTimer.stop();
        }
        if (heldMaGheChuyen != null) {
            controller.releaseHeldSeat(heldMaGheChuyen, heldExpiry);
            heldMaGheChuyen = null;
            heldExpiry = null;
            heldViTriGhe = null;
        }
        if (lblGheChonBan != null) {
            lblGheChonBan.setText("Chưa chọn ghế");
        }
    }

    private void refreshBanVeTab() {
        Integer currentTripId = getSelectedTripId(cboChuyenBan);
        loadSellableTripsIntoCombo(cboChuyenBan, true, currentTripId);
        loadSeatMapAndPointsBan();
    }

    private void refreshDoiVeTrips() {
        Integer currentTripId = getSelectedTripId(cboChuyenDoi);
        loadSellableTripsIntoCombo(cboChuyenDoi, false, currentTripId);
        loadDoiVeSeatMapAndPoints();
        updatePriceDifferenceLabel();
    }

    private void loadSellableTripsIntoCombo(JComboBox<TripComboItem> combo, boolean isBanTab, Integer preferredTripId) {
        ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> res = controller.loadSellableTrips();
        if (!res.isSuccess() || res.getData() == null) {
            return;
        }
        if (isBanTab) {
            suppressBanCombo = true;
        } else {
            suppressDoiCombo = true;
        }
        try {
            combo.removeAllItems();
            int selectIdx = -1;
            List<ChuyenXeDAO.ChuyenXeInfo> trips = res.getData();
            for (int i = 0; i < trips.size(); i++) {
                ChuyenXeDAO.ChuyenXeInfo info = trips.get(i);
                combo.addItem(new TripComboItem(info));
                if (preferredTripId != null && info.getChuyenXe().getMaChuyenXe() == preferredTripId) {
                    selectIdx = i;
                }
            }
            if (selectIdx >= 0) {
                combo.setSelectedIndex(selectIdx);
            } else if (combo.getItemCount() > 0) {
                combo.setSelectedIndex(0);
            }
        } finally {
            if (isBanTab) {
                suppressBanCombo = false;
            } else {
                suppressDoiCombo = false;
            }
        }
    }

    private Integer getSelectedTripId(JComboBox<TripComboItem> combo) {
        TripComboItem item = (TripComboItem) combo.getSelectedItem();
        return item != null ? item.getMaChuyenXe() : null;
    }

    private void loadSeatMapAndPointsBan() {
        TripComboItem item = (TripComboItem) cboChuyenBan.getSelectedItem();
        if (item == null) {
            lblTripInfoBan.setText("Hiện chưa có chuyến xe nào ở trạng thái 'Chờ xuất bến'.");
            lblGiaVeBan.setText("0 đ");
            seatMapBanContainer.removeAll();
            seatMapBanContainer.add(new JLabel("Không có dữ liệu chuyến xe.", SwingConstants.CENTER), BorderLayout.CENTER);
            seatMapBanContainer.revalidate();
            seatMapBanContainer.repaint();
            cboDiemDonBan.removeAllItems();
            cboDiemTraBan.removeAllItems();
            return;
        }

        ChuyenXeDAO.ChuyenXeInfo info = item.getInfo();
        ChuyenXe cx = info.getChuyenXe();
        String xbStr = cx.getThoiGianXuatBen() != null ? cx.getThoiGianXuatBen().format(DT_FMT) : "";
        String denStr = cx.getThoiGianDuKienDen() != null ? cx.getThoiGianDuKienDen().format(DT_FMT) : "";
        String giaStr = cx.getGiaVeThucTe() != null ? MONEY_FMT.format(cx.getGiaVeThucTe()) + " đ" : "0 đ";

        lblTripInfoBan.setText("Tuyến: " + info.getTenTuyen()
                + "  |  Xe: " + cx.getBienSoXe() + " (" + info.getTenLoaiXe() + ")"
                + "  |  Xuất bến: " + xbStr + "  |  Dự kiến đến: " + denStr);
        lblGiaVeBan.setText(giaStr);

        loadDiemCombosForRoute(cx.getMaTuyen(), cboDiemDonBan, cboDiemTraBan, null, null);
        loadSeatMapOnlyBan();
    }

    private void loadSeatMapOnlyBan() {
        TripComboItem item = (TripComboItem) cboChuyenBan.getSelectedItem();
        if (item == null) {
            return;
        }
        ActionResult<List<GheChuyenXeDAO.GheChuyenXeInfo>> res = controller.loadSeatMap(item.getMaChuyenXe());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi tải sơ đồ ghế", JOptionPane.ERROR_MESSAGE);
            return;
        }
        renderSeatMap(seatMapBanContainer, res.getData(), true);
    }

    private void loadDoiVeSeatMapAndPoints() {
        TripComboItem item = (TripComboItem) cboChuyenDoi.getSelectedItem();
        if (item == null) {
            seatMapDoiContainer.removeAll();
            seatMapDoiContainer.add(new JLabel("Không có chuyến xe khả dụng.", SwingConstants.CENTER), BorderLayout.CENTER);
            seatMapDoiContainer.revalidate();
            seatMapDoiContainer.repaint();
            cboDiemDonMoi.removeAllItems();
            cboDiemTraMoi.removeAllItems();
            return;
        }

        ChuyenXe cx = item.getInfo().getChuyenXe();
        Integer preferredDon = null;
        Integer preferredTra = null;
        if (selectedTicketInfo != null && selectedTicketInfo.getMaTuyen() == cx.getMaTuyen()) {
            preferredDon = selectedTicketInfo.getVeXe().getMaDiemDon();
            preferredTra = selectedTicketInfo.getVeXe().getMaDiemTra();
        }
        loadDiemCombosForRoute(cx.getMaTuyen(), cboDiemDonMoi, cboDiemTraMoi, preferredDon, preferredTra);

        ActionResult<List<GheChuyenXeDAO.GheChuyenXeInfo>> res = controller.loadSeatMap(cx.getMaChuyenXe());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Lỗi tải sơ đồ ghế", JOptionPane.ERROR_MESSAGE);
            return;
        }
        renderSeatMap(seatMapDoiContainer, res.getData(), false);
    }

    private void renderSeatMap(JPanel container, List<GheChuyenXeDAO.GheChuyenXeInfo> seats, final boolean isBanTab) {
        container.removeAll();
        if (seats == null || seats.isEmpty()) {
            container.add(new JLabel("Chuyến xe chưa có sơ đồ ghế.", SwingConstants.CENTER), BorderLayout.CENTER);
            container.revalidate();
            container.repaint();
            return;
        }

        Map<Integer, List<GheChuyenXeDAO.GheChuyenXeInfo>> byFloor = new TreeMap<>();
        for (GheChuyenXeDAO.GheChuyenXeInfo s : seats) {
            int tang = s.getTang();
            List<GheChuyenXeDAO.GheChuyenXeInfo> floorList = byFloor.get(tang);
            if (floorList == null) {
                floorList = new ArrayList<>();
                byFloor.put(tang, floorList);
            }
            floorList.add(s);
        }

        JPanel floorsWrapper = new JPanel(new GridLayout(1, byFloor.size(), 12, 0));
        floorsWrapper.setBackground(Color.WHITE);
        floorsWrapper.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        for (Map.Entry<Integer, List<GheChuyenXeDAO.GheChuyenXeInfo>> entry : byFloor.entrySet()) {
            int tang = entry.getKey();
            String floorTitle = byFloor.size() > 1
                    ? (tang == 1 ? "Tầng 1 (Dưới)" : "Tầng " + tang + (tang == 2 ? " (Trên)" : ""))
                    : "Sơ đồ ghế";

            JPanel floorCard = new JPanel(new BorderLayout(0, 6));
            floorCard.setBackground(new Color(250, 252, 255));
            floorCard.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(new Color(215, 224, 236), 1),
                    floorTitle
            ));

            JPanel gridPanel = new JPanel(new GridBagLayout());
            gridPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 4, 4, 4);

            for (final GheChuyenXeDAO.GheChuyenXeInfo info : entry.getValue()) {
                GheChuyenXe gc = info.getGheChuyenXe();
                final long maGheChuyen = gc.getMaGheChuyen();
                String status = gc.getTrangThaiGhe();

                JButton btnSeat = new JButton(info.getViTriGhe());
                btnSeat.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btnSeat.setFocusPainted(false);
                btnSeat.setPreferredSize(isBanTab ? new Dimension(66, 40) : new Dimension(56, 32));

                boolean isMySelection = isBanTab
                        ? (heldMaGheChuyen != null && heldMaGheChuyen.longValue() == maGheChuyen)
                        : (selectedNewMaGheChuyen != null && selectedNewMaGheChuyen.longValue() == maGheChuyen);

                if (!info.isTrangThaiSuDung()) {
                    btnSeat.setBackground(COLOR_BAN_BG);
                    btnSeat.setForeground(COLOR_BAN_FG);
                    btnSeat.setBorder(BorderFactory.createLineBorder(COLOR_BAN_BORDER, 1));
                    btnSeat.setEnabled(false);
                    btnSeat.setToolTipText("Ghế " + info.getViTriGhe() + " - Ngừng sử dụng");
                } else if (isMySelection) {
                    btnSeat.setBackground(COLOR_CHON_BG);
                    btnSeat.setForeground(Color.WHITE);
                    btnSeat.setBorder(BorderFactory.createLineBorder(COLOR_CHON_BORDER, 2));
                    btnSeat.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    btnSeat.setToolTipText("Ghế " + info.getViTriGhe() + " - Đang chọn");
                } else if ("TRONG".equals(status)) {
                    btnSeat.setBackground(COLOR_TRONG_BG);
                    btnSeat.setForeground(COLOR_TRONG_FG);
                    btnSeat.setBorder(BorderFactory.createLineBorder(COLOR_TRONG_BORDER, 1));
                    btnSeat.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    btnSeat.setToolTipText("Ghế " + info.getViTriGhe() + " - Trống (Click để chọn)");
                } else if ("DANG_GIU".equals(status)) {
                    btnSeat.setBackground(COLOR_GIU_BG);
                    btnSeat.setForeground(COLOR_GIU_FG);
                    btnSeat.setBorder(BorderFactory.createLineBorder(COLOR_GIU_BORDER, 1));
                    String expStr = gc.getThoiDiemHetHanGiu() != null
                            ? gc.getThoiDiemHetHanGiu().format(TIME_FMT) : "";
                    btnSeat.setToolTipText("Ghế " + info.getViTriGhe() + " - Đang giữ đến " + expStr);
                } else {
                    btnSeat.setBackground(COLOR_BAN_BG);
                    btnSeat.setForeground(COLOR_BAN_FG);
                    btnSeat.setBorder(BorderFactory.createLineBorder(COLOR_BAN_BORDER, 1));
                    btnSeat.setEnabled(false);
                    btnSeat.setToolTipText("Ghế " + info.getViTriGhe() + " - Đã bán");
                }

                btnSeat.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (isBanTab) {
                            handleBanSeatClick(info);
                        } else {
                            handleDoiSeatClick(info);
                        }
                    }
                });

                gbc.gridx = Math.max(0, info.getDay() - 1);
                gbc.gridy = Math.max(0, info.getHang() - 1);
                gridPanel.add(btnSeat, gbc);
            }

            floorCard.add(gridPanel, BorderLayout.NORTH);
            floorsWrapper.add(floorCard);
        }

        container.add(floorsWrapper, BorderLayout.NORTH);
        container.revalidate();
        container.repaint();
    }

    private void handleBanSeatClick(GheChuyenXeDAO.GheChuyenXeInfo info) {
        GheChuyenXe gc = info.getGheChuyenXe();
        long clickedId = gc.getMaGheChuyen();

        if (heldMaGheChuyen != null && heldMaGheChuyen.longValue() == clickedId) {
            releaseCurrentHoldIfAny();
            loadSeatMapOnlyBan();
            return;
        }

        if (!"TRONG".equals(gc.getTrangThaiGhe())) {
            String expStr = gc.getThoiDiemHetHanGiu() != null
                    ? gc.getThoiDiemHetHanGiu().format(TIME_FMT) : "";
            JOptionPane.showMessageDialog(this,
                    "Ghế " + info.getViTriGhe() + " đang được giữ bởi quầy khác (hết hạn lúc " + expStr + ").",
                    "Ghế đang được giữ", JOptionPane.WARNING_MESSAGE);
            loadSeatMapOnlyBan();
            return;
        }

        releaseCurrentHoldIfAny();
        ActionResult<GheChuyenXe> holdRes = controller.holdSeat(clickedId);
        if (!holdRes.isSuccess() || holdRes.getData() == null) {
            JOptionPane.showMessageDialog(this, holdRes.getMessage(), "Không thể giữ ghế", JOptionPane.WARNING_MESSAGE);
            loadSeatMapOnlyBan();
            return;
        }

        GheChuyenXe heldSeat = holdRes.getData();
        heldMaGheChuyen = heldSeat.getMaGheChuyen();
        heldExpiry = heldSeat.getThoiDiemHetHanGiu();
        heldViTriGhe = info.getViTriGhe();
        lblGheChonBan.setText("Ghế " + heldViTriGhe + " (Giữ còn 03:00)");
        holdTimer.restart();
        loadSeatMapOnlyBan();
    }

    private void handleDoiSeatClick(GheChuyenXeDAO.GheChuyenXeInfo info) {
        GheChuyenXe gc = info.getGheChuyenXe();
        if (!"TRONG".equals(gc.getTrangThaiGhe())) {
            JOptionPane.showMessageDialog(this,
                    "Ghế " + info.getViTriGhe() + " hiện không ở trạng thái 'TRONG'. Vui lòng chọn ghế màu xanh lá.",
                    "Không thể chọn ghế", JOptionPane.WARNING_MESSAGE);
            loadDoiVeSeatMapAndPoints();
            return;
        }
        selectedNewMaGheChuyen = gc.getMaGheChuyen();
        selectedNewViTriGhe = info.getViTriGhe();
        lblGheMoiChon.setText("Ghế mới: " + selectedNewViTriGhe);
        loadDoiVeSeatMapAndPoints();
        updatePriceDifferenceLabel();
    }

    private void loadDiemCombosForRoute(int maTuyen,
                                        JComboBox<DiemComboItem> cboDon,
                                        JComboBox<DiemComboItem> cboTra,
                                        Integer preferredDonId,
                                        Integer preferredTraId) {
        cboDon.removeAllItems();
        cboDon.addItem(new DiemComboItem(null, "-- Tại bến / Không chọn --"));
        ActionResult<List<DiemDonTra>> donRes = controller.loadDiemDon(maTuyen);
        if (donRes.isSuccess() && donRes.getData() != null) {
            for (DiemDonTra d : donRes.getData()) {
                cboDon.addItem(new DiemComboItem(d, ""));
            }
        }
        selectDiemById(cboDon, preferredDonId);

        cboTra.removeAllItems();
        cboTra.addItem(new DiemComboItem(null, "-- Tại bến / Không chọn --"));
        ActionResult<List<DiemDonTra>> traRes = controller.loadDiemTra(maTuyen);
        if (traRes.isSuccess() && traRes.getData() != null) {
            for (DiemDonTra d : traRes.getData()) {
                cboTra.addItem(new DiemComboItem(d, ""));
            }
        }
        selectDiemById(cboTra, preferredTraId);
    }

    private void selectDiemById(JComboBox<DiemComboItem> combo, Integer maDiem) {
        if (maDiem == null) {
            if (combo.getItemCount() > 0) {
                combo.setSelectedIndex(0);
            }
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            Integer id = combo.getItemAt(i).getMaDiem();
            if (id != null && id.equals(maDiem)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void handleFindCustomerByPhone() {
        String sdt = txtSdtBan.getText().trim();
        ActionResult<KhachHang> res = controller.findCustomerByPhone(sdt);
        if (res.isSuccess() && res.getData() != null) {
            KhachHang kh = res.getData();
            txtHoTenBan.setText(kh.getHoTen() != null ? kh.getHoTen() : "");
            txtEmailBan.setText(kh.getEmail() != null ? kh.getEmail() : "");
            txtDiaChiBan.setText(kh.getDiaChi() != null ? kh.getDiaChi() : "");
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Tra cứu khách hàng", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleBanVe() {
        if (heldMaGheChuyen == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng click chọn một ghế trống trên sơ đồ trước khi xác nhận bán vé.",
                    "Chưa chọn ghế", JOptionPane.WARNING_MESSAGE);
            return;
        }

        KhachHang kh = new KhachHang(
                txtHoTenBan.getText().trim(),
                txtSdtBan.getText().trim(),
                txtEmailBan.getText().trim(),
                txtDiaChiBan.getText().trim()
        );
        DiemComboItem donItem = (DiemComboItem) cboDiemDonBan.getSelectedItem();
        DiemComboItem traItem = (DiemComboItem) cboDiemTraBan.getSelectedItem();
        Integer maDiemDon = donItem != null ? donItem.getMaDiem() : null;
        Integer maDiemTra = traItem != null ? traItem.getMaDiem() : null;
        String phuongThuc = (String) cboPhuongThucBan.getSelectedItem();

        ActionResult<VeXeDAO.VeXeInfo> res = controller.banVe(
                heldMaGheChuyen, heldExpiry, kh, maDiemDon, maDiemTra, phuongThuc);
        if (res.isSuccess() && res.getData() != null) {
            if (holdTimer != null && holdTimer.isRunning()) {
                holdTimer.stop();
            }
            heldMaGheChuyen = null;
            heldExpiry = null;
            heldViTriGhe = null;
            lblGheChonBan.setText("Chưa chọn ghế");

            showReceiptDialog("BIÊN NHẬN XUẤT VÉ THÀNH CÔNG", res.getData(), null);
            clearBanForm();
            refreshBanVeTab();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể bán vé", JOptionPane.WARNING_MESSAGE);
            loadSeatMapOnlyBan();
        }
    }

    private void handleSearchTickets() {
        boolean byMaVe = rdoMaVe.isSelected();
        ActionResult<List<VeXeDAO.VeXeInfo>> res = controller.searchTickets(txtTimVe.getText(), byMaVe);
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        searchedTickets = res.getData();
        ticketTableModel.setRowCount(0);
        for (VeXeDAO.VeXeInfo info : searchedTickets) {
            VeXe vx = info.getVeXe();
            ticketTableModel.addRow(new Object[]{
                    vx.getMaVe(),
                    info.getHoTenKhachHang(),
                    info.getSoDienThoai(),
                    info.getMaChuyenXe(),
                    info.getTenTuyen(),
                    info.getThoiGianXuatBen() != null ? info.getThoiGianXuatBen().format(DT_FMT) : "",
                    info.getViTriGhe(),
                    vx.getGiaVe() != null ? MONEY_FMT.format(vx.getGiaVe()) + " đ" : "0 đ",
                    vx.getTrangThaiVe()
            });
        }

        if (searchedTickets.isEmpty()) {
            selectedTicketInfo = null;
            txtChiTietVe.setText("Không tìm thấy vé phù hợp.");
            updatePriceDifferenceLabel();
            JOptionPane.showMessageDialog(this, "Không tìm thấy vé phù hợp.", "Kết quả tìm kiếm",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            ticketTable.setRowSelectionInterval(0, 0);
        }
    }

    private void fillSelectedTicketDetails() {
        int row = ticketTable.getSelectedRow();
        if (row < 0 || row >= searchedTickets.size()) {
            selectedTicketInfo = null;
            txtChiTietVe.setText("Vui lòng tìm và chọn một vé trong bảng phía trên.");
            updatePriceDifferenceLabel();
            return;
        }

        selectedTicketInfo = searchedTickets.get(row);
        VeXe vx = selectedTicketInfo.getVeXe();

        boolean isSold = "Đã bán".equals(vx.getTrangThaiVe());
        boolean beforeTwoHours = selectedTicketInfo.getThoiGianXuatBen() != null
                && !LocalDateTime.now().isAfter(selectedTicketInfo.getThoiGianXuatBen().minusHours(2));
        String eligibility;
        if (!isSold) {
            eligibility = "KHÔNG HỢP LỆ (Vé đã ở trạng thái '" + vx.getTrangThaiVe() + "')";
        } else if (!beforeTwoHours) {
            eligibility = "KHÔNG ĐỦ ĐIỀU KIỆN (Còn dưới 2 tiếng trước giờ xuất bến)";
        } else {
            eligibility = "ĐỦ ĐIỀU KIỆN ĐỔI / HỦY VÉ (Trước xuất bến >= 2 tiếng)";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Mã vé: #").append(vx.getMaVe())
                .append("  |  Trạng thái: ").append(vx.getTrangThaiVe()).append("\n");
        sb.append("Hành khách: ").append(selectedTicketInfo.getHoTenKhachHang())
                .append("  |  SĐT: ").append(selectedTicketInfo.getSoDienThoai()).append("\n");
        sb.append("Chuyến #").append(selectedTicketInfo.getMaChuyenXe())
                .append(": ").append(selectedTicketInfo.getTenTuyen())
                .append("  |  Xe: ").append(selectedTicketInfo.getBienSoXe()).append("\n");
        sb.append("Xuất bến: ").append(selectedTicketInfo.getThoiGianXuatBen() != null
                ? selectedTicketInfo.getThoiGianXuatBen().format(DT_FMT) : "")
                .append("  |  Ghế: ").append(selectedTicketInfo.getViTriGhe()).append("\n");
        sb.append("Điểm đón: ").append(selectedTicketInfo.getTenDiemDon() != null
                ? selectedTicketInfo.getTenDiemDon() : "Tại bến").append("\n");
        sb.append("Điểm trả: ").append(selectedTicketInfo.getTenDiemTra() != null
                ? selectedTicketInfo.getTenDiemTra() : "Tại bến").append("\n");
        sb.append("Giá vé: ").append(MONEY_FMT.format(vx.getGiaVe())).append(" đ")
                .append("  |  PTTT: ").append(selectedTicketInfo.getPhuongThucThanhToan() != null
                ? selectedTicketInfo.getPhuongThucThanhToan() : "N/A").append("\n");
        sb.append("Điều kiện đổi/hủy: ").append(eligibility);

        txtChiTietVe.setText(sb.toString());
        txtChiTietVe.setCaretPosition(0);
        TripComboItem newTripItem = (TripComboItem) cboChuyenDoi.getSelectedItem();
        if (newTripItem != null && newTripItem.getInfo().getChuyenXe().getMaTuyen() == selectedTicketInfo.getMaTuyen()) {
            selectDiemById(cboDiemDonMoi, vx.getMaDiemDon());
            selectDiemById(cboDiemTraMoi, vx.getMaDiemTra());
        }
        updatePriceDifferenceLabel();
    }

    private void updatePriceDifferenceLabel() {
        if (selectedTicketInfo == null) {
            lblChenhLech.setText("Chênh lệch giá vé: --");
            lblChenhLech.setForeground(new Color(55, 65, 81));
            return;
        }
        TripComboItem newTripItem = (TripComboItem) cboChuyenDoi.getSelectedItem();
        if (newTripItem == null) {
            lblChenhLech.setText("Chênh lệch giá vé: Chưa có chuyến mới");
            lblChenhLech.setForeground(new Color(55, 65, 81));
            return;
        }
        BigDecimal oldPrice = selectedTicketInfo.getVeXe().getGiaVe();
        BigDecimal newPrice = newTripItem.getInfo().getChuyenXe().getGiaVeThucTe();
        BigDecimal diff = newPrice.subtract(oldPrice);
        int cmp = diff.compareTo(BigDecimal.ZERO);
        if (cmp > 0) {
            lblChenhLech.setText("Giá cũ: " + MONEY_FMT.format(oldPrice) + " đ | Mới: "
                    + MONEY_FMT.format(newPrice) + " đ -> Thu thêm: +" + MONEY_FMT.format(diff) + " đ");
            lblChenhLech.setForeground(new Color(198, 40, 40));
        } else if (cmp < 0) {
            lblChenhLech.setText("Giá cũ: " + MONEY_FMT.format(oldPrice) + " đ | Mới: "
                    + MONEY_FMT.format(newPrice) + " đ -> Hoàn lại: " + MONEY_FMT.format(diff.abs()) + " đ");
            lblChenhLech.setForeground(new Color(46, 125, 50));
        } else {
            lblChenhLech.setText("Giá cũ: " + MONEY_FMT.format(oldPrice) + " đ | Mới: "
                    + MONEY_FMT.format(newPrice) + " đ -> Không chênh lệch (0 đ)");
            lblChenhLech.setForeground(new Color(25, 103, 210));
        }
    }

    private void handleHuyVe() {
        if (selectedTicketInfo == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn vé cần hủy trong bảng.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        VeXe vx = selectedTicketInfo.getVeXe();
        String lyDo = txtLyDo.getText().trim();
        if (lyDo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập lý do hủy vé.",
                    "Thiếu lý do", JOptionPane.WARNING_MESSAGE);
            txtLyDo.requestFocusInWindow();
            return;
        }
        String phuongThuc = (String) cboPhuongThucXuLy.getSelectedItem();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận HỦY vé #" + vx.getMaVe()
                        + " (Ghế " + selectedTicketInfo.getViTriGhe()
                        + ", Chuyến #" + selectedTicketInfo.getMaChuyenXe() + ")?\n"
                        + "Số tiền hoàn lại: " + MONEY_FMT.format(vx.getGiaVe()) + " đ (" + phuongThuc + ").",
                "Xác nhận hủy vé", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ActionResult<VeXeDAO.VeXeInfo> res = controller.huyVe(vx.getMaVe(), lyDo, phuongThuc);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Hủy vé thành công", JOptionPane.INFORMATION_MESSAGE);
            txtLyDo.setText("");
            handleSearchTickets();
            refreshDoiVeTrips();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể hủy vé", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDoiVe() {
        if (selectedTicketInfo == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn vé cần đổi trong bảng.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedNewMaGheChuyen == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng click chọn một ghế trống mới ở sơ đồ bên phải.",
                    "Chưa chọn ghế mới", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String lyDo = txtLyDo.getText().trim();
        if (lyDo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập lý do đổi vé.",
                    "Thiếu lý do", JOptionPane.WARNING_MESSAGE);
            txtLyDo.requestFocusInWindow();
            return;
        }

        VeXe oldVe = selectedTicketInfo.getVeXe();
        TripComboItem newTripItem = (TripComboItem) cboChuyenDoi.getSelectedItem();
        if (newTripItem == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyến xe mới.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal diff = newTripItem.getInfo().getChuyenXe().getGiaVeThucTe().subtract(oldVe.getGiaVe());
        String phuongThuc = (String) cboPhuongThucXuLy.getSelectedItem();
        String diffText;
        if (diff.compareTo(BigDecimal.ZERO) > 0) {
            diffText = "Thu thêm khách: " + MONEY_FMT.format(diff) + " đ (" + phuongThuc + ")";
        } else if (diff.compareTo(BigDecimal.ZERO) < 0) {
            diffText = "Hoàn lại khách: " + MONEY_FMT.format(diff.abs()) + " đ (" + phuongThuc + ")";
        } else {
            diffText = "Không chênh lệch (0 đ)";
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận ĐỔI vé #" + oldVe.getMaVe()
                        + " (Chuyến #" + selectedTicketInfo.getMaChuyenXe() + " - Ghế " + selectedTicketInfo.getViTriGhe() + ")\n"
                        + "Sang Chuyến #" + newTripItem.getMaChuyenXe() + " - Ghế " + selectedNewViTriGhe + "\n"
                        + diffText + "?",
                "Xác nhận đổi vé", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        DiemComboItem donMoiItem = (DiemComboItem) cboDiemDonMoi.getSelectedItem();
        DiemComboItem traMoiItem = (DiemComboItem) cboDiemTraMoi.getSelectedItem();
        Integer newMaDiemDon = donMoiItem != null ? donMoiItem.getMaDiem() : null;
        Integer newMaDiemTra = traMoiItem != null ? traMoiItem.getMaDiem() : null;

        ActionResult<VeXeDAO.VeXeInfo> res = controller.doiVe(
                oldVe.getMaVe(),
                selectedNewMaGheChuyen,
                newMaDiemDon,
                newMaDiemTra,
                phuongThuc,
                lyDo
        );
        if (res.isSuccess() && res.getData() != null) {
            selectedNewMaGheChuyen = null;
            selectedNewViTriGhe = null;
            lblGheMoiChon.setText("Ghế mới: Chưa chọn");
            txtLyDo.setText("");

            String extraNote = "Đổi từ vé cũ #" + oldVe.getMaVe() + " | " + diffText;
            showReceiptDialog("ĐỔI VÉ THÀNH CÔNG - THÔNG TIN VÉ MỚI", res.getData(), extraNote);
            handleSearchTickets();
            refreshDoiVeTrips();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Không thể đổi vé", JOptionPane.WARNING_MESSAGE);
            loadDoiVeSeatMapAndPoints();
        }
    }

    private void showReceiptDialog(String title, VeXeDAO.VeXeInfo info, String extraNote) {
        VeXe vx = info.getVeXe();
        StringBuilder sb = new StringBuilder();
        sb.append("===========================================\n");
        sb.append("          BIÊN NHẬN / THÔNG TIN VÉ XE      \n");
        sb.append("===========================================\n");
        sb.append("Mã vé           : #").append(vx.getMaVe()).append("\n");
        sb.append("Trạng thái vé   : ").append(vx.getTrangThaiVe()).append("\n");
        sb.append("Chuyến xe       : #").append(info.getMaChuyenXe()).append(" - ").append(info.getTenTuyen()).append("\n");
        sb.append("Biển số xe      : ").append(info.getBienSoXe()).append("\n");
        sb.append("Xuất bến        : ").append(info.getThoiGianXuatBen() != null
                ? info.getThoiGianXuatBen().format(DT_FMT) : "").append("\n");
        sb.append("Dự kiến đến     : ").append(info.getThoiGianDuKienDen() != null
                ? info.getThoiGianDuKienDen().format(DT_FMT) : "").append("\n");
        sb.append("Vị trí ghế      : ").append(info.getViTriGhe())
                .append(" (Tầng ").append(info.getTang())
                .append(", Hàng ").append(info.getHang())
                .append(", Dãy ").append(info.getDay()).append(")\n");
        sb.append("-------------------------------------------\n");
        sb.append("Hành khách      : ").append(info.getHoTenKhachHang()).append("\n");
        sb.append("Số điện thoại   : ").append(info.getSoDienThoai()).append("\n");
        sb.append("Điểm đón        : ").append(info.getTenDiemDon() != null ? info.getTenDiemDon() : "Tại bến").append("\n");
        sb.append("Điểm trả        : ").append(info.getTenDiemTra() != null ? info.getTenDiemTra() : "Tại bến").append("\n");
        sb.append("-------------------------------------------\n");
        sb.append("Giá vé          : ").append(MONEY_FMT.format(vx.getGiaVe())).append(" đ\n");
        sb.append("Phương thức TT  : ").append(info.getPhuongThucThanhToan() != null
                ? info.getPhuongThucThanhToan() : "Tiền mặt").append("\n");
        sb.append("Nhân viên xuất  : ").append(vx.getTenDangNhap()).append("\n");
        sb.append("Thời điểm xuất  : ").append(vx.getThoiDiemDat() != null
                ? vx.getThoiDiemDat().format(DT_FMT) : "").append("\n");
        if (extraNote != null && !extraNote.trim().isEmpty()) {
            sb.append("Ghi chú         : ").append(extraNote).append("\n");
        }
        sb.append("===========================================");

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBackground(new Color(248, 250, 253));
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(470, 360));
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearBanForm() {
        txtSdtBan.setText("");
        txtHoTenBan.setText("");
        txtEmailBan.setText("");
        txtDiaChiBan.setText("");
        if (cboDiemDonBan.getItemCount() > 0) {
            cboDiemDonBan.setSelectedIndex(0);
        }
        if (cboDiemTraBan.getItemCount() > 0) {
            cboDiemTraBan.setSelectedIndex(0);
        }
        cboPhuongThucBan.setSelectedIndex(0);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private JPanel createLegendItem(String text, Color bg, Color border) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        item.setOpaque(false);
        JPanel swatch = new JPanel();
        swatch.setPreferredSize(new Dimension(16, 16));
        swatch.setBackground(bg);
        swatch.setBorder(BorderFactory.createLineBorder(border, 1));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.add(swatch);
        item.add(lbl);
        return item;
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
