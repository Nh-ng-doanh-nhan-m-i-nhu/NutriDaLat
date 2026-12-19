package vn.nutridalat.backend.service;

import java.util.Locale;

enum NganHangVietQr {
    TCB("970407", "Techcombank"), MB("970422", "MB Bank"), ACB("970416", "ACB");

    final String bin;
    final String ten;

    NganHangVietQr(String bin, String ten) {
        this.bin = bin;
        this.ten = ten;
    }

    static NganHangVietQr tuMa(String giaTri) {
        if (giaTri == null) return null;
        return switch (giaTri.strip().toUpperCase(Locale.ROOT)) {
            case "TCB", "TECHCOMBANK" -> TCB;
            case "MB", "MBBANK", "MB BANK" -> MB;
            case "ACB" -> ACB;
            default -> null;
        };
    }

    boolean hoTroSePay() { return this == MB || this == ACB; }
}
