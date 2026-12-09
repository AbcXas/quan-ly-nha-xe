package com.nhaxe.model;

public class GheXe {

    private int maGhe;
    private int maLoaiXe;
    private String viTriGhe;
    private int tang;
    private int hang;
    private int day;
    private boolean trangThaiSuDung;

    public GheXe() {
    }

    public GheXe(int maGhe, int maLoaiXe, String viTriGhe, int tang,
                 int hang, int day, boolean trangThaiSuDung) {
        this.maGhe = maGhe;
        this.maLoaiXe = maLoaiXe;
        this.viTriGhe = viTriGhe;
        this.tang = tang;
        this.hang = hang;
        this.day = day;
        this.trangThaiSuDung = trangThaiSuDung;
    }

    public int getMaGhe() {
        return maGhe;
    }

    public void setMaGhe(int maGhe) {
        this.maGhe = maGhe;
    }

    public int getMaLoaiXe() {
        return maLoaiXe;
    }

    public void setMaLoaiXe(int maLoaiXe) {
        this.maLoaiXe = maLoaiXe;
    }

    public String getViTriGhe() {
        return viTriGhe;
    }

    public void setViTriGhe(String viTriGhe) {
        this.viTriGhe = viTriGhe;
    }

    public int getTang() {
        return tang;
    }

    public void setTang(int tang) {
        this.tang = tang;
    }

    public int getHang() {
        return hang;
    }

    public void setHang(int hang) {
        this.hang = hang;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public boolean isTrangThaiSuDung() {
        return trangThaiSuDung;
    }

    public void setTrangThaiSuDung(boolean trangThaiSuDung) {
        this.trangThaiSuDung = trangThaiSuDung;
    }

    @Override
    public String toString() {
        return viTriGhe;
    }
}
