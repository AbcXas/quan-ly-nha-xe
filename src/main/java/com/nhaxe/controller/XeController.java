package com.nhaxe.controller;

import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.dao.XeDAO;
import com.nhaxe.model.Xe;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.time.Year;
import java.util.List;

public class XeController {

    private final XeDAO xeDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public XeController() {
        this.xeDAO = new XeDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<XeDAO.XeInfo>> search(String keyword, String trangThai) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng quản lý xe.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.", xeDAO.search(keyword, trangThai));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách xe: " + e.getMessage());
        }
    }

    public ActionResult<Xe> create(Xe xe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm xe.");
        }
        String err = validate(xe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        String bienSo = xe.getBienSoXe().trim().toUpperCase();
        xe.setBienSoXe(bienSo);

        try {
            if (xeDAO.exists(bienSo)) {
                return ActionResult.fail("Biển số xe '" + bienSo + "' đã tồn tại.");
            }
            boolean ok = xeDAO.insert(xe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_XE", "XE",
                        bienSo, "Thêm xe biển số " + bienSo + ", trạng thái: " + xe.getTrangThai());
                return ActionResult.ok("Thêm xe thành công.", xe);
            }
            return ActionResult.fail("Không thể thêm xe.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm xe: " + e.getMessage());
        }
    }

    public ActionResult<Xe> update(Xe xe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật xe.");
        }
        String err = validate(xe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        String bienSo = xe.getBienSoXe().trim().toUpperCase();
        xe.setBienSoXe(bienSo);

        try {
            boolean ok = xeDAO.update(xe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_XE", "XE",
                        bienSo, "Cập nhật xe " + bienSo + ", trạng thái: " + xe.getTrangThai());
                return ActionResult.ok("Cập nhật xe thành công.", xe);
            }
            return ActionResult.fail("Không tìm thấy xe biển số '" + bienSo + "'.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật xe: " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(String bienSoXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa xe.");
        }
        if (bienSoXe == null || bienSoXe.trim().isEmpty()) {
            return ActionResult.fail("Vui lòng chọn xe cần xóa.");
        }
        String bienSo = bienSoXe.trim();
        try {
            boolean ok = xeDAO.delete(bienSo);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "XOA_XE", "XE",
                        bienSo, "Xóa xe biển số " + bienSo);
                return ActionResult.ok("Xóa xe thành công.");
            }
            return ActionResult.fail("Không tìm thấy xe để xóa.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa xe vì xe đã được phân công vào chuyến xe.");
        }
    }

    private String validate(Xe xe) {
        if (xe == null || xe.getBienSoXe() == null || xe.getBienSoXe().trim().isEmpty()) {
            return "Vui lòng nhập biển số xe.";
        }
        if (xe.getBienSoXe().trim().length() > 15) {
            return "Biển số xe tối đa 15 ký tự.";
        }
        if (xe.getMaLoaiXe() <= 0) {
            return "Vui lòng chọn loại xe.";
        }
        if (xe.getHangXe() != null && xe.getHangXe().trim().length() > 50) {
            return "Hãng xe tối đa 50 ký tự.";
        }
        if (xe.getNamSanXuat() != null) {
            int currentYear = Year.now().getValue();
            if (xe.getNamSanXuat() < 1980 || xe.getNamSanXuat() > currentYear + 1) {
                return "Năm sản xuất phải nằm trong khoảng 1980 - " + (currentYear + 1) + ".";
            }
        }
        if (xe.getTrangThai() == null || xe.getTrangThai().trim().isEmpty()) {
            return "Vui lòng chọn trạng thái xe.";
        }
        return null;
    }
}
