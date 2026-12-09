package com.nhaxe.dao;

import com.nhaxe.model.PhuXe;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PhuXeDAO {

    public List<PhuXe> findAll() throws SQLException {
        return search(null, null);
    }

    public List<PhuXe> search(String keyword, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaPhuXe, HoTen, SoCCCD, SoDienThoai, TrangThai FROM PHU_XE WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (HoTen LIKE ? OR SoCCCD LIKE ? OR SoDienThoai LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND TrangThai = ? ");
            params.add(trangThai.trim());
        }

        sql.append("ORDER BY MaPhuXe ASC");

        List<PhuXe> list = new ArrayList<>();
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

    public PhuXe findById(int maPhuXe) throws SQLException {
        String sql = "SELECT MaPhuXe, HoTen, SoCCCD, SoDienThoai, TrangThai FROM PHU_XE WHERE MaPhuXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhuXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public PhuXe findById(Connection conn, int maPhuXe) throws SQLException {
        String sql = "SELECT MaPhuXe, HoTen, SoCCCD, SoDienThoai, TrangThai FROM PHU_XE WHERE MaPhuXe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhuXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByCCCD(String soCCCD, Integer excludeMaPhuXe) throws SQLException {
        String sql = excludeMaPhuXe == null
                ? "SELECT 1 FROM PHU_XE WHERE SoCCCD = ?"
                : "SELECT 1 FROM PHU_XE WHERE SoCCCD = ? AND MaPhuXe <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soCCCD.trim());
            if (excludeMaPhuXe != null) {
                ps.setInt(2, excludeMaPhuXe);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(PhuXe phuXe) throws SQLException {
        String sql = "INSERT INTO PHU_XE (HoTen, SoCCCD, SoDienThoai, TrangThai) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, phuXe.getHoTen().trim());
            ps.setString(2, phuXe.getSoCCCD().trim());
            ps.setString(3, phuXe.getSoDienThoai().trim());
            ps.setString(4, phuXe.getTrangThai());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    phuXe.setMaPhuXe(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(PhuXe phuXe) throws SQLException {
        String sql = "UPDATE PHU_XE SET HoTen = ?, SoCCCD = ?, SoDienThoai = ?, TrangThai = ? WHERE MaPhuXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phuXe.getHoTen().trim());
            ps.setString(2, phuXe.getSoCCCD().trim());
            ps.setString(3, phuXe.getSoDienThoai().trim());
            ps.setString(4, phuXe.getTrangThai());
            ps.setInt(5, phuXe.getMaPhuXe());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int maPhuXe) throws SQLException {
        String sql = "DELETE FROM PHU_XE WHERE MaPhuXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhuXe);
            return ps.executeUpdate() > 0;
        }
    }

    private PhuXe mapRow(ResultSet rs) throws SQLException {
        PhuXe px = new PhuXe();
        px.setMaPhuXe(rs.getInt("MaPhuXe"));
        px.setHoTen(rs.getString("HoTen"));
        px.setSoCCCD(rs.getString("SoCCCD"));
        px.setSoDienThoai(rs.getString("SoDienThoai"));
        px.setTrangThai(rs.getString("TrangThai"));
        return px;
    }
}
