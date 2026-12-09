package com.nhaxe.dao;

import com.nhaxe.model.TaiXe;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TaiXeDAO {

    public List<TaiXe> findAll() throws SQLException {
        return search(null, null);
    }

    public List<TaiXe> search(String keyword, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaTaiXe, HoTen, SoCCCD, HangBangLai, SoDienThoai, NgayHetHanBangLai, TrangThai "
                + "FROM TAI_XE WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (HoTen LIKE ? OR SoCCCD LIKE ? OR SoDienThoai LIKE ? OR HangBangLai LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND TrangThai = ? ");
            params.add(trangThai.trim());
        }

        sql.append("ORDER BY MaTaiXe ASC");

        List<TaiXe> list = new ArrayList<>();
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

    public TaiXe findById(int maTaiXe) throws SQLException {
        String sql = "SELECT MaTaiXe, HoTen, SoCCCD, HangBangLai, SoDienThoai, NgayHetHanBangLai, TrangThai "
                + "FROM TAI_XE WHERE MaTaiXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public TaiXe findById(Connection conn, int maTaiXe) throws SQLException {
        String sql = "SELECT MaTaiXe, HoTen, SoCCCD, HangBangLai, SoDienThoai, NgayHetHanBangLai, TrangThai "
                + "FROM TAI_XE WHERE MaTaiXe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByCCCD(String soCCCD, Integer excludeMaTaiXe) throws SQLException {
        String sql = excludeMaTaiXe == null
                ? "SELECT 1 FROM TAI_XE WHERE SoCCCD = ?"
                : "SELECT 1 FROM TAI_XE WHERE SoCCCD = ? AND MaTaiXe <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soCCCD.trim());
            if (excludeMaTaiXe != null) {
                ps.setInt(2, excludeMaTaiXe);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(TaiXe taiXe) throws SQLException {
        String sql = "INSERT INTO TAI_XE (HoTen, SoCCCD, HangBangLai, SoDienThoai, NgayHetHanBangLai, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, taiXe.getHoTen().trim());
            ps.setString(2, taiXe.getSoCCCD().trim());
            ps.setString(3, taiXe.getHangBangLai().trim());
            ps.setString(4, taiXe.getSoDienThoai().trim());
            ps.setDate(5, Date.valueOf(taiXe.getNgayHetHanBangLai()));
            ps.setString(6, taiXe.getTrangThai());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    taiXe.setMaTaiXe(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(TaiXe taiXe) throws SQLException {
        String sql = "UPDATE TAI_XE SET HoTen = ?, SoCCCD = ?, HangBangLai = ?, SoDienThoai = ?, "
                + "NgayHetHanBangLai = ?, TrangThai = ? WHERE MaTaiXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taiXe.getHoTen().trim());
            ps.setString(2, taiXe.getSoCCCD().trim());
            ps.setString(3, taiXe.getHangBangLai().trim());
            ps.setString(4, taiXe.getSoDienThoai().trim());
            ps.setDate(5, Date.valueOf(taiXe.getNgayHetHanBangLai()));
            ps.setString(6, taiXe.getTrangThai());
            ps.setInt(7, taiXe.getMaTaiXe());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int maTaiXe) throws SQLException {
        String sql = "DELETE FROM TAI_XE WHERE MaTaiXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiXe);
            return ps.executeUpdate() > 0;
        }
    }

    private TaiXe mapRow(ResultSet rs) throws SQLException {
        TaiXe tx = new TaiXe();
        tx.setMaTaiXe(rs.getInt("MaTaiXe"));
        tx.setHoTen(rs.getString("HoTen"));
        tx.setSoCCCD(rs.getString("SoCCCD"));
        tx.setHangBangLai(rs.getString("HangBangLai"));
        tx.setSoDienThoai(rs.getString("SoDienThoai"));
        Date date = rs.getDate("NgayHetHanBangLai");
        tx.setNgayHetHanBangLai(date != null ? date.toLocalDate() : null);
        tx.setTrangThai(rs.getString("TrangThai"));
        return tx;
    }
}
