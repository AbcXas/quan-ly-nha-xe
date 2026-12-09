package com.nhaxe.dao;

import com.nhaxe.model.GheXe;
import com.nhaxe.model.LoaiXe;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LoaiXeDAO {

    public List<LoaiXe> findAll() throws SQLException {
        String sql = "SELECT MaLoaiXe, TenLoaiXe, SoGhe, SoTang, SoHang, SoDay, TrangThai "
                + "FROM LOAI_XE ORDER BY MaLoaiXe ASC";
        List<LoaiXe> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<LoaiXe> findActive() throws SQLException {
        String sql = "SELECT MaLoaiXe, TenLoaiXe, SoGhe, SoTang, SoHang, SoDay, TrangThai "
                + "FROM LOAI_XE WHERE TrangThai = 1 ORDER BY TenLoaiXe ASC";
        List<LoaiXe> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<LoaiXe> search(String keyword) throws SQLException {
        String sql = "SELECT MaLoaiXe, TenLoaiXe, SoGhe, SoTang, SoHang, SoDay, TrangThai "
                + "FROM LOAI_XE WHERE TenLoaiXe LIKE ? ORDER BY MaLoaiXe ASC";
        List<LoaiXe> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public LoaiXe findById(int maLoaiXe) throws SQLException {
        String sql = "SELECT MaLoaiXe, TenLoaiXe, SoGhe, SoTang, SoHang, SoDay, TrangThai "
                + "FROM LOAI_XE WHERE MaLoaiXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoaiXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByTen(String tenLoaiXe, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT 1 FROM LOAI_XE WHERE LOWER(TenLoaiXe) = LOWER(?)"
                : "SELECT 1 FROM LOAI_XE WHERE LOWER(TenLoaiXe) = LOWER(?) AND MaLoaiXe <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenLoaiXe.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int countSeatsInTemplate(int maLoaiXe) throws SQLException {
        String sql = "SELECT COUNT(*) FROM GHE_XE WHERE MaLoaiXe = ? AND TrangThaiSuDung = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoaiXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<GheXe> findSeatsByLoaiXe(int maLoaiXe) throws SQLException {
        String sql = "SELECT MaGhe, MaLoaiXe, ViTriGhe, Tang, Hang, Day, TrangThaiSuDung "
                + "FROM GHE_XE WHERE MaLoaiXe = ? ORDER BY Tang, Hang, Day, MaGhe";
        List<GheXe> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoaiXe);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GheXe ghe = new GheXe();
                    ghe.setMaGhe(rs.getInt("MaGhe"));
                    ghe.setMaLoaiXe(rs.getInt("MaLoaiXe"));
                    ghe.setViTriGhe(rs.getString("ViTriGhe"));
                    ghe.setTang(rs.getInt("Tang"));
                    ghe.setHang(rs.getInt("Hang"));
                    ghe.setDay(rs.getInt("Day"));
                    ghe.setTrangThaiSuDung(rs.getBoolean("TrangThaiSuDung"));
                    list.add(ghe);
                }
            }
        }
        return list;
    }

    public int insertWithAutoSeats(LoaiXe loaiXe) throws SQLException {
        String insertLoaiSql = "INSERT INTO LOAI_XE (TenLoaiXe, SoGhe, SoTang, SoHang, SoDay, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String insertGheSql = "INSERT INTO GHE_XE (MaLoaiXe, ViTriGhe, Tang, Hang, Day, TrangThaiSuDung) "
                + "VALUES (?, ?, ?, ?, ?, 1)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int generatedId = -1;
            try (PreparedStatement ps = conn.prepareStatement(insertLoaiSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, loaiXe.getTenLoaiXe().trim());
                ps.setInt(2, loaiXe.getSoGhe());
                ps.setInt(3, loaiXe.getSoTang());
                ps.setInt(4, loaiXe.getSoHang());
                ps.setInt(5, loaiXe.getSoDay());
                ps.setBoolean(6, loaiXe.isTrangThai());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        loaiXe.setMaLoaiXe(generatedId);
                    }
                }
            }

            if (generatedId <= 0) {
                throw new SQLException("Không lấy được mã loại xe sau khi thêm.");
            }

            insertDefaultSeats(conn, insertGheSql, loaiXe);
            conn.commit();
            return generatedId;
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

    public boolean update(LoaiXe loaiXe) throws SQLException {
        String sql = "UPDATE LOAI_XE SET TenLoaiXe = ?, SoGhe = ?, SoTang = ?, SoHang = ?, SoDay = ?, TrangThai = ? "
                + "WHERE MaLoaiXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loaiXe.getTenLoaiXe().trim());
            ps.setInt(2, loaiXe.getSoGhe());
            ps.setInt(3, loaiXe.getSoTang());
            ps.setInt(4, loaiXe.getSoHang());
            ps.setInt(5, loaiXe.getSoDay());
            ps.setBoolean(6, loaiXe.isTrangThai());
            ps.setInt(7, loaiXe.getMaLoaiXe());
            return ps.executeUpdate() > 0;
        }
    }

    public void regenerateSeatsIfUnused(LoaiXe loaiXe) throws SQLException {
        String deleteSql = "DELETE FROM GHE_XE WHERE MaLoaiXe = ?";
        String insertGheSql = "INSERT INTO GHE_XE (MaLoaiXe, ViTriGhe, Tang, Hang, Day, TrangThaiSuDung) "
                + "VALUES (?, ?, ?, ?, ?, 1)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                psDel.setInt(1, loaiXe.getMaLoaiXe());
                psDel.executeUpdate();
            }
            insertDefaultSeats(conn, insertGheSql, loaiXe);
            conn.commit();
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

    public boolean delete(int maLoaiXe) throws SQLException {
        String deleteSeatsSql = "DELETE FROM GHE_XE WHERE MaLoaiXe = ?";
        String deleteLoaiSql = "DELETE FROM LOAI_XE WHERE MaLoaiXe = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement psSeats = conn.prepareStatement(deleteSeatsSql)) {
                psSeats.setInt(1, maLoaiXe);
                psSeats.executeUpdate();
            }
            int affected;
            try (PreparedStatement psLoai = conn.prepareStatement(deleteLoaiSql)) {
                psLoai.setInt(1, maLoaiXe);
                affected = psLoai.executeUpdate();
            }
            conn.commit();
            return affected > 0;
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

    private void insertDefaultSeats(Connection conn, String insertGheSql, LoaiXe loaiXe) throws SQLException {
        int totalNeeded = loaiXe.getSoGhe();
        int created = 0;
        try (PreparedStatement psGhe = conn.prepareStatement(insertGheSql)) {
            for (int tang = 1; tang <= loaiXe.getSoTang() && created < totalNeeded; tang++) {
                String prefix = loaiXe.getSoTang() > 1 ? (tang == 1 ? "A" : "B" + (tang > 2 ? tang : "")) : "G";
                int seatIndexOnFloor = 1;
                for (int hang = 1; hang <= loaiXe.getSoHang() && created < totalNeeded; hang++) {
                    for (int day = 1; day <= loaiXe.getSoDay() && created < totalNeeded; day++) {
                        String viTri = prefix + String.format("%02d", seatIndexOnFloor);
                        psGhe.setInt(1, loaiXe.getMaLoaiXe());
                        psGhe.setString(2, viTri);
                        psGhe.setInt(3, tang);
                        psGhe.setInt(4, hang);
                        psGhe.setInt(5, day);
                        psGhe.addBatch();
                        seatIndexOnFloor++;
                        created++;
                    }
                }
            }
            // In case SoGhe > SoTang * SoHang * SoDay, pad remaining seats cleanly
            int extraIndex = created + 1;
            while (created < totalNeeded) {
                String viTri = "G" + String.format("%02d", extraIndex);
                psGhe.setInt(1, loaiXe.getMaLoaiXe());
                psGhe.setString(2, viTri);
                psGhe.setInt(3, loaiXe.getSoTang());
                psGhe.setInt(4, loaiXe.getSoHang());
                psGhe.setInt(5, loaiXe.getSoDay());
                psGhe.addBatch();
                extraIndex++;
                created++;
            }
            psGhe.executeBatch();
        }
    }

    private LoaiXe mapRow(ResultSet rs) throws SQLException {
        LoaiXe lx = new LoaiXe();
        lx.setMaLoaiXe(rs.getInt("MaLoaiXe"));
        lx.setTenLoaiXe(rs.getString("TenLoaiXe"));
        lx.setSoGhe(rs.getInt("SoGhe"));
        lx.setSoTang(rs.getInt("SoTang"));
        lx.setSoHang(rs.getInt("SoHang"));
        lx.setSoDay(rs.getInt("SoDay"));
        lx.setTrangThai(rs.getBoolean("TrangThai"));
        return lx;
    }
}
