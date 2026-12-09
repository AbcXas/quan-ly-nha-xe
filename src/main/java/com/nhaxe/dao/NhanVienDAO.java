package com.nhaxe.dao;

import com.nhaxe.model.NhanVien;
import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    private final NhatKyHeThongDAO nhatKyDAO = new NhatKyHeThongDAO();

    public List<NhanVien> findAll() throws SQLException {
        return search(null, null);
    }

    public List<NhanVien> search(String keyword, Boolean trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaNhanVien, HoTen, SoDienThoai, DiaChi, NgayVaoLam, ChucVu, TrangThai "
                + "FROM NHAN_VIEN WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (HoTen LIKE ? OR IFNULL(SoDienThoai, '') LIKE ? "
                    + "OR IFNULL(DiaChi, '') LIKE ? OR ChucVu LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (trangThai != null) {
            sql.append("AND TrangThai = ? ");
            params.add(trangThai);
        }

        sql.append("ORDER BY MaNhanVien ASC");

        List<NhanVien> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<NhanVien> findActiveWithoutAccount() throws SQLException {
        String sql = "SELECT nv.MaNhanVien, nv.HoTen, nv.SoDienThoai, nv.DiaChi, "
                + "nv.NgayVaoLam, nv.ChucVu, nv.TrangThai "
                + "FROM NHAN_VIEN nv "
                + "LEFT JOIN TAI_KHOAN tk ON nv.MaNhanVien = tk.MaNhanVien "
                + "WHERE nv.TrangThai = 1 AND tk.TenDangNhap IS NULL "
                + "ORDER BY nv.MaNhanVien ASC";
        List<NhanVien> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public NhanVien findById(int maNhanVien) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findById(conn, maNhanVien);
        }
    }

    public NhanVien findById(Connection conn, int maNhanVien) throws SQLException {
        String sql = "SELECT MaNhanVien, HoTen, SoDienThoai, DiaChi, NgayVaoLam, ChucVu, TrangThai "
                + "FROM NHAN_VIEN WHERE MaNhanVien = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsBySoDienThoai(Connection conn, String soDienThoai, Integer excludeMaNhanVien)
            throws SQLException {
        if (soDienThoai == null || soDienThoai.trim().isEmpty()) {
            return false;
        }
        String sql = excludeMaNhanVien == null
                ? "SELECT 1 FROM NHAN_VIEN WHERE SoDienThoai = ? LIMIT 1"
                : "SELECT 1 FROM NHAN_VIEN WHERE SoDienThoai = ? AND MaNhanVien <> ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soDienThoai.trim());
            if (excludeMaNhanVien != null) {
                ps.setInt(2, excludeMaNhanVien);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(NhanVien nv, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String sql = "INSERT INTO NHAN_VIEN (HoTen, SoDienThoai, DiaChi, NgayVaoLam, ChucVu, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (existsBySoDienThoai(conn, nv.getSoDienThoai(), null)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Số điện thoại '" + nv.getSoDienThoai().trim() + "' đã tồn tại ở nhân viên khác.");
            }

            int id = -1;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bindParams(ps, nv);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        id = keys.getInt(1);
                        nv.setMaNhanVien(id);
                    }
                }
            }

            if (id <= 0) {
                throw new SQLException("Không lấy được mã nhân viên sau khi thêm.");
            }

            writeLog(conn, actorUsername, "THEM_NHAN_VIEN", String.valueOf(id),
                    "Thêm nhân viên #" + id + ": " + nv.getHoTen().trim()
                            + " (Chức vụ: " + nv.getChucVu().trim() + ").");

            conn.commit();
            return id;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean update(NhanVien nv, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String sql = "UPDATE NHAN_VIEN SET HoTen = ?, SoDienThoai = ?, DiaChi = ?, "
                + "NgayVaoLam = ?, ChucVu = ?, TrangThai = ? WHERE MaNhanVien = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            NhanVien existing = findById(conn, nv.getMaNhanVien());
            if (existing == null) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Không tìm thấy nhân viên #" + nv.getMaNhanVien() + " cần cập nhật.");
            }

            if (existsBySoDienThoai(conn, nv.getSoDienThoai(), nv.getMaNhanVien())) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Số điện thoại '" + nv.getSoDienThoai().trim() + "' đã tồn tại ở nhân viên khác.");
            }

            int affected;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bindParams(ps, nv);
                ps.setInt(7, nv.getMaNhanVien());
                affected = ps.executeUpdate();
            }

            writeLog(conn, actorUsername, "SUA_NHAN_VIEN", String.valueOf(nv.getMaNhanVien()),
                    "Cập nhật nhân viên #" + nv.getMaNhanVien() + ": " + nv.getHoTen().trim()
                            + " (Trạng thái: " + (nv.isTrangThai() ? "Đang làm việc" : "Ngừng làm việc") + ").");

            conn.commit();
            return affected > 0;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean delete(int maNhanVien, String actorUsername)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String checkAccountSql = "SELECT TenDangNhap FROM TAI_KHOAN WHERE MaNhanVien = ? LIMIT 1";
        String deleteSql = "DELETE FROM NHAN_VIEN WHERE MaNhanVien = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            NhanVien existing = findById(conn, maNhanVien);
            if (existing == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy nhân viên #" + maNhanVien + ".");
            }

            try (PreparedStatement psCheck = conn.prepareStatement(checkAccountSql)) {
                psCheck.setInt(1, maNhanVien);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new ChuyenXeDAO.BusinessRuleException(
                                "Nhân viên #" + maNhanVien + " đã liên kết tài khoản '"
                                        + rs.getString("TenDangNhap")
                                        + "' nên không thể xóa vật lý. Vui lòng chuyển trạng thái sang 'Ngừng làm việc' (TrangThai = 0).");
                    }
                }
            }

            int affected;
            try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                psDel.setInt(1, maNhanVien);
                affected = psDel.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException ex) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Nhân viên đã phát sinh dữ liệu liên quan nên không thể xóa vật lý. "
                                + "Vui lòng chuyển trạng thái sang 'Ngừng làm việc' (TrangThai = 0).");
            }

            writeLog(conn, actorUsername, "XOA_NHAN_VIEN", String.valueOf(maNhanVien),
                    "Xóa nhân viên #" + maNhanVien + " (" + existing.getHoTen() + ").");

            conn.commit();
            return affected > 0;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private void bindParams(PreparedStatement ps, NhanVien nv) throws SQLException {
        ps.setString(1, nv.getHoTen().trim());
        if (nv.getSoDienThoai() != null && !nv.getSoDienThoai().trim().isEmpty()) {
            ps.setString(2, nv.getSoDienThoai().trim());
        } else {
            ps.setNull(2, Types.VARCHAR);
        }
        if (nv.getDiaChi() != null && !nv.getDiaChi().trim().isEmpty()) {
            ps.setString(3, nv.getDiaChi().trim());
        } else {
            ps.setNull(3, Types.VARCHAR);
        }
        if (nv.getNgayVaoLam() != null) {
            ps.setDate(4, Date.valueOf(nv.getNgayVaoLam()));
        } else {
            ps.setNull(4, Types.DATE);
        }
        ps.setString(5, nv.getChucVu().trim());
        ps.setBoolean(6, nv.isTrangThai());
    }

    private void writeLog(Connection conn, String username, String hanhDong, String maDoiTuong, String noiDung)
            throws SQLException {
        NhatKyHeThong log = new NhatKyHeThong();
        log.setTenDangNhap(username);
        log.setHanhDong(hanhDong);
        log.setDoiTuong("NHAN_VIEN");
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

    private NhanVien mapRow(ResultSet rs) throws SQLException {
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
