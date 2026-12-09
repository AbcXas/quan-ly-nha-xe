package com.nhaxe.model;

import java.math.BigDecimal;

public class TuyenDuong {

    private int maTuyen;
    private String diemDi;
    private String diemDen;
    private BigDecimal quangDuong;
    private int thoiGianDuKien;
    private BigDecimal giaVeNiemYet;
    private String trangThai;

    public TuyenDuong() {
    }

    public TuyenDuong(int maTuyen, String diemDi, String diemDen, BigDecimal quangDuong,
                      int thoiGianDuKien, BigDecimal giaVeNiemYet, String trangThai) {
        this.maTuyen = maTuyen;
        this.diemDi = diemDi;
        this.diemDen = diemDen;
        this.quangDuong = quangDuong;
        this.thoiGianDuKien = thoiGianDuKien;
        this.giaVeNiemYet = giaVeNiemYet;
        this.trangThai = trangThai;
    }

    public int getMaTuyen() {
        return maTuyen;
    }

    public void setMaTuyen(int maTuyen) {
        this.maTuyen = maTuyen;
    }

    public String getDiemDi() {
        return diemDi;
    }

    public void setDiemDi(String diemDi) {
        this.diemDi = diemDi;
    }

    public String getDiemDen() {
        return diemDen;
    }

    public void setDiemDen(String diemDen) {
        this.diemDen = diemDen;
    }

    public BigDecimal getQuangDuong() {
        return quangDuong;
    }

    public void setQuangDuong(BigDecimal quangDuong) {
        this.quangDuong = quangDuong;
    }

    public int getThoiGianDuKien() {
        return thoiGianDuKien;
    }

    public void setThoiGianDuKien(int thoiGianDuKien) {
        this.thoiGianDuKien = thoiGianDuKien;
    }

    public BigDecimal getGiaVeNiemYet() {
        return giaVeNiemYet;
    }

    public void setGiaVeNiemYet(BigDecimal giaVeNiemYet) {
        this.giaVeNiemYet = giaVeNiemYet;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return diemDi + " -> " + diemDen;
    }
}
