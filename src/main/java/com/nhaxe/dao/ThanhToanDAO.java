package com.nhaxe.dao;

import com.nhaxe.model.ThanhToan;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ThanhToanDAO {

    public long insert(Connection conn, ThanhToan tt) throws SQLException {
        String sql = "INSERT INTO THANH_TOAN (MaVe, SoTien, LoaiGiaoDich, PhuongThuc, TrangThai, ThoiDiem) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tt.getMaVe());
            ps.setBigDecimal(2, tt.getSoTien());
            ps.setString(3, tt.getLoaiGiaoDich());
            if (tt.getPhuongThuc() != null && !tt.getPhuongThuc().trim().isEmpty()) {
                ps.setString(4, tt.getPhuongThuc().trim());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, tt.getTrangThai());
            LocalDateTime thoiDiem = tt.getThoiDiem() != null ? tt.getThoiDiem() : LocalDateTime.now();
            ps.setTimestamp(6, Timestamp.valueOf(thoiDiem));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    tt.setMaThanhToan(id);
                    return id;
                }
            }
        }
        return -1L;
    }

    public List<ThanhToan> findByMaVe(int maVe) throws SQLException {
        String sql = "SELECT MaThanhToan, MaVe, SoTien, LoaiGiaoDich, PhuongThuc, TrangThai, ThoiDiem "
                + "FROM THANH_TOAN WHERE MaVe = ? ORDER BY MaThanhToan ASC";
        List<ThanhToan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maVe);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<ThanhToan> findAll() throws SQLException {
        String sql = "SELECT MaThanhToan, MaVe, SoTien, LoaiGiaoDich, PhuongThuc, TrangThai, ThoiDiem "
                + "FROM THANH_TOAN ORDER BY MaThanhToan ASC";
        List<ThanhToan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private ThanhToan mapRow(ResultSet rs) throws SQLException {
        ThanhToan tt = new ThanhToan();
        tt.setMaThanhToan(rs.getLong("MaThanhToan"));
        tt.setMaVe(rs.getInt("MaVe"));
        tt.setSoTien(rs.getBigDecimal("SoTien"));
        tt.setLoaiGiaoDich(rs.getString("LoaiGiaoDich"));
        tt.setPhuongThuc(rs.getString("PhuongThuc"));
        tt.setTrangThai(rs.getString("TrangThai"));
        Timestamp ts = rs.getTimestamp("ThoiDiem");
        tt.setThoiDiem(ts != null ? ts.toLocalDateTime() : null);
        return tt;
    }
}
