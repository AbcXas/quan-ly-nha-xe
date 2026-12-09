package com.nhaxe.model;

public class DiemDonTra {

    private int maDiem;
    private int maTuyen;
    private String tenDiem;
    private String diaChi;
    private int thuTu;
    private String loaiDiem;
    private boolean trangThai;

    public DiemDonTra() {
    }

    public DiemDonTra(int maDiem, int maTuyen, String tenDiem, String diaChi,
                      int thuTu, String loaiDiem, boolean trangThai) {
        this.maDiem = maDiem;
        this.maTuyen = maTuyen;
        this.tenDiem = tenDiem;
        this.diaChi = diaChi;
        this.thuTu = thuTu;
        this.loaiDiem = loaiDiem;
        this.trangThai = trangThai;
    }

    public int getMaDiem() {
        return maDiem;
    }

    public void setMaDiem(int maDiem) {
        this.maDiem = maDiem;
    }

    public int getMaTuyen() {
        return maTuyen;
    }

    public void setMaTuyen(int maTuyen) {
        this.maTuyen = maTuyen;
    }

    public String getTenDiem() {
        return tenDiem;
    }

    public void setTenDiem(String tenDiem) {
        this.tenDiem = tenDiem;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public int getThuTu() {
        return thuTu;
    }

    public void setThuTu(int thuTu) {
        this.thuTu = thuTu;
    }

    public String getLoaiDiem() {
        return loaiDiem;
    }

    public void setLoaiDiem(String loaiDiem) {
        this.loaiDiem = loaiDiem;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return tenDiem + " (" + loaiDiem + ")";
    }
}
