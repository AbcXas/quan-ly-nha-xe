package com.nhaxe.dao;

import com.nhaxe.model.Xe;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class XeDAO {

    public static class XeInfo {
        private final Xe xe;
        private final String tenLoaiXe;
        private final int soGhe;

        public XeInfo(Xe xe, String tenLoaiXe, int soGhe) {
            this.xe = xe;
            this.tenLoaiXe = tenLoaiXe;
            this.soGhe = soGhe;
        }

        public Xe getXe() {
            return xe;
        }

        public String getTenLoaiXe() {
            return tenLoaiXe;
        }

        public int getSoGhe() {
            return soGhe;
        }
    }

    public List<Xe> findAll() throws SQLException {
        String sql = "SELECT BienSoXe, MaLoaiXe, HangXe, NamSanXuat, TrangThai "
                + "FROM XE ORDER BY BienSoXe ASC";
        List<Xe> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<XeInfo> findAllWithLoaiXe() throws SQLException {
        return search(null, null);
    }

    public List<XeInfo> search(String keyword, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT x.BienSoXe, x.MaLoaiXe, x.HangXe, x.NamSanXuat, x.TrangThai, "
                + "lx.TenLoaiXe, lx.SoGhe "
                + "FROM XE x "
                + "INNER JOIN LOAI_XE lx ON x.MaLoaiXe = lx.MaLoaiXe "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (x.BienSoXe LIKE ? OR x.HangXe LIKE ? OR lx.TenLoaiXe LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND x.TrangThai = ? ");
            params.add(trangThai.trim());
        }

        sql.append("ORDER BY x.BienSoXe ASC");

        List<XeInfo> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Xe xe = mapRow(rs);
                    String tenLoaiXe = rs.getString("TenLoaiXe");
                    int soGhe = rs.getInt("SoGhe");
                    list.add(new XeInfo(xe, tenLoaiXe, soGhe));
                }
            }
        }
        return list;
    }

    public Xe findByBienSo(String bienSoXe) throws SQLException {
        String sql = "SELECT BienSoXe, MaLoaiXe, HangXe, NamSanXuat, TrangThai FROM XE WHERE BienSoXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSoXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Xe findByBienSo(Connection conn, String bienSoXe) throws SQLException {
        String sql = "SELECT BienSoXe, MaLoaiXe, HangXe, NamSanXuat, TrangThai FROM XE WHERE BienSoXe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSoXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean exists(String bienSoXe) throws SQLException {
        String sql = "SELECT 1 FROM XE WHERE BienSoXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSoXe);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Xe xe) throws SQLException {
        String sql = "INSERT INTO XE (BienSoXe, MaLoaiXe, HangXe, NamSanXuat, TrangThai) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, xe.getBienSoXe());
            ps.setInt(2, xe.getMaLoaiXe());
            if (xe.getHangXe() != null && !xe.getHangXe().trim().isEmpty()) {
                ps.setString(3, xe.getHangXe().trim());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            if (xe.getNamSanXuat() != null) {
                ps.setInt(4, xe.getNamSanXuat());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, xe.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Xe xe) throws SQLException {
        String sql = "UPDATE XE SET MaLoaiXe = ?, HangXe = ?, NamSanXuat = ?, TrangThai = ? WHERE BienSoXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, xe.getMaLoaiXe());
            if (xe.getHangXe() != null && !xe.getHangXe().trim().isEmpty()) {
                ps.setString(2, xe.getHangXe().trim());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            if (xe.getNamSanXuat() != null) {
                ps.setInt(3, xe.getNamSanXuat());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, xe.getTrangThai());
            ps.setString(5, xe.getBienSoXe());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String bienSoXe) throws SQLException {
        String sql = "DELETE FROM XE WHERE BienSoXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSoXe);
            return ps.executeUpdate() > 0;
        }
    }

    private Xe mapRow(ResultSet rs) throws SQLException {
        Xe xe = new Xe();
        xe.setBienSoXe(rs.getString("BienSoXe"));
        xe.setMaLoaiXe(rs.getInt("MaLoaiXe"));
        xe.setHangXe(rs.getString("HangXe"));
        xe.setNamSanXuat(extractYear(rs.getObject("NamSanXuat")));
        xe.setTrangThai(rs.getString("TrangThai"));
        return xe;
    }

    private Integer extractYear(Object rawYear) {
        if (rawYear == null) {
            return null;
        }
        if (rawYear instanceof Number) {
            return ((Number) rawYear).intValue();
        }
        if (rawYear instanceof Date) {
            return ((Date) rawYear).toLocalDate().getYear();
        }
        String text = rawYear.toString().trim();
        if (text.length() >= 4) {
            return Integer.parseInt(text.substring(0, 4));
        }
        return Integer.parseInt(text);
    }
}
