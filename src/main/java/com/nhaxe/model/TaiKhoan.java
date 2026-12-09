package com.nhaxe.model;

public class TaiKhoan {

    private String tenDangNhap;
    private int maNhanVien;
    private String matKhau;
    private String vaiTro;
    private boolean trangThai;
    private int soLanDangNhapSai;

    public TaiKhoan() {
    }

    public TaiKhoan(String tenDangNhap, int maNhanVien, String matKhau, String vaiTro) {
        this.tenDangNhap = tenDangNhap;
        this.maNhanVien = maNhanVien;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.trangThai = true;
        this.soLanDangNhapSai = 0;
    }

    public TaiKhoan(String tenDangNhap, int maNhanVien, String matKhau,
                    String vaiTro, boolean trangThai, int soLanDangNhapSai) {
        this.tenDangNhap = tenDangNhap;
        this.maNhanVien = maNhanVien;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
        this.soLanDangNhapSai = soLanDangNhapSai;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public int getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(int maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public int getSoLanDangNhapSai() {
        return soLanDangNhapSai;
    }

    public void setSoLanDangNhapSai(int soLanDangNhapSai) {
        this.soLanDangNhapSai = soLanDangNhapSai;
    }

    @Override
    public String toString() {
        return "TaiKhoan{" +
                "tenDangNhap='" + tenDangNhap + '\'' +
                ", maNhanVien=" + maNhanVien +
                ", vaiTro='" + vaiTro + '\'' +
                ", trangThai=" + trangThai +
                ", soLanDangNhapSai=" + soLanDangNhapSai +
                '}';
    }
}
