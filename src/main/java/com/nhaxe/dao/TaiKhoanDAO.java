package com.nhaxe.dao;

import com.nhaxe.model.NhanVien;
import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.util.DBConnection;
import com.nhaxe.util.PasswordUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaiKhoanDAO {

    public static class TaiKhoanInfo {
        private final TaiKhoan taiKhoan;
        private final String hoTenNhanVien;
        private final String chucVu;
        private final String soDienThoai;
        private final boolean nhanVienTrangThai;

        public TaiKhoanInfo(TaiKhoan taiKhoan, String hoTenNhanVien, String chucVu,
                            String soDienThoai, boolean nhanVienTrangThai) {
            this.taiKhoan = taiKhoan;
            this.hoTenNhanVien = hoTenNhanVien;
            this.chucVu = chucVu;
            this.soDienThoai = soDienThoai;
            this.nhanVienTrangThai = nhanVienTrangThai;
        }

        public TaiKhoan getTaiKhoan() {
            return taiKhoan;
        }

        public String getHoTenNhanVien() {
            return hoTenNhanVien;
        }

        public String getChucVu() {
            return chucVu;
        }

        public String getSoDienThoai() {
            return soDienThoai;
        }

        public boolean isNhanVienTrangThai() {
            return nhanVienTrangThai;
        }
    }

    private final NhatKyHeThongDAO nhatKyDAO = new NhatKyHeThongDAO();

    public TaiKhoan findByUsername(String tenDangNhap) throws SQLException {
        String sql = "SELECT TenDangNhap, MaNhanVien, MatKhau, VaiTro, TrangThai, SoLanDangNhapSai "
                + "FROM TAI_KHOAN WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    public NhanVien findNhanVienByMa(int maNhanVien) throws SQLException {
        String sql = "SELECT MaNhanVien, HoTen, SoDienThoai, DiaChi, NgayVaoLam, ChucVu, TrangThai "
                + "FROM NHAN_VIEN WHERE MaNhanVien = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapNhanVien(rs);
                }
            }
        }
        return null;
    }

    public boolean resetFailedAttempts(String tenDangNhap) throws SQLException {
        String sql = "UPDATE TAI_KHOAN SET SoLanDangNhapSai = 0 WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateFailedAttemptsAndStatus(String tenDangNhap, int soLanSai, boolean trangThai) throws SQLException {
        String sql = "UPDATE TAI_KHOAN SET SoLanDangNhapSai = ?, TrangThai = ? WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soLanSai);
            ps.setBoolean(2, trangThai);
            ps.setString(3, tenDangNhap);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean lockAccount(String tenDangNhap) throws SQLException {
        String sql = "UPDATE TAI_KHOAN SET TrangThai = 0 WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean unlockAccount(String tenDangNhap) throws SQLException {
        String sql = "UPDATE TAI_KHOAN SET TrangThai = 1, SoLanDangNhapSai = 0 WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean insert(TaiKhoan taiKhoan) throws SQLException {
        String sql = "INSERT INTO TAI_KHOAN (TenDangNhap, MaNhanVien, MatKhau, VaiTro, TrangThai, SoLanDangNhapSai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taiKhoan.getTenDangNhap());
            ps.setInt(2, taiKhoan.getMaNhanVien());
            ps.setString(3, taiKhoan.getMatKhau());
            ps.setString(4, taiKhoan.getVaiTro());
            ps.setBoolean(5, taiKhoan.isTrangThai());
            ps.setInt(6, taiKhoan.getSoLanDangNhapSai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(String tenDangNhap, String hashedPassword) throws SQLException {
        String sql = "UPDATE TAI_KHOAN SET MatKhau = ? WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setString(2, tenDangNhap);
            return ps.executeUpdate() > 0;
        }
    }

    public List<TaiKhoan> findAll() throws SQLException {
        String sql = "SELECT TenDangNhap, MaNhanVien, MatKhau, VaiTro, TrangThai, SoLanDangNhapSai "
                + "FROM TAI_KHOAN ORDER BY TenDangNhap ASC";
        List<TaiKhoan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTaiKhoan(rs));
            }
        }
        return list;
    }

    public List<TaiKhoanInfo> searchWithNhanVien(String keyword, String vaiTro, Boolean trangThai)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT tk.TenDangNhap, tk.MaNhanVien, tk.MatKhau, tk.VaiTro, tk.TrangThai, tk.SoLanDangNhapSai, "
                + "nv.HoTen AS HoTenNhanVien, nv.ChucVu, nv.SoDienThoai, nv.TrangThai AS NhanVienTrangThai "
                + "FROM TAI_KHOAN tk "
                + "INNER JOIN NHAN_VIEN nv ON tk.MaNhanVien = nv.MaNhanVien "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (tk.TenDangNhap LIKE ? OR nv.HoTen LIKE ? OR nv.ChucVu LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (vaiTro != null && !vaiTro.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(vaiTro.trim())) {
            sql.append("AND tk.VaiTro = ? ");
            params.add(vaiTro.trim().toUpperCase());
        }
        if (trangThai != null) {
            sql.append("AND tk.TrangThai = ? ");
            params.add(trangThai);
        }

        sql.append("ORDER BY tk.TenDangNhap ASC");

        List<TaiKhoanInfo> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TaiKhoanInfo(
                            mapTaiKhoan(rs),
                            rs.getString("HoTenNhanVien"),
                            rs.getString("ChucVu"),
                            rs.getString("SoDienThoai"),
                            rs.getBoolean("NhanVienTrangThai")
                    ));
                }
            }
        }
        return list;
    }

    public TaiKhoan createAccount(int maNhanVien, String tenDangNhap, String plainPassword,
                                  String vaiTro, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String checkUserSql = "SELECT 1 FROM TAI_KHOAN WHERE TenDangNhap = ? FOR UPDATE";
        String checkEmpSql = "SELECT MaNhanVien, HoTen, TrangThai FROM NHAN_VIEN WHERE MaNhanVien = ? FOR UPDATE";
        String checkEmpAccSql = "SELECT TenDangNhap FROM TAI_KHOAN WHERE MaNhanVien = ? LIMIT 1";
        String insertSql = "INSERT INTO TAI_KHOAN (TenDangNhap, MaNhanVien, MatKhau, VaiTro, TrangThai, SoLanDangNhapSai) "
                + "VALUES (?, ?, ?, ?, 1, 0)";

        String username = tenDangNhap.trim();
        String role = vaiTro.trim().toUpperCase();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psUser = conn.prepareStatement(checkUserSql)) {
                psUser.setString(1, username);
                try (ResultSet rs = psUser.executeQuery()) {
                    if (rs.next()) {
                        throw new ChuyenXeDAO.BusinessRuleException(
                                "Tên đăng nhập '" + username + "' đã tồn tại.");
                    }
                }
            }

            String hoTenNv;
            boolean nvTrangThai;
            try (PreparedStatement psEmp = conn.prepareStatement(checkEmpSql)) {
                psEmp.setInt(1, maNhanVien);
                try (ResultSet rs = psEmp.executeQuery()) {
                    if (!rs.next()) {
                        throw new ChuyenXeDAO.BusinessRuleException(
                                "Không tìm thấy nhân viên #" + maNhanVien + ".");
                    }
                    hoTenNv = rs.getString("HoTen");
                    nvTrangThai = rs.getBoolean("TrangThai");
                }
            }
            if (!nvTrangThai) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Nhân viên '" + hoTenNv + "' đang ở trạng thái ngừng làm việc, không thể cấp tài khoản.");
            }

            try (PreparedStatement psEmpAcc = conn.prepareStatement(checkEmpAccSql)) {
                psEmpAcc.setInt(1, maNhanVien);
                try (ResultSet rs = psEmpAcc.executeQuery()) {
                    if (rs.next()) {
                        throw new ChuyenXeDAO.BusinessRuleException(
                                "Nhân viên '" + hoTenNv + "' đã có tài khoản '" + rs.getString("TenDangNhap") + "'.");
                    }
                }
            }

            String hashed = PasswordUtil.hashPassword(plainPassword);
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                psInsert.setString(1, username);
                psInsert.setInt(2, maNhanVien);
                psInsert.setString(3, hashed);
                psInsert.setString(4, role);
                psInsert.executeUpdate();
            }

            writeLog(conn, actorUsername, "TAO_TAI_KHOAN", username,
                    "Tạo tài khoản '" + username + "' (Vai trò: " + role + ") cho nhân viên #"
                            + maNhanVien + " - " + hoTenNv + ".");

            conn.commit();
            return new TaiKhoan(username, maNhanVien, hashed, role, true, 0);
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean updateRole(String tenDangNhap, String newRole, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String lockSql = "SELECT TenDangNhap, MaNhanVien, MatKhau, VaiTro, TrangThai, SoLanDangNhapSai "
                + "FROM TAI_KHOAN WHERE TenDangNhap = ? FOR UPDATE";
        String countOtherAdminsSql = "SELECT COUNT(*) FROM TAI_KHOAN "
                + "WHERE VaiTro = 'ADMIN' AND TrangThai = 1 AND TenDangNhap <> ?";
        String updateSql = "UPDATE TAI_KHOAN SET VaiTro = ? WHERE TenDangNhap = ?";

        String role = newRole.trim().toUpperCase();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            TaiKhoan existing = null;
            try (PreparedStatement psLock = conn.prepareStatement(lockSql)) {
                psLock.setString(1, tenDangNhap);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (rs.next()) {
                        existing = mapTaiKhoan(rs);
                    }
                }
            }
            if (existing == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy tài khoản '" + tenDangNhap + "'.");
            }
            if (tenDangNhap.equalsIgnoreCase(actorUsername) && !"ADMIN".equals(role)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Không thể tự hạ quyền tài khoản ADMIN đang đăng nhập.");
            }
            if ("ADMIN".equalsIgnoreCase(existing.getVaiTro()) && !"ADMIN".equals(role)) {
                try (PreparedStatement psCount = conn.prepareStatement(countOtherAdminsSql)) {
                    psCount.setString(1, tenDangNhap);
                    try (ResultSet rs = psCount.executeQuery()) {
                        if (rs.next() && rs.getInt(1) == 0) {
                            throw new ChuyenXeDAO.BusinessRuleException(
                                    "Hệ thống phải có ít nhất một tài khoản ADMIN đang hoạt động.");
                        }
                    }
                }
            }

            int affected;
            try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                psUpd.setString(1, role);
                psUpd.setString(2, tenDangNhap);
                affected = psUpd.executeUpdate();
            }

            writeLog(conn, actorUsername, "DOI_VAI_TRO", tenDangNhap,
                    "Đổi vai trò tài khoản '" + tenDangNhap + "' từ " + existing.getVaiTro() + " sang " + role + ".");

            conn.commit();
            return affected > 0;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean resetPassword(String tenDangNhap, String newPlainPassword, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String lockSql = "SELECT 1 FROM TAI_KHOAN WHERE TenDangNhap = ? FOR UPDATE";
        String updateSql = "UPDATE TAI_KHOAN SET MatKhau = ? WHERE TenDangNhap = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psLock = conn.prepareStatement(lockSql)) {
                psLock.setString(1, tenDangNhap);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new ChuyenXeDAO.BusinessRuleException(
                                "Không tìm thấy tài khoản '" + tenDangNhap + "'.");
                    }
                }
            }

            String hashed = PasswordUtil.hashPassword(newPlainPassword);
            int affected;
            try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                psUpd.setString(1, hashed);
                psUpd.setString(2, tenDangNhap);
                affected = psUpd.executeUpdate();
            }

            writeLog(conn, actorUsername, "DAT_LAI_MAT_KHAU", tenDangNhap,
                    "Đặt lại mật khẩu mới (BCrypt) cho tài khoản '" + tenDangNhap + "'.");

            conn.commit();
            return affected > 0;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean setAccountLocked(String tenDangNhap, boolean lock, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String lockSql = "SELECT TenDangNhap, MaNhanVien, MatKhau, VaiTro, TrangThai, SoLanDangNhapSai "
                + "FROM TAI_KHOAN WHERE TenDangNhap = ? FOR UPDATE";
        String updateSql = lock
                ? "UPDATE TAI_KHOAN SET TrangThai = 0 WHERE TenDangNhap = ?"
                : "UPDATE TAI_KHOAN SET TrangThai = 1, SoLanDangNhapSai = 0 WHERE TenDangNhap = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            TaiKhoan existing = null;
            try (PreparedStatement psLock = conn.prepareStatement(lockSql)) {
                psLock.setString(1, tenDangNhap);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (rs.next()) {
                        existing = mapTaiKhoan(rs);
                    }
                }
            }
            if (existing == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy tài khoản '" + tenDangNhap + "'.");
            }
            if (lock && tenDangNhap.equalsIgnoreCase(actorUsername)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Không thể tự khóa tài khoản đang đăng nhập.");
            }

            int affected;
            try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                psUpd.setString(1, tenDangNhap);
                affected = psUpd.executeUpdate();
            }

            String action = lock ? "KHOA_TAI_KHOAN" : "MO_KHOA_TAI_KHOAN";
            String desc = lock
                    ? "Khóa tài khoản '" + tenDangNhap + "'."
                    : "Mở khóa tài khoản '" + tenDangNhap + "' và đặt lại số lần đăng nhập sai = 0.";
            writeLog(conn, actorUsername, action, tenDangNhap, desc);

            conn.commit();
            return affected > 0;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private void writeLog(Connection conn, String username, String hanhDong, String maDoiTuong, String noiDung)
            throws SQLException {
        NhatKyHeThong log = new NhatKyHeThong();
        log.setTenDangNhap(username);
        log.setHanhDong(hanhDong);
        log.setDoiTuong("TAI_KHOAN");
        log.setMaDoiTuong(maDoiTuong);
        log.setThoiDiem(LocalDateTime.now());
        log.setNoiDung(noiDung);
        nhatKyDAO.insert(conn, log);
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private TaiKhoan mapTaiKhoan(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(rs.getString("TenDangNhap"));
        tk.setMaNhanVien(rs.getInt("MaNhanVien"));
        tk.setMatKhau(rs.getString("MatKhau"));
        tk.setVaiTro(rs.getString("VaiTro"));
        tk.setTrangThai(rs.getBoolean("TrangThai"));
        tk.setSoLanDangNhapSai(rs.getInt("SoLanDangNhapSai"));
        return tk;
    }

    private NhanVien mapNhanVien(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setMaNhanVien(rs.getInt("MaNhanVien"));
        nv.setHoTen(rs.getString("HoTen"));
        nv.setSoDienThoai(rs.getString("SoDienThoai"));
        nv.setDiaChi(rs.getString("DiaChi"));
        Date ngayVaoLam = rs.getDate("NgayVaoLam");
        nv.setNgayVaoLam(ngayVaoLam != null ? ngayVaoLam.toLocalDate() : null);
        nv.setChucVu(rs.getString("ChucVu"));
        nv.setTrangThai(rs.getBoolean("TrangThai"));
        return nv;
    }
}
