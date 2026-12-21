package vn.nutridalat.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@EnabledIfEnvironmentVariable(named = "NUTRIDALAT_TEST_POSTGRES", matches = "true")
class FlywayNangCapThanhToanPostgreSqlTest {

    @Test
    void nangCapQuaV7DenV20GiuNguyenDonCuVaQuyenXemBill() throws SQLException {
        String schema = "thu_nang_cap_" + UUID.randomUUID().toString().replace("-", "");
        Flyway flyway = flyway(schema, "4");
        assertEquals(5, flyway.migrate().migrationsExecuted);
        assertEquals("4", flyway.info().current().getVersion().getVersion());

        try (Connection ketNoi = ketNoi(schema)) {
            taoDonMau(ketNoi, "THU-COD");
            themQuyenBill(ketNoi, "THU-COD");
        }

        assertEquals(1, flyway(schema, "5").migrate().migrationsExecuted);
        try (Connection ketNoi = ketNoi(schema)) {
            taoDonMau(ketNoi, "THU-VNPAY");
            try (var lenh = ketNoi.createStatement()) {
                assertEquals(1, lenh.executeUpdate("""
                    UPDATE don_hang
                    SET phuong_thuc_thanh_toan = 'VNPAY', trang_thai_vnpay = 'DA_THANH_TOAN',
                        ma_giao_dich_vnpay = 'VNPAY-THU-1'
                    WHERE ma_don_hang = 'THU-VNPAY'
                    """));
            }
            themQuyenBill(ketNoi, "THU-VNPAY");
        }

        assertEquals(1, flyway(schema, "6").migrate().migrationsExecuted);
        String donCu;
        String dongHangCu;
        String quyenBillCu;
        try (Connection ketNoi = ketNoi(schema)) {
            taoDonMau(ketNoi, "THU-VIETQR");
            try (var lenh = ketNoi.createStatement()) {
                assertEquals(1, lenh.executeUpdate("""
                    UPDATE don_hang
                    SET phuong_thuc_thanh_toan = 'VIETQR', vietqr_so_tai_khoan = '0000000000',
                        vietqr_ten_tai_khoan = 'TAI KHOAN THU', vietqr_ma_giao_dich = 'QR-THU-1',
                        vietqr_xac_nhan_at = CURRENT_TIMESTAMP
                    WHERE ma_don_hang = 'THU-VIETQR'
                    """));
            }
            themQuyenBill(ketNoi, "THU-VIETQR");
            donCu = docDonCu(ketNoi);
            dongHangCu = docMotGiaTri(ketNoi, "SELECT jsonb_agg(to_jsonb(c) ORDER BY c.id)::text FROM chi_tiet_don_hang c");
            quyenBillCu = docQuyenBill(ketNoi);
        }

        assertEquals(1, flyway(schema, "7").migrate().migrationsExecuted);
        try (Connection ketNoi = ketNoi(schema)) {
            assertEquals(donCu, docDonCu(ketNoi));
        }

        Flyway banMoi = flyway(schema, "9");
        assertEquals(2, banMoi.migrate().migrationsExecuted);
        banMoi.validate();
        assertEquals(List.of("1", "2", "3", "4", "5", "6", "7", "8", "9"),
                Arrays.stream(banMoi.info().applied()).filter(m -> m.getVersion() != null)
                        .map(m -> m.getVersion().getVersion()).toList());
        assertEquals(0, banMoi.migrate().migrationsExecuted);

        Flyway banVanChuyen = flyway(schema, "20");
        assertEquals(1, banVanChuyen.migrate().migrationsExecuted);
        banVanChuyen.validate();
        assertEquals("20", banVanChuyen.info().current().getVersion().getVersion());

        try (Connection ketNoi = ketNoi(schema)) {
            assertEquals(donCu, docDonCu(ketNoi));
            assertEquals(dongHangCu, docMotGiaTri(ketNoi,
                    "SELECT jsonb_agg(to_jsonb(c) ORDER BY c.id)::text FROM chi_tiet_don_hang c"));
            assertEquals(quyenBillCu, docQuyenBill(ketNoi));
            assertEquals("3", docMotGiaTri(ketNoi, """
                SELECT count(*) FROM don_hang
                WHERE thanh_toan_ma_phien IS NULL AND thanh_toan_lien_ket IS NULL
                  AND thanh_toan_trang_thai IS NULL AND thanh_toan_ma_giao_dich IS NULL
                  AND thanh_toan_xac_nhan_at IS NULL AND tai_khoan_khach_hang_id IS NULL
                  AND ma_hang_van_chuyen = 'NOI_BO' AND ma_van_don_doi_tac IS NULL
                """));
            assertEquals("0", docMotGiaTri(ketNoi, "SELECT count(*) FROM tai_khoan_khach_hang"));
            assertEquals("0", docMotGiaTri(ketNoi, "SELECT count(*) FROM xac_thuc_tai_khoan_khach"));
        }
    }

