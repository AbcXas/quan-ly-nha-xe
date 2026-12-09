package com.nhaxe.dao;

import com.nhaxe.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ThongKeDAO {

    public static class ThongKeTongQuan {
        private final int soVeDaBan;
        private final int soVeDaDoi;
        private final int soVeDaHuy;
        private final BigDecimal tongThu;
        private final BigDecimal tongHoanTra;
        private final BigDecimal doanhThuThucNhan;

        public ThongKeTongQuan(int soVeDaBan, int soVeDaDoi, int soVeDaHuy,
                               BigDecimal tongThu, BigDecimal tongHoanTra, BigDecimal doanhThuThucNhan) {
            this.soVeDaBan = soVeDaBan;
            this.soVeDaDoi = soVeDaDoi;
            this.soVeDaHuy = soVeDaHuy;
            this.tongThu = tongThu;
            this.tongHoanTra = tongHoanTra;
            this.doanhThuThucNhan = doanhThuThucNhan;
        }

        public int getSoVeDaBan() {
            return soVeDaBan;
        }

        public int getSoVeDaDoi() {
            return soVeDaDoi;
        }

        public int getSoVeDaHuy() {
            return soVeDaHuy;
        }

        public BigDecimal getTongThu() {
            return tongThu;
        }

        public BigDecimal getTongHoanTra() {
            return tongHoanTra;
        }

        public BigDecimal getDoanhThuThucNhan() {
            return doanhThuThucNhan;
        }
    }

    public static class ThongKeChiTiet {
        private final int maChuyenXe;
        private final int maTuyen;
        private final String tenTuyen;
        private final String bienSoXe;
        private final LocalDateTime thoiGianXuatBen;
        private final int soVeDaBan;
        private final int soVeDaDoi;
        private final int soVeDaHuy;
        private final BigDecimal tongThu;
        private final BigDecimal tongHoanTra;
        private final BigDecimal doanhThuThucNhan;

        public ThongKeChiTiet(int maChuyenXe, int maTuyen, String tenTuyen, String bienSoXe,
                              LocalDateTime thoiGianXuatBen, int soVeDaBan, int soVeDaDoi, int soVeDaHuy,
                              BigDecimal tongThu, BigDecimal tongHoanTra, BigDecimal doanhThuThucNhan) {
            this.maChuyenXe = maChuyenXe;
            this.maTuyen = maTuyen;
            this.tenTuyen = tenTuyen;
            this.bienSoXe = bienSoXe;
            this.thoiGianXuatBen = thoiGianXuatBen;
            this.soVeDaBan = soVeDaBan;
            this.soVeDaDoi = soVeDaDoi;
            this.soVeDaHuy = soVeDaHuy;
            this.tongThu = tongThu;
            this.tongHoanTra = tongHoanTra;
            this.doanhThuThucNhan = doanhThuThucNhan;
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

        public int getSoVeDaBan() {
            return soVeDaBan;
        }

        public int getSoVeDaDoi() {
            return soVeDaDoi;
        }

        public int getSoVeDaHuy() {
            return soVeDaHuy;
        }

        public BigDecimal getTongThu() {
            return tongThu;
        }

        public BigDecimal getTongHoanTra() {
            return tongHoanTra;
        }

        public BigDecimal getDoanhThuThucNhan() {
            return doanhThuThucNhan;
        }
    }

    public static class ThongKeTuyen {
        private final int maTuyen;
        private final String tenTuyen;
        private final int soVeDaBan;
        private final int soVeDaDoi;
        private final int soVeDaHuy;
        private final BigDecimal tongThu;
        private final BigDecimal tongHoanTra;
        private final BigDecimal doanhThuThucNhan;

        public ThongKeTuyen(int maTuyen, String tenTuyen, int soVeDaBan, int soVeDaDoi, int soVeDaHuy,
                            BigDecimal tongThu, BigDecimal tongHoanTra, BigDecimal doanhThuThucNhan) {
            this.maTuyen = maTuyen;
            this.tenTuyen = tenTuyen;
            this.soVeDaBan = soVeDaBan;
            this.soVeDaDoi = soVeDaDoi;
            this.soVeDaHuy = soVeDaHuy;
            this.tongThu = tongThu;
            this.tongHoanTra = tongHoanTra;
            this.doanhThuThucNhan = doanhThuThucNhan;
        }

        public int getMaTuyen() {
            return maTuyen;
        }

        public String getTenTuyen() {
            return tenTuyen;
        }

        public int getSoVeDaBan() {
            return soVeDaBan;
        }

        public int getSoVeDaDoi() {
            return soVeDaDoi;
        }

        public int getSoVeDaHuy() {
            return soVeDaHuy;
        }

        public BigDecimal getTongThu() {
            return tongThu;
        }

        public BigDecimal getTongHoanTra() {
            return tongHoanTra;
        }

        public BigDecimal getDoanhThuThucNhan() {
            return doanhThuThucNhan;
        }
    }

    public static class ThongKeResult {
        private final ThongKeTongQuan tongQuan;
        private final List<ThongKeChiTiet> chiTietTheoChuyen;
        private final List<ThongKeTuyen> tongHopTheoTuyen;

        public ThongKeResult(ThongKeTongQuan tongQuan,
                             List<ThongKeChiTiet> chiTietTheoChuyen,
                             List<ThongKeTuyen> tongHopTheoTuyen) {
            this.tongQuan = tongQuan;
            this.chiTietTheoChuyen = chiTietTheoChuyen;
            this.tongHopTheoTuyen = tongHopTheoTuyen;
        }

        public ThongKeTongQuan getTongQuan() {
            return tongQuan;
        }

        public List<ThongKeChiTiet> getChiTietTheoChuyen() {
            return chiTietTheoChuyen;
        }

        public List<ThongKeTuyen> getTongHopTheoTuyen() {
            return tongHopTheoTuyen;
        }
    }

    private static class TripAccumulator {
        private final int maChuyenXe;
        private final int maTuyen;
        private final String tenTuyen;
        private final String bienSoXe;
        private final LocalDateTime thoiGianXuatBen;
        private int soVeDaBan;
        private int soVeDaDoi;
        private int soVeDaHuy;
        private BigDecimal tongThu = BigDecimal.ZERO;
        private BigDecimal tongHoanTra = BigDecimal.ZERO;

        private TripAccumulator(int maChuyenXe, int maTuyen, String tenTuyen,
                                String bienSoXe, LocalDateTime thoiGianXuatBen) {
            this.maChuyenXe = maChuyenXe;
            this.maTuyen = maTuyen;
            this.tenTuyen = tenTuyen;
            this.bienSoXe = bienSoXe;
            this.thoiGianXuatBen = thoiGianXuatBen;
        }
    }

    private static class RouteAccumulator {
        private final int maTuyen;
        private final String tenTuyen;
        private int soVeDaBan;
        private int soVeDaDoi;
        private int soVeDaHuy;
        private BigDecimal tongThu = BigDecimal.ZERO;
        private BigDecimal tongHoanTra = BigDecimal.ZERO;

        private RouteAccumulator(int maTuyen, String tenTuyen) {
            this.maTuyen = maTuyen;
            this.tenTuyen = tenTuyen;
        }
    }

    public ThongKeResult thongKeDoanhThu(LocalDate tuNgay, LocalDate denNgay,
                                         Integer maTuyen, Integer maChuyenXe,
                                         String tenDangNhap) throws SQLException {
        Map<Integer, TripAccumulator> tripMap = new TreeMap<>();

        try (Connection conn = DBConnection.getConnection()) {
            loadTicketCounts(conn, tripMap, tuNgay, denNgay, maTuyen, maChuyenXe, tenDangNhap);
            loadPaymentTotals(conn, tripMap, tuNgay, denNgay, maTuyen, maChuyenXe, tenDangNhap);
        }

        List<ThongKeChiTiet> chiTietList = new ArrayList<>();
        Map<Integer, RouteAccumulator> routeMap = new TreeMap<>();

        int totalBan = 0;
        int totalDoi = 0;
        int totalHuy = 0;
        BigDecimal totalThu = BigDecimal.ZERO;
        BigDecimal totalHoanTra = BigDecimal.ZERO;

        for (TripAccumulator acc : tripMap.values()) {
            BigDecimal thucNhan = acc.tongThu.subtract(acc.tongHoanTra);
            chiTietList.add(new ThongKeChiTiet(
                    acc.maChuyenXe,
                    acc.maTuyen,
                    acc.tenTuyen,
                    acc.bienSoXe,
                    acc.thoiGianXuatBen,
                    acc.soVeDaBan,
                    acc.soVeDaDoi,
                    acc.soVeDaHuy,
                    acc.tongThu,
                    acc.tongHoanTra,
                    thucNhan
            ));

            totalBan += acc.soVeDaBan;
            totalDoi += acc.soVeDaDoi;
            totalHuy += acc.soVeDaHuy;
            totalThu = totalThu.add(acc.tongThu);
            totalHoanTra = totalHoanTra.add(acc.tongHoanTra);

            RouteAccumulator rAcc = routeMap.get(acc.maTuyen);
            if (rAcc == null) {
                rAcc = new RouteAccumulator(acc.maTuyen, acc.tenTuyen);
                routeMap.put(acc.maTuyen, rAcc);
            }
            rAcc.soVeDaBan += acc.soVeDaBan;
            rAcc.soVeDaDoi += acc.soVeDaDoi;
            rAcc.soVeDaHuy += acc.soVeDaHuy;
            rAcc.tongThu = rAcc.tongThu.add(acc.tongThu);
            rAcc.tongHoanTra = rAcc.tongHoanTra.add(acc.tongHoanTra);
        }

        List<ThongKeTuyen> tuyenList = new ArrayList<>();
        for (RouteAccumulator rAcc : routeMap.values()) {
            BigDecimal thucNhan = rAcc.tongThu.subtract(rAcc.tongHoanTra);
            tuyenList.add(new ThongKeTuyen(
                    rAcc.maTuyen,
                    rAcc.tenTuyen,
                    rAcc.soVeDaBan,
                    rAcc.soVeDaDoi,
                    rAcc.soVeDaHuy,
                    rAcc.tongThu,
                    rAcc.tongHoanTra,
                    thucNhan
            ));
        }

        ThongKeTongQuan tongQuan = new ThongKeTongQuan(
                totalBan,
                totalDoi,
                totalHuy,
                totalThu,
                totalHoanTra,
                totalThu.subtract(totalHoanTra)
        );
        return new ThongKeResult(tongQuan, chiTietList, tuyenList);
    }

    private void loadTicketCounts(Connection conn, Map<Integer, TripAccumulator> tripMap,
                                  LocalDate tuNgay, LocalDate denNgay,
                                  Integer maTuyen, Integer maChuyenXe, String tenDangNhap) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT cx.MaChuyenXe, cx.MaTuyen, CONCAT(td.DiemDi, ' -> ', td.DiemDen) AS TenTuyen, "
                + "cx.BienSoXe, cx.ThoiGianXuatBen, "
                + "COUNT(CASE WHEN vx.TrangThaiVe = 'Đã bán' THEN 1 END) AS SoVeDaBan, "
                + "COUNT(CASE WHEN vx.TrangThaiVe = 'Đã đổi' THEN 1 END) AS SoVeDaDoi, "
                + "COUNT(CASE WHEN vx.TrangThaiVe = 'Đã hủy' THEN 1 END) AS SoVeDaHuy "
                + "FROM VE_XE vx "
                + "INNER JOIN GHE_CHUYEN_XE gc ON vx.MaGheChuyen = gc.MaGheChuyen "
                + "INNER JOIN CHUYEN_XE cx ON gc.MaChuyenXe = cx.MaChuyenXe "
                + "INNER JOIN TUYEN_DUONG td ON cx.MaTuyen = td.MaTuyen "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appendCommonFilters(sql, params, "vx.ThoiDiemDat", tuNgay, denNgay, maTuyen, maChuyenXe, tenDangNhap);
        sql.append("GROUP BY cx.MaChuyenXe, cx.MaTuyen, td.DiemDi, td.DiemDen, cx.BienSoXe, cx.ThoiGianXuatBen "
                + "ORDER BY cx.MaChuyenXe ASC");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TripAccumulator acc = getOrCreateTrip(tripMap, rs);
                    acc.soVeDaBan = rs.getInt("SoVeDaBan");
                    acc.soVeDaDoi = rs.getInt("SoVeDaDoi");
                    acc.soVeDaHuy = rs.getInt("SoVeDaHuy");
                }
            }
        }
    }

    private void loadPaymentTotals(Connection conn, Map<Integer, TripAccumulator> tripMap,
                                   LocalDate tuNgay, LocalDate denNgay,
                                   Integer maTuyen, Integer maChuyenXe, String tenDangNhap) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT cx.MaChuyenXe, cx.MaTuyen, CONCAT(td.DiemDi, ' -> ', td.DiemDen) AS TenTuyen, "
                + "cx.BienSoXe, cx.ThoiGianXuatBen, "
                + "COALESCE(SUM(CASE WHEN tt.LoaiGiaoDich = 'Thu tiền' THEN tt.SoTien ELSE 0 END), 0) AS TongThu, "
                + "COALESCE(SUM(CASE WHEN tt.LoaiGiaoDich = 'Hoàn tiền' THEN tt.SoTien ELSE 0 END), 0) AS TongHoanTra "
                + "FROM THANH_TOAN tt "
                + "INNER JOIN VE_XE vx ON tt.MaVe = vx.MaVe "
                + "INNER JOIN GHE_CHUYEN_XE gc ON vx.MaGheChuyen = gc.MaGheChuyen "
                + "INNER JOIN CHUYEN_XE cx ON gc.MaChuyenXe = cx.MaChuyenXe "
                + "INNER JOIN TUYEN_DUONG td ON cx.MaTuyen = td.MaTuyen "
                + "WHERE tt.TrangThai = 'Thành công' ");
        List<Object> params = new ArrayList<>();
        appendCommonFilters(sql, params, "tt.ThoiDiem", tuNgay, denNgay, maTuyen, maChuyenXe, tenDangNhap);
        sql.append("GROUP BY cx.MaChuyenXe, cx.MaTuyen, td.DiemDi, td.DiemDen, cx.BienSoXe, cx.ThoiGianXuatBen "
                + "ORDER BY cx.MaChuyenXe ASC");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TripAccumulator acc = getOrCreateTrip(tripMap, rs);
                    BigDecimal thu = rs.getBigDecimal("TongThu");
                    BigDecimal hoan = rs.getBigDecimal("TongHoanTra");
                    acc.tongThu = thu != null ? thu : BigDecimal.ZERO;
                    acc.tongHoanTra = hoan != null ? hoan : BigDecimal.ZERO;
                }
            }
        }
    }

    private void appendCommonFilters(StringBuilder sql, List<Object> params, String dateColumn,
                                     LocalDate tuNgay, LocalDate denNgay,
                                     Integer maTuyen, Integer maChuyenXe, String tenDangNhap) {
        if (tuNgay != null) {
            sql.append("AND ").append(dateColumn).append(" >= ? ");
            params.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
        }
        if (denNgay != null) {
            sql.append("AND ").append(dateColumn).append(" < ? ");
            params.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
        }
        if (maTuyen != null && maTuyen > 0) {
            sql.append("AND cx.MaTuyen = ? ");
            params.add(maTuyen);
        }
        if (maChuyenXe != null && maChuyenXe > 0) {
            sql.append("AND cx.MaChuyenXe = ? ");
            params.add(maChuyenXe);
        }
        if (tenDangNhap != null && !tenDangNhap.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(tenDangNhap.trim())) {
            sql.append("AND vx.TenDangNhap = ? ");
            params.add(tenDangNhap.trim());
        }
    }

    private TripAccumulator getOrCreateTrip(Map<Integer, TripAccumulator> tripMap, ResultSet rs) throws SQLException {
        int maChuyenXe = rs.getInt("MaChuyenXe");
        TripAccumulator acc = tripMap.get(maChuyenXe);
        if (acc == null) {
            Timestamp xb = rs.getTimestamp("ThoiGianXuatBen");
            acc = new TripAccumulator(
                    maChuyenXe,
                    rs.getInt("MaTuyen"),
                    rs.getString("TenTuyen"),
                    rs.getString("BienSoXe"),
                    xb != null ? xb.toLocalDateTime() : null
            );
            tripMap.put(maChuyenXe, acc);
        }
        return acc;
    }
}
