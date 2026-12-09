package com.nhaxe.controller;

import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.KhachHangDAO;
import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.dao.VeXeDAO;
import com.nhaxe.model.KhachHang;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class KhachHangController {

    private final KhachHangDAO khachHangDAO;
    private final VeXeDAO veXeDAO;
    private final ChuyenXeDAO chuyenXeDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public KhachHangController() {
        this.khachHangDAO = new KhachHangDAO();
        this.veXeDAO = new VeXeDAO();
        this.chuyenXeDAO = new ChuyenXeDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<KhachHang>> searchCustomers(String keyword) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để tra cứu khách hàng.");
        }
        try {
            return ActionResult.ok("Tải danh sách khách hàng thành công.", khachHangDAO.search(keyword));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách khách hàng: " + e.getMessage());
        }
    }

    public ActionResult<KhachHang> createCustomer(KhachHang kh) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để thêm khách hàng.");
        }
        String err = validate(kh);
        if (err != null) {
            return ActionResult.fail(err);
        }
        try {
            KhachHang existing = khachHangDAO.findBySoDienThoai(kh.getSoDienThoai().trim());
            if (existing != null) {
                return ActionResult.fail("Số điện thoại '" + kh.getSoDienThoai().trim()
                        + "' đã tồn tại ở khách hàng #" + existing.getMaKhachHang() + ".");
            }
            int id = khachHangDAO.insert(kh);
            if (id > 0) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_KHACH_HANG", "KHACH_HANG",
                        String.valueOf(id), "Thêm khách hàng " + kh.getHoTen().trim()
                                + " (SĐT: " + kh.getSoDienThoai().trim() + ")");
                return ActionResult.ok("Thêm khách hàng thành công.", kh);
            }
            return ActionResult.fail("Không thể thêm khách hàng.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm khách hàng: " + e.getMessage());
        }
    }

    public ActionResult<KhachHang> updateCustomer(KhachHang kh) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để cập nhật khách hàng.");
        }
        if (kh == null || kh.getMaKhachHang() <= 0) {
            return ActionResult.fail("Vui lòng chọn khách hàng cần cập nhật.");
        }
        String err = validate(kh);
        if (err != null) {
            return ActionResult.fail(err);
        }
        try {
            KhachHang existing = khachHangDAO.findBySoDienThoai(kh.getSoDienThoai().trim());
            if (existing != null && existing.getMaKhachHang() != kh.getMaKhachHang()) {
                return ActionResult.fail("Số điện thoại '" + kh.getSoDienThoai().trim()
                        + "' đã được sử dụng bởi khách hàng #" + existing.getMaKhachHang() + ".");
            }
            boolean ok = khachHangDAO.update(kh);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_KHACH_HANG", "KHACH_HANG",
                        String.valueOf(kh.getMaKhachHang()),
                        "Cập nhật thông tin khách hàng #" + kh.getMaKhachHang() + " (" + kh.getHoTen().trim() + ")");
                return ActionResult.ok("Cập nhật thông tin khách hàng thành công.", kh);
            }
            return ActionResult.fail("Không tìm thấy khách hàng để cập nhật.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật khách hàng: " + e.getMessage());
        }
    }

    public ActionResult<List<VeXeDAO.VeXeInfo>> getCustomerTicketHistory(int maKhachHang) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        if (maKhachHang <= 0) {
            return ActionResult.fail("Mã khách hàng không hợp lệ.");
        }
        try {
            return ActionResult.ok("Thành công.", veXeDAO.findByMaKhachHang(maKhachHang));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải lịch sử vé của khách hàng: " + e.getMessage());
        }
    }

    public ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> loadAllTrips() {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        try {
            return ActionResult.ok("Thành công.", chuyenXeDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<List<VeXeDAO.VeXeInfo>> getPassengersByTrip(int maChuyenXe, String sortBy) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập.");
        }
        if (maChuyenXe <= 0) {
            return ActionResult.fail("Vui lòng chọn chuyến xe.");
        }
        try {
            return ActionResult.ok("Tải danh sách hành khách thành công.",
                    veXeDAO.findPassengersByChuyenXe(maChuyenXe, sortBy));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách hành khách: " + e.getMessage());
        }
    }

    private String validate(KhachHang kh) {
        if (kh == null || kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            return "Vui lòng nhập họ tên khách hàng.";
        }
        if (kh.getHoTen().trim().length() > 100) {
            return "Họ tên khách hàng tối đa 100 ký tự.";
        }
        if (kh.getSoDienThoai() == null || !kh.getSoDienThoai().trim().matches("^0[0-9]{8,10}$")) {
            return "Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).";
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
