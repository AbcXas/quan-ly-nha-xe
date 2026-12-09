package com.nhaxe.dao;

import com.nhaxe.model.DiemDonTra;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DiemDonTraDAO {

    public static class DiemDonTraInfo {
        private final DiemDonTra diemDonTra;
        private final String tenTuyen;

        public DiemDonTraInfo(DiemDonTra diemDonTra, String tenTuyen) {
            this.diemDonTra = diemDonTra;
            this.tenTuyen = tenTuyen;
        }

        public DiemDonTra getDiemDonTra() {
            return diemDonTra;
        }

        public String getTenTuyen() {
            return tenTuyen;
        }
    }

    public List<DiemDonTra> findByTuyen(int maTuyen) throws SQLException {
        String sql = "SELECT MaDiem, MaTuyen, TenDiem, DiaChi, ThuTu, LoaiDiem, TrangThai "
                + "FROM DIEM_DON_TRA WHERE MaTuyen = ? ORDER BY ThuTu ASC, MaDiem ASC";
        List<DiemDonTra> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTuyen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<DiemDonTra> findDiemDonByTuyen(int maTuyen) throws SQLException {
        return findActiveByTuyenAndTypes(maTuyen, "ĐÓN", "CẢ HAI");
    }

    public List<DiemDonTra> findDiemTraByTuyen(int maTuyen) throws SQLException {
        return findActiveByTuyenAndTypes(maTuyen, "TRẢ", "CẢ HAI");
    }

    private List<DiemDonTra> findActiveByTuyenAndTypes(int maTuyen, String loai1, String loai2) throws SQLException {
        String sql = "SELECT MaDiem, MaTuyen, TenDiem, DiaChi, ThuTu, LoaiDiem, TrangThai "
                + "FROM DIEM_DON_TRA "
                + "WHERE MaTuyen = ? AND TrangThai = 1 AND LoaiDiem IN (?, ?) "
                + "ORDER BY ThuTu ASC, MaDiem ASC";
        List<DiemDonTra> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTuyen);
            ps.setString(2, loai1);
            ps.setString(3, loai2);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<DiemDonTraInfo> search(Integer maTuyen, String loaiDiem, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT d.MaDiem, d.MaTuyen, d.TenDiem, d.DiaChi, d.ThuTu, d.LoaiDiem, d.TrangThai, "
                + "CONCAT(t.DiemDi, ' -> ', t.DiemDen) AS TenTuyen "
                + "FROM DIEM_DON_TRA d "
                + "INNER JOIN TUYEN_DUONG t ON d.MaTuyen = t.MaTuyen "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (maTuyen != null && maTuyen > 0) {
            sql.append("AND d.MaTuyen = ? ");
            params.add(maTuyen);
        }

        if (loaiDiem != null && !loaiDiem.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(loaiDiem.trim())) {
            sql.append("AND d.LoaiDiem = ? ");
            params.add(loaiDiem.trim());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (d.TenDiem LIKE ? OR d.DiaChi LIKE ? OR t.DiemDi LIKE ? OR t.DiemDen LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY d.MaDiem ASC");

        List<DiemDonTraInfo> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DiemDonTraInfo(mapRow(rs), rs.getString("TenTuyen")));
                }
            }
        }
        return list;
    }

    public DiemDonTra findById(int maDiem) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findById(conn, maDiem);
        }
    }

    public DiemDonTra findById(Connection conn, int maDiem) throws SQLException {
        String sql = "SELECT MaDiem, MaTuyen, TenDiem, DiaChi, ThuTu, LoaiDiem, TrangThai "
                + "FROM DIEM_DON_TRA WHERE MaDiem = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDiem);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(DiemDonTra diem) throws SQLException {
        String sql = "INSERT INTO DIEM_DON_TRA (MaTuyen, TenDiem, DiaChi, ThuTu, LoaiDiem, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindParams(ps, diem);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    diem.setMaDiem(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(DiemDonTra diem) throws SQLException {
        String sql = "UPDATE DIEM_DON_TRA SET MaTuyen = ?, TenDiem = ?, DiaChi = ?, ThuTu = ?, "
                + "LoaiDiem = ?, TrangThai = ? WHERE MaDiem = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, diem);
            ps.setInt(7, diem.getMaDiem());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int maDiem) throws SQLException {
        String sql = "DELETE FROM DIEM_DON_TRA WHERE MaDiem = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDiem);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindParams(PreparedStatement ps, DiemDonTra diem) throws SQLException {
        ps.setInt(1, diem.getMaTuyen());
        ps.setString(2, diem.getTenDiem().trim());
        if (diem.getDiaChi() != null && !diem.getDiaChi().trim().isEmpty()) {
            ps.setString(3, diem.getDiaChi().trim());
        } else {
            ps.setNull(3, Types.VARCHAR);
        }
        ps.setInt(4, diem.getThuTu());
        ps.setString(5, diem.getLoaiDiem());
        ps.setBoolean(6, diem.isTrangThai());
    }

    private DiemDonTra mapRow(ResultSet rs) throws SQLException {
        DiemDonTra d = new DiemDonTra();
        d.setMaDiem(rs.getInt("MaDiem"));
        d.setMaTuyen(rs.getInt("MaTuyen"));
        d.setTenDiem(rs.getString("TenDiem"));
        d.setDiaChi(rs.getString("DiaChi"));
        d.setThuTu(rs.getInt("ThuTu"));
        d.setLoaiDiem(rs.getString("LoaiDiem"));
        d.setTrangThai(rs.getBoolean("TrangThai"));
        return d;
    }
}
