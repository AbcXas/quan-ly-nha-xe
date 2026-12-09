package com.nhaxe.util;

import com.nhaxe.model.NhanVien;
import com.nhaxe.model.TaiKhoan;

public class SessionManager {

    private static TaiKhoan currentUser;
    private static NhanVien currentNhanVien;

    private SessionManager() {
    }

    public static void login(TaiKhoan taiKhoan) {
        currentUser = taiKhoan;
        currentNhanVien = null;
    }

    public static void login(TaiKhoan taiKhoan, NhanVien nhanVien) {
        currentUser = taiKhoan;
        currentNhanVien = nhanVien;
    }

    public static void logout() {
        currentUser = null;
        currentNhanVien = null;
    }

    public static TaiKhoan getCurrentUser() {
        return currentUser;
    }

    public static NhanVien getCurrentNhanVien() {
        return currentNhanVien;
    }

    public static String getCurrentUsername() {
        return currentUser != null ? currentUser.getTenDangNhap() : null;
    }

    public static String getCurrentRole() {
        return currentUser != null ? currentUser.getVaiTro() : null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getVaiTro());
    }

    public static boolean isStaff() {
        return currentUser != null && "STAFF".equalsIgnoreCase(currentUser.getVaiTro());
    }
}
