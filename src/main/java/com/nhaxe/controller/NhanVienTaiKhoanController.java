package com.nhaxe.controller;

import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.NhanVienDAO;
import com.nhaxe.dao.TaiKhoanDAO;
import com.nhaxe.model.NhanVien;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class NhanVienTaiKhoanController {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final NhanVienDAO nhanVienDAO;
    private final TaiKhoanDAO taiKhoanDAO;

    public NhanVienTaiKhoanController() {
        this.nhanVienDAO = new NhanVienDAO();
        this.taiKhoanDAO = new TaiKhoanDAO();
    }

    public ActionResult<List<NhanVien>> searchEmployees(String keyword, Boolean trangThai) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền quản lý nhân viên.");
        }
        try {
            return ActionResult.ok("Tải danh sách nhân viên thành công.",
                    nhanVienDAO.search(keyword, trangThai));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách nhân viên: " + e.getMessage());
        }
    }

    public ActionResult<List<NhanVien>> loadEmployeesWithoutAccount() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", nhanVienDAO.findActiveWithoutAccount());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải nhân viên chưa có tài khoản: " + e.getMessage());
        }
    }

    public ActionResult<NhanVien> createEmployee(NhanVien nv) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm nhân viên.");
        }
        String err = validateEmployee(nv);
        if (err != null) {
            return ActionResult.fail(err);
        }
        try {
            int id = nhanVienDAO.insert(nv, SessionManager.getCurrentUsername());
            if (id > 0) {
                return ActionResult.ok("Thêm nhân viên #" + id + " thành công.", nv);
            }
            return ActionResult.fail("Không thể thêm nhân viên.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm nhân viên: " + e.getMessage());
        }
    }

    public ActionResult<NhanVien> updateEmployee(NhanVien nv) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật nhân viên.");
        }
        if (nv == null || nv.getMaNhanVien() <= 0) {
            return ActionResult.fail("Vui lòng chọn nhân viên cần cập nhật.");
        }
        String err = validateEmployee(nv);
        if (err != null) {
            return ActionResult.fail(err);
        }
        try {
            boolean ok = nhanVienDAO.update(nv, SessionManager.getCurrentUsername());
            if (ok) {
                return ActionResult.ok("Cập nhật nhân viên #" + nv.getMaNhanVien() + " thành công.", nv);
            }
            return ActionResult.fail("Không tìm thấy nhân viên cần cập nhật.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật nhân viên: " + e.getMessage());
        }
    }

    public ActionResult<Void> deleteEmployee(int maNhanVien) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa nhân viên.");
        }
        if (maNhanVien <= 0) {
            return ActionResult.fail("Vui lòng chọn nhân viên cần xóa.");
        }
        try {
            boolean ok = nhanVienDAO.delete(maNhanVien, SessionManager.getCurrentUsername());
            if (ok) {
                return ActionResult.ok("Đã xóa nhân viên #" + maNhanVien + " thành công.");
            }
            return ActionResult.fail("Không tìm thấy nhân viên để xóa.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa nhân viên vì đã phát sinh dữ liệu liên quan. "
                    + "Vui lòng chuyển trạng thái sang 'Ngừng làm việc'.");
        }
    }

    public ActionResult<List<TaiKhoanDAO.TaiKhoanInfo>> searchAccounts(String keyword, String vaiTro, Boolean trangThai) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền quản lý tài khoản.");
        }
        try {
            return ActionResult.ok("Tải danh sách tài khoản thành công.",
                    taiKhoanDAO.searchWithNhanVien(keyword, vaiTro, trangThai));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tài khoản: " + e.getMessage());
        }
    }

    public ActionResult<TaiKhoan> createAccount(int maNhanVien, String tenDangNhap, String matKhau, String vaiTro) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền tạo tài khoản.");
        }
        if (maNhanVien <= 0) {
            return ActionResult.fail("Vui lòng chọn nhân viên sở hữu tài khoản.");
        }
        if (tenDangNhap == null || !tenDangNhap.trim().matches("^[a-zA-Z0-9._-]{3,50}$")) {
            return ActionResult.fail(
                    "Tên đăng nhập phải từ 3-50 ký tự, chỉ gồm chữ cái, số và ký tự '.', '_', '-'.");
        }
        if (matKhau == null || matKhau.length() < MIN_PASSWORD_LENGTH) {
            return ActionResult.fail("Mật khẩu phải có tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        if (!"ADMIN".equalsIgnoreCase(vaiTro) && !"STAFF".equalsIgnoreCase(vaiTro)) {
            return ActionResult.fail("Vai trò chỉ được phép là 'ADMIN' hoặc 'STAFF'.");
        }

        try {
            TaiKhoan created = taiKhoanDAO.createAccount(
                    maNhanVien,
                    tenDangNhap.trim(),
                    matKhau,
                    vaiTro.trim().toUpperCase(),
                    SessionManager.getCurrentUsername()
            );
            return ActionResult.ok("Tạo tài khoản '" + created.getTenDangNhap() + "' thành công.", created);
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi tạo tài khoản: " + e.getMessage());
        }
    }

    public ActionResult<Void> updateRole(String tenDangNhap, String vaiTro) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền phân quyền tài khoản.");
        }
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn tài khoản cần đổi vai trò.");
        }
        if (!"ADMIN".equalsIgnoreCase(vaiTro) && !"STAFF".equalsIgnoreCase(vaiTro)) {
            return ActionResult.fail("Vai trò chỉ được phép là 'ADMIN' hoặc 'STAFF'.");
        }
        try {
            boolean ok = taiKhoanDAO.updateRole(
                    tenDangNhap.trim(),
                    vaiTro.trim().toUpperCase(),
                    SessionManager.getCurrentUsername()
            );
            if (ok) {
                return ActionResult.ok("Đã cập nhật vai trò tài khoản '" + tenDangNhap.trim()
                        + "' thành " + vaiTro.trim().toUpperCase() + ".");
            }
            return ActionResult.fail("Không thể cập nhật vai trò.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi đổi vai trò: " + e.getMessage());
        }
    }

    public ActionResult<Void> resetPassword(String tenDangNhap, String newPassword) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền đặt lại mật khẩu.");
        }
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn tài khoản cần đặt lại mật khẩu.");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            return ActionResult.fail("Mật khẩu mới phải có tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        try {
            boolean ok = taiKhoanDAO.resetPassword(
                    tenDangNhap.trim(),
                    newPassword,
                    SessionManager.getCurrentUsername()
            );
            if (ok) {
                return ActionResult.ok("Đặt lại mật khẩu mới cho tài khoản '" + tenDangNhap.trim() + "' thành công.");
            }
            return ActionResult.fail("Không thể đặt lại mật khẩu.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi đặt lại mật khẩu: " + e.getMessage());
        }
    }

    public ActionResult<Void> setAccountLocked(String tenDangNhap, boolean lock) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền khóa / mở khóa tài khoản.");
        }
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn tài khoản.");
        }
        try {
            boolean ok = taiKhoanDAO.setAccountLocked(
                    tenDangNhap.trim(),
                    lock,
                    SessionManager.getCurrentUsername()
            );
            if (ok) {
                return ActionResult.ok(lock
                        ? "Đã khóa tài khoản '" + tenDangNhap.trim() + "'."
                        : "Đã mở khóa tài khoản '" + tenDangNhap.trim() + "' và reset số lần đăng nhập sai = 0.");
            }
            return ActionResult.fail("Không thể thay đổi trạng thái tài khoản.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi khóa / mở khóa tài khoản: " + e.getMessage());
        }
    }

    private String validateEmployee(NhanVien nv) {
        if (nv == null || nv.getHoTen() == null || nv.getHoTen().trim().isEmpty()) {
            return "Vui lòng nhập họ tên nhân viên.";
        }
        if (nv.getHoTen().trim().length() > 100) {
            return "Họ tên nhân viên tối đa 100 ký tự.";
        }
        if (nv.getSoDienThoai() != null && !nv.getSoDienThoai().trim().isEmpty()) {
            if (!nv.getSoDienThoai().trim().matches("^0[0-9]{8,10}$")) {
                return "Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).";
            }
        }
        if (nv.getDiaChi() != null && nv.getDiaChi().trim().length() > 255) {
            return "Địa chỉ tối đa 255 ký tự.";
        }
        if (nv.getChucVu() == null || nv.getChucVu().trim().isEmpty()) {
            return "Vui lòng nhập/chọn chức vụ nhân viên.";
        }
        if (nv.getChucVu().trim().length() > 50) {
            return "Chức vụ tối đa 50 ký tự.";
        }
        return null;
    }
}