    @Test
    void flywayV21KhongCapQuyenNhanXetHoiTo() throws SQLException {
        String schema = "thu_v21_" + UUID.randomUUID().toString().replace("-", "");
        flyway(schema, "20").migrate();
        try (Connection ketNoi = ketNoi(schema)) {
            taoDonMau(ketNoi, "THU-KHACH-VANG-LAI");
        }
        var migration = flyway(schema, "21");
        assertEquals(1, migration.migrate().migrationsExecuted);
        migration.validate();
        try (Connection ketNoi = ketNoi(schema)) {
            assertEquals("false", docMotGiaTri(ketNoi,
                    "SELECT dat_khi_dang_nhap::text FROM don_hang WHERE ma_don_hang = 'THU-KHACH-VANG-LAI'"));
            assertEquals("0", docMotGiaTri(ketNoi, "SELECT count(*) FROM khuyen_mai WHERE chi_thanh_vien"));
        }

        String schemaSach = "thu_v21_sach_" + UUID.randomUUID().toString().replace("-", "");
        var banSach = flyway(schemaSach, "21");
        banSach.migrate();
        banSach.validate();
        assertEquals("21", banSach.info().current().getVersion().getVersion());
    }

    @Test
    void nangCapV22VaV23BaoToanDuLieuVaTachQuyenKhachHang() throws SQLException {
        String schema = "thu_v23_" + UUID.randomUUID().toString().replace("-", "");
        flyway(schema, "21").migrate();
        try (Connection ketNoi = ketNoi(schema)) {
            taoDonMau(ketNoi, "THU-TRUOC-V23");
        }
        var banMoi = flyway(schema, "23");
        assertEquals(2, banMoi.migrate().migrationsExecuted);
        banMoi.validate();
        try (Connection ketNoi = ketNoi(schema)) {
            assertEquals("ADMIN", docMotGiaTri(ketNoi, """
                SELECT string_agg(vt.ma, ',' ORDER BY vt.ma) FROM vai_tro_quyen vq
                JOIN vai_tro vt ON vt.id = vq.vai_tro_id JOIN quyen q ON q.id = vq.quyen_id
                WHERE q.ma = 'KHACH_HANG_QUAN_LY'
                """));
            assertEquals("true", docMotGiaTri(ketNoi, """
                SELECT (thanh_toan_het_han_at IS NULL)::text FROM don_hang WHERE ma_don_hang = 'THU-TRUOC-V23'
                """));
        }
    }

