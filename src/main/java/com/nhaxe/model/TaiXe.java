package com.nhaxe.model;

import java.time.LocalDate;

public class TaiXe {

    private int maTaiXe;
    private String hoTen;
    private String soCCCD;
    private String hangBangLai;
    private String soDienThoai;
    private LocalDate ngayHetHanBangLai;
    private String trangThai;

    public TaiXe() {
    }

    public TaiXe(int maTaiXe, String hoTen, String soCCCD, String hangBangLai,
                 String soDienThoai, LocalDate ngayHetHanBangLai, String trangThai) {
        this.maTaiXe = maTaiXe;
        this.hoTen = hoTen;
        this.soCCCD = soCCCD;
        this.hangBangLai = hangBangLai;
        this.soDienThoai = soDienThoai;
        this.ngayHetHanBangLai = ngayHetHanBangLai;
        this.trangThai = trangThai;
    }

    public int getMaTaiXe() {
        return maTaiXe;
    }

    public void setMaTaiXe(int maTaiXe) {
        this.maTaiXe = maTaiXe;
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

    public String getHangBangLai() {
        return hangBangLai;
    }

    public void setHangBangLai(String hangBangLai) {
        this.hangBangLai = hangBangLai;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public LocalDate getNgayHetHanBangLai() {
        return ngayHetHanBangLai;
    }

    public void setNgayHetHanBangLai(LocalDate ngayHetHanBangLai) {
        this.ngayHetHanBangLai = ngayHetHanBangLai;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return hoTen + " (" + hangBangLai + ")";
    }
}
