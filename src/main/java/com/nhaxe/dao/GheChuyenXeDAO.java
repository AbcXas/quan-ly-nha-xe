package com.nhaxe.dao;

import com.nhaxe.model.GheChuyenXe;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class GheChuyenXeDAO {

    public static final int HOLD_DURATION_MINUTES = 3;

    public static class GheChuyenXeInfo {
        private final GheChuyenXe gheChuyenXe;
        private final String viTriGhe;
        private final int tang;
        private final int hang;
        private final int day;
        private final boolean trangThaiSuDung;

        public GheChuyenXeInfo(GheChuyenXe gheChuyenXe, String viTriGhe, int tang,
                               int hang, int day, boolean trangThaiSuDung) {
            this.gheChuyenXe = gheChuyenXe;
            this.viTriGhe = viTriGhe;
            this.tang = tang;
            this.hang = hang;
            this.day = day;
            this.trangThaiSuDung = trangThaiSuDung;
        }

        public GheChuyenXe getGheChuyenXe() {
            return gheChuyenXe;
        }

        public String getViTriGhe() {
            return viTriGhe;
        }

        public int getTang() {
            return tang;
        }

        public int getHang() {
            return hang;
        }

        public int getDay() {
            return day;
        }

        public boolean isTrangThaiSuDung() {
            return trangThaiSuDung;
        }
    }

    public int releaseExpiredHolds() throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            int released = releaseExpiredHolds(conn);
            conn.commit();
            return released;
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

    public int releaseExpiredHolds(Connection conn) throws SQLException {
        String sql = "UPDATE GHE_CHUYEN_XE "
                + "SET TrangThaiGhe = 'TRONG', ThoiDiemHetHanGiu = NULL "
                + "WHERE TrangThaiGhe = 'DANG_GIU' "
                + "AND ThoiDiemHetHanGiu IS NOT NULL "
                + "AND ThoiDiemHetHanGiu <= ?";
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(now));
            return ps.executeUpdate();
        }
    }

    public List<GheChuyenXeInfo> findSeatMapByChuyenXe(int maChuyenXe) throws SQLException {
        String sql = "SELECT gc.MaGheChuyen, gc.MaChuyenXe, gc.MaGhe, gc.TrangThaiGhe, gc.ThoiDiemHetHanGiu, "
                + "gx.ViTriGhe, gx.Tang, gx.Hang, gx.Day, gx.TrangThaiSuDung "
                + "FROM GHE_CHUYEN_XE gc "
                + "INNER JOIN GHE_XE gx ON gc.MaGhe = gx.MaGhe "
                + "WHERE gc.MaChuyenXe = ? "
                + "ORDER BY gc.MaGheChuyen ASC";

        List<GheChuyenXeInfo> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            releaseExpiredHolds(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, maChuyenXe);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new GheChuyenXeInfo(
                                mapRow(rs),
                                rs.getString("ViTriGhe"),
                                rs.getInt("Tang"),
                                rs.getInt("Hang"),
                                rs.getInt("Day"),
                                rs.getBoolean("TrangThaiSuDung")
                        ));
                    }
                }
            }

            conn.commit();
            return list;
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

    public GheChuyenXe findById(long maGheChuyen) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findById(conn, maGheChuyen);
        }
    }

    public GheChuyenXe findById(Connection conn, long maGheChuyen) throws SQLException {
        String sql = "SELECT MaGheChuyen, MaChuyenXe, MaGhe, TrangThaiGhe, ThoiDiemHetHanGiu "
                + "FROM GHE_CHUYEN_XE WHERE MaGheChuyen = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, maGheChuyen);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public GheChuyenXe holdSeat(long maGheChuyen) throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String lockSql = "SELECT gc.MaGheChuyen, gc.MaChuyenXe, gc.MaGhe, gc.TrangThaiGhe, gc.ThoiDiemHetHanGiu, "
                + "cx.TrangThai AS TrangThaiChuyen "
                + "FROM GHE_CHUYEN_XE gc "
                + "INNER JOIN CHUYEN_XE cx ON gc.MaChuyenXe = cx.MaChuyenXe "
                + "WHERE gc.MaGheChuyen = ? FOR UPDATE";
        String updateSql = "UPDATE GHE_CHUYEN_XE "
                + "SET TrangThaiGhe = 'DANG_GIU', ThoiDiemHetHanGiu = ? "
                + "WHERE MaGheChuyen = ? AND TrangThaiGhe = 'TRONG'";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            releaseExpiredHolds(conn);

            GheChuyenXe seat = null;
            String trangThaiChuyen = null;
            try (PreparedStatement psLock = conn.prepareStatement(lockSql)) {
                psLock.setLong(1, maGheChuyen);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (rs.next()) {
                        seat = mapRow(rs);
                        trangThaiChuyen = rs.getString("TrangThaiChuyen");
                    }
                }
            }

            if (seat == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy ghế chuyến xe được chọn.");
            }
            if (!"Chờ xuất bến".equalsIgnoreCase(trangThaiChuyen)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Chuyến xe đang ở trạng thái '" + trangThaiChuyen + "', không thể giữ ghế bán vé.");
            }
            if (!"TRONG".equals(seat.getTrangThaiGhe())) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Ghế này hiện không trống (trạng thái: " + seat.getTrangThaiGhe() + ").");
            }

            LocalDateTime expiry = LocalDateTime.now().plusMinutes(HOLD_DURATION_MINUTES).truncatedTo(ChronoUnit.SECONDS);
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setTimestamp(1, Timestamp.valueOf(expiry));
                psUpdate.setLong(2, maGheChuyen);
                int updated = psUpdate.executeUpdate();
                if (updated == 0) {
                    throw new ChuyenXeDAO.BusinessRuleException("Không thể giữ ghế, vui lòng tải lại sơ đồ.");
                }
            }

            seat.setTrangThaiGhe("DANG_GIU");
            seat.setThoiDiemHetHanGiu(expiry);

            conn.commit();
            return seat;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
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

    public boolean releaseHeldSeat(long maGheChuyen, LocalDateTime expectedExpiry) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int affected;
            if (expectedExpiry != null) {
                String sql = "UPDATE GHE_CHUYEN_XE "
                        + "SET TrangThaiGhe = 'TRONG', ThoiDiemHetHanGiu = NULL "
                        + "WHERE MaGheChuyen = ? AND TrangThaiGhe = 'DANG_GIU' AND ThoiDiemHetHanGiu = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, maGheChuyen);
                    ps.setTimestamp(2, Timestamp.valueOf(expectedExpiry.truncatedTo(ChronoUnit.SECONDS)));
                    affected = ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE GHE_CHUYEN_XE "
                        + "SET TrangThaiGhe = 'TRONG', ThoiDiemHetHanGiu = NULL "
                        + "WHERE MaGheChuyen = ? AND TrangThaiGhe = 'DANG_GIU'";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, maGheChuyen);
                    affected = ps.executeUpdate();
                }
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

    private GheChuyenXe mapRow(ResultSet rs) throws SQLException {
        GheChuyenXe gc = new GheChuyenXe();
        gc.setMaGheChuyen(rs.getLong("MaGheChuyen"));
        gc.setMaChuyenXe(rs.getInt("MaChuyenXe"));
        gc.setMaGhe(rs.getInt("MaGhe"));
        gc.setTrangThaiGhe(rs.getString("TrangThaiGhe"));
        Timestamp ts = rs.getTimestamp("ThoiDiemHetHanGiu");
        gc.setThoiDiemHetHanGiu(ts != null ? ts.toLocalDateTime() : null);
        return gc;
    }
}
