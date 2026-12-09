package com.nhaxe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VeXe {

    private int maVe;
    private long maGheChuyen;
    private int maKhachHang;
    private String tenDangNhap;
    private Integer maDiemDon;
    private Integer maDiemTra;
    private BigDecimal giaVe;
    private LocalDateTime thoiDiemDat;
    private String trangThaiVe;
    private Long maGheHieuLuc;

    public VeXe() {
    }

    public VeXe(long maGheChuyen, int maKhachHang, String tenDangNhap,
                Integer maDiemDon, Integer maDiemTra, BigDecimal giaVe,
                LocalDateTime thoiDiemDat, String trangThaiVe) {
        this.maGheChuyen = maGheChuyen;
        this.maKhachHang = maKhachHang;
        this.tenDangNhap = tenDangNhap;
        this.maDiemDon = maDiemDon;
        this.maDiemTra = maDiemTra;
        this.giaVe = giaVe;
        this.thoiDiemDat = thoiDiemDat;
        this.trangThaiVe = trangThaiVe;
    }

    public VeXe(int maVe, long maGheChuyen, int maKhachHang, String tenDangNhap,
                Integer maDiemDon, Integer maDiemTra, BigDecimal giaVe,
                LocalDateTime thoiDiemDat, String trangThaiVe, Long maGheHieuLuc) {
        this.maVe = maVe;
        this.maGheChuyen = maGheChuyen;
        this.maKhachHang = maKhachHang;
        this.tenDangNhap = tenDangNhap;
        this.maDiemDon = maDiemDon;
        this.maDiemTra = maDiemTra;
        this.giaVe = giaVe;
        this.thoiDiemDat = thoiDiemDat;
        this.trangThaiVe = trangThaiVe;
        this.maGheHieuLuc = maGheHieuLuc;
    }

    public int getMaVe() {
        return maVe;
    }

    public void setMaVe(int maVe) {
        this.maVe = maVe;
    }

    public long getMaGheChuyen() {
        return maGheChuyen;
    }

    public void setMaGheChuyen(long maGheChuyen) {
        this.maGheChuyen = maGheChuyen;
    }

    public int getMaKhachHang() {
        return maKhachHang;
    }

    public void setMaKhachHang(int maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public Integer getMaDiemDon() {
        return maDiemDon;
    }

    public void setMaDiemDon(Integer maDiemDon) {
        this.maDiemDon = maDiemDon;
    }

    public Integer getMaDiemTra() {
        return maDiemTra;
    }

    public void setMaDiemTra(Integer maDiemTra) {
        this.maDiemTra = maDiemTra;
    }

    public BigDecimal getGiaVe() {
        return giaVe;
    }

    public void setGiaVe(BigDecimal giaVe) {
        this.giaVe = giaVe;
    }

    public LocalDateTime getThoiDiemDat() {
        return thoiDiemDat;
    }

    public void setThoiDiemDat(LocalDateTime thoiDiemDat) {
        this.thoiDiemDat = thoiDiemDat;
    }

    public String getTrangThaiVe() {
        return trangThaiVe;
    }

    public void setTrangThaiVe(String trangThaiVe) {
        this.trangThaiVe = trangThaiVe;
    }

    public Long getMaGheHieuLuc() {
        return maGheHieuLuc;
    }

    public void setMaGheHieuLuc(Long maGheHieuLuc) {
        this.maGheHieuLuc = maGheHieuLuc;
    }

    @Override
    public String toString() {
        return "VeXe{" +
                "maVe=" + maVe +
                ", maGheChuyen=" + maGheChuyen +
                ", maKhachHang=" + maKhachHang +
                ", trangThaiVe='" + trangThaiVe + '\'' +
                ", giaVe=" + giaVe +
                '}';
    }
}
