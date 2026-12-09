package com.nhaxe.controller;

import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.dao.TaiKhoanDAO;
import com.nhaxe.model.NhanVien;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.util.PasswordUtil;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;

public class LoginController {

    public static final int MAX_FAILED_ATTEMPTS = 5;

    private final TaiKhoanDAO taiKhoanDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public LoginController() {
        this.taiKhoanDAO = new TaiKhoanDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public LoginResult authenticate(String tenDangNhap, String matKhau) {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return new LoginResult(false, false, "Vui lòng nhập tên đăng nhập.", null);
        }
        if (matKhau == null || matKhau.isEmpty()) {
            return new LoginResult(false, false, "Vui lòng nhập mật khẩu.", null);
        }

        String username = tenDangNhap.trim();
        try {
            TaiKhoan taiKhoan = taiKhoanDAO.findByUsername(username);
            if (taiKhoan == null) {
                nhatKyDAO.ghiNhatKy(null, "DANG_NHAP_THAT_BAI", "TAI_KHOAN", username,
                        "Tài khoản không tồn tại: " + username);
                return new LoginResult(false, false, "Tên đăng nhập hoặc mật khẩu không đúng.", null);
            }

            if (!taiKhoan.isTrangThai()) {
                nhatKyDAO.ghiNhatKy(username, "DANG_NHAP_THAT_BAI", "TAI_KHOAN", username,
                        "Thử đăng nhập vào tài khoản đang bị khóa.");
                return new LoginResult(false, true,
                        "Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên.", null);
            }

            if (!PasswordUtil.checkPassword(matKhau, taiKhoan.getMatKhau())) {
                int newFailedCount = taiKhoan.getSoLanDangNhapSai() + 1;
                boolean shouldLock = newFailedCount >= MAX_FAILED_ATTEMPTS;
                boolean newStatus = !shouldLock;

                taiKhoanDAO.updateFailedAttemptsAndStatus(username, newFailedCount, newStatus);

                if (shouldLock) {
                    nhatKyDAO.ghiNhatKy(username, "KHOA_TAI_KHOAN", "TAI_KHOAN", username,
                            "Khóa tài khoản do nhập sai mật khẩu " + MAX_FAILED_ATTEMPTS + " lần liên tiếp.");
                    return new LoginResult(false, true,
                            "Bạn đã nhập sai mật khẩu " + MAX_FAILED_ATTEMPTS
                                    + " lần liên tiếp. Tài khoản đã bị khóa!", null);
                }

                int remaining = MAX_FAILED_ATTEMPTS - newFailedCount;
                nhatKyDAO.ghiNhatKy(username, "DANG_NHAP_THAT_BAI", "TAI_KHOAN", username,
                        "Sai mật khẩu lần " + newFailedCount + "/" + MAX_FAILED_ATTEMPTS);
                return new LoginResult(false, false,
                        "Mật khẩu không đúng. Còn " + remaining + " lần thử trước khi khóa tài khoản.", null);
            }

            NhanVien nhanVien = taiKhoanDAO.findNhanVienByMa(taiKhoan.getMaNhanVien());
            if (nhanVien != null && !nhanVien.isTrangThai()) {
                nhatKyDAO.ghiNhatKy(username, "DANG_NHAP_THAT_BAI", "TAI_KHOAN", username,
                        "Nhân viên đã ngừng hoạt động.");
                return new LoginResult(false, true,
                        "Nhân viên gắn với tài khoản này đã ngừng hoạt động.", null);
            }

            if (taiKhoan.getSoLanDangNhapSai() > 0) {
                taiKhoanDAO.resetFailedAttempts(username);
                taiKhoan.setSoLanDangNhapSai(0);
            }

            SessionManager.login(taiKhoan, nhanVien);
            nhatKyDAO.ghiNhatKy(username, "DANG_NHAP", "TAI_KHOAN", username,
                    "Đăng nhập thành công với vai trò " + taiKhoan.getVaiTro());

            return new LoginResult(true, false, "Đăng nhập thành công.", taiKhoan);
        } catch (SQLException e) {
            return new LoginResult(false, false,
                    "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), null);
        }
    }

    public void logout() {
        String username = SessionManager.getCurrentUsername();
        if (username != null) {
            nhatKyDAO.ghiNhatKy(username, "DANG_XUAT", "TAI_KHOAN", username, "Đăng xuất khỏi hệ thống.");
        }
        SessionManager.logout();
    }

    public static class LoginResult {
        private final boolean success;
        private final boolean accountLocked;
        private final String message;
        private final TaiKhoan taiKhoan;

        public LoginResult(boolean success, boolean accountLocked, String message, TaiKhoan taiKhoan) {
            this.success = success;
            this.accountLocked = accountLocked;
            this.message = message;
            this.taiKhoan = taiKhoan;
        }

        public boolean isSuccess() {
            return success;
        }

        public boolean isAccountLocked() {
            return accountLocked;
        }

        public String getMessage() {
            return message;
        }

        public TaiKhoan getTaiKhoan() {
            return taiKhoan;
        }
    }
}
