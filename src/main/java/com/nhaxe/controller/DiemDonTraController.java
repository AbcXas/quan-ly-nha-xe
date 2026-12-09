package com.nhaxe.controller;

import com.nhaxe.dao.DiemDonTraDAO;
import com.nhaxe.dao.NhatKyHeThongDAO;
import com.nhaxe.model.DiemDonTra;
import com.nhaxe.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class DiemDonTraController {

    private final DiemDonTraDAO diemDonTraDAO;
    private final NhatKyHeThongDAO nhatKyDAO;

    public DiemDonTraController() {
        this.diemDonTraDAO = new DiemDonTraDAO();
        this.nhatKyDAO = new NhatKyHeThongDAO();
    }

    public ActionResult<List<DiemDonTraDAO.DiemDonTraInfo>> search(Integer maTuyen, String loaiDiem, String keyword) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Bạn không có quyền truy cập chức năng quản lý điểm đón/trả.");
        }
        try {
            return ActionResult.ok("Tải dữ liệu thành công.", diemDonTraDAO.search(maTuyen, loaiDiem, keyword));
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi tải danh sách điểm đón/trả: " + e.getMessage());
        }
    }

    public ActionResult<DiemDonTra> create(DiemDonTra diem) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền thêm điểm đón/trả.");
        }
        String err = validate(diem);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            int id = diemDonTraDAO.insert(diem);
            if (id > 0) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "THEM_DIEM_DON_TRA", "DIEM_DON_TRA",
                        String.valueOf(id), "Thêm điểm " + diem.getTenDiem() + " (" + diem.getLoaiDiem()
                                + ") cho tuyến #" + diem.getMaTuyen());
                return ActionResult.ok("Thêm điểm đón/trả thành công.", diem);
            }
            return ActionResult.fail("Không thể thêm điểm đón/trả.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi thêm điểm đón/trả: " + e.getMessage());
        }
    }

    public ActionResult<DiemDonTra> update(DiemDonTra diem) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền cập nhật điểm đón/trả.");
        }
        if (diem.getMaDiem() <= 0) {
            return ActionResult.fail("Vui lòng chọn điểm đón/trả cần cập nhật.");
        }
        String err = validate(diem);
        if (err != null) {
            return ActionResult.fail(err);
        }

        try {
            boolean ok = diemDonTraDAO.update(diem);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "SUA_DIEM_DON_TRA", "DIEM_DON_TRA",
                        String.valueOf(diem.getMaDiem()), "Cập nhật điểm " + diem.getTenDiem());
                return ActionResult.ok("Cập nhật điểm đón/trả thành công.", diem);
            }
            return ActionResult.fail("Không tìm thấy điểm đón/trả để cập nhật.");
        } catch (SQLException e) {
            return ActionResult.fail("Lỗi CSDL khi cập nhật điểm đón/trả: " + e.getMessage());
        }
    }

    public ActionResult<Void> delete(int maDiem) {
        if (!SessionManager.isAdmin()) {
            return ActionResult.fail("Chỉ ADMIN mới có quyền xóa điểm đón/trả.");
        }
        try {
            boolean ok = diemDonTraDAO.delete(maDiem);
            if (ok) {
                nhatKyDAO.ghiNhatKy(SessionManager.getCurrentUsername(), "XOA_DIEM_DON_TRA", "DIEM_DON_TRA",
                        String.valueOf(maDiem), "Xóa điểm đón/trả #" + maDiem);
                return ActionResult.ok("Xóa điểm đón/trả thành công.");
            }
            return ActionResult.fail("Không tìm thấy điểm đón/trả để xóa.");
        } catch (SQLException e) {
            return ActionResult.fail("Không thể xóa điểm đón/trả vì đã được sử dụng trong vé xe.");
        }
    }

    private String validate(DiemDonTra d) {
        if (d == null || d.getMaTuyen() <= 0) {
            return "Vui lòng chọn tuyến đường.";
        }
        if (d.getTenDiem() == null || d.getTenDiem().trim().isEmpty()) {
            return "Vui lòng nhập tên điểm đón/trả.";
        }
        if (d.getTenDiem().trim().length() > 150) {
            return "Tên điểm tối đa 150 ký tự.";
        }
        if (d.getThuTu() < 0) {
            return "Thứ tự phải lớn hơn hoặc bằng 0.";
        }
        String loai = d.getLoaiDiem();
        if (!"ĐÓN".equals(loai) && !"TRẢ".equals(loai) && !"CẢ HAI".equals(loai)) {
            return "Loại điểm chỉ được phép là 'ĐÓN', 'TRẢ' hoặc 'CẢ HAI'.";
        }
        return null;
    }
}
