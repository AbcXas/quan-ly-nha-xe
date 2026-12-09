package com.nhaxe.controller;

import com.nhaxe.dao.LoaiXeDAO;
import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.model.GheXe;
import com.nhaxe.model.LoaiXe;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class LoaiXeController {

    private final LoaiXeDAO loaiXeDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public LoaiXeController() {
        this.loaiXeDAO = new LoaiXeDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<LoaiXe>> search(String keyword) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng quản lý loại xe.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.", loaiXeDAO.search(keyword));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách loại xe: " + e.getMessage());
        }
    }

    public ActionResult<List<LoaiXe>> findActive() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", loaiXeDAO.findActive());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải loại xe hoạt động: " + e.getMessage());
        }
    }

    public ActionResult<List<GheXe>> findSeatsByLoaiXe(int maLoaiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", loaiXeDAO.findSeatsByLoaiXe(maLoaiXe));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách ghế mẫu: " + e.getMessage());
        }
    }

    public ActionResult<LoaiXe> create(LoaiXe loaiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm loại xe.");
        }
        String err = validate(loaiXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (loaiXeDAO.existsByTen(loaiXe.getTenLoaiXe(), null)) {
                return ActionResult.fail("Tên loại xe đã tồn tại.");
            }
            int id = loaiXeDAO.insertWithAutoSeats(loaiXe);
            if (id > 0) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_LOAI_XE", "LOAI_XE",
                        String.valueOf(id), "Thêm loại xe " + loaiXe.getTenLoaiXe()
                                + " (" + loaiXe.getSoGhe() + " ghế) và tự động sinh sơ đồ ghế.");
                return ActionResult.ok("Thêm loại xe và sinh " + loaiXe.getSoGhe() + " ghế thành công.", loaiXe);
            }
            return ActionResult.fail("Không thể thêm loại xe.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm loại xe: " + e.getMessage());
        }
    }

    public ActionResult<LoaiXe> update(LoaiXe loaiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật loại xe.");
        }
        if (loaiXe.getMaLoaiXe() <= 0) {
            return ActionResult.fail("Vui lòng chọn loại xe cần cập nhật.");
        }
        String err = validate(loaiXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (loaiXeDAO.existsByTen(loaiXe.getTenLoaiXe(), loaiXe.getMaLoaiXe())) {
                return ActionResult.fail("Tên loại xe đã tồn tại.");
            }
            boolean ok = loaiXeDAO.update(loaiXe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_LOAI_XE", "LOAI_XE",
                        String.valueOf(loaiXe.getMaLoaiXe()), "Cập nhật loại xe " + loaiXe.getTenLoaiXe());
                return ActionResult.ok("Cập nhật loại xe thành công.", loaiXe);
            }
            return ActionResult.fail("Không tìm thấy loại xe để cập nhật.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật loại xe: " + e.getMessage());
        }
    }

    public ActionResult<Void> regenerateSeats(int maLoaiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền sinh lại sơ đồ ghế.");
        }
        try {
            LoaiXe lx = loaiXeDAO.findById(maLoaiXe);
            if (lx == null) {
                return ActionResult.fail("Không tìm thấy loại xe.");
            }
            loaiXeDAO.regenerateSeatsIfUnused(lx);
            nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SINH_LAI_GHE_MAU", "LOAI_XE",
                    String.valueOf(maLoaiXe), "Sinh lại " + lx.getSoGhe() + " ghế mẫu cho " + lx.getTenLoaiXe());
            return ActionResult.ok("Đã sinh lại " + lx.getSoGhe() + " ghế mẫu thành công.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể sinh lại ghế mẫu (có thể ghế đã được gắn vào chuyến xe): " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(int maLoaiXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa loại xe.");
        }
        try {
            boolean ok = loaiXeDAO.delete(maLoaiXe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "XOA_LOAI_XE", "LOAI_XE",
                        String.valueOf(maLoaiXe), "Xóa loại xe #" + maLoaiXe);
                return ActionResult.ok("Xóa loại xe thành công.");
            }
            return ActionResult.fail("Không tìm thấy loại xe để xóa.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa loại xe vì đang được xe hoặc chuyến xe sử dụng.");
        }
    }

    private String validate(LoaiXe lx) {
        if (lx == null || lx.getTenLoaiXe() == null || lx.getTenLoaiXe().trim().isEmpty()) {
            return "Vui lòng nhập tên loại xe.";
        }
        if (lx.getTenLoaiXe().trim().length() > 50) {
            return "Tên loại xe tối đa 50 ký tự.";
        }
        if (lx.getSoGhe() <= 0) {
            return "Số ghế phải lớn hơn 0.";
        }
        if (lx.getSoTang() <= 0 || lx.getSoHang() <= 0 || lx.getSoDay() <= 0) {
            return "Số tầng, số hàng và số dãy phải lớn hơn 0.";
        }
        return null;
    }
}
