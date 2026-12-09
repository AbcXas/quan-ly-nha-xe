package com.nhaxe.controller;

import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.GheChuyenXeDAO;
import com.nhaxe.dao.TuyenDuongDAO;
import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TraCuuChuyenXeController {

    private final ChuyenXeDAO chuyenXeDAO;
    private final TuyenDuongDAO tuyenDuongDAO;
    private final GheChuyenXeDAO gheChuyenXeDAO;

    public TraCuuChuyenXeController() {
        this.chuyenXeDAO = new ChuyenXeDAO();
        this.tuyenDuongDAO = new TuyenDuongDAO();
        this.gheChuyenXeDAO = new GheChuyenXeDAO();
    }

    public ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> search(String maChuyenText, String diemDi, String diemDen,
                                                               LocalDate ngayKhoiHanh, String trangThai) {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để sử dụng chức năng tra cứu chuyến xe.");
        }

        Integer maChuyen = null;
        if (maChuyenText != null && !maChuyenText.trim().isEmpty()) {
            try {
                int parsed = Integer.parseInt(maChuyenText.trim());
                if (parsed <= 0) {
                    return ActionResult.fail("Mã chuyến xe phải là số nguyên dương.");
                }
                maChuyen = parsed;
            } catch (NumberFormatException e) {
                return ActionResult.fail("Mã chuyến xe phải là số nguyên hợp lệ.");
            }
        }

        try {
            gheChuyenXeDAO.releaseExpiredHolds();
            List<ChuyenXeDAO.ChuyenXeInfo> list =
                    chuyenXeDAO.searchForLookup(maChuyen, diemDi, diemDen, ngayKhoiHanh, trangThai);
            return ActionResult.ok("Tải danh sách chuyến xe thành công.", list);
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi tra cứu chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<List<TuyenDuong>> loadAllRoutes() {
        if (!SessionManager.isLoggedIn()) {
            return ActionResult.fail("Vui lòng đăng nhập để sử dụng chức năng này.");
        }
        try {
            return ActionResult.ok("Thành công.", tuyenDuongDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tuyến đường: " + e.getMessage());
        }
    }
}
