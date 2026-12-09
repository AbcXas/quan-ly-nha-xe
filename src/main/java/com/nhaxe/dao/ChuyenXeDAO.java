package com.nhaxe.dao;

import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.model.TaiXe;
import com.nhaxe.model.Xe;
import com.nhaxe.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ChuyenXeDAO {

    private static final DateTimeFormatter LOG_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static class ChuyenXeInfo {
        private final ChuyenXe chuyenXe;
        private final String tenTuyen;
        private final String tenLoaiXe;
        private final String hoTenTaiXe;
        private final String hoTenPhuXe;
        private final int tongGhe;
        private final int gheTrong;

        public ChuyenXeInfo(ChuyenXe chuyenXe, String tenTuyen, String tenLoaiXe,
                            String hoTenTaiXe, String hoTenPhuXe, int tongGhe, int gheTrong) {
            this.chuyenXe = chuyenXe;
            this.tenTuyen = tenTuyen;
            this.tenLoaiXe = tenLoaiXe;
            this.hoTenTaiXe = hoTenTaiXe;
            this.hoTenPhuXe = hoTenPhuXe;
            this.tongGhe = tongGhe;
            this.gheTrong = gheTrong;
        }

        public ChuyenXe getChuyenXe() {
            return chuyenXe;
        }

        public String getTenTuyen() {
            return tenTuyen;
        }

        public String getTenLoaiXe() {
            return tenLoaiXe;
        }

        public String getHoTenTaiXe() {
            return hoTenTaiXe;
        }

        public String getHoTenPhuXe() {
            return hoTenPhuXe;
        }

        public int getTongGhe() {
            return tongGhe;
        }

        public int getGheTrong() {
            return gheTrong;
        }
    }

    public static class BusinessRuleException extends Exception {
        public BusinessRuleException(String message) {
            super(message);
        }
    }

    private static final String SELECT_INFO_SQL =
            "SELECT cx.MaChuyenXe, cx.MaTuyen, cx.BienSoXe, cx.MaTaiXe, cx.MaPhuXe, "
            + "cx.ThoiGianXuatBen, cx.ThoiGianDuKienDen, cx.GiaVeThucTe, cx.TrangThai, "
            + "CONCAT(td.DiemDi, ' -> ', td.DiemDen) AS TenTuyen, "
            + "lx.TenLoaiXe, "
            + "tx.HoTen AS HoTenTaiXe, "
            + "px.HoTen AS HoTenPhuXe, "
            + "(SELECT COUNT(*) FROM GHE_CHUYEN_XE gc WHERE gc.MaChuyenXe = cx.MaChuyenXe) AS TongGhe, "
            + "(SELECT COUNT(*) FROM GHE_CHUYEN_XE gc WHERE gc.MaChuyenXe = cx.MaChuyenXe AND gc.TrangThaiGhe = 'TRONG') AS GheTrong "
            + "FROM CHUYEN_XE cx "
            + "INNER JOIN TUYEN_DUONG td ON cx.MaTuyen = td.MaTuyen "
            + "INNER JOIN XE x ON cx.BienSoXe = x.BienSoXe "
            + "INNER JOIN LOAI_XE lx ON x.MaLoaiXe = lx.MaLoaiXe "
            + "INNER JOIN TAI_XE tx ON cx.MaTaiXe = tx.MaTaiXe "
            + "LEFT JOIN PHU_XE px ON cx.MaPhuXe = px.MaPhuXe ";

    public List<ChuyenXeInfo> findAll() throws SQLException {
        return search(null, null, null, null, null);
    }

    public List<ChuyenXeInfo> search(Integer maTuyen, LocalDate tuNgay, LocalDate denNgay,
                                     String trangThai, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_INFO_SQL + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (maTuyen != null && maTuyen > 0) {
            sql.append("AND cx.MaTuyen = ? ");
            params.add(maTuyen);
        }

        if (tuNgay != null) {
            sql.append("AND cx.ThoiGianXuatBen >= ? ");
            params.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
        }

        if (denNgay != null) {
            sql.append("AND cx.ThoiGianXuatBen < ? ");
            params.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND cx.TrangThai = ? ");
            params.add(trangThai.trim());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append("AND (cx.BienSoXe LIKE ? OR td.DiemDi LIKE ? OR td.DiemDen LIKE ? "
                    + "OR tx.HoTen LIKE ? OR IFNULL(px.HoTen, '') LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY cx.MaChuyenXe ASC");
        return executeInfoQuery(sql.toString(), params);
    }

    public List<ChuyenXeInfo> searchForLookup(Integer maChuyenXe, String diemDi, String diemDen,
                                              LocalDate ngayKhoiHanh, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_INFO_SQL + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (maChuyenXe != null && maChuyenXe > 0) {
            sql.append("AND cx.MaChuyenXe = ? ");
            params.add(maChuyenXe);
        }

        if (diemDi != null && !diemDi.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(diemDi.trim())) {
            sql.append("AND td.DiemDi LIKE ? ");
            params.add("%" + diemDi.trim() + "%");
        }

        if (diemDen != null && !diemDen.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(diemDen.trim())) {
            sql.append("AND td.DiemDen LIKE ? ");
            params.add("%" + diemDen.trim() + "%");
        }

        if (ngayKhoiHanh != null) {
            sql.append("AND cx.ThoiGianXuatBen >= ? AND cx.ThoiGianXuatBen < ? ");
            params.add(Timestamp.valueOf(ngayKhoiHanh.atStartOfDay()));
            params.add(Timestamp.valueOf(ngayKhoiHanh.plusDays(1).atStartOfDay()));
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND cx.TrangThai = ? ");
            params.add(trangThai.trim());
        }

        sql.append("ORDER BY cx.MaChuyenXe ASC");
        return executeInfoQuery(sql.toString(), params);
    }

    public ChuyenXeInfo findInfoById(int maChuyenXe) throws SQLException {
        String sql = SELECT_INFO_SQL + "WHERE cx.MaChuyenXe = ?";
        List<Object> params = new ArrayList<>();
        params.add(maChuyenXe);
        List<ChuyenXeInfo> result = executeInfoQuery(sql, params);
        return result.isEmpty() ? null : result.get(0);
    }

    private List<ChuyenXeInfo> executeInfoQuery(String sql, List<Object> params) throws SQLException {
        List<ChuyenXeInfo> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChuyenXe cx = mapRow(rs);
                    list.add(new ChuyenXeInfo(
                            cx,
                            rs.getString("TenTuyen"),
                            rs.getString("TenLoaiXe"),
                            rs.getString("HoTenTaiXe"),
                            rs.getString("HoTenPhuXe"),
                            rs.getInt("TongGhe"),
                            rs.getInt("GheTrong")
                    ));
                }
            }
        }
        return list;
    }

    public ChuyenXe findById(int maChuyenXe) throws SQLException {
        String sql = "SELECT MaChuyenXe, MaTuyen, BienSoXe, MaTaiXe, MaPhuXe, "
                + "ThoiGianXuatBen, ThoiGianDuKienDen, GiaVeThucTe, TrangThai "
                + "FROM CHUYEN_XE WHERE MaChuyenXe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maChuyenXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insertWithSeats(ChuyenXe chuyenXe, String username)
            throws SQLException, BusinessRuleException {
        String insertChuyenSql = "INSERT INTO CHUYEN_XE "
                + "(MaTuyen, BienSoXe, MaTaiXe, MaPhuXe, ThoiGianXuatBen, ThoiGianDuKienDen, GiaVeThucTe, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String selectSeatsSql = "SELECT MaGhe FROM GHE_XE WHERE MaLoaiXe = ? AND TrangThaiSuDung = 1 "
                + "ORDER BY Tang ASC, Hang ASC, Day ASC, MaGhe ASC";
        String insertSeatTripSql = "INSERT INTO GHE_CHUYEN_XE (MaChuyenXe, MaGhe, TrangThaiGhe, ThoiDiemHetHanGiu) "
                + "VALUES (?, ?, 'TRONG', NULL)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Xe xe = validateScheduleConstraints(conn, chuyenXe, null);

            List<Integer> seatIds = new ArrayList<>();
            try (PreparedStatement psSeats = conn.prepareStatement(selectSeatsSql)) {
                psSeats.setInt(1, xe.getMaLoaiXe());
                try (ResultSet rsSeats = psSeats.executeQuery()) {
                    while (rsSeats.next()) {
                        seatIds.add(rsSeats.getInt("MaGhe"));
                    }
                }
            }

            if (seatIds.isEmpty()) {
                throw new BusinessRuleException(
                        "Loại xe của xe '" + xe.getBienSoXe() + "' chưa có ghế khả dụng trong bảng GHE_XE.");
            }

            int maChuyenXe = -1;
            try (PreparedStatement psInsert = conn.prepareStatement(insertChuyenSql, Statement.RETURN_GENERATED_KEYS)) {
                bindChuyenXeParams(psInsert, chuyenXe);
                psInsert.executeUpdate();
                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        maChuyenXe = keys.getInt(1);
                        chuyenXe.setMaChuyenXe(maChuyenXe);
                    }
                }
            }

            if (maChuyenXe <= 0) {
                throw new SQLException("Không lấy được mã chuyến xe sau khi thêm.");
            }

            try (PreparedStatement psBatch = conn.prepareStatement(insertSeatTripSql)) {
                for (Integer maGhe : seatIds) {
                    psBatch.setInt(1, maChuyenXe);
                    psBatch.setInt(2, maGhe);
                    psBatch.addBatch();
                }
                psBatch.executeBatch();
            }

            writeLog(conn, username, "LAP_LICH_CHUYEN", String.valueOf(maChuyenXe),
                    "Tạo chuyến xe #" + maChuyenXe + " (Xe " + chuyenXe.getBienSoXe()
                            + ", xuất bến " + chuyenXe.getThoiGianXuatBen().format(LOG_FMT)
                            + "), sinh " + seatIds.size() + " ghế.");

            conn.commit();
            return maChuyenXe;
        } catch (BusinessRuleException | SQLException e) {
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

    public boolean updateChuyenXe(ChuyenXe chuyenXe, String username)
            throws SQLException, BusinessRuleException {
        String updateSql = "UPDATE CHUYEN_XE SET MaTuyen = ?, BienSoXe = ?, MaTaiXe = ?, MaPhuXe = ?, "
                + "ThoiGianXuatBen = ?, ThoiGianDuKienDen = ?, GiaVeThucTe = ?, TrangThai = ? "
                + "WHERE MaChuyenXe = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            ChuyenXe existing = findById(conn, chuyenXe.getMaChuyenXe());
            if (existing == null) {
                throw new BusinessRuleException("Không tìm thấy chuyến xe cần cập nhật.");
            }

            if (!"Đã hủy".equalsIgnoreCase(chuyenXe.getTrangThai())) {
                validateScheduleConstraints(conn, chuyenXe, chuyenXe.getMaChuyenXe());
            }

            if (!existing.getBienSoXe().equals(chuyenXe.getBienSoXe()) && hasBookedOrHeldSeats(conn, chuyenXe.getMaChuyenXe())) {
                throw new BusinessRuleException(
                        "Không thể đổi xe cho chuyến đã có ghế được giữ hoặc đã bán vé.");
            }

            int affected;
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                bindChuyenXeParams(ps, chuyenXe);
                ps.setInt(9, chuyenXe.getMaChuyenXe());
                affected = ps.executeUpdate();
            }

            if (!existing.getBienSoXe().equals(chuyenXe.getBienSoXe())) {
                syncSeatsOnVehicleChange(conn, chuyenXe.getMaChuyenXe(), chuyenXe.getBienSoXe());
            }

            writeLog(conn, username, "CAP_NHAT_CHUYEN", String.valueOf(chuyenXe.getMaChuyenXe()),
                    "Cập nhật chuyến xe #" + chuyenXe.getMaChuyenXe()
                            + " (Xe " + chuyenXe.getBienSoXe() + ", trạng thái " + chuyenXe.getTrangThai() + ").");

            conn.commit();
            return affected > 0;
        } catch (BusinessRuleException | SQLException e) {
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

    public boolean deleteChuyenXe(int maChuyenXe, String username)
            throws SQLException, BusinessRuleException {
        String checkTicketsSql = "SELECT 1 FROM VE_XE vx "
                + "INNER JOIN GHE_CHUYEN_XE gc ON vx.MaGheChuyen = gc.MaGheChuyen "
                + "WHERE gc.MaChuyenXe = ? LIMIT 1";
        String deleteSeatsSql = "DELETE FROM GHE_CHUYEN_XE WHERE MaChuyenXe = ?";
        String deleteTripSql = "DELETE FROM CHUYEN_XE WHERE MaChuyenXe = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psCheck = conn.prepareStatement(checkTicketsSql)) {
                psCheck.setInt(1, maChuyenXe);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new BusinessRuleException(
                                "Chuyến xe đã phát sinh vé nên không thể xóa. Hãy chuyển trạng thái sang 'Đã hủy'.");
                    }
                }
            }

            if (hasBookedOrHeldSeats(conn, maChuyenXe)) {
                throw new BusinessRuleException(
                        "Chuyến xe đang có ghế được giữ hoặc đã bán nên không thể xóa.");
            }

            try (PreparedStatement psDelSeats = conn.prepareStatement(deleteSeatsSql)) {
                psDelSeats.setInt(1, maChuyenXe);
                psDelSeats.executeUpdate();
            }

            int affected;
            try (PreparedStatement psDelTrip = conn.prepareStatement(deleteTripSql)) {
                psDelTrip.setInt(1, maChuyenXe);
                affected = psDelTrip.executeUpdate();
            }

            writeLog(conn, username, "XOA_CHUYEN_XE", String.valueOf(maChuyenXe),
                    "Xóa chuyến xe #" + maChuyenXe + " chưa phát sinh vé.");

            conn.commit();
            return affected > 0;
        } catch (BusinessRuleException | SQLException e) {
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

    private Xe validateScheduleConstraints(Connection conn, ChuyenXe chuyenXe, Integer excludeMaChuyenXe)
            throws SQLException, BusinessRuleException {
        XeDAO xeDAO = new XeDAO();
        Xe xe = xeDAO.findByBienSo(conn, chuyenXe.getBienSoXe());
        if (xe == null) {
            throw new BusinessRuleException("Không tìm thấy xe biển số: " + chuyenXe.getBienSoXe());
        }
        if ("Bảo trì".equalsIgnoreCase(xe.getTrangThai())) {
            throw new BusinessRuleException(
                    "Không thể lập lịch: Xe " + xe.getBienSoXe() + " đang ở trạng thái 'Bảo trì'.");
        }
        if ("Ngừng hoạt động".equalsIgnoreCase(xe.getTrangThai())) {
            throw new BusinessRuleException(
                    "Không thể lập lịch: Xe " + xe.getBienSoXe() + " đã ngừng hoạt động.");
        }

        TaiXeDAO taiXeDAO = new TaiXeDAO();
        TaiXe taiXe = taiXeDAO.findById(conn, chuyenXe.getMaTaiXe());
        if (taiXe == null) {
            throw new BusinessRuleException("Không tìm thấy tài xế được chọn.");
        }
        if (taiXe.getNgayHetHanBangLai() == null || taiXe.getNgayHetHanBangLai().isBefore(LocalDate.now())) {
            throw new BusinessRuleException(
                    "Không thể lập lịch: Bằng lái của tài xế " + taiXe.getHoTen()
                            + " đã hết hạn (" + taiXe.getNgayHetHanBangLai() + ").");
        }
        if ("Nghỉ việc".equalsIgnoreCase(taiXe.getTrangThai()) || "Tạm nghỉ".equalsIgnoreCase(taiXe.getTrangThai())) {
            throw new BusinessRuleException(
                    "Không thể lập lịch: Tài xế " + taiXe.getHoTen()
                            + " đang ở trạng thái '" + taiXe.getTrangThai() + "'.");
        }

        if (chuyenXe.getMaPhuXe() != null) {
            PhuXeDAO phuXeDAO = new PhuXeDAO();
            com.nhaxe.model.PhuXe phuXe = phuXeDAO.findById(conn, chuyenXe.getMaPhuXe());
            if (phuXe == null) {
                throw new BusinessRuleException("Không tìm thấy phụ xe được chọn.");
            }
            if ("Nghỉ việc".equalsIgnoreCase(phuXe.getTrangThai()) || "Tạm nghỉ".equalsIgnoreCase(phuXe.getTrangThai())) {
                throw new BusinessRuleException(
                        "Không thể lập lịch: Phụ xe " + phuXe.getHoTen()
                                + " đang ở trạng thái '" + phuXe.getTrangThai() + "'.");
            }
        }

        ChuyenXe conflictXe = findOverlappingTrip(conn, "BienSoXe", chuyenXe.getBienSoXe(),
                chuyenXe.getThoiGianXuatBen(), chuyenXe.getThoiGianDuKienDen(), excludeMaChuyenXe);
        if (conflictXe != null) {
            throw new BusinessRuleException(formatConflictMessage("Xe " + chuyenXe.getBienSoXe(), conflictXe));
        }

        ChuyenXe conflictTaiXe = findOverlappingTrip(conn, "MaTaiXe", chuyenXe.getMaTaiXe(),
                chuyenXe.getThoiGianXuatBen(), chuyenXe.getThoiGianDuKienDen(), excludeMaChuyenXe);
        if (conflictTaiXe != null) {
            throw new BusinessRuleException(formatConflictMessage("Tài xế " + taiXe.getHoTen(), conflictTaiXe));
        }

        if (chuyenXe.getMaPhuXe() != null) {
            ChuyenXe conflictPhuXe = findOverlappingTrip(conn, "MaPhuXe", chuyenXe.getMaPhuXe(),
                    chuyenXe.getThoiGianXuatBen(), chuyenXe.getThoiGianDuKienDen(), excludeMaChuyenXe);
            if (conflictPhuXe != null) {
                throw new BusinessRuleException(formatConflictMessage("Phụ xe đã chọn", conflictPhuXe));
            }
        }

        return xe;
    }

    private ChuyenXe findOverlappingTrip(Connection conn, String columnName, Object resourceId,
                                         LocalDateTime start, LocalDateTime end, Integer excludeMaChuyenXe)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT MaChuyenXe, MaTuyen, BienSoXe, MaTaiXe, MaPhuXe, "
                + "ThoiGianXuatBen, ThoiGianDuKienDen, GiaVeThucTe, TrangThai "
                + "FROM CHUYEN_XE "
                + "WHERE " + columnName + " = ? "
                + "AND TrangThai <> 'Đã hủy' "
                + "AND ThoiGianXuatBen < ? "
                + "AND ThoiGianDuKienDen > ? ");
        if (excludeMaChuyenXe != null) {
            sql.append("AND MaChuyenXe <> ? ");
        }
        sql.append("LIMIT 1");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setObject(1, resourceId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            if (excludeMaChuyenXe != null) {
                ps.setInt(4, excludeMaChuyenXe);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private String formatConflictMessage(String subject, ChuyenXe conflict) {
        return subject + " bị trùng khung giờ với chuyến #" + conflict.getMaChuyenXe()
                + " (" + conflict.getThoiGianXuatBen().format(LOG_FMT)
                + " - " + conflict.getThoiGianDuKienDen().format(LOG_FMT) + ").";
    }

    private boolean hasBookedOrHeldSeats(Connection conn, int maChuyenXe) throws SQLException {
        String sql = "SELECT 1 FROM GHE_CHUYEN_XE WHERE MaChuyenXe = ? AND TrangThaiGhe <> 'TRONG' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maChuyenXe);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void syncSeatsOnVehicleChange(Connection conn, int maChuyenXe, String newBienSoXe)
            throws SQLException, BusinessRuleException {
        XeDAO xeDAO = new XeDAO();
        Xe newXe = xeDAO.findByBienSo(conn, newBienSoXe);
        if (newXe == null) {
            throw new BusinessRuleException("Không tìm thấy xe mới: " + newBienSoXe);
        }

        String selectSeatsSql = "SELECT MaGhe FROM GHE_XE WHERE MaLoaiXe = ? AND TrangThaiSuDung = 1 "
                + "ORDER BY Tang ASC, Hang ASC, Day ASC, MaGhe ASC";
        List<Integer> seatIds = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(selectSeatsSql)) {
            ps.setInt(1, newXe.getMaLoaiXe());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seatIds.add(rs.getInt("MaGhe"));
                }
            }
        }
        if (seatIds.isEmpty()) {
            throw new BusinessRuleException("Loại xe mới chưa có ghế khả dụng trong bảng GHE_XE.");
        }

        try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM GHE_CHUYEN_XE WHERE MaChuyenXe = ?")) {
            psDel.setInt(1, maChuyenXe);
            psDel.executeUpdate();
        }

        String insertSeatTripSql = "INSERT INTO GHE_CHUYEN_XE (MaChuyenXe, MaGhe, TrangThaiGhe, ThoiDiemHetHanGiu) "
                + "VALUES (?, ?, 'TRONG', NULL)";
        try (PreparedStatement psBatch = conn.prepareStatement(insertSeatTripSql)) {
            for (Integer maGhe : seatIds) {
                psBatch.setInt(1, maChuyenXe);
                psBatch.setInt(2, maGhe);
                psBatch.addBatch();
            }
            psBatch.executeBatch();
        }
    }

    private ChuyenXe findById(Connection conn, int maChuyenXe) throws SQLException {
        String sql = "SELECT MaChuyenXe, MaTuyen, BienSoXe, MaTaiXe, MaPhuXe, "
                + "ThoiGianXuatBen, ThoiGianDuKienDen, GiaVeThucTe, TrangThai "
                + "FROM CHUYEN_XE WHERE MaChuyenXe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maChuyenXe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private void bindChuyenXeParams(PreparedStatement ps, ChuyenXe cx) throws SQLException {
        ps.setInt(1, cx.getMaTuyen());
        ps.setString(2, cx.getBienSoXe());
        ps.setInt(3, cx.getMaTaiXe());
        if (cx.getMaPhuXe() != null) {
            ps.setInt(4, cx.getMaPhuXe());
        } else {
            ps.setNull(4, Types.INTEGER);
        }
        ps.setTimestamp(5, Timestamp.valueOf(cx.getThoiGianXuatBen()));
        ps.setTimestamp(6, Timestamp.valueOf(cx.getThoiGianDuKienDen()));
        ps.setBigDecimal(7, cx.getGiaVeThucTe());
        ps.setString(8, cx.getTrangThai());
    }

    private void writeLog(Connection conn, String username, String hanhDong, String maDoiTuong, String noiDung)
            throws SQLException {
        NhatKyHeThongDAO logDAO = new NhatKyHeThongDAO();
        NhatKyHeThong log = new NhatKyHeThong();
        log.setTenDangNhap(username);
        log.setHanhDong(hanhDong);
        log.setDoiTuong("CHUYEN_XE");
        log.setMaDoiTuong(maDoiTuong);
        log.setThoiDiem(LocalDateTime.now());
        log.setNoiDung(noiDung);
        logDAO.insert(conn, log);
    }

    private ChuyenXe mapRow(ResultSet rs) throws SQLException {
        ChuyenXe cx = new ChuyenXe();
        cx.setMaChuyenXe(rs.getInt("MaChuyenXe"));
        cx.setMaTuyen(rs.getInt("MaTuyen"));
        cx.setBienSoXe(rs.getString("BienSoXe"));
        cx.setMaTaiXe(rs.getInt("MaTaiXe"));
        int maPhuXe = rs.getInt("MaPhuXe");
        cx.setMaPhuXe(rs.wasNull() ? null : maPhuXe);
        Timestamp xb = rs.getTimestamp("ThoiGianXuatBen");
        cx.setThoiGianXuatBen(xb != null ? xb.toLocalDateTime() : null);
        Timestamp den = rs.getTimestamp("ThoiGianDuKienDen");
        cx.setThoiGianDuKienDen(den != null ? den.toLocalDateTime() : null);
        cx.setGiaVeThucTe(rs.getBigDecimal("GiaVeThucTe"));
        cx.setTrangThai(rs.getString("TrangThai"));
        return cx;
    }
}
