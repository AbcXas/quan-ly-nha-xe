package com.nhaxe.controller;

import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.TaiKhoanDAO;
import com.nhaxe.dao.ThongKeDAO;
import com.nhaxe.dao.TuyenDuongDAO;
import com.nhaxe.model.TaiKhoan;
import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ThongKeController {

    private final ThongKeDAO thongKeDAO;
    private final TuyenDuongDAO tuyenDuongDAO;
    private final ChuyenXeDAO chuyenXeDAO;
    private final TaiKhoanDAO taiKhoanDAO;

    public ThongKeController() {
        this.thongKeDAO = new ThongKeDAO();
        this.tuyenDuongDAO = new TuyenDuongDAO();
        this.chuyenXeDAO = new ChuyenXeDAO();
        this.taiKhoanDAO = new TaiKhoanDAO();
    }

    public ActionResult<List<TuyenDuong>> loadRoutes() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xem thống kê doanh thu.");
        }
        try {
            return ActionResult.ok("Thành công.", tuyenDuongDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tuyến đường: " + e.getMessage());
        }
    }

    public ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> loadTrips(Integer maTuyen) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", chuyenXeDAO.search(maTuyen, null, null, null, null));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<List<TaiKhoan>> loadAccounts() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", taiKhoanDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tài khoản: " + e.getMessage());
        }
    }

    public ActionResult<ThongKeDAO.ThongKeResult> getStatistics(LocalDate tuNgay, LocalDate denNgay,
                                                                Integer maTuyen, Integer maChuyenXe,
                                                                String tenDangNhap) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xem thống kê doanh thu.");
        }
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            return ActionResult.fail("'Từ ngày' không được lớn hơn 'Đến ngày'.");
        }
        try {
            ThongKeDAO.ThongKeResult result = thongKeDAO.thongKeDoanhThu(
                    tuNgay, denNgay, maTuyen, maChuyenXe, tenDangNhap);
            return ActionResult.ok("Thống kê doanh thu thành công.", result);
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thống kê doanh thu: " + e.getMessage());
        }
    }
}
