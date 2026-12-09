package com.nhaxe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ThanhToan {

    private long maThanhToan;
    private int maVe;
    private BigDecimal soTien;
    private String loaiGiaoDich;
    private String phuongThuc;
    private String trangThai;
    private LocalDateTime thoiDiem;

    public ThanhToan() {
    }

    public ThanhToan(int maVe, BigDecimal soTien, String loaiGiaoDich,
                     String phuongThuc, String trangThai, LocalDateTime thoiDiem) {
        this.maVe = maVe;
        this.soTien = soTien;
        this.loaiGiaoDich = loaiGiaoDich;
        this.phuongThuc = phuongThuc;
        this.trangThai = trangThai;
        this.thoiDiem = thoiDiem;
    }

    public ThanhToan(long maThanhToan, int maVe, BigDecimal soTien, String loaiGiaoDich,
                     String phuongThuc, String trangThai, LocalDateTime thoiDiem) {
        this.maThanhToan = maThanhToan;
        this.maVe = maVe;
        this.soTien = soTien;
        this.loaiGiaoDich = loaiGiaoDich;
        this.phuongThuc = phuongThuc;
        this.trangThai = trangThai;
        this.thoiDiem = thoiDiem;
    }

    public long getMaThanhToan() {
        return maThanhToan;
    }

    public void setMaThanhToan(long maThanhToan) {
        this.maThanhToan = maThanhToan;
    }

    public int getMaVe() {
        return maVe;
    }

    public void setMaVe(int maVe) {
        this.maVe = maVe;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getLoaiGiaoDich() {
        return loaiGiaoDich;
    }

    public void setLoaiGiaoDich(String loaiGiaoDich) {
        this.loaiGiaoDich = loaiGiaoDich;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

    @Override
    public String toString() {
        return "ThanhToan{" +
                "maThanhToan=" + maThanhToan +
                ", maVe=" + maVe +
                ", soTien=" + soTien +
                ", loaiGiaoDich='" + loaiGiaoDich + '\'' +
                ", trangThai='" + trangThai + '\'' +
                '}';
    }
}