    @Test
    void nangCapV27GiuDonCuVaBaoVeMaThanhToanRieng() throws SQLException {
        String schema = "thu_v27_" + UUID.randomUUID().toString().replace("-", "");
        flyway(schema, "26").migrate();
        try (Connection ketNoi = ketNoi(schema)) {
            taoDonMau(ketNoi, "THU-V27-CU");
            try (var lenh = ketNoi.createStatement()) {
                assertEquals(1, lenh.executeUpdate("""
                    UPDATE don_hang SET phuong_thuc_thanh_toan='VIETQR', vietqr_ngan_hang='MB',
                      vietqr_so_tai_khoan='0000000001', vietqr_ten_tai_khoan='TAI KHOAN THU'
                    WHERE ma_don_hang='THU-V27-CU'
                    """));
            }
        }

        var banMoi = flyway(schema, "27");
        assertEquals(1, banMoi.migrate().migrationsExecuted);
        banMoi.validate();
        try (Connection ketNoi = ketNoi(schema); var lenh = ketNoi.createStatement()) {
            assertEquals("true", docMotGiaTri(ketNoi, """
                SELECT (vietqr_ma_thanh_toan IS NULL AND vietqr_sepay_giao_dich_id IS NULL
                    AND vietqr_xac_nhan_at IS NULL)::text FROM don_hang WHERE ma_don_hang='THU-V27-CU'
                """));
            String ma1 = "NDLP" + "A".repeat(21);
            String ma2 = "NDLP" + "B".repeat(21);
            chenDonVietQrV27(ketNoi, "THU-V27-MOI1", ma1);
            chenDonVietQrV27(ketNoi, "THU-V27-MOI2", ma2);
            assertEquals("23505", assertThrows(SQLException.class,
                    () -> chenDonVietQrV27(ketNoi, "THU-V27-TRUNG", ma1)).getSQLState());
            assertEquals("23514", assertThrows(SQLException.class, () -> lenh.executeUpdate("""
                UPDATE don_hang SET vietqr_ma_thanh_toan='NDLPAAAAAAAAAAAAAAAAAAAAA'
                WHERE ma_don_hang='THU-V27-CU'
                """)).getSQLState());
            assertEquals("23514", assertThrows(SQLException.class, () -> lenh.executeUpdate("""
                UPDATE don_hang SET vietqr_so_tai_khoan='0000000002' WHERE ma_don_hang='THU-V27-MOI1'
                """)).getSQLState());
            assertEquals("23514", assertThrows(SQLException.class, () -> lenh.executeUpdate("""
                UPDATE don_hang SET vietqr_so_tien_yeu_cau=1, tong_cod=1 WHERE ma_don_hang='THU-V27-MOI1'
                """)).getSQLState());
            assertEquals("23514", assertThrows(SQLException.class, () -> lenh.executeUpdate("""
                UPDATE don_hang SET vietqr_ma_giao_dich='THU-1', vietqr_xac_nhan_at=CURRENT_TIMESTAMP
                WHERE ma_don_hang='THU-V27-MOI1'
                """)).getSQLState());
            String xid = UUID.randomUUID().toString();
            try (var capNhat = ketNoi.prepareStatement("""
                UPDATE don_hang SET vietqr_ma_giao_dich=?, vietqr_xac_nhan_at=CURRENT_TIMESTAMP,
                  vietqr_sepay_giao_dich_id=CAST(? AS UUID) WHERE ma_don_hang=?
                """)) {
                capNhat.setString(1, "THU-1");
                capNhat.setString(2, xid);
                capNhat.setString(3, "THU-V27-MOI1");
                assertEquals(1, capNhat.executeUpdate());
                capNhat.setString(1, "THU-2");
                capNhat.setString(3, "THU-V27-MOI2");
                assertEquals("23505", assertThrows(SQLException.class, capNhat::executeUpdate).getSQLState());
            }
            assertEquals("23514", assertThrows(SQLException.class, () -> lenh.executeUpdate("""
                UPDATE don_hang SET vietqr_sepay_giao_dich_id=NULL WHERE ma_don_hang='THU-V27-MOI1'
                """)).getSQLState());
            assertEquals("1", docMotGiaTri(ketNoi, "SELECT count(*)::text FROM don_hang WHERE vietqr_sepay_giao_dich_id IS NOT NULL"));
        }
    }

