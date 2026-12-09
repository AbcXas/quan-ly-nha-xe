package com.nhaxe.model;

public class PhuXe {

    private int maPhuXe;
    private String hoTen;
    private String soCCCD;
    private String soDienThoai;
    private String trangThai;

    public PhuXe() {
    }

    public PhuXe(int maPhuXe, String hoTen, String soCCCD, String soDienThoai, String trangThai) {
        this.maPhuXe = maPhuXe;
        this.hoTen = hoTen;
        this.soCCCD = soCCCD;
        this.soDienThoai = soDienThoai;
        this.trangThai = trangThai;
    }

    public int getMaPhuXe() {
        return maPhuXe;
    }

    public void setMaPhuXe(int maPhuXe) {
        this.maPhuXe = maPhuXe;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoCCCD() {
        return soCCCD;
    }

    public void setSoCCCD(String soCCCD) {
        this.soCCCD = soCCCD;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return hoTen;
    }
}
