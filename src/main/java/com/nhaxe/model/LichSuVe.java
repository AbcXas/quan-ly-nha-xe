package com.nhaxe.model;

import java.time.LocalDateTime;

public class LichSuVe {

    private long maLichSu;
    private int maVe;
    private String tenDangNhap;
    private String loaiThaoTac;
    private LocalDateTime thoiDiem;
    private String lyDo;
    private String thongTinCu;
    private String thongTinMoi;

    public LichSuVe() {
    }

    public LichSuVe(int maVe, String tenDangNhap, String loaiThaoTac,
                    LocalDateTime thoiDiem, String lyDo, String thongTinCu, String thongTinMoi) {
        this.maVe = maVe;
        this.tenDangNhap = tenDangNhap;
        this.loaiThaoTac = loaiThaoTac;
        this.thoiDiem = thoiDiem;
        this.lyDo = lyDo;
        this.thongTinCu = thongTinCu;
        this.thongTinMoi = thongTinMoi;
    }

    public LichSuVe(long maLichSu, int maVe, String tenDangNhap, String loaiThaoTac,
                    LocalDateTime thoiDiem, String lyDo, String thongTinCu, String thongTinMoi) {
        this.maLichSu = maLichSu;
        this.maVe = maVe;
        this.tenDangNhap = tenDangNhap;
        this.loaiThaoTac = loaiThaoTac;
        this.thoiDiem = thoiDiem;
        this.lyDo = lyDo;
        this.thongTinCu = thongTinCu;
        this.thongTinMoi = thongTinMoi;
    }

    public long getMaLichSu() {
        return maLichSu;
    }

    public void setMaLichSu(long maLichSu) {
        this.maLichSu = maLichSu;
    }

    public int getMaVe() {
        return maVe;
    }

    public void setMaVe(int maVe) {
        this.maVe = maVe;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getLoaiThaoTac() {
        return loaiThaoTac;
    }

    public void setLoaiThaoTac(String loaiThaoTac) {
        this.loaiThaoTac = loaiThaoTac;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getThongTinCu() {
        return thongTinCu;
    }

    public void setThongTinCu(String thongTinCu) {
        this.thongTinCu = thongTinCu;
    }

    public String getThongTinMoi() {
        return thongTinMoi;
    }

    public void setThongTinMoi(String thongTinMoi) {
        this.thongTinMoi = thongTinMoi;
    }

    @Override
    public String toString() {
        return "LichSuVe{" +
                "maLichSu=" + maLichSu +
                ", maVe=" + maVe +
                ", tenDangNhap='" + tenDangNhap + '\'' +
                ", loaiThaoTac='" + loaiThaoTac + '\'' +
                ", thoiDiem=" + thoiDiem +
                '}';
    }
}
