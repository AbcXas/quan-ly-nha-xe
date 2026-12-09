package com.nhaxe.model;

import java.time.LocalDateTime;

public class NhatKyHeThong {

    private long maNhatKy;
    private String tenDangNhap;
    private String hanhDong;
    private String doiTuong;
    private String maDoiTuong;
    private LocalDateTime thoiDiem;
    private String noiDung;

    public NhatKyHeThong() {
    }

    public NhatKyHeThong(String tenDangNhap, String hanhDong, String doiTuong,
                         String maDoiTuong, LocalDateTime thoiDiem, String noiDung) {
        this.tenDangNhap = tenDangNhap;
        this.hanhDong = hanhDong;
        this.doiTuong = doiTuong;
        this.maDoiTuong = maDoiTuong;
        this.thoiDiem = thoiDiem;
        this.noiDung = noiDung;
    }

    public NhatKyHeThong(long maNhatKy, String tenDangNhap, String hanhDong,
                         String doiTuong, String maDoiTuong, LocalDateTime thoiDiem, String noiDung) {
        this.maNhatKy = maNhatKy;
        this.tenDangNhap = tenDangNhap;
        this.hanhDong = hanhDong;
        this.doiTuong = doiTuong;
        this.maDoiTuong = maDoiTuong;
        this.thoiDiem = thoiDiem;
        this.noiDung = noiDung;
    }

    public long getMaNhatKy() {
        return maNhatKy;
    }

    public void setMaNhatKy(long maNhatKy) {
        this.maNhatKy = maNhatKy;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getDoiTuong() {
        return doiTuong;
    }

    public void setDoiTuong(String doiTuong) {
        this.doiTuong = doiTuong;
    }

    public String getMaDoiTuong() {
        return maDoiTuong;
    }

    public void setMaDoiTuong(String maDoiTuong) {
        this.maDoiTuong = maDoiTuong;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    @Override
    public String toString() {
        return "NhatKyHeThong{" +
                "maNhatKy=" + maNhatKy +
                ", tenDangNhap='" + tenDangNhap + '\'' +
                ", hanhDong='" + hanhDong + '\'' +
                ", doiTuong='" + doiTuong + '\'' +
                ", maDoiTuong='" + maDoiTuong + '\'' +
                ", thoiDiem=" + thoiDiem +
                '}';
    }
}
