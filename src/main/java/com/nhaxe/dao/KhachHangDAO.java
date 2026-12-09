package com.nhaxe.dao;

import com.nhaxe.model.KhachHang;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {

    public List<KhachHang> findAll() throws SQLException {
        return search(null);
    }

    public List<KhachHang> search(String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaKhachHang, HoTen, SoDienThoai, Email, DiaChi FROM KHACH_HANG WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (HoTen LIKE ? OR SoDienThoai LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY MaKhachHang ASC");

        List<KhachHang> list = new ArrayList<>();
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

    public KhachHang findById(int maKhachHang) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findById(conn, maKhachHang);
        }
    }

    public KhachHang findById(Connection conn, int maKhachHang) throws SQLException {
        String sql = "SELECT MaKhachHang, HoTen, SoDienThoai, Email, DiaChi FROM KHACH_HANG WHERE MaKhachHang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhachHang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public KhachHang findBySoDienThoai(String soDienThoai) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findBySoDienThoai(conn, soDienThoai);
        }
    }

    public KhachHang findBySoDienThoai(Connection conn, String soDienThoai) throws SQLException {
        if (soDienThoai == null || soDienThoai.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT MaKhachHang, HoTen, SoDienThoai, Email, DiaChi "
                + "FROM KHACH_HANG WHERE SoDienThoai = ? ORDER BY MaKhachHang ASC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soDienThoai.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(KhachHang kh) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            int id = insert(conn, kh);
            conn.commit();
            return id;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public int insert(Connection conn, KhachHang kh) throws SQLException {
        String sql = "INSERT INTO KHACH_HANG (HoTen, SoDienThoai, Email, DiaChi) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindParams(ps, kh);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    kh.setMaKhachHang(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(KhachHang kh) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            boolean ok = update(conn, kh);
            conn.commit();
            return ok;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public boolean update(Connection conn, KhachHang kh) throws SQLException {
        String sql = "UPDATE KHACH_HANG SET HoTen = ?, SoDienThoai = ?, Email = ?, DiaChi = ? WHERE MaKhachHang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, kh);
            ps.setInt(5, kh.getMaKhachHang());
            return ps.executeUpdate() > 0;
        }
    }

    public int saveOrUpdateBySoDienThoai(Connection conn, KhachHang kh) throws SQLException {
        String sdt = kh.getSoDienThoai().trim();
        KhachHang existing = findBySoDienThoai(conn, sdt);
        if (existing == null) {
            return insert(conn, kh);
        }

        existing.setHoTen(kh.getHoTen().trim());
        existing.setSoDienThoai(sdt);
        if (kh.getEmail() != null && !kh.getEmail().trim().isEmpty()) {
            existing.setEmail(kh.getEmail().trim());
        }
        if (kh.getDiaChi() != null && !kh.getDiaChi().trim().isEmpty()) {
            existing.setDiaChi(kh.getDiaChi().trim());
        }
        update(conn, existing);
        kh.setMaKhachHang(existing.getMaKhachHang());
        return existing.getMaKhachHang();
    }

    private void bindParams(PreparedStatement ps, KhachHang kh) throws SQLException {
        ps.setString(1, kh.getHoTen().trim());
        ps.setString(2, kh.getSoDienThoai().trim());
        if (kh.getEmail() != null && !kh.getEmail().trim().isEmpty()) {
            ps.setString(3, kh.getEmail().trim());
        } else {
            ps.setNull(3, Types.VARCHAR);
        }
        if (kh.getDiaChi() != null && !kh.getDiaChi().trim().isEmpty()) {
            ps.setString(4, kh.getDiaChi().trim());
        } else {
            ps.setNull(4, Types.VARCHAR);
        }
    }

    private KhachHang mapRow(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang();
        kh.setMaKhachHang(rs.getInt("MaKhachHang"));
        kh.setHoTen(rs.getString("HoTen"));
        kh.setSoDienThoai(rs.getString("SoDienThoai"));
        kh.setEmail(rs.getString("Email"));
        kh.setDiaChi(rs.getString("DiaChi"));
        return kh;
    }
}
