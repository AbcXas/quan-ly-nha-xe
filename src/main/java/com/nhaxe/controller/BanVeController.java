package com.nhaxe.controller;

import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.DiemDonTraDAO;
import com.nhaxe.dao.GheChuyenXeDAO;
import com.nhaxe.dao.KhachHangDAO;
import com.nhaxe.dao.LichSuVeDAO;
import com.nhaxe.dao.VeXeDAO;
import com.nhaxe.model.DiemDonTra;
import com.nhaxe.model.GheChuyenXe;
import com.nhaxe.model.KhachHang;
import com.nhaxe.model.LichSuVe;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class BanVeController {

    private final ChuyenXeDAO chuyenXeDAO;
    private final GheChuyenXeDAO gheChuyenXeDAO;
    private final DiemDonTraDAO diemDonTraDAO;
    private final KhachHangDAO khachHangDAO;
    private final VeXeDAO veXeDAO;
    private final LichSuVeDAO lichSuVeDAO;

    public BanVeController() {
        this.chuyenXeDAO = new ChuyenXeDAO();
        this.gheChuyenXeDAO = new GheChuyenXeDAO();
        this.diemDonTraDAO = new DiemDonTraDAO();
        this.khachHangDAO = new KhachHangDAO();
        this.veXeDAO = new VeXeDAO();
        this.lichSuVeDAO = new LichSuVeDAO();
    }

    public ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> loadSellableTrips() {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để sử dụng chức năng bán vé.");
        }
        try {
            gheChuyenXeDAO.releaseExpiredHolds();
            List<ChuyenXeDAO.ChuyenXeInfo> list =
                    chuyenXeDAO.searchForLookup(null, null, null, null, "Chờ xuất bến");
            return ActionResult.ok("Thành công.", list);
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<List<GheChuyenXeDAO.GheChuyenXeInfo>> loadSeatMap(int maChuyenXe) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để xem sơ đồ ghế.");
        }
        if (maChuyenXe <= 0) {
            return ActionResult.fail("Vui lòng chọn chuyến xe hợp lệ.");
        }
        try {
            return ActionResult.ok("Thành công.", gheChuyenXeDAO.findSeatMapByChuyenXe(maChuyenXe));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải sơ đồ ghế chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<GheChuyenXe> holdSeat(long maGheChuyen) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để giữ ghế.");
        }
        if (maGheChuyen <= 0) {
            return ActionResult.fail("Ghế được chọn không hợp lệ.");
        }
        try {
            GheChuyenXe seat = gheChuyenXeDAO.holdSeat(maGheChuyen);
            return ActionResult.ok("Đã tạm giữ ghế trong 3 phút.", seat);
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi tạm giữ ghế: " + e.getMessage());
        }
    }

    public ActionResult<Void> releaseHeldSeat(long maGheChuyen, LocalDateTime expectedExpiry) {
        if (maGheChuyen <= 0) {
            return ActionResult.ok("Không có ghế cần nhả.");
        }
        try {
            gheChuyenXeDAO.releaseHeldSeat(maGheChuyen, expectedExpiry);
            return ActionResult.ok("Đã nhả ghế đang giữ.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi khi nhả ghế đang giữ: " + e.getMessage());
        }
    }

    public ActionResult<List<DiemDonTra>> loadDiemDon(int maTuyen) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        if (maTuyen <= 0) {
            return ActionResult.fail("Mã tuyến không hợp lệ.");
        }
        try {
            return ActionResult.ok("Thành công.", diemDonTraDAO.findDiemDonByTuyen(maTuyen));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải điểm đón: " + e.getMessage());
        }
    }

    public ActionResult<List<DiemDonTra>> loadDiemTra(int maTuyen) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        if (maTuyen <= 0) {
            return ActionResult.fail("Mã tuyến không hợp lệ.");
        }
        try {
            return ActionResult.ok("Thành công.", diemDonTraDAO.findDiemTraByTuyen(maTuyen));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải điểm trả: " + e.getMessage());
        }
    }

    public ActionResult<KhachHang> findCustomerByPhone(String soDienThoai) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        if (soDienThoai == null || !soDienThoai.trim().matches("^0[0-9]{8,10}$")) {
            return ActionResult.fail("Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).");
        }
        try {
            KhachHang kh = khachHangDAO.findBySoDienThoai(soDienThoai.trim());
            if (kh == null) {
                return ActionResult.fail("Chưa có khách hàng với SĐT này, hệ thống sẽ tạo mới khi bán vé.");
            }
            return ActionResult.ok("Tìm thấy thông tin khách hàng.", kh);
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tra cứu khách hàng: " + e.getMessage());
        }
    }

    public ActionResult<VeXeDAO.VeXeInfo> banVe(long maGheChuyen, LocalDateTime expectedHoldExpiry,
                                                KhachHang khachHang, Integer maDiemDon, Integer maDiemTra,
                                                String phuongThuc) {
        if (!SessionManager.isLoggedIn() || SessionManager.getCurrentUsername() == null) {
            return ActionResult.fail("Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại.");
        }
        if (maGheChuyen <= 0) {
            return ActionResult.fail("Vui lòng chọn một ghế trống trên sơ đồ.");
        }
        String custErr = validateCustomer(khachHang);
        if (custErr != null) {
            return ActionResult.fail(custErr);
        }
        if (phuongThuc == null || phuongThuc.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn phương thức thanh toán.");
        }
        if (phuongThuc.trim().length() > 30) {
            return ActionResult.fail("Phương thức thanh toán tối đa 30 ký tự.");
        }

        try {
            VeXeDAO.VeXeInfo info = veXeDAO.banVeTransaction(
                    maGheChuyen,
                    expectedHoldExpiry,
                    khachHang,
                    maDiemDon,
                    maDiemTra,
                    phuongThuc.trim()
            );
            return ActionResult.ok("Bán vé #" + info.getVeXe().getMaVe() + " thành công.", info);
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi bán vé: " + e.getMessage());
        }
    }

    public ActionResult<List<VeXeDAO.VeXeInfo>> searchTickets(String keyword, boolean byMaVe) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để tra cứu vé.");
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return ActionResult.fail(byMaVe
                    ? "Vui lòng nhập mã vé cần tìm."
                    : "Vui lòng nhập số điện thoại khách hàng cần tìm.");
        }
        String text = keyword.trim();
        try {
            if (byMaVe) {
                int maVe;
                try {
                    maVe = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    return ActionResult.fail("Mã vé phải là số nguyên dương.");
                }
                if (maVe <= 0) {
                    return ActionResult.fail("Mã vé phải lớn hơn 0.");
                }
                VeXeDAO.VeXeInfo found = veXeDAO.findByMaVe(maVe);
                java.util.List<VeXeDAO.VeXeInfo> list = new java.util.ArrayList<>();
                if (found != null) {
                    list.add(found);
                }
                return ActionResult.ok("Tìm kiếm thành công.", list);
            }

            if (!text.matches("^[0-9]{3,15}$")) {
                return ActionResult.fail("Số điện thoại tìm kiếm phải gồm 3 đến 15 chữ số.");
            }
            return ActionResult.ok("Tìm kiếm thành công.", veXeDAO.findBySoDienThoai(text));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tra cứu vé: " + e.getMessage());
        }
    }

    public ActionResult<VeXeDAO.VeXeInfo> huyVe(int maVe, String lyDo, String phuongThucHoan) {
        if (!SessionManager.isLoggedIn() || SessionManager.getCurrentUsername() == null) {
            return ActionResult.fail("Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại.");
        }
        if (maVe <= 0) {
            return ActionResult.fail("Vui lòng chọn vé cần hủy.");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng nhập lý do hủy vé.");
        }
        if (lyDo.trim().length() > 255) {
            return ActionResult.fail("Lý do hủy vé tối đa 255 ký tự.");
        }
        if (phuongThucHoan == null || phuongThucHoan.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn phương thức hoàn tiền.");
        }

        try {
            VeXeDAO.VeXeInfo result = veXeDAO.huyVeTransaction(maVe, lyDo.trim(), phuongThucHoan.trim());
            return ActionResult.ok("Hủy vé #" + maVe + " thành công.", result);
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi hủy vé: " + e.getMessage());
        }
    }

    public ActionResult<VeXeDAO.VeXeInfo> doiVe(int oldMaVe, long newMaGheChuyen,
                                                Integer newMaDiemDon, Integer newMaDiemTra,
                                                String phuongThucChenhLech, String lyDo) {
        if (!SessionManager.isLoggedIn() || SessionManager.getCurrentUsername() == null) {
            return ActionResult.fail("Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại.");
        }
        if (oldMaVe <= 0) {
            return ActionResult.fail("Vui lòng chọn vé cần đổi.");
        }
        if (newMaGheChuyen <= 0) {
            return ActionResult.fail("Vui lòng chọn ghế mới trên sơ đồ để đổi vé.");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng nhập lý do đổi vé.");
        }
        if (lyDo.trim().length() > 255) {
            return ActionResult.fail("Lý do đổi vé tối đa 255 ký tự.");
        }
        if (phuongThucChenhLech == null || phuongThucChenhLech.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn phương thức thanh toán/hoàn tiền chênh lệch.");
        }

        try {
            VeXeDAO.VeXeInfo newInfo = veXeDAO.doiVeTransaction(
                    oldMaVe,
                    newMaGheChuyen,
                    newMaDiemDon,
                    newMaDiemTra,
                    phuongThucChenhLech.trim(),
                    lyDo.trim()
            );
            return ActionResult.ok(
                    "Đổi vé #" + oldMaVe + " sang vé mới #" + newInfo.getVeXe().getMaVe() + " thành công.",
                    newInfo
            );
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi đổi vé: " + e.getMessage());
        }
    }

    public ActionResult<List<LichSuVe>> loadTicketHistory(int maVe) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        if (maVe <= 0) {
            return ActionResult.fail("Mã vé không hợp lệ.");
        }
        try {
            return ActionResult.ok("Thành công.", lichSuVeDAO.findByMaVe(maVe));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải lịch sử vé: " + e.getMessage());
        }
    }

    private String validateCustomer(KhachHang kh) {
        if (kh == null) {
            return "Thông tin khách hàng không hợp lệ.";
        }
        if (kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            return "Vui lòng nhập họ tên hành khách.";
        }
        if (kh.getHoTen().trim().length() > 100) {
            return "Họ tên hành khách tối đa 100 ký tự.";
        }
        if (kh.getSoDienThoai() == null || !kh.getSoDienThoai().trim().matches("^0[0-9]{8,10}$")) {
            return "Số điện thoại hành khách không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).";
        }
        if (kh.getEmail() != null && !kh.getEmail().trim().isEmpty()) {
            String email = kh.getEmail().trim();
            if (email.length() > 100) {
                return "Email tối đa 100 ký tự.";
            }
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                return "Địa chỉ email không đúng định dạng.";
            }
        }
        if (kh.getDiaChi() != null && kh.getDiaChi().trim().length() > 255) {
            return "Địa chỉ tối đa 255 ký tự.";
        }
        return null;
    }
}
