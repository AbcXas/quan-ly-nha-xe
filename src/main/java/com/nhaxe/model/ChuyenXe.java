package com.nhaxe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ChuyenXe {

    private int maChuyenXe;
    private int maTuyen;
    private String bienSoXe;
    private int maTaiXe;
    private Integer maPhuXe;
    private LocalDateTime thoiGianXuatBen;
    private LocalDateTime thoiGianDuKienDen;
    private BigDecimal giaVeThucTe;
    private String trangThai;

    public ChuyenXe() {
    }

    public ChuyenXe(int maChuyenXe, int maTuyen, String bienSoXe, int maTaiXe, Integer maPhuXe,
                    LocalDateTime thoiGianXuatBen, LocalDateTime thoiGianDuKienDen,
                    BigDecimal giaVeThucTe, String trangThai) {
        this.maChuyenXe = maChuyenXe;
        this.maTuyen = maTuyen;
        this.bienSoXe = bienSoXe;
        this.maTaiXe = maTaiXe;
        this.maPhuXe = maPhuXe;
        this.thoiGianXuatBen = thoiGianXuatBen;
        this.thoiGianDuKienDen = thoiGianDuKienDen;
        this.giaVeThucTe = giaVeThucTe;
        this.trangThai = trangThai;
    }

    public int getMaChuyenXe() {
        return maChuyenXe;
    }

    public void setMaChuyenXe(int maChuyenXe) {
        this.maChuyenXe = maChuyenXe;
    }

    public int getMaTuyen() {
        return maTuyen;
    }

    public void setMaTuyen(int maTuyen) {
        this.maTuyen = maTuyen;
    }

    public String getBienSoXe() {
        return bienSoXe;
    }

    public void setBienSoXe(String bienSoXe) {
        this.bienSoXe = bienSoXe;
    }

    public int getMaTaiXe() {
        return maTaiXe;
    }

    public void setMaTaiXe(int maTaiXe) {
        this.maTaiXe = maTaiXe;
    }

    public Integer getMaPhuXe() {
        return maPhuXe;
    }

    public void setMaPhuXe(Integer maPhuXe) {
        this.maPhuXe = maPhuXe;
    }

    public LocalDateTime getThoiGianXuatBen() {
        return thoiGianXuatBen;
    }

    public void setThoiGianXuatBen(LocalDateTime thoiGianXuatBen) {
        this.thoiGianXuatBen = thoiGianXuatBen;
    }

    public LocalDateTime getThoiGianDuKienDen() {
        return thoiGianDuKienDen;
    }

    public void setThoiGianDuKienDen(LocalDateTime thoiGianDuKienDen) {
        this.thoiGianDuKienDen = thoiGianDuKienDen;
    }

    public BigDecimal getGiaVeThucTe() {
        return giaVeThucTe;
    }

    public void setGiaVeThucTe(BigDecimal giaVeThucTe) {
        this.giaVeThucTe = giaVeThucTe;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "ChuyenXe{" +
                "maChuyenXe=" + maChuyenXe +
                ", bienSoXe='" + bienSoXe + '\'' +
                ", thoiGianXuatBen=" + thoiGianXuatBen +
                ", trangThai='" + trangThai + '\'' +
                '}';
    }
}
