package com.nhaxe.view;

import com.nhaxe.controller.LoginController;
import com.nhaxe.model.NhanVien;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.util.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;
import java.util.Set;

public class MainFrame extends JFrame {

    private static final String CARD_TRANG_CHU = "TRANG_CHU";
    private static final String CARD_BAN_VE = "BAN_VE";
    private static final String CARD_CHUYEN_XE = "CHUYEN_XE";
    private static final String CARD_KHACH_HANG = "KHACH_HANG";
    private static final String CARD_TUYEN_DUONG = "TUYEN_DUONG";
    private static final String CARD_XE = "XE";
    private static final String CARD_TAI_XE = "TAI_XE";
    private static final String CARD_LAP_LICH = "LAP_LICH";
    private static final String CARD_TAI_KHOAN = "TAI_KHOAN";
    private static final String CARD_THONG_KE = "THONG_KE";
    private static final String CARD_NHAT_KY = "NHAT_KY";

    private final LoginController loginController;
    private final Set<String> adminOnlyCards;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel lblUserInfo;
    private JLabel lblAdminSection;

    private JButton btnTrangChu;
    private JButton btnBanVe;
    private JButton btnChuyenXe;
    private JButton btnKhachHang;
    private JButton btnTuyenDuong;
    private JButton btnXe;
    private JButton btnTaiXe;
    private JButton btnLapLich;
    private JButton btnTaiKhoan;
    private JButton btnThongKe;
    private JButton btnNhatKy;
    private JButton btnDangXuat;

    private BanVePanel banVePanel;
    private TraCuuChuyenXePanel traCuuChuyenXePanel;
    private KhachHangPanel khachHangPanel;

    private TuyenDuongPanel tuyenDuongPanel;
    private DiemDonTraPanel diemDonTraPanel;
    private XePanel xePanel;
    private LoaiXePanel loaiXePanel;
    private TaiXePanel taiXePanel;
    private PhuXePanel phuXePanel;
    private ChuyenXePanel chuyenXePanel;
    private NhanVienTaiKhoanPanel nhanVienTaiKhoanPanel;
    private ThongKePanel thongKePanel;
    private NhatKyHeThongPanel nhatKyHeThongPanel;

    private JTabbedPane tabTuyenDuong;
    private JTabbedPane tabXe;
    private JTabbedPane tabTaiXe;

    public MainFrame() {
        this.loginController = new LoginController();
        this.adminOnlyCards = new HashSet<>();
        adminOnlyCards.add(CARD_TUYEN_DUONG);
        adminOnlyCards.add(CARD_XE);
        adminOnlyCards.add(CARD_TAI_XE);
        adminOnlyCards.add(CARD_LAP_LICH);
        adminOnlyCards.add(CARD_TAI_KHOAN);
        adminOnlyCards.add(CARD_THONG_KE);
        adminOnlyCards.add(CARD_NHAT_KY);

        initComponents();
        applyRolePermissions();
        bindEvents();
    }