    private void chenDonVietQrV27(Connection ketNoi, String maDon, String maThanhToan) throws SQLException {
        try (var lenh = ketNoi.prepareStatement("""
            INSERT INTO don_hang (ma_don_hang, khoa_idempotency, hash_yeu_cau, trang_thai,
                ho_ten_nguoi_nhan, so_dien_thoai, tinh_thanh_id, phuong_xa_id, ten_tinh_snapshot,
                ten_phuong_xa_snapshot, dia_chi_chi_tiet, bang_phi_van_chuyen_id, loai_quy_tac_phi,
                nguon_khoang_cach, phuong_thuc_tinh_phi, khu_vuc_van_chuyen_snapshot,
                tien_hang, phi_van_chuyen, tong_cod, so_ngay_giao_min, so_ngay_giao_max,
                phuong_thuc_thanh_toan, vietqr_ngan_hang, vietqr_so_tai_khoan, vietqr_ten_tai_khoan,
                vietqr_ma_thanh_toan, vietqr_so_tien_yeu_cau, vietqr_tien_te, vietqr_phat_hanh_at, created_at)
            SELECT ?, ?, hash_yeu_cau, trang_thai, ho_ten_nguoi_nhan, so_dien_thoai, tinh_thanh_id, phuong_xa_id,
                ten_tinh_snapshot, ten_phuong_xa_snapshot, dia_chi_chi_tiet, bang_phi_van_chuyen_id,
                loai_quy_tac_phi, nguon_khoang_cach, phuong_thuc_tinh_phi, khu_vuc_van_chuyen_snapshot,
                tien_hang, phi_van_chuyen, tong_cod, so_ngay_giao_min, so_ngay_giao_max,
                'VIETQR', 'MB', vietqr_so_tai_khoan, vietqr_ten_tai_khoan, ?, tong_cod, 'VND',
                CURRENT_TIMESTAMP, CURRENT_TIMESTAMP FROM don_hang WHERE ma_don_hang='THU-V27-CU'
            """)) {
            lenh.setString(1, maDon);
            lenh.setString(2, maDon);
            lenh.setString(3, maThanhToan);
            assertEquals(1, lenh.executeUpdate());
        }
    }
    private Flyway flyway(String schema, String mucTieu) {
        return Flyway.configure()
                .dataSource(urlPostgreSqlThu(), System.getenv("SPRING_DATASOURCE_USERNAME"),
                        System.getenv("SPRING_DATASOURCE_PASSWORD"))
                .schemas(schema).target(MigrationVersion.fromVersion(mucTieu)).load();
    }

    private Connection ketNoi(String schema) throws SQLException {
        Connection ketNoi = DriverManager.getConnection(urlPostgreSqlThu(),
                System.getenv("SPRING_DATASOURCE_USERNAME"), System.getenv("SPRING_DATASOURCE_PASSWORD"));
        ketNoi.setSchema(schema);
        return ketNoi;
    }

    private String urlPostgreSqlThu() {
        String url = System.getenv("SPRING_DATASOURCE_URL");
        assertTrue(url != null && (url.startsWith("jdbc:postgresql://127.0.0.1:")
                || url.startsWith("jdbc:postgresql://localhost:")), "Ca nâng cấp cần PostgreSQL thử trên loopback.");
        return url;
    }

