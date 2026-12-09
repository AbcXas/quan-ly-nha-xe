package com.nhaxe.controller;

import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.model.NhatKyHeThong;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NhatKyController {

    private final NhatKyHeThongDAO nhatKyDAO;

    public NhatKyController() {
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<NhatKyHeThong>> search(String tenDangNhap, String hanhDong, String doiTuong,
                                                      LocalDate tuNgay, LocalDate denNgay, String keyword) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xem nhật ký hệ thống.");
        }
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            return ActionResult.fail("'Từ ngày' không được lớn hơn 'Đến ngày'.");
        }
        try {
            return ActionResult.ok("Tải nhật ký hệ thống thành công.",
                    nhatKyDAO.search(tenDangNhap, hanhDong, doiTuong, tuNgay, denNgay, keyword));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải nhật ký hệ thống: " + e.getMessage());
        }
    }

    public ActionResult<List<String>> loadDistinctUsernames() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", nhatKyDAO.findDistinctUsernames());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tài khoản nhật ký: " + e.getMessage());
        }
    }

    public ActionResult<List<String>> loadDistinctActions() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", nhatKyDAO.findDistinctActions());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách hành động: " + e.getMessage());
        }
    }

    public ActionResult<List<String>> loadDistinctTargets() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", nhatKyDAO.findDistinctTargets());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách đối tượng: " + e.getMessage());
        }
    }
}