    private void initComponents() {
        setTitle("Hệ thống Quản lý Nhà xe");
        setSize(1200, 740);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout());

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(21, 56, 112));
        headerPanel.setPreferredSize(new Dimension(0, 58));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel lblAppTitle = new JLabel("QUẢN LÝ NHÀ XE - BÁN VÉ & ĐIỀU HÀNH");
        lblAppTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblAppTitle.setForeground(Color.WHITE);
        headerPanel.add(lblAppTitle, BorderLayout.WEST);

        JPanel userPanel = new JPanel();
        userPanel.setOpaque(false);
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.X_AXIS));

        lblUserInfo = new JLabel();
        lblUserInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUserInfo.setForeground(new Color(225, 236, 255));
        updateUserHeaderLabel();

        btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDangXuat.setBackground(new Color(211, 47, 47));
        btnDangXuat.setForeground(Color.WHITE);
        btnDangXuat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDangXuat.setFocusPainted(false);

        userPanel.add(lblUserInfo);
        userPanel.add(Box.createHorizontalStrut(14));
        userPanel.add(btnDangXuat);
        headerPanel.add(userPanel, BorderLayout.EAST);

        mainContainer.add(headerPanel, BorderLayout.NORTH);

        // Left Sidebar
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(242, 245, 250));
        sidebarPanel.setPreferredSize(new Dimension(250, 0));
        sidebarPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(215, 222, 232)),
                BorderFactory.createEmptyBorder(14, 12, 14, 12)
        ));

        JLabel lblStaffSection = createSectionLabel("NGHIỆP VỤ CHUNG");
        sidebarPanel.add(lblStaffSection);
        sidebarPanel.add(Box.createVerticalStrut(6));

        btnTrangChu = createNavButton("Trang chủ");
        btnBanVe = createNavButton("Bán / Đổi / Hủy vé");
        btnChuyenXe = createNavButton("Tra cứu chuyến xe");
        btnKhachHang = createNavButton("Khách hàng");

        sidebarPanel.add(btnTrangChu);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnBanVe);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnChuyenXe);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnKhachHang);

        sidebarPanel.add(Box.createVerticalStrut(16));
        lblAdminSection = createSectionLabel("QUẢN TRỊ HỆ THỐNG (ADMIN)");
        sidebarPanel.add(lblAdminSection);
        sidebarPanel.add(Box.createVerticalStrut(6));

        btnTuyenDuong = createNavButton("Tuyến đường & Điểm đón/trả");
        btnXe = createNavButton("Xe & Loại xe");
        btnTaiXe = createNavButton("Tài xế & Phụ xe");
        btnLapLich = createNavButton("Lập lịch chuyến xe");
        btnTaiKhoan = createNavButton("Nhân viên & Tài khoản");
        btnThongKe = createNavButton("Thống kê doanh thu");
        btnNhatKy = createNavButton("Nhật ký hệ thống");

        sidebarPanel.add(btnTuyenDuong);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnXe);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnTaiXe);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnLapLich);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnTaiKhoan);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnThongKe);
        sidebarPanel.add(Box.createVerticalStrut(6));
        sidebarPanel.add(btnNhatKy);
        sidebarPanel.add(Box.createVerticalGlue());

        mainContainer.add(sidebarPanel, BorderLayout.WEST);

        // Center Content Area (CardLayout)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        banVePanel = new BanVePanel();
        traCuuChuyenXePanel = new TraCuuChuyenXePanel(new TraCuuChuyenXePanel.TripSelectionListener() {
            @Override
            public void onBookTripRequested(int maChuyenXe) {
                banVePanel.selectTripForBooking(maChuyenXe);
                cardLayout.show(contentPanel, CARD_BAN_VE);
            }
        });
        khachHangPanel = new KhachHangPanel();

        contentPanel.add(createHomePanel(), CARD_TRANG_CHU);
        contentPanel.add(banVePanel, CARD_BAN_VE);
        contentPanel.add(traCuuChuyenXePanel, CARD_CHUYEN_XE);
        contentPanel.add(khachHangPanel, CARD_KHACH_HANG);

        if (SessionManager.isAdmin()) {
            contentPanel.add(createTuyenDuongTabbedPane(), CARD_TUYEN_DUONG);
            contentPanel.add(createXeTabbedPane(), CARD_XE);
            contentPanel.add(createTaiXeTabbedPane(), CARD_TAI_XE);
            chuyenXePanel = new ChuyenXePanel();
            contentPanel.add(chuyenXePanel, CARD_LAP_LICH);
            nhanVienTaiKhoanPanel = new NhanVienTaiKhoanPanel();
            contentPanel.add(nhanVienTaiKhoanPanel, CARD_TAI_KHOAN);
            thongKePanel = new ThongKePanel();
            contentPanel.add(thongKePanel, CARD_THONG_KE);
            nhatKyHeThongPanel = new NhatKyHeThongPanel();
            contentPanel.add(nhatKyHeThongPanel, CARD_NHAT_KY);
        } else {
            contentPanel.add(createModulePlaceholder("Quản lý Tuyến đường & Điểm đón/trả",
                    "Chức năng dành riêng cho ADMIN."), CARD_TUYEN_DUONG);
            contentPanel.add(createModulePlaceholder("Quản lý Xe & Loại xe",
                    "Chức năng dành riêng cho ADMIN."), CARD_XE);
            contentPanel.add(createModulePlaceholder("Quản lý Tài xế & Phụ xe",
                    "Chức năng dành riêng cho ADMIN."), CARD_TAI_XE);
            contentPanel.add(createModulePlaceholder("Lập lịch chuyến xe",
                    "Chức năng dành riêng cho ADMIN: kiểm tra trùng lịch, bằng lái, sinh ghế tự động."), CARD_LAP_LICH);
            contentPanel.add(createModulePlaceholder("Quản lý Nhân viên & Tài khoản",
                    "Chức năng dành riêng cho ADMIN: cấp tài khoản, mở khóa tài khoản."), CARD_TAI_KHOAN);
            contentPanel.add(createModulePlaceholder("Thống kê Doanh thu",
                    "Chức năng dành riêng cho ADMIN: báo cáo doanh thu thu tiền / hoàn tiền."), CARD_THONG_KE);
            contentPanel.add(createModulePlaceholder("Nhật ký Hệ thống",
                    "Chức năng dành riêng cho ADMIN: theo dõi lịch sử thao tác hệ thống."), CARD_NHAT_KY);
        }

        mainContainer.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainContainer);
    }

    private void updateUserHeaderLabel() {
        TaiKhoan user = SessionManager.getCurrentUser();
        NhanVien nv = SessionManager.getCurrentNhanVien();
        if (user == null) {
            lblUserInfo.setText("Chưa đăng nhập");
            return;
        }
        String displayName = (nv != null && nv.getHoTen() != null)
                ? nv.getHoTen() + " (" + user.getTenDangNhap() + ")"
                : user.getTenDangNhap();
        lblUserInfo.setText("Xin chào: " + displayName + "  |  Vai trò: " + user.getVaiTro());
    }

    private void applyRolePermissions() {
        boolean isAdmin = SessionManager.isAdmin();

        // Quyền STAFF bị ẩn các chức năng quản trị danh mục, tài khoản và thống kê doanh thu
        lblAdminSection.setVisible(isAdmin);
        btnTuyenDuong.setVisible(isAdmin);
        btnXe.setVisible(isAdmin);
        btnTaiXe.setVisible(isAdmin);
        btnLapLich.setVisible(isAdmin);
        btnTaiKhoan.setVisible(isAdmin);
        btnThongKe.setVisible(isAdmin);
        btnNhatKy.setVisible(isAdmin);
    }

    private void bindEvents() {
        bindNavAction(btnTrangChu, CARD_TRANG_CHU);
        bindNavAction(btnBanVe, CARD_BAN_VE);
        bindNavAction(btnChuyenXe, CARD_CHUYEN_XE);
        bindNavAction(btnKhachHang, CARD_KHACH_HANG);
        bindNavAction(btnTuyenDuong, CARD_TUYEN_DUONG);
        bindNavAction(btnXe, CARD_XE);
        bindNavAction(btnTaiXe, CARD_TAI_XE);
        bindNavAction(btnLapLich, CARD_LAP_LICH);
        bindNavAction(btnTaiKhoan, CARD_TAI_KHOAN);
        bindNavAction(btnThongKe, CARD_THONG_KE);
        bindNavAction(btnNhatKy, CARD_NHAT_KY);

        btnDangXuat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });
    }

    private void bindNavAction(JButton button, final String cardName) {
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(cardName);
            }
        });
    }

    private JTabbedPane createTuyenDuongTabbedPane() {
        tabTuyenDuong = new JTabbedPane();
        tabTuyenDuong.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tuyenDuongPanel = new TuyenDuongPanel();
        diemDonTraPanel = new DiemDonTraPanel();
        tabTuyenDuong.addTab("Tuyến đường", tuyenDuongPanel);
        tabTuyenDuong.addTab("Điểm đón / trả", diemDonTraPanel);
        tabTuyenDuong.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int idx = tabTuyenDuong.getSelectedIndex();
                if (idx == 0 && tuyenDuongPanel != null) {
                    tuyenDuongPanel.refreshData();
                } else if (idx == 1 && diemDonTraPanel != null) {
                    diemDonTraPanel.refreshData();
                }
            }
        });
        return tabTuyenDuong;
    }

    private JTabbedPane createXeTabbedPane() {
        tabXe = new JTabbedPane();
        tabXe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        xePanel = new XePanel();
        loaiXePanel = new LoaiXePanel();
        tabXe.addTab("Xe", xePanel);
        tabXe.addTab("Loại xe", loaiXePanel);
        tabXe.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int idx = tabXe.getSelectedIndex();
                if (idx == 0 && xePanel != null) {
                    xePanel.refreshData();
                } else if (idx == 1 && loaiXePanel != null) {
                    loaiXePanel.refreshData();
                }
            }
        });
        return tabXe;
    }

    private JTabbedPane createTaiXeTabbedPane() {
        tabTaiXe = new JTabbedPane();
        tabTaiXe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        taiXePanel = new TaiXePanel();
        phuXePanel = new PhuXePanel();
        tabTaiXe.addTab("Tài xế", taiXePanel);
        tabTaiXe.addTab("Phụ xe", phuXePanel);
        tabTaiXe.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int idx = tabTaiXe.getSelectedIndex();
                if (idx == 0 && taiXePanel != null) {
                    taiXePanel.refreshData();
                } else if (idx == 1 && phuXePanel != null) {
                    phuXePanel.refreshData();
                }
            }
        });
        return tabTaiXe;
    }

    private void showCard(String cardName) {
        if (adminOnlyCards.contains(cardName) && !SessionManager.isAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bạn không có quyền truy cập chức năng quản trị này.",
                    "Từ chối truy cập",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (banVePanel != null && !CARD_BAN_VE.equals(cardName)) {
            banVePanel.releaseCurrentHoldIfAny();
        }
        if (CARD_BAN_VE.equals(cardName) && banVePanel != null) {
            banVePanel.refreshData();
        } else if (CARD_CHUYEN_XE.equals(cardName) && traCuuChuyenXePanel != null) {
            traCuuChuyenXePanel.refreshData();
        } else if (CARD_KHACH_HANG.equals(cardName) && khachHangPanel != null) {
            khachHangPanel.refreshData();
        } else if (CARD_TUYEN_DUONG.equals(cardName) && tabTuyenDuong != null) {
            if (tabTuyenDuong.getSelectedIndex() == 0 && tuyenDuongPanel != null) {
                tuyenDuongPanel.refreshData();
            } else if (diemDonTraPanel != null) {
                diemDonTraPanel.refreshData();
            }
        } else if (CARD_XE.equals(cardName) && tabXe != null) {
            if (tabXe.getSelectedIndex() == 0 && xePanel != null) {
                xePanel.refreshData();
            } else if (loaiXePanel != null) {
                loaiXePanel.refreshData();
            }
        } else if (CARD_TAI_XE.equals(cardName) && tabTaiXe != null) {
            if (tabTaiXe.getSelectedIndex() == 0 && taiXePanel != null) {
                taiXePanel.refreshData();
            } else if (phuXePanel != null) {
                phuXePanel.refreshData();
            }
        } else if (CARD_LAP_LICH.equals(cardName) && chuyenXePanel != null) {
            chuyenXePanel.refreshData();
        } else if (CARD_TAI_KHOAN.equals(cardName) && nhanVienTaiKhoanPanel != null) {
            nhanVienTaiKhoanPanel.refreshData();
        } else if (CARD_THONG_KE.equals(cardName) && thongKePanel != null) {
            thongKePanel.refreshData();
        } else if (CARD_NHAT_KY.equals(cardName) && nhatKyHeThongPanel != null) {
            nhatKyHeThongPanel.refreshData();
        }
        cardLayout.show(contentPanel, cardName);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (banVePanel != null) {
                banVePanel.releaseCurrentHoldIfAny();
            }
            loginController.logout();
            dispose();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        }
    }

    private void handleWindowClose() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có muốn thoát ứng dụng?",
                "Xác nhận thoát",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (banVePanel != null) {
                banVePanel.releaseCurrentHoldIfAny();
            }
            loginController.logout();
            System.exit(0);
        }
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(105, 118, 138));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        return label;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(226, 38));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        return btn;
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        TaiKhoan user = SessionManager.getCurrentUser();
        String roleText = (user != null) ? user.getVaiTro() : "N/A";
        String permissionDesc = SessionManager.isAdmin()
                ? "Toàn quyền quản trị danh mục, lập lịch, bán vé, quản lý tài khoản và thống kê doanh thu."
                : "Quyền nhân viên bán vé: tra cứu chuyến xe, bán/đổi/hủy vé và quản lý thông tin khách hàng.";

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(new Color(248, 250, 253));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                BorderFactory.createEmptyBorder(28, 36, 28, 36)
        ));

        JLabel lblWelcome = new JLabel("Chào mừng đến với Hệ thống Quản lý Nhà xe", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(new Color(25, 65, 130));

        JLabel lblRoleInfo = new JLabel(
                "<html><div style='text-align:center;'>Vai trò hiện tại: <b>" + roleText + "</b><br/><br/>"
                        + permissionDesc + "</div></html>",
                SwingConstants.CENTER
        );
        lblRoleInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblRoleInfo.setForeground(new Color(70, 80, 95));

        card.add(lblWelcome, BorderLayout.NORTH);
        card.add(lblRoleInfo, BorderLayout.CENTER);
        panel.add(card);
        return panel;
    }

    private JPanel createModulePlaceholder(String title, String description) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        JPanel box = new JPanel(new BorderLayout(0, 8));
        box.setBackground(new Color(248, 250, 253));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 240), 1),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)
        ));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 70, 135));

        JLabel lblDesc = new JLabel(description, SwingConstants.CENTER);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(95, 105, 120));

        box.add(lblTitle, BorderLayout.NORTH);
        box.add(lblDesc, BorderLayout.CENTER);
        panel.add(box);
        return panel;
    }
}