    private void taoDonMau(Connection ketNoi, String maDon) throws SQLException {
        try (var lenh = ketNoi.prepareStatement("""
            INSERT INTO don_hang (ma_don_hang, khoa_idempotency, hash_yeu_cau, trang_thai,
                ho_ten_nguoi_nhan, so_dien_thoai, tinh_thanh_id, phuong_xa_id, ten_tinh_snapshot,
                ten_phuong_xa_snapshot, dia_chi_chi_tiet, bang_phi_van_chuyen_id, loai_quy_tac_phi,
                nguon_khoang_cach, phuong_thuc_tinh_phi, khu_vuc_van_chuyen_snapshot,
                tien_hang, phi_van_chuyen, tong_cod, so_ngay_giao_min, so_ngay_giao_max)
            SELECT ?, ?, 'yeu-cau-thu', 'CHO_XAC_NHAN', 'Nguoi nhan thu', '0900000000',
                t.id, p.id, t.ten, p.ten, 'Dia chi thu', b.id, b.loai_quy_tac,
                'FALLBACK', 'FALLBACK_ZONE', 'NOI_THANH_DALAT', 100000, b.phi, 100000+b.phi,
                b.so_ngay_min, b.so_ngay_max
            FROM phuong_xa p
            JOIN tinh_thanh t ON t.id = p.tinh_thanh_id
            JOIN bang_phi_van_chuyen b ON b.khu_vuc_van_chuyen_id = p.khu_vuc_van_chuyen_id
            WHERE p.ma = 'LD_DL_P01' AND b.loai_quy_tac = 'FALLBACK_ZONE'
            """)) {
            lenh.setString(1, maDon);
            lenh.setString(2, maDon);
            assertEquals(1, lenh.executeUpdate());
        }
        try (var lenh = ketNoi.prepareStatement("""
            INSERT INTO chi_tiet_don_hang (don_hang_id, bien_the_san_pham_id, ten_san_pham_snapshot,
                ten_bien_the_snapshot, sku_snapshot, so_luong, don_gia, thanh_tien)
            SELECT d.id, b.id, 'Dac san thu', 'Goi thu', b.sku, 1, d.tien_hang, d.tien_hang
            FROM don_hang d CROSS JOIN (SELECT id, sku FROM bien_the_san_pham ORDER BY id LIMIT 1) b
            WHERE d.ma_don_hang = ?
            """)) {
            lenh.setString(1, maDon);
            assertEquals(1, lenh.executeUpdate());
        }
    }

    private void themQuyenBill(Connection ketNoi, String maDon) throws SQLException {
        try (var lenh = ketNoi.prepareStatement("""
            INSERT INTO quyen_truy_cap_don_hang (don_hang_id, muc_dich, token_hash)
            SELECT id, 'XEM_DON', ? FROM don_hang WHERE ma_don_hang = ?
            """)) {
            lenh.setString(1, "grant-" + maDon);
            lenh.setString(2, maDon);
            assertEquals(1, lenh.executeUpdate());
        }
    }

    private String docDonCu(Connection ketNoi) throws SQLException {
        return docMotGiaTri(ketNoi, """
            SELECT jsonb_agg(to_jsonb(d) - ARRAY['thanh_toan_ma_phien', 'thanh_toan_lien_ket',
                'thanh_toan_trang_thai', 'thanh_toan_ma_giao_dich', 'thanh_toan_xac_nhan_at',
                'tai_khoan_khach_hang_id', 'ma_hang_van_chuyen', 'ten_hang_van_chuyen',
                'ma_dich_vu_van_chuyen', 'ten_dich_vu_van_chuyen', 'ma_van_don_doi_tac',
                'trang_thai_van_don_doi_tac', 'duong_dan_in_nhan', 'khoi_luong_gram',
                'thoi_gian_giao_du_kien', 'phi_van_chuyen_doi_tac'] ORDER BY d.id)::text
            FROM don_hang d
            """);
    }

    private String docQuyenBill(Connection ketNoi) throws SQLException {
        return docMotGiaTri(ketNoi, """
            SELECT jsonb_agg(to_jsonb(q) ORDER BY q.id)::text FROM quyen_truy_cap_don_hang q
            """);
    }

    private String docMotGiaTri(Connection ketNoi, String sql) throws SQLException {
        try (var lenh = ketNoi.createStatement(); var ketQua = lenh.executeQuery(sql)) {
            assertTrue(ketQua.next());
            return ketQua.getString(1);
        }
    }
}
