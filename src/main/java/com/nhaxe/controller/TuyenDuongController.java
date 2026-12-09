package com.nhaxe.controller;

import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.dao.TuyenDuongDAO;
import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.SessionManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TuyenDuongController {

    private final TuyenDuongDAO tuyenDuongDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public TuyenDuongController() {
        this.tuyenDuongDAO = new TuyenDuongDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<TuyenDuong>> search(String keyword, String trangThai) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng quản lý tuyến đường.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.", tuyenDuongDAO.search(keyword, trangThai));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tuyến đường: " + e.getMessage());
        }
    }

    public ActionResult<List<TuyenDuong>> findAll() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", tuyenDuongDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tuyến đường: " + e.getMessage());
        }
    }

    public ActionResult<TuyenDuong> create(TuyenDuong tuyen) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm tuyến đường.");
        }
        String err = validate(tuyen);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (tuyenDuongDAO.existsRoute(tuyen.getDiemDi(), tuyen.getDiemDen(), null)) {
                return ActionResult.fail("Tuyến đường '" + tuyen.getDiemDi().trim()
                        + " -> " + tuyen.getDiemDen().trim() + "' đã tồn tại.");
            }
            int id = tuyenDuongDAO.insert(tuyen);
            if (id > 0) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_TUYEN_DUONG", "TUYEN_DUONG",
                        String.valueOf(id), "Thêm tuyến " + tuyen.getDiemDi() + " -> " + tuyen.getDiemDen());
                return ActionResult.ok("Thêm tuyến đường thành công.", tuyen);
            }
            return ActionResult.fail("Không thể thêm tuyến đường.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm tuyến đường: " + e.getMessage());
        }
    }

    public ActionResult<TuyenDuong> update(TuyenDuong tuyen) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật tuyến đường.");
        }
        if (tuyen.getMaTuyen() <= 0) {
            return ActionResult.fail("Vui lòng chọn tuyến đường cần cập nhật.");
        }
        String err = validate(tuyen);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (tuyenDuongDAO.existsRoute(tuyen.getDiemDi(), tuyen.getDiemDen(), tuyen.getMaTuyen())) {
                return ActionResult.fail("Tuyến đường '" + tuyen.getDiemDi().trim()
                        + " -> " + tuyen.getDiemDen().trim() + "' đã tồn tại.");
            }
            boolean ok = tuyenDuongDAO.update(tuyen);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_TUYEN_DUONG", "TUYEN_DUONG",
                        String.valueOf(tuyen.getMaTuyen()),
                        "Cập nhật tuyến " + tuyen.getDiemDi() + " -> " + tuyen.getDiemDen());
                return ActionResult.ok("Cập nhật tuyến đường thành công.", tuyen);
            }
            return ActionResult.fail("Không tìm thấy tuyến đường để cập nhật.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật tuyến đường: " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(int maTuyen) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa tuyến đường.");
        }
        try {
            boolean ok = tuyenDuongDAO.delete(maTuyen);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "XOA_TUYEN_DUONG", "TUYEN_DUONG",
                        String.valueOf(maTuyen), "Xóa tuyến đường #" + maTuyen);
                return ActionResult.ok("Xóa tuyến đường thành công.");
            }
            return ActionResult.fail("Không tìm thấy tuyến đường để xóa.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa tuyến đường vì đã có điểm đón/trả hoặc chuyến xe liên kết.");
        }
    }

    private String validate(TuyenDuong td) {
        if (td == null || td.getDiemDi() == null || td.getDiemDi().trim().isEmpty()) {
            return "Vui lòng nhập điểm đi.";
        }
        if (td.getDiemDen() == null || td.getDiemDen().trim().isEmpty()) {
            return "Vui lòng nhập điểm đến.";
        }
        if (td.getDiemDi().trim().equalsIgnoreCase(td.getDiemDen().trim())) {
            return "Điểm đi và điểm đến không được trùng nhau.";
        }
        if (td.getQuangDuong() != null && td.getQuangDuong().compareTo(BigDecimal.ZERO) < 0) {
            return "Quãng đường phải lớn hơn hoặc bằng 0.";
        }
        if (td.getThoiGianDuKien() <= 0) {
            return "Thời gian dự kiến (phút) phải lớn hơn 0.";
        }
        if (td.getGiaVeNiemYet() == null || td.getGiaVeNiemYet().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá vé niêm yết phải lớn hơn hoặc bằng 0.";
        }
        if (td.getTrangThai() == null || td.getTrangThai().trim().isEmpty()) {
            return "Vui lòng chọn trạng thái tuyến đường.";
        }
        return null;
    }
}
