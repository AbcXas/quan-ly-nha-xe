package com.nhaxe.controller;

import com.nhaxe.dao.ChuyenXeDAO;
import com.nhaxe.dao.PhuXeDAO;
import com.nhaxe.dao.TaiXeDAO;
import com.nhaxe.dao.TuyenDuongDAO;
import com.nhaxe.dao.XeDAO;
import com.nhaxe.model.ChuyenXe;
import com.nhaxe.model.PhuXe;
import com.nhaxe.model.TaiXe;
import com.nhaxe.model.TuyenDuong;
import com.nhaxe.util.SessionManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ChuyenXeController {

    private final ChuyenXeDAO chuyenXeDAO;
    private final TuyenDuongDAO tuyenDuongDAO;
    private final XeDAO xeDAO;
    private final TaiXeDAO taiXeDAO;
    private final PhuXeDAO phuXeDAO;

    public ChuyenXeController() {
        this.chuyenXeDAO = new ChuyenXeDAO();
        this.tuyenDuongDAO = new TuyenDuongDAO();
        this.xeDAO = new XeDAO();
        this.taiXeDAO = new TaiXeDAO();
        this.phuXeDAO = new PhuXeDAO();
    }

    public ActionResult<List<ChuyenXeDAO.ChuyenXeInfo>> search(Integer maTuyen, LocalDate tuNgay, LocalDate denNgay,
                                                               String trangThai, String keyword) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng lập lịch chuyến xe.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.",
                    chuyenXeDAO.search(maTuyen, tuNgay, denNgay, trangThai, keyword));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<List<TuyenDuong>> loadAllRoutes() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", tuyenDuongDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tuyến đường: " + e.getMessage());
        }
    }

    public ActionResult<List<XeDAO.XeInfo>> loadAllVehicles() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", xeDAO.findAllWithLoaiXe());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách xe: " + e.getMessage());
        }
    }

    public ActionResult<List<TaiXe>> loadAllDrivers() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", taiXeDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách tài xế: " + e.getMessage());
        }
    }

    public ActionResult<List<PhuXe>> loadAllAssistants() {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập.");
        }
        try {
            return ActionResult.ok("Thành công.", phuXeDAO.findAll());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách phụ xe: " + e.getMessage());
        }
    }

    public ActionResult<ChuyenXe> create(ChuyenXe chuyenXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền lập lịch chuyến xe.");
        }
        String err = validateInput(chuyenXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            int maChuyen = chuyenXeDAO.insertWithSeats(chuyenXe, SessionManager.getCurrentUsername());
            return ActionResult.ok("Lập lịch chuyến #" + maChuyen
                    + " và sinh toàn bộ ghế 'TRONG' thành công.", chuyenXe);
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi lập lịch chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<ChuyenXe> update(ChuyenXe chuyenXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật chuyến xe.");
        }
        if (chuyenXe.getMaChuyenXe() <= 0) {
            return ActionResult.fail("Vui lòng chọn chuyến xe cần cập nhật.");
        }
        String err = validateInput(chuyenXe);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            boolean ok = chuyenXeDAO.updateChuyenXe(chuyenXe, SessionManager.getCurrentUsername());
            if (ok) {
                return ActionResult.ok("Cập nhật chuyến xe #" + chuyenXe.getMaChuyenXe() + " thành công.", chuyenXe);
            }
            return ActionResult.fail("Không tìm thấy chuyến xe cần cập nhật.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật chuyến xe: " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(int maChuyenXe) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa chuyến xe.");
        }
        try {
            boolean ok = chuyenXeDAO.deleteChuyenXe(maChuyenXe, SessionManager.getCurrentUsername());
            if (ok) {
                return ActionResult.ok("Đã xóa chuyến xe #" + maChuyenXe + " và toàn bộ ghế của chuyến.");
            }
            return ActionResult.fail("Không tìm thấy chuyến xe để xóa.");
        } catch (ChuyenXeDAO.BusinessRuleException e) {
            return ActionResult.fail(e.getMessage());
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi xóa chuyến xe: " + e.getMessage());
        }
    }

    private String validateInput(ChuyenXe cx) {
        if (cx == null || cx.getMaTuyen() <= 0) {
            return "Vui lòng chọn tuyến đường.";
        }
        if (cx.getBienSoXe() == null || cx.getBienSoXe().trim().isEmpty()) {
            return "Vui lòng chọn xe.";
        }
        if (cx.getMaTaiXe() <= 0) {
            return "Vui lòng chọn tài xế.";
        }
        if (cx.getThoiGianXuatBen() == null) {
            return "Vui lòng chọn thời gian xuất bến.";
        }
        if (cx.getThoiGianDuKienDen() == null) {
            return "Vui lòng chọn thời gian dự kiến đến.";
        }
        if (!cx.getThoiGianDuKienDen().isAfter(cx.getThoiGianXuatBen())) {
            return "Thời gian dự kiến đến phải sau thời gian xuất bến.";
        }
        if (cx.getGiaVeThucTe() == null || cx.getGiaVeThucTe().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá vé thực tế phải lớn hơn hoặc bằng 0.";
        }
        if (cx.getTrangThai() == null || cx.getTrangThai().trim().isEmpty()) {
            return "Vui lòng chọn trạng thái chuyến xe.";
        }
        return null;
    }
}
