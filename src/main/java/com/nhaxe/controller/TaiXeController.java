package com.nhaxe.controller;

import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.dao.TaiXeDAO;
import com.nhaxe.model.TaiXe;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class TaiXeController {

    private final TaiXeDAO taiXeDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public TaiXeController() {
        this.taiXeDAO = new TaiXeDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<TaiXe>> search(String keyword, String trangThai) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng quản lý tài xế.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.", taiXeDAO.search(keyword, trangThai));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tài xế: " + e.getMessage());
        }
    }

    public ActionResult<TaiXe> create(TaiXe taiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm tài xế.");
        }
        String err = validate(taiXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (taiXeDAO.existsByCCCD(taiXe.getSoCCCD(), null)) {
                return ActionResult.fail("Số CCCD '" + taiXe.getSoCCCD().trim() + "' đã tồn tại.");
            }
            int id = taiXeDAO.insert(taiXe);
            if (id > 0) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_TAI_XE", "TAI_XE",
                        String.valueOf(id), "Thêm tài xế " + taiXe.getHoTen() + " (CCCD: " + taiXe.getSoCCCD() + ")");
                return ActionResult.ok("Thêm tài xế thành công.", taiXe);
            }
            return ActionResult.fail("Không thể thêm tài xế.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm tài xế: " + e.getMessage());
        }
    }

    public ActionResult<TaiXe> update(TaiXe taiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật tài xế.");
        }
        if (taiXe.getMaTaiXe() <= 0) {
            return ActionResult.fail("Vui lòng chọn tài xế cần cập nhật.");
        }
        String err = validate(taiXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (taiXeDAO.existsByCCCD(taiXe.getSoCCCD(), taiXe.getMaTaiXe())) {
                return ActionResult.fail("Số CCCD '" + taiXe.getSoCCCD().trim() + "' đã tồn tại ở tài xế khác.");
            }
            boolean ok = taiXeDAO.update(taiXe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_TAI_XE", "TAI_XE",
                        String.valueOf(taiXe.getMaTaiXe()), "Cập nhật tài xế " + taiXe.getHoTen());
                return ActionResult.ok("Cập nhật tài xế thành công.", taiXe);
            }
            return ActionResult.fail("Không tìm thấy tài xế để cập nhật.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật tài xế: " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(int maTaiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa tài xế.");
        }
        try {
            boolean ok = taiXeDAO.delete(maTaiXe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "XOA_TAI_XE", "TAI_XE",
                        String.valueOf(maTaiXe), "Xóa tài xế #" + maTaiXe);
                return ActionResult.ok("Xóa tài xế thành công.");
            }
            return ActionResult.fail("Không tìm thấy tài xế để xóa.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa tài xế vì đã được phân công trong chuyến xe.");
        }
    }

    private String validate(TaiXe tx) {
        if (tx == null || tx.getHoTen() == null || tx.getHoTen().trim().isEmpty()) {
            return "Vui lòng nhập họ tên tài xế.";
        }
        if (tx.getHoTen().trim().length() > 100) {
            return "Họ tên tối đa 100 ký tự.";
        }
        if (tx.getSoCCCD() == null || !tx.getSoCCCD().trim().matches("^[0-9]{9,12}$")) {
            return "Số CCCD phải gồm 9 đến 12 chữ số.";
        }
        if (tx.getHangBangLai() == null || tx.getHangBangLai().trim().isEmpty()) {
            return "Vui lòng nhập/chọn hạng bằng lái.";
        }
        if (tx.getSoDienThoai() == null || !tx.getSoDienThoai().trim().matches("^0[0-9]{8,10}$")) {
            return "Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).";
        }
        if (tx.getNgayHetHanBangLai() == null) {
            return "Vui lòng chọn ngày hết hạn bằng lái.";
        }
        if (tx.getTrangThai() == null || tx.getTrangThai().trim().isEmpty()) {
            return "Vui lòng chọn trạng thái tài xế.";
        }
        return null;
    }
}
