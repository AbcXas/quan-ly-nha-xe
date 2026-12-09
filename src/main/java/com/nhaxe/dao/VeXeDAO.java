package com.nhaxe.dao;

import com.nhaxe.model.DiemDonTra;
import com.nhaxe.model.KhachHang;
import com.nhaxe.model.LichSuVe;
import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.model.ThanhToan;
import com.nhaxe.model.VeXe;
import com.nhaxe.util.DBConnection;
import com.nhaxe.util.SessionManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class VeXeDAO {

    public static final String SORT_MA_VE = "MA_VE";
    public static final String SORT_VI_TRI_GHE = "VI_TRI_GHE";
    public static final String SORT_DIEM_DON = "DIEM_DON";
    public static final String SORT_DIEM_TRA = "DIEM_TRA";

    private static final int MIN_HOURS_BEFORE_DEPARTURE = 2;
    private static final DateTimeFormatter LOG_DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");

    private static final String SELECT_VE_INFO_SQL =
            "SELECT vx.MaVe, vx.MaGheChuyen, vx.MaKhachHang, vx.TenDangNhap, vx.MaDiemDon, vx.MaDiemTra, "
            + "vx.GiaVe, vx.ThoiDiemDat, vx.TrangThaiVe, vx.MaGheHieuLuc, "
            + "kh.HoTen AS HoTenKhachHang, kh.SoDienThoai AS SoDienThoaiKhach, "
            + "kh.Email AS EmailKhachHang, kh.DiaChi AS DiaChiKhachHang, "
            + "cx.MaChuyenXe, cx.MaTuyen, cx.BienSoXe, cx.ThoiGianXuatBen, "
            + "cx.ThoiGianDuKienDen, cx.TrangThai AS TrangThaiChuyen, "
            + "CONCAT(td.DiemDi, ' -> ', td.DiemDen) AS TenTuyen, "
            + "gx.ViTriGhe, gx.Tang, gx.Hang, gx.Day, "
            + "dd.TenDiem AS TenDiemDon, dd.ThuTu AS ThuTuDiemDon, "
            + "dt.TenDiem AS TenDiemTra, dt.ThuTu AS ThuTuDiemTra, "
            + "(SELECT tt.PhuongThuc FROM THANH_TOAN tt WHERE tt.MaVe = vx.MaVe "
            + "ORDER BY tt.MaThanhToan ASC LIMIT 1) AS PhuongThucThanhToan "
            + "FROM VE_XE vx "
            + "INNER JOIN GHE_CHUYEN_XE gc ON vx.MaGheChuyen = gc.MaGheChuyen "
            + "INNER JOIN GHE_XE gx ON gc.MaGhe = gx.MaGhe "
            + "INNER JOIN CHUYEN_XE cx ON gc.MaChuyenXe = cx.MaChuyenXe "
            + "INNER JOIN TUYEN_DUONG td ON cx.MaTuyen = td.MaTuyen "
            + "INNER JOIN KHACH_HANG kh ON vx.MaKhachHang = kh.MaKhachHang "
            + "LEFT JOIN DIEM_DON_TRA dd ON vx.MaDiemDon = dd.MaDiem "
            + "LEFT JOIN DIEM_DON_TRA dt ON vx.MaDiemTra = dt.MaDiem ";

    public static class VeXeInfo {
        private final VeXe veXe;
        private final String hoTenKhachHang;
        private final String soDienThoai;
        private final String emailKhachHang;
        private final String diaChiKhachHang;
        private final int maChuyenXe;
        private final int maTuyen;
        private final String tenTuyen;
        private final String bienSoXe;
        private final LocalDateTime thoiGianXuatBen;
        private final LocalDateTime thoiGianDuKienDen;
        private final String trangThaiChuyen;
        private final String viTriGhe;
        private final int tang;
        private final int hang;
        private final int day;
        private final String tenDiemDon;
        private final Integer thuTuDiemDon;
        private final String tenDiemTra;
        private final Integer thuTuDiemTra;
        private final String phuongThucThanhToan;
        private BigDecimal chenhLech;

        public VeXeInfo(VeXe veXe, String hoTenKhachHang, String soDienThoai,
                        String emailKhachHang, String diaChiKhachHang,
                        int maChuyenXe, int maTuyen, String tenTuyen, String bienSoXe,
                        LocalDateTime thoiGianXuatBen, LocalDateTime thoiGianDuKienDen, String trangThaiChuyen,
                        String viTriGhe, int tang, int hang, int day,
                        String tenDiemDon, Integer thuTuDiemDon,
                        String tenDiemTra, Integer thuTuDiemTra,
                        String phuongThucThanhToan) {
            this.veXe = veXe;
            this.hoTenKhachHang = hoTenKhachHang;
            this.soDienThoai = soDienThoai;
            this.emailKhachHang = emailKhachHang;
            this.diaChiKhachHang = diaChiKhachHang;
            this.maChuyenXe = maChuyenXe;
            this.maTuyen = maTuyen;
            this.tenTuyen = tenTuyen;
            this.bienSoXe = bienSoXe;
            this.thoiGianXuatBen = thoiGianXuatBen;
            this.thoiGianDuKienDen = thoiGianDuKienDen;
            this.trangThaiChuyen = trangThaiChuyen;
            this.viTriGhe = viTriGhe;
            this.tang = tang;
            this.hang = hang;
            this.day = day;
            this.tenDiemDon = tenDiemDon;
            this.thuTuDiemDon = thuTuDiemDon;
            this.tenDiemTra = tenDiemTra;
            this.thuTuDiemTra = thuTuDiemTra;
            this.phuongThucThanhToan = phuongThucThanhToan;
        }

        public VeXe getVeXe() {
            return veXe;
        }

        public String getHoTenKhachHang() {
            return hoTenKhachHang;
        }

        public String getSoDienThoai() {
            return soDienThoai;
        }

        public String getEmailKhachHang() {
            return emailKhachHang;
        }

        public String getDiaChiKhachHang() {
            return diaChiKhachHang;
        }

        public int getMaChuyenXe() {
            return maChuyenXe;
        }

        public int getMaTuyen() {
            return maTuyen;
        }

        public String getTenTuyen() {
            return tenTuyen;
        }

        public String getBienSoXe() {
            return bienSoXe;
        }

        public LocalDateTime getThoiGianXuatBen() {
            return thoiGianXuatBen;
        }

        public LocalDateTime getThoiGianDuKienDen() {
            return thoiGianDuKienDen;
        }

        public String getTrangThaiChuyen() {
            return trangThaiChuyen;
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

        public String getTenDiemDon() {
            return tenDiemDon;
        }

        public Integer getThuTuDiemDon() {
            return thuTuDiemDon;
        }

        public String getTenDiemTra() {
            return tenDiemTra;
        }

        public Integer getThuTuDiemTra() {
            return thuTuDiemTra;
        }

        public String getPhuongThucThanhToan() {
            return phuongThucThanhToan;
        }

        public BigDecimal getChenhLech() {
            return chenhLech;
        }

        public void setChenhLech(BigDecimal chenhLech) {
            this.chenhLech = chenhLech;
        }
    }

    private static class LockedSeatTrip {
        private long maGheChuyen;
        private int maChuyenXe;
        private String trangThaiGhe;
        private LocalDateTime thoiDiemHetHanGiu;
        private String viTriGhe;
        private int maTuyen;
        private String tenTuyen;
        private String bienSoXe;
        private LocalDateTime thoiGianXuatBen;
        private BigDecimal giaVeThucTe;
        private String trangThaiChuyen;
    }

    private static class LockedTicket {
        private int maVe;
        private long maGheChuyen;
        private int maKhachHang;
        private Integer maDiemDon;
        private Integer maDiemTra;
        private BigDecimal giaVe;
        private String trangThaiVe;
        private int maChuyenXe;
        private int maTuyen;
        private String tenTuyen;
        private String bienSoXe;
        private LocalDateTime thoiGianXuatBen;
        private String viTriGhe;
        private String hoTenKhach;
        private String sdtKhach;
    }

    private final GheChuyenXeDAO gheChuyenXeDAO = new GheChuyenXeDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final DiemDonTraDAO diemDonTraDAO = new DiemDonTraDAO();
    private final ThanhToanDAO thanhToanDAO = new ThanhToanDAO();
    private final LichSuVeDAO lichSuVeDAO = new LichSuVeDAO();
    private final NhatKyHeThongDAO nhatKyDAO = new NhatKyHeThongDAO();

    public VeXeInfo banVeTransaction(long maGheChuyen, LocalDateTime expectedHoldExpiry,
                                     KhachHang khachHang, Integer maDiemDon, Integer maDiemTra,
                                     String phuongThuc)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String username = resolveUsername();
        String insertVeSql = "INSERT INTO VE_XE "
                + "(MaGheChuyen, MaKhachHang, TenDangNhap, MaDiemDon, MaDiemTra, GiaVe, ThoiDiemDat, TrangThaiVe) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Đã bán')";
        String updateSeatSql = "UPDATE GHE_CHUYEN_XE "
                + "SET TrangThaiGhe = 'DA_BAN', ThoiDiemHetHanGiu = NULL WHERE MaGheChuyen = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            gheChuyenXeDAO.releaseExpiredHolds(conn);

            LockedSeatTrip seatTrip = lockSeatAndTrip(conn, maGheChuyen);
            if (seatTrip == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy ghế chuyến xe được chọn.");
            }
            if (!"Chờ xuất bến".equalsIgnoreCase(seatTrip.trangThaiChuyen)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Chỉ được bán vé cho chuyến xe ở trạng thái 'Chờ xuất bến' (hiện tại: "
                                + seatTrip.trangThaiChuyen + ").");
            }

            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            validateSeatAvailableForSale(conn, seatTrip, expectedHoldExpiry, now);
            validatePickupAndDropoff(conn, seatTrip.maTuyen, maDiemDon, maDiemTra);

            int maKhachHang = khachHangDAO.saveOrUpdateBySoDienThoai(conn, khachHang);

            int maVe = -1;
            try (PreparedStatement psVe = conn.prepareStatement(insertVeSql, Statement.RETURN_GENERATED_KEYS)) {
                psVe.setLong(1, maGheChuyen);
                psVe.setInt(2, maKhachHang);
                psVe.setString(3, username);
                setNullableInt(psVe, 4, maDiemDon);
                setNullableInt(psVe, 5, maDiemTra);
                psVe.setBigDecimal(6, seatTrip.giaVeThucTe);
                psVe.setTimestamp(7, Timestamp.valueOf(now));
                psVe.executeUpdate();
                try (ResultSet keys = psVe.getGeneratedKeys()) {
                    if (keys.next()) {
                        maVe = keys.getInt(1);
                    }
                }
            }
            if (maVe <= 0) {
                throw new SQLException("Không lấy được mã vé sau khi tạo.");
            }

            try (PreparedStatement psSeat = conn.prepareStatement(updateSeatSql)) {
                psSeat.setLong(1, maGheChuyen);
                psSeat.executeUpdate();
            }

            ThanhToan tt = new ThanhToan(maVe, seatTrip.giaVeThucTe, "Thu tiền",
                    phuongThuc, "Thành công", now);
            thanhToanDAO.insert(conn, tt);

            String logMsg = "Bán vé #" + maVe + " | Chuyến #" + seatTrip.maChuyenXe
                    + " (" + seatTrip.tenTuyen + ") | Ghế " + seatTrip.viTriGhe
                    + " | Khách: " + khachHang.getHoTen().trim() + " (" + khachHang.getSoDienThoai().trim() + ")"
                    + " | Số tiền: " + MONEY_FMT.format(seatTrip.giaVeThucTe) + " đ (" + phuongThuc + ").";
            writeLog(conn, username, "BAN_VE", String.valueOf(maVe), logMsg);

            VeXeInfo info = findVeInfoById(conn, maVe);
            conn.commit();
            return info;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public VeXeInfo huyVeTransaction(int maVe, String lyDo, String phuongThucHoan)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String username = resolveUsername();
        String updateVeSql = "UPDATE VE_XE SET TrangThaiVe = 'Đã hủy' WHERE MaVe = ?";
        String releaseSeatSql = "UPDATE GHE_CHUYEN_XE "
                + "SET TrangThaiGhe = 'TRONG', ThoiDiemHetHanGiu = NULL WHERE MaGheChuyen = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            LockedTicket ticket = lockTicket(conn, maVe);
            if (ticket == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy vé #" + maVe + ".");
            }
            if (!"Đã bán".equals(ticket.trangThaiVe)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Vé #" + maVe + " đang ở trạng thái '" + ticket.trangThaiVe
                                + "', chỉ được hủy vé có trạng thái 'Đã bán'.");
            }

            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            validateMinimumTwoHoursBeforeDeparture(now, ticket.thoiGianXuatBen, "hủy vé");

            try (PreparedStatement psVe = conn.prepareStatement(updateVeSql)) {
                psVe.setInt(1, maVe);
                psVe.executeUpdate();
            }

            try (PreparedStatement psSeat = conn.prepareStatement(releaseSeatSql)) {
                psSeat.setLong(1, ticket.maGheChuyen);
                psSeat.executeUpdate();
            }

            ThanhToan refund = new ThanhToan(maVe, ticket.giaVe, "Hoàn tiền",
                    phuongThucHoan, "Thành công", now);
            thanhToanDAO.insert(conn, refund);

            String thongTinCu = "Vé #" + maVe + " | Trạng thái: Đã bán | Chuyến #" + ticket.maChuyenXe
                    + " (" + ticket.tenTuyen + ", xuất bến " + ticket.thoiGianXuatBen.format(LOG_DT_FMT)
                    + ") | Ghế: " + ticket.viTriGhe + " | Giá vé: " + MONEY_FMT.format(ticket.giaVe) + " đ";
            String thongTinMoi = "Vé #" + maVe + " | Trạng thái: Đã hủy | Giải phóng ghế " + ticket.viTriGhe
                    + " về TRONG | Hoàn tiền: " + MONEY_FMT.format(ticket.giaVe) + " đ (" + phuongThucHoan + ")";

            LichSuVe history = new LichSuVe(maVe, username, "Hủy", now, lyDo.trim(), thongTinCu, thongTinMoi);
            lichSuVeDAO.insert(conn, history);

            String logMsg = "Hủy vé #" + maVe + " (Khách: " + ticket.hoTenKhach + " - " + ticket.sdtKhach
                    + ") | Chuyến #" + ticket.maChuyenXe + " Ghế " + ticket.viTriGhe
                    + " | Hoàn tiền: " + MONEY_FMT.format(ticket.giaVe) + " đ | Lý do: " + lyDo.trim();
            writeLog(conn, username, "HUY_VE", String.valueOf(maVe), logMsg);

            VeXeInfo info = findVeInfoById(conn, maVe);
            conn.commit();
            return info;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public VeXeInfo doiVeTransaction(int oldMaVe, long newMaGheChuyen,
                                     Integer newMaDiemDon, Integer newMaDiemTra,
                                     String phuongThucChenhLech, String lyDo)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String username = resolveUsername();
        String updateOldVeSql = "UPDATE VE_XE SET TrangThaiVe = 'Đã đổi' WHERE MaVe = ?";
        String releaseOldSeatSql = "UPDATE GHE_CHUYEN_XE "
                + "SET TrangThaiGhe = 'TRONG', ThoiDiemHetHanGiu = NULL WHERE MaGheChuyen = ?";
        String insertNewVeSql = "INSERT INTO VE_XE "
                + "(MaGheChuyen, MaKhachHang, TenDangNhap, MaDiemDon, MaDiemTra, GiaVe, ThoiDiemDat, TrangThaiVe) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Đã bán')";
        String lockNewSeatSql = "UPDATE GHE_CHUYEN_XE "
                + "SET TrangThaiGhe = 'DA_BAN', ThoiDiemHetHanGiu = NULL WHERE MaGheChuyen = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            gheChuyenXeDAO.releaseExpiredHolds(conn);

            LockedTicket oldTicket = lockTicket(conn, oldMaVe);
            if (oldTicket == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy vé #" + oldMaVe + ".");
            }
            if (!"Đã bán".equals(oldTicket.trangThaiVe)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Vé #" + oldMaVe + " đang ở trạng thái '" + oldTicket.trangThaiVe
                                + "', chỉ được đổi vé có trạng thái 'Đã bán'.");
            }
            if (oldTicket.maGheChuyen == newMaGheChuyen) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Ghế mới không được trùng với ghế hiện tại của vé.");
            }

            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            validateMinimumTwoHoursBeforeDeparture(now, oldTicket.thoiGianXuatBen, "đổi vé");

            // Khóa hai dòng ghế theo thứ tự khóa chính tăng dần để tránh deadlock
            lockTwoSeatsOrdered(conn, oldTicket.maGheChuyen, newMaGheChuyen);

            LockedSeatTrip newSeatTrip = lockSeatAndTrip(conn, newMaGheChuyen);
            if (newSeatTrip == null) {
                throw new ChuyenXeDAO.BusinessRuleException("Không tìm thấy ghế mới được chọn.");
            }
            if (!"Chờ xuất bến".equalsIgnoreCase(newSeatTrip.trangThaiChuyen)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Chuyến xe mới đang ở trạng thái '" + newSeatTrip.trangThaiChuyen
                                + "', chỉ có thể đổi sang chuyến 'Chờ xuất bến'.");
            }
            if (!"TRONG".equals(newSeatTrip.trangThaiGhe)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Ghế mới " + newSeatTrip.viTriGhe + " hiện không ở trạng thái 'TRONG' (hiện tại: "
                                + newSeatTrip.trangThaiGhe + ").");
            }
            if (hasActiveTicketOnSeat(conn, newMaGheChuyen)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Ghế mới " + newSeatTrip.viTriGhe + " đã có vé hiệu lực.");
            }

            Integer effectiveDon = newMaDiemDon;
            Integer effectiveTra = newMaDiemTra;
            if (effectiveDon == null && oldTicket.maTuyen == newSeatTrip.maTuyen) {
                effectiveDon = oldTicket.maDiemDon;
            }
            if (effectiveTra == null && oldTicket.maTuyen == newSeatTrip.maTuyen) {
                effectiveTra = oldTicket.maDiemTra;
            }
            validatePickupAndDropoff(conn, newSeatTrip.maTuyen, effectiveDon, effectiveTra);

            try (PreparedStatement psOldVe = conn.prepareStatement(updateOldVeSql)) {
                psOldVe.setInt(1, oldMaVe);
                psOldVe.executeUpdate();
            }

            try (PreparedStatement psOldSeat = conn.prepareStatement(releaseOldSeatSql)) {
                psOldSeat.setLong(1, oldTicket.maGheChuyen);
                psOldSeat.executeUpdate();
            }

            int newMaVe = -1;
            try (PreparedStatement psNewVe = conn.prepareStatement(insertNewVeSql, Statement.RETURN_GENERATED_KEYS)) {
                psNewVe.setLong(1, newMaGheChuyen);
                psNewVe.setInt(2, oldTicket.maKhachHang);
                psNewVe.setString(3, username);
                setNullableInt(psNewVe, 4, effectiveDon);
                setNullableInt(psNewVe, 5, effectiveTra);
                psNewVe.setBigDecimal(6, newSeatTrip.giaVeThucTe);
                psNewVe.setTimestamp(7, Timestamp.valueOf(now));
                psNewVe.executeUpdate();
                try (ResultSet keys = psNewVe.getGeneratedKeys()) {
                    if (keys.next()) {
                        newMaVe = keys.getInt(1);
                    }
                }
            }
            if (newMaVe <= 0) {
                throw new SQLException("Không lấy được mã vé mới sau khi đổi vé.");
            }

            try (PreparedStatement psNewSeat = conn.prepareStatement(lockNewSeatSql)) {
                psNewSeat.setLong(1, newMaGheChuyen);
                psNewSeat.executeUpdate();
            }

            BigDecimal chenhLech = newSeatTrip.giaVeThucTe.subtract(oldTicket.giaVe);
            int cmp = chenhLech.compareTo(BigDecimal.ZERO);
            String diffSummary;
            if (cmp > 0) {
                ThanhToan thuThem = new ThanhToan(newMaVe, chenhLech, "Thu tiền",
                        phuongThucChenhLech, "Thành công", now);
                thanhToanDAO.insert(conn, thuThem);
                diffSummary = "Thu thêm " + MONEY_FMT.format(chenhLech) + " đ (" + phuongThucChenhLech + ")";
            } else if (cmp < 0) {
                BigDecimal hoanTien = chenhLech.abs();
                ThanhToan hoanLai = new ThanhToan(oldMaVe, hoanTien, "Hoàn tiền",
                        phuongThucChenhLech, "Thành công", now);
                thanhToanDAO.insert(conn, hoanLai);
                diffSummary = "Hoàn lại " + MONEY_FMT.format(hoanTien) + " đ (" + phuongThucChenhLech + ")";
            } else {
                diffSummary = "Không chênh lệch (0 đ)";
            }

            String thongTinCu = "Vé cũ #" + oldMaVe + " | Chuyến #" + oldTicket.maChuyenXe
                    + " (" + oldTicket.tenTuyen + ", xuất bến " + oldTicket.thoiGianXuatBen.format(LOG_DT_FMT)
                    + ") | Ghế: " + oldTicket.viTriGhe + " | Giá: " + MONEY_FMT.format(oldTicket.giaVe) + " đ";
            String thongTinMoi = "Đổi sang Vé mới #" + newMaVe + " | Chuyến #" + newSeatTrip.maChuyenXe
                    + " (" + newSeatTrip.tenTuyen + ", xuất bến " + newSeatTrip.thoiGianXuatBen.format(LOG_DT_FMT)
                    + ") | Ghế: " + newSeatTrip.viTriGhe + " | Giá: " + MONEY_FMT.format(newSeatTrip.giaVeThucTe)
                    + " đ | " + diffSummary;

            LichSuVe history = new LichSuVe(oldMaVe, username, "Đổi", now, lyDo.trim(), thongTinCu, thongTinMoi);
            lichSuVeDAO.insert(conn, history);

            String logMsg = "Đổi vé #" + oldMaVe + " -> Vé mới #" + newMaVe
                    + " | Khách: " + oldTicket.hoTenKhach + " (" + oldTicket.sdtKhach + ")"
                    + " | Cũ: Chuyến #" + oldTicket.maChuyenXe + " Ghế " + oldTicket.viTriGhe
                    + " -> Mới: Chuyến #" + newSeatTrip.maChuyenXe + " Ghế " + newSeatTrip.viTriGhe
                    + " | " + diffSummary + " | Lý do: " + lyDo.trim();
            writeLog(conn, username, "DOI_VE", String.valueOf(oldMaVe), logMsg);

            VeXeInfo info = findVeInfoById(conn, newMaVe);
            if (info != null) {
                info.setChenhLech(chenhLech);
            }
            conn.commit();
            return info;
        } catch (ChuyenXeDAO.BusinessRuleException | SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public VeXeInfo findByMaVe(int maVe) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findVeInfoById(conn, maVe);
        }
    }

    public List<VeXeInfo> findBySoDienThoai(String soDienThoai) throws SQLException {
        String sql = SELECT_VE_INFO_SQL
                + "WHERE kh.SoDienThoai LIKE ? "
                + "ORDER BY vx.MaVe ASC";
        List<Object> params = new ArrayList<>();
        params.add("%" + soDienThoai.trim() + "%");
        return executeVeInfoQuery(sql, params);
    }

    public List<VeXeInfo> findByMaKhachHang(int maKhachHang) throws SQLException {
        String sql = SELECT_VE_INFO_SQL
                + "WHERE vx.MaKhachHang = ? "
                + "ORDER BY vx.MaVe ASC";
        List<Object> params = new ArrayList<>();
        params.add(maKhachHang);
        return executeVeInfoQuery(sql, params);
    }

    public List<VeXeInfo> findPassengersByChuyenXe(int maChuyenXe, String sortBy) throws SQLException {
        String orderClause;
        if (SORT_VI_TRI_GHE.equalsIgnoreCase(sortBy)) {
            orderClause = "ORDER BY gx.Tang ASC, gx.Hang ASC, gx.Day ASC, gx.ViTriGhe ASC, vx.MaVe ASC";
        } else if (SORT_DIEM_DON.equalsIgnoreCase(sortBy)) {
            orderClause = "ORDER BY COALESCE(dd.ThuTu, 999999) ASC, IFNULL(dd.TenDiem, '') ASC, vx.MaVe ASC";
        } else if (SORT_DIEM_TRA.equalsIgnoreCase(sortBy)) {
            orderClause = "ORDER BY COALESCE(dt.ThuTu, 999999) ASC, IFNULL(dt.TenDiem, '') ASC, vx.MaVe ASC";
        } else {
            orderClause = "ORDER BY vx.MaVe ASC";
        }

        String sql = SELECT_VE_INFO_SQL
                + "WHERE gc.MaChuyenXe = ? AND vx.TrangThaiVe = 'Đã bán' "
                + orderClause;
        List<Object> params = new ArrayList<>();
        params.add(maChuyenXe);
        return executeVeInfoQuery(sql, params);
    }

    private VeXeInfo findVeInfoById(Connection conn, int maVe) throws SQLException {
        String sql = SELECT_VE_INFO_SQL + "WHERE vx.MaVe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maVe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVeInfoRow(rs);
                }
            }
        }
        return null;
    }

    private List<VeXeInfo> executeVeInfoQuery(String sql, List<Object> params) throws SQLException {
        List<VeXeInfo> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapVeInfoRow(rs));
                }
            }
        }
        return list;
    }

    private LockedSeatTrip lockSeatAndTrip(Connection conn, long maGheChuyen) throws SQLException {
        String sql = "SELECT gc.MaGheChuyen, gc.MaChuyenXe, gc.TrangThaiGhe, gc.ThoiDiemHetHanGiu, "
                + "gx.ViTriGhe, cx.MaTuyen, cx.BienSoXe, cx.ThoiGianXuatBen, cx.GiaVeThucTe, "
                + "cx.TrangThai AS TrangThaiChuyen, CONCAT(td.DiemDi, ' -> ', td.DiemDen) AS TenTuyen "
                + "FROM GHE_CHUYEN_XE gc "
                + "INNER JOIN GHE_XE gx ON gc.MaGhe = gx.MaGhe "
                + "INNER JOIN CHUYEN_XE cx ON gc.MaChuyenXe = cx.MaChuyenXe "
                + "INNER JOIN TUYEN_DUONG td ON cx.MaTuyen = td.MaTuyen "
                + "WHERE gc.MaGheChuyen = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, maGheChuyen);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LockedSeatTrip info = new LockedSeatTrip();
                    info.maGheChuyen = rs.getLong("MaGheChuyen");
                    info.maChuyenXe = rs.getInt("MaChuyenXe");
                    info.trangThaiGhe = rs.getString("TrangThaiGhe");
                    Timestamp ts = rs.getTimestamp("ThoiDiemHetHanGiu");
                    info.thoiDiemHetHanGiu = ts != null ? ts.toLocalDateTime() : null;
                    info.viTriGhe = rs.getString("ViTriGhe");
                    info.maTuyen = rs.getInt("MaTuyen");
                    info.tenTuyen = rs.getString("TenTuyen");
                    info.bienSoXe = rs.getString("BienSoXe");
                    Timestamp xb = rs.getTimestamp("ThoiGianXuatBen");
                    info.thoiGianXuatBen = xb != null ? xb.toLocalDateTime() : null;
                    info.giaVeThucTe = rs.getBigDecimal("GiaVeThucTe");
                    info.trangThaiChuyen = rs.getString("TrangThaiChuyen");
                    return info;
                }
            }
        }
        return null;
    }

    private LockedTicket lockTicket(Connection conn, int maVe) throws SQLException {
        String sql = "SELECT vx.MaVe, vx.MaGheChuyen, vx.MaKhachHang, vx.MaDiemDon, vx.MaDiemTra, "
                + "vx.GiaVe, vx.TrangThaiVe, "
                + "cx.MaChuyenXe, cx.MaTuyen, cx.BienSoXe, cx.ThoiGianXuatBen, "
                + "CONCAT(td.DiemDi, ' -> ', td.DiemDen) AS TenTuyen, "
                + "gx.ViTriGhe, kh.HoTen AS HoTenKhach, kh.SoDienThoai AS SdtKhach "
                + "FROM VE_XE vx "
                + "INNER JOIN GHE_CHUYEN_XE gc ON vx.MaGheChuyen = gc.MaGheChuyen "
                + "INNER JOIN GHE_XE gx ON gc.MaGhe = gx.MaGhe "
                + "INNER JOIN CHUYEN_XE cx ON gc.MaChuyenXe = cx.MaChuyenXe "
                + "INNER JOIN TUYEN_DUONG td ON cx.MaTuyen = td.MaTuyen "
                + "INNER JOIN KHACH_HANG kh ON vx.MaKhachHang = kh.MaKhachHang "
                + "WHERE vx.MaVe = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maVe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LockedTicket t = new LockedTicket();
                    t.maVe = rs.getInt("MaVe");
                    t.maGheChuyen = rs.getLong("MaGheChuyen");
                    t.maKhachHang = rs.getInt("MaKhachHang");
                    int dd = rs.getInt("MaDiemDon");
                    t.maDiemDon = rs.wasNull() ? null : dd;
                    int dt = rs.getInt("MaDiemTra");
                    t.maDiemTra = rs.wasNull() ? null : dt;
                    t.giaVe = rs.getBigDecimal("GiaVe");
                    t.trangThaiVe = rs.getString("TrangThaiVe");
                    t.maChuyenXe = rs.getInt("MaChuyenXe");
                    t.maTuyen = rs.getInt("MaTuyen");
                    t.tenTuyen = rs.getString("TenTuyen");
                    t.bienSoXe = rs.getString("BienSoXe");
                    Timestamp xb = rs.getTimestamp("ThoiGianXuatBen");
                    t.thoiGianXuatBen = xb != null ? xb.toLocalDateTime() : null;
                    t.viTriGhe = rs.getString("ViTriGhe");
                    t.hoTenKhach = rs.getString("HoTenKhach");
                    t.sdtKhach = rs.getString("SdtKhach");
                    return t;
                }
            }
        }
        return null;
    }

    private void lockTwoSeatsOrdered(Connection conn, long seatA, long seatB) throws SQLException {
        long minId = Math.min(seatA, seatB);
        long maxId = Math.max(seatA, seatB);
        String sql = "SELECT MaGheChuyen FROM GHE_CHUYEN_XE "
                + "WHERE MaGheChuyen IN (?, ?) ORDER BY MaGheChuyen ASC FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, minId);
            ps.setLong(2, maxId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Khóa hàng theo thứ tự tăng dần
                }
            }
        }
    }

    private void validateSeatAvailableForSale(Connection conn, LockedSeatTrip seatTrip,
                                              LocalDateTime expectedHoldExpiry, LocalDateTime now)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        String state = seatTrip.trangThaiGhe;
        boolean isAvailableEmpty = "TRONG".equals(state);
        boolean isValidHold = "DANG_GIU".equals(state)
                && seatTrip.thoiDiemHetHanGiu != null
                && seatTrip.thoiDiemHetHanGiu.isAfter(now);

        if (!isAvailableEmpty && !isValidHold) {
            throw new ChuyenXeDAO.BusinessRuleException(
                    "Ghế " + seatTrip.viTriGhe + " đã được bán hoặc hết hạn giữ chỗ. Vui lòng chọn ghế khác.");
        }
        if (isValidHold && expectedHoldExpiry != null) {
            LocalDateTime dbExp = seatTrip.thoiDiemHetHanGiu.truncatedTo(ChronoUnit.SECONDS);
            LocalDateTime clientExp = expectedHoldExpiry.truncatedTo(ChronoUnit.SECONDS);
            if (!dbExp.equals(clientExp)) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Ghế " + seatTrip.viTriGhe + " hiện đang được giữ bởi một quầy/phiên giao dịch khác.");
            }
        }
        if (hasActiveTicketOnSeat(conn, seatTrip.maGheChuyen)) {
            throw new ChuyenXeDAO.BusinessRuleException(
                    "Ghế " + seatTrip.viTriGhe + " đã có vé 'Đã bán' hiệu lực.");
        }
    }

    private boolean hasActiveTicketOnSeat(Connection conn, long maGheChuyen) throws SQLException {
        String sql = "SELECT 1 FROM VE_XE WHERE MaGheChuyen = ? AND TrangThaiVe = 'Đã bán' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, maGheChuyen);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void validateMinimumTwoHoursBeforeDeparture(LocalDateTime now, LocalDateTime departure, String actionLabel)
            throws ChuyenXeDAO.BusinessRuleException {
        if (departure == null) {
            throw new ChuyenXeDAO.BusinessRuleException("Không xác định được thời gian xuất bến của chuyến xe.");
        }
        LocalDateTime cutoff = departure.minusHours(MIN_HOURS_BEFORE_DEPARTURE);
        if (now.isAfter(cutoff)) {
            throw new ChuyenXeDAO.BusinessRuleException(
                    "Không thể " + actionLabel + ": Chỉ cho phép thao tác trước giờ xuất bến ("
                            + departure.format(LOG_DT_FMT) + ") tối thiểu "
                            + MIN_HOURS_BEFORE_DEPARTURE + " tiếng.");
        }
    }

    private void validatePickupAndDropoff(Connection conn, int maTuyen, Integer maDiemDon, Integer maDiemTra)
            throws SQLException, ChuyenXeDAO.BusinessRuleException {
        if (maDiemDon != null) {
            DiemDonTra don = diemDonTraDAO.findById(conn, maDiemDon);
            if (don == null || don.getMaTuyen() != maTuyen || !don.isTrangThai()) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Điểm đón không hợp lệ hoặc không thuộc tuyến của chuyến xe.");
            }
            if (!"ĐÓN".equals(don.getLoaiDiem()) && !"CẢ HAI".equals(don.getLoaiDiem())) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Điểm '" + don.getTenDiem() + "' không phải điểm ĐÓN.");
            }
        }
        if (maDiemTra != null) {
            DiemDonTra tra = diemDonTraDAO.findById(conn, maDiemTra);
            if (tra == null || tra.getMaTuyen() != maTuyen || !tra.isTrangThai()) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Điểm trả không hợp lệ hoặc không thuộc tuyến của chuyến xe.");
            }
            if (!"TRẢ".equals(tra.getLoaiDiem()) && !"CẢ HAI".equals(tra.getLoaiDiem())) {
                throw new ChuyenXeDAO.BusinessRuleException(
                        "Điểm '" + tra.getTenDiem() + "' không phải điểm TRẢ.");
            }
        }
    }

    private String resolveUsername() throws ChuyenXeDAO.BusinessRuleException {
        String username = SessionManager.getCurrentUsername();
        if (username == null || username.trim().isEmpty()) {
            throw new ChuyenXeDAO.BusinessRuleException(
                    "Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại.");
        }
        return username.trim();
    }

    private void writeLog(Connection conn, String username, String hanhDong, String maDoiTuong, String noiDung)
            throws SQLException {
        NhatKyHeThong log = new NhatKyHeThong();
        log.setTenDangNhap(username);
        log.setHanhDong(hanhDong);
        log.setDoiTuong("VE_XE");
        log.setMaDoiTuong(maDoiTuong);
        log.setThoiDiem(LocalDateTime.now());
        log.setNoiDung(noiDung);
        nhatKyDAO.insert(conn, log);
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value != null && value > 0) {
            ps.setInt(index, value);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private VeXeInfo mapVeInfoRow(ResultSet rs) throws SQLException {
        VeXe vx = new VeXe();
        vx.setMaVe(rs.getInt("MaVe"));
        vx.setMaGheChuyen(rs.getLong("MaGheChuyen"));
        vx.setMaKhachHang(rs.getInt("MaKhachHang"));
        vx.setTenDangNhap(rs.getString("TenDangNhap"));
        int maDiemDon = rs.getInt("MaDiemDon");
        vx.setMaDiemDon(rs.wasNull() ? null : maDiemDon);
        int maDiemTra = rs.getInt("MaDiemTra");
        vx.setMaDiemTra(rs.wasNull() ? null : maDiemTra);
        vx.setGiaVe(rs.getBigDecimal("GiaVe"));
        Timestamp dat = rs.getTimestamp("ThoiDiemDat");
        vx.setThoiDiemDat(dat != null ? dat.toLocalDateTime() : null);
        vx.setTrangThaiVe(rs.getString("TrangThaiVe"));
        long gheHieuLuc = rs.getLong("MaGheHieuLuc");
        vx.setMaGheHieuLuc(rs.wasNull() ? null : gheHieuLuc);

        Timestamp xb = rs.getTimestamp("ThoiGianXuatBen");
        Timestamp den = rs.getTimestamp("ThoiGianDuKienDen");

        int ttDon = rs.getInt("ThuTuDiemDon");
        Integer thuTuDon = rs.wasNull() ? null : ttDon;
        int ttTra = rs.getInt("ThuTuDiemTra");
        Integer thuTuTra = rs.wasNull() ? null : ttTra;

        return new VeXeInfo(
                vx,
                rs.getString("HoTenKhachHang"),
                rs.getString("SoDienThoaiKhach"),
                rs.getString("EmailKhachHang"),
                rs.getString("DiaChiKhachHang"),
                rs.getInt("MaChuyenXe"),
                rs.getInt("MaTuyen"),
                rs.getString("TenTuyen"),
                rs.getString("BienSoXe"),
                xb != null ? xb.toLocalDateTime() : null,
                den != null ? den.toLocalDateTime() : null,
                rs.getString("TrangThaiChuyen"),
                rs.getString("ViTriGhe"),
                rs.getInt("Tang"),
                rs.getInt("Hang"),
                rs.getInt("Day"),
                rs.getString("TenDiemDon"),
                thuTuDon,
                rs.getString("TenDiemTra"),
                thuTuTra,
                rs.getString("PhuongThucThanhToan")
        );
    }
}
