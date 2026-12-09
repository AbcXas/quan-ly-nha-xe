package com.nhaxe.dao;

import com.nhaxe.model.LichSuVe;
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

public class LichSuVeDAO {

    public long insert(Connection conn, LichSuVe ls) throws SQLException {
        String sql = "INSERT INTO LICH_SU_VE "
                + "(MaVe, TenDangNhap, LoaiThaoTac, ThoiDiem, LyDo, ThongTinCu, ThongTinMoi) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ls.getMaVe());
            ps.setString(2, ls.getTenDangNhap());
            ps.setString(3, ls.getLoaiThaoTac());
            LocalDateTime thoiDiem = ls.getThoiDiem() != null ? ls.getThoiDiem() : LocalDateTime.now();
            ps.setTimestamp(4, Timestamp.valueOf(thoiDiem));
            if (ls.getLyDo() != null && !ls.getLyDo().trim().isEmpty()) {
                ps.setString(5, ls.getLyDo().trim());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            if (ls.getThongTinCu() != null) {
                ps.setString(6, ls.getThongTinCu());
            } else {
                ps.setNull(6, Types.LONGVARCHAR);
            }
            if (ls.getThongTinMoi() != null) {
                ps.setString(7, ls.getThongTinMoi());
            } else {
                ps.setNull(7, Types.LONGVARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    ls.setMaLichSu(id);
                    return id;
                }
            }
        }
        return -1L;
    }

    public List<LichSuVe> findByMaVe(int maVe) throws SQLException {
        String sql = "SELECT MaLichSu, MaVe, TenDangNhap, LoaiThaoTac, ThoiDiem, LyDo, ThongTinCu, ThongTinMoi "
                + "FROM LICH_SU_VE WHERE MaVe = ? ORDER BY MaLichSu ASC";
        List<LichSuVe> list = new ArrayList<>();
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

    public List<LichSuVe> findAll() throws SQLException {
        String sql = "SELECT MaLichSu, MaVe, TenDangNhap, LoaiThaoTac, ThoiDiem, LyDo, ThongTinCu, ThongTinMoi "
                + "FROM LICH_SU_VE ORDER BY MaLichSu ASC";
        List<LichSuVe> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private LichSuVe mapRow(ResultSet rs) throws SQLException {
        LichSuVe ls = new LichSuVe();
        ls.setMaLichSu(rs.getLong("MaLichSu"));
        ls.setMaVe(rs.getInt("MaVe"));
        ls.setTenDangNhap(rs.getString("TenDangNhap"));
        ls.setLoaiThaoTac(rs.getString("LoaiThaoTac"));
        Timestamp ts = rs.getTimestamp("ThoiDiem");
        ls.setThoiDiem(ts != null ? ts.toLocalDateTime() : null);
        ls.setLyDo(rs.getString("LyDo"));
        ls.setThongTinCu(rs.getString("ThongTinCu"));
        ls.setThongTinMoi(rs.getString("ThongTinMoi"));
        return ls;
    }
}
