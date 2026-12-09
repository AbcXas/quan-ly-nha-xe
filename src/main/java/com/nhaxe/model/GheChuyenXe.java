package com.nhaxe.model;

import java.time.LocalDateTime;

public class GheChuyenXe {

    private long maGheChuyen;
    private int maChuyenXe;
    private int maGhe;
    private String trangThaiGhe;
    private LocalDateTime thoiDiemHetHanGiu;

    public GheChuyenXe() {
    }

    public GheChuyenXe(int maChuyenXe, int maGhe, String trangThaiGhe, LocalDateTime thoiDiemHetHanGiu) {
        this.maChuyenXe = maChuyenXe;
        this.maGhe = maGhe;
        this.trangThaiGhe = trangThaiGhe;
        this.thoiDiemHetHanGiu = thoiDiemHetHanGiu;
    }

    public GheChuyenXe(long maGheChuyen, int maChuyenXe, int maGhe,
                       String trangThaiGhe, LocalDateTime thoiDiemHetHanGiu) {
        this.maGheChuyen = maGheChuyen;
        this.maChuyenXe = maChuyenXe;
        this.maGhe = maGhe;
        this.trangThaiGhe = trangThaiGhe;
        this.thoiDiemHetHanGiu = thoiDiemHetHanGiu;
    }

    public long getMaGheChuyen() {
        return maGheChuyen;
    }

    public void setMaGheChuyen(long maGheChuyen) {
        this.maGheChuyen = maGheChuyen;
    }

    public int getMaChuyenXe() {
        return maChuyenXe;
    }

    public void setMaChuyenXe(int maChuyenXe) {
        this.maChuyenXe = maChuyenXe;
    }

    public int getMaGhe() {
        return maGhe;
    }

    public void setMaGhe(int maGhe) {
        this.maGhe = maGhe;
    }

    public String getTrangThaiGhe() {
        return trangThaiGhe;
    }

    public void setTrangThaiGhe(String trangThaiGhe) {
        this.trangThaiGhe = trangThaiGhe;
    }

    public LocalDateTime getThoiDiemHetHanGiu() {
        return thoiDiemHetHanGiu;
    }

    public void setThoiDiemHetHanGiu(LocalDateTime thoiDiemHetHanGiu) {
        this.thoiDiemHetHanGiu = thoiDiemHetHanGiu;
    }

    @Override
    public String toString() {
        return "GheChuyenXe{" +
                "maGheChuyen=" + maGheChuyen +
                ", maChuyenXe=" + maChuyenXe +
                ", maGhe=" + maGhe +
                ", trangThaiGhe='" + trangThaiGhe + '\'' +
                '}';
    }
}
