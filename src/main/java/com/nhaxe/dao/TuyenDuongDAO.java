package com.nhaxe.dao;

import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TuyenDuongDAO {

    public List<TuyenDuong> findAll() throws SQLException {
        return search(null, null);
    }

    public List<TuyenDuong> findActive() throws SQLException {
        String sql = "SELECT MaTuyen, DiemDi, DiemDen, QuangDuong, ThoiGianDuKien, GiaVeNiemYet, TrangThai "
                + "FROM TUYEN_DUONG WHERE TrangThai = 'Hoạt động' ORDER BY DiemDi ASC, DiemDen ASC";
        List<TuyenDuong> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<TuyenDuong> search(String keyword, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaTuyen, DiemDi, DiemDen, QuangDuong, ThoiGianDuKien, GiaVeNiemYet, TrangThai "
                + "FROM TUYEN_DUONG WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (DiemDi LIKE ? OR DiemDen LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND TrangThai = ? ");
            params.add(trangThai.trim());
        }

        sql.append("ORDER BY MaTuyen ASC");

        List<TuyenDuong> list = new ArrayList<>();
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

    public TuyenDuong findById(int maTuyen) throws SQLException {
        String sql = "SELECT MaTuyen, DiemDi, DiemDen, QuangDuong, ThoiGianDuKien, GiaVeNiemYet, TrangThai "
                + "FROM TUYEN_DUONG WHERE MaTuyen = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTuyen);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsRoute(String diemDi, String diemDen, Integer excludeMaTuyen) throws SQLException {
        String sql = excludeMaTuyen == null
                ? "SELECT 1 FROM TUYEN_DUONG WHERE LOWER(DiemDi) = LOWER(?) AND LOWER(DiemDen) = LOWER(?)"
                : "SELECT 1 FROM TUYEN_DUONG WHERE LOWER(DiemDi) = LOWER(?) AND LOWER(DiemDen) = LOWER(?) AND MaTuyen <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, diemDi.trim());
            ps.setString(2, diemDen.trim());
            if (excludeMaTuyen != null) {
                ps.setInt(3, excludeMaTuyen);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(TuyenDuong tuyen) throws SQLException {
        String sql = "INSERT INTO TUYEN_DUONG (DiemDi, DiemDen, QuangDuong, ThoiGianDuKien, GiaVeNiemYet, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindParams(ps, tuyen);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    tuyen.setMaTuyen(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(TuyenDuong tuyen) throws SQLException {
        String sql = "UPDATE TUYEN_DUONG SET DiemDi = ?, DiemDen = ?, QuangDuong = ?, ThoiGianDuKien = ?, "
                + "GiaVeNiemYet = ?, TrangThai = ? WHERE MaTuyen = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, tuyen);
            ps.setInt(7, tuyen.getMaTuyen());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int maTuyen) throws SQLException {
        String sql = "DELETE FROM TUYEN_DUONG WHERE MaTuyen = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTuyen);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindParams(PreparedStatement ps, TuyenDuong tuyen) throws SQLException {
        ps.setString(1, tuyen.getDiemDi().trim());
        ps.setString(2, tuyen.getDiemDen().trim());
        BigDecimal quangDuong = tuyen.getQuangDuong();
        if (quangDuong != null) {
            ps.setBigDecimal(3, quangDuong);
        } else {
            ps.setNull(3, Types.DECIMAL);
        }
        ps.setInt(4, tuyen.getThoiGianDuKien());
        ps.setBigDecimal(5, tuyen.getGiaVeNiemYet());
        ps.setString(6, tuyen.getTrangThai());
    }

    private TuyenDuong mapRow(ResultSet rs) throws SQLException {
        TuyenDuong td = new TuyenDuong();
        td.setMaTuyen(rs.getInt("MaTuyen"));
        td.setDiemDi(rs.getString("DiemDi"));
        td.setDiemDen(rs.getString("DiemDen"));
        td.setQuangDuong(rs.getBigDecimal("QuangDuong"));
        td.setThoiGianDuKien(rs.getInt("ThoiGianDuKien"));
        td.setGiaVeNiemYet(rs.getBigDecimal("GiaVeNiemYet"));
        td.setTrangThai(rs.getString("TrangThai"));
        return td;
    }
}
