package com.nhaxe.model;

public class LoaiXe {

    private int maLoaiXe;
    private String tenLoaiXe;
    private int soGhe;
    private int soTang;
    private int soHang;
    private int soDay;
    private boolean trangThai;

    public LoaiXe() {
    }

    public LoaiXe(int maLoaiXe, String tenLoaiXe, int soGhe, int soTang,
                  int soHang, int soDay, boolean trangThai) {
        this.maLoaiXe = maLoaiXe;
        this.tenLoaiXe = tenLoaiXe;
        this.soGhe = soGhe;
        this.soTang = soTang;
        this.soHang = soHang;
        this.soDay = soDay;
        this.trangThai = trangThai;
    }

    public int getMaLoaiXe() {
        return maLoaiXe;
    }

    public void setMaLoaiXe(int maLoaiXe) {
        this.maLoaiXe = maLoaiXe;
    }

    public String getTenLoaiXe() {
        return tenLoaiXe;
    }

    public void setTenLoaiXe(String tenLoaiXe) {
        this.tenLoaiXe = tenLoaiXe;
    }

    public int getSoGhe() {
        return soGhe;
    }

    public void setSoGhe(int soGhe) {
        this.soGhe = soGhe;
    }

    public int getSoTang() {
        return soTang;
    }

    public void setSoTang(int soTang) {
        this.soTang = soTang;
    }

    public int getSoHang() {
        return soHang;
    }

    public void setSoHang(int soHang) {
        this.soHang = soHang;
    }

    public int getSoDay() {
        return soDay;
    }

    public void setSoDay(int soDay) {
        this.soDay = soDay;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return tenLoaiXe;
    }
}
