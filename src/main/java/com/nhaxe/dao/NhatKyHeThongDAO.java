package com.nhaxe.dao;

import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NhatKyHeThongDAO {

    public long insert(NhatKyHeThong log) throws SQLException {
        String sql = "INSERT INTO NHAT_KY_HE_THONG (TenDangNhap, HanhDong, DoiTuong, MaDoiTuong, ThoiDiem, NoiDung) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindInsertParams(ps, log);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    log.setMaNhatKy(id);
                    return id;
                }
            }
        }
        return -1L;
    }

    public long insert(Connection conn, NhatKyHeThong log) throws SQLException {
        String sql = "INSERT INTO NHAT_KY_HE_THONG (TenDangNhap, HanhDong, DoiTuong, MaDoiTuong, ThoiDiem, NoiDung) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindInsertParams(ps, log);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    log.setMaNhatKy(id);
                    return id;
                }
            }
        }
        return -1L;
    }

    public void ghiNhatKy(String tenDangNhap, String hanhDong, String doiTuong, String maDoiTuong, String noiDung) {
        NhatKyHeThong log = new NhatKyHeThong();
        log.setTenDangNhap(tenDangNhap);
        log.setHanhDong(hanhDong);
        log.setDoiTuong(doiTuong);
        log.setMaDoiTuong(maDoiTuong);
        log.setThoiDiem(LocalDateTime.now());
        log.setNoiDung(noiDung);
        try {
            insert(log);
        } catch (SQLException e) {
            System.err.println("Không thể ghi nhật ký hệ thống: " + e.getMessage());
        }
    }

    public List<NhatKyHeThong> findRecent(int limit) throws SQLException {
        String sql = "SELECT MaNhatKy, TenDangNhap, HanhDong, DoiTuong, MaDoiTuong, ThoiDiem, NoiDung "
                + "FROM NHAT_KY_HE_THONG ORDER BY ThoiDiem DESC, MaNhatKy DESC LIMIT ?";
        List<NhatKyHeThong> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<NhatKyHeThong> search(String tenDangNhap, String hanhDong, String doiTuong,
                                      LocalDate tuNgay, LocalDate denNgay, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaNhatKy, TenDangNhap, HanhDong, DoiTuong, MaDoiTuong, ThoiDiem, NoiDung "
                + "FROM NHAT_KY_HE_THONG WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tenDangNhap != null && !tenDangNhap.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(tenDangNhap.trim())) {
            sql.append("AND TenDangNhap = ? ");
            params.add(tenDangNhap.trim());
        }
        if (hanhDong != null && !hanhDong.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(hanhDong.trim())) {
            sql.append("AND HanhDong = ? ");
            params.add(hanhDong.trim());
        }
        if (doiTuong != null && !doiTuong.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(doiTuong.trim())) {
            sql.append("AND DoiTuong = ? ");
            params.add(doiTuong.trim());
        }
        if (tuNgay != null) {
            sql.append("AND ThoiDiem >= ? ");
            params.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
        }
        if (denNgay != null) {
            sql.append("AND ThoiDiem < ? ");
            params.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (IFNULL(NoiDung, '') LIKE ? OR IFNULL(MaDoiTuong, '') LIKE ? "
                    + "OR IFNULL(TenDangNhap, '') LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY MaNhatKy DESC");

        List<NhatKyHeThong> list = new ArrayList<>();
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

    public List<String> findDistinctUsernames() throws SQLException {
        return findDistinctColumn("TenDangNhap");
    }

    public List<String> findDistinctActions() throws SQLException {
        return findDistinctColumn("HanhDong");
    }

    public List<String> findDistinctTargets() throws SQLException {
        return findDistinctColumn("DoiTuong");
    }

    private List<String> findDistinctColumn(String columnName) throws SQLException {
        String sql = "SELECT DISTINCT " + columnName + " FROM NHAT_KY_HE_THONG "
                + "WHERE " + columnName + " IS NOT NULL AND " + columnName + " <> '' "
                + "ORDER BY " + columnName + " ASC";
        List<String> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    private void bindInsertParams(PreparedStatement ps, NhatKyHeThong log) throws SQLException {
        if (log.getTenDangNhap() != null && !log.getTenDangNhap().isBlank()) {
            ps.setString(1, log.getTenDangNhap());
        } else {
            ps.setNull(1, Types.VARCHAR);
        }
        ps.setString(2, log.getHanhDong());
        if (log.getDoiTuong() != null) {
            ps.setString(3, log.getDoiTuong());
        } else {
            ps.setNull(3, Types.VARCHAR);
        }
        if (log.getMaDoiTuong() != null) {
            ps.setString(4, log.getMaDoiTuong());
        } else {
            ps.setNull(4, Types.VARCHAR);
        }
        LocalDateTime thoiDiem = log.getThoiDiem() != null ? log.getThoiDiem() : LocalDateTime.now();
        ps.setTimestamp(5, Timestamp.valueOf(thoiDiem));
        if (log.getNoiDung() != null) {
            ps.setString(6, log.getNoiDung());
        } else {
            ps.setNull(6, Types.LONGVARCHAR);
        }
    }

    private NhatKyHeThong mapRow(ResultSet rs) throws SQLException {
        NhatKyHeThong log = new NhatKyHeThong();
        log.setMaNhatKy(rs.getLong("MaNhatKy"));
        log.setTenDangNhap(rs.getString("TenDangNhap"));
        log.setHanhDong(rs.getString("HanhDong"));
        log.setDoiTuong(rs.getString("DoiTuong"));
        log.setMaDoiTuong(rs.getString("MaDoiTuong"));
        Timestamp ts = rs.getTimestamp("ThoiDiem");
        log.setThoiDiem(ts != null ? ts.toLocalDateTime() : null);
        log.setNoiDung(rs.getString("NoiDung"));
        return log;
    }
}
