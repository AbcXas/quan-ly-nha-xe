package com.nhaxe.controller;

import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.dao.PhuXeDAO;
import com.nhaxe.model.PhuXe;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class PhuXeController {

    private final PhuXeDAO phuXeDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public PhuXeController() {
        this.phuXeDAO = new PhuXeDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<PhuXe>> search(String keyword, String trangThai) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng quản lý phụ xe.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.", phuXeDAO.search(keyword, trangThai));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách phụ xe: " + e.getMessage());
        }
    }

    public ActionResult<PhuXe> create(PhuXe phuXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm phụ xe.");
        }
        String err = validate(phuXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (phuXeDAO.existsByCCCD(phuXe.getSoCCCD(), null)) {
                return ActionResult.fail("Số CCCD '" + phuXe.getSoCCCD().trim() + "' đã tồn tại.");
            }
            int id = phuXeDAO.insert(phuXe);
            if (id > 0) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_PHU_XE", "PHU_XE",
                        String.valueOf(id), "Thêm phụ xe " + phuXe.getHoTen() + " (CCCD: " + phuXe.getSoCCCD() + ")");
                return ActionResult.ok("Thêm phụ xe thành công.", phuXe);
            }
            return ActionResult.fail("Không thể thêm phụ xe.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm phụ xe: " + e.getMessage());
        }
    }

    public ActionResult<PhuXe> update(PhuXe phuXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật phụ xe.");
        }
        if (phuXe.getMaPhuXe() <= 0) {
            return ActionResult.fail("Vui lòng chọn phụ xe cần cập nhật.");
        }
        String err = validate(phuXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            if (phuXeDAO.existsByCCCD(phuXe.getSoCCCD(), phuXe.getMaPhuXe())) {
                return ActionResult.fail("Số CCCD '" + phuXe.getSoCCCD().trim() + "' đã tồn tại ở phụ xe khác.");
            }
            boolean ok = phuXeDAO.update(phuXe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_PHU_XE", "PHU_XE",
                        String.valueOf(phuXe.getMaPhuXe()), "Cập nhật phụ xe " + phuXe.getHoTen());
                return ActionResult.ok("Cập nhật phụ xe thành công.", phuXe);
            }
            return ActionResult.fail("Không tìm thấy phụ xe để cập nhật.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật phụ xe: " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(int maPhuXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa phụ xe.");
        }
        try {
            boolean ok = phuXeDAO.delete(maPhuXe);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "XOA_PHU_XE", "PHU_XE",
                        String.valueOf(maPhuXe), "Xóa phụ xe #" + maPhuXe);
                return ActionResult.ok("Xóa phụ xe thành công.");
            }
            return ActionResult.fail("Không tìm thấy phụ xe để xóa.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa phụ xe vì đã được phân công trong chuyến xe.");
        }
    }

    private String validate(PhuXe px) {
        if (px == null || px.getHoTen() == null || px.getHoTen().trim().isEmpty()) {
            return "Vui lòng nhập họ tên phụ xe.";
        }
        if (px.getHoTen().trim().length() > 100) {
            return "Họ tên tối đa 100 ký tự.";
        }
        if (px.getSoCCCD() == null || !px.getSoCCCD().trim().matches("^[0-9]{9,12}$")) {
            return "Số CCCD phải gồm 9 đến 12 chữ số.";
        }
        if (px.getSoDienThoai() == null || !px.getSoDienThoai().trim().matches("^0[0-9]{8,10}$")) {
            return "Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).";
        }
        if (px.getTrangThai() == null || px.getTrangThai().trim().isEmpty()) {
            return "Vui lòng chọn trạng thái phụ xe.";
        }
        return null;
    }
}
