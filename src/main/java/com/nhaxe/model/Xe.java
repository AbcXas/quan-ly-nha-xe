package com.nhaxe.model;

public class Xe {

    private String bienSoXe;
    private int maLoaiXe;
    private String hangXe;
    private Integer namSanXuat;
    private String trangThai;

    public Xe() {
    }

    public Xe(String bienSoXe, int maLoaiXe, String hangXe, Integer namSanXuat, String trangThai) {
        this.bienSoXe = bienSoXe;
        this.maLoaiXe = maLoaiXe;
        this.hangXe = hangXe;
        this.namSanXuat = namSanXuat;
        this.trangThai = trangThai;
    }

    public String getBienSoXe() {
        return bienSoXe;
    }

    public void setBienSoXe(String bienSoXe) {
        this.bienSoXe = bienSoXe;
    }

    public int getMaLoaiXe() {
        return maLoaiXe;
    }

    public void setMaLoaiXe(int maLoaiXe) {
        this.maLoaiXe = maLoaiXe;
    }

    public String getHangXe() {
        return hangXe;
    }

    public void setHangXe(String hangXe) {
        this.hangXe = hangXe;
    }

    public Integer getNamSanXuat() {
        return namSanXuat;
    }

    public void setNamSanXuat(Integer namSanXuat) {
        this.namSanXuat = namSanXuat;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return bienSoXe;
    }
}
