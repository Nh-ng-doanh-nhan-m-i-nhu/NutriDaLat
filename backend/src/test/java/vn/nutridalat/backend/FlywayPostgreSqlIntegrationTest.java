package vn.nutridalat.backend;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.postgresql.util.PSQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "NUTRIDALAT_TEST_POSTGRES", matches = "true")
class FlywayPostgreSqlIntegrationTest {

    private static final String PHI_PHUONG = """
            INSERT INTO bang_phi_van_chuyen (loai_quy_tac, pham_vi, phuong_xa_id, phi,
                so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den)
            VALUES ('FALLBACK_ZONE', 'PHUONG_XA', ?, 0, 1, 2, ?::timestamptz, ?::timestamptz)
            RETURNING id
            """;
    private static final String PHI_KM = """
            INSERT INTO bang_phi_van_chuyen (loai_quy_tac, cuc_ly_co_so_km, buoc_nhay_km,
                phi_co_so, phi_buoc_nhay, phi_tran, so_ngay_min, so_ngay_max,
                hieu_luc_tu, hieu_luc_den, dang_ap_dung)
            VALUES ('KM_STEP', 0, ?, 0, 1000, 10000, 1, 2, ?::timestamptz, ?::timestamptz, ?)
            RETURNING id
            """;
    private static final String DONG_HOAN = """
            INSERT INTO chi_tiet_hang_hoan (phieu_hoan_hang_id, chi_tiet_don_hang_id,
                bien_the_san_pham_id, don_hang_id, so_luong_thuc_nhan, so_luong_dat_chuan, so_luong_khong_dat)
            VALUES (?, ?, ?, ?, 1, 1, 0) RETURNING id
            """;

    @Autowired
    private DataSource dataSource;

    private Connection connection;
    private String maThu;
    private long tinh;
    private long phuong;
    private long phi;
    private long bienThe;
    private long donA;
    private long dongA;

    @BeforeEach
    void taoDuLieu() throws SQLException {
        connection = dataSource.getConnection();
        assertEquals("PostgreSQL", connection.getMetaData().getDatabaseProductName());
        connection.setAutoCommit(false);

        maThu = "db02-" + UUID.randomUUID().toString().substring(0, 12);
        long vung = docSo("INSERT INTO khu_vuc_van_chuyen (ma_vung, ten_vung) VALUES (?, 'Vung thu') RETURNING id", maThu);
        tinh = taoTinh(maThu);
        phuong = docSo("""
                INSERT INTO phuong_xa (tinh_thanh_id, khu_vuc_van_chuyen_id, ma, ten)
                VALUES (?, ?, ?, 'Phuong thu') RETURNING id
                """, tinh, vung, maThu);
        phi = docSo(PHI_PHUONG, phuong, "2000-01-01", "2000-02-01");

        long danhMuc = docSo("INSERT INTO danh_muc (ten, slug) VALUES ('Danh muc thu', ?) RETURNING id", maThu);
        long sanPham = docSo("""
                INSERT INTO san_pham (danh_muc_id, ten, slug, trang_thai)
                VALUES (?, 'San pham thu', ?, 'CONG_KHAI') RETURNING id
                """, danhMuc, maThu);
        bienThe = docSo("""
                INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, gia_ban, so_luong_ton)
                VALUES (?, ?, 'Bien the thu', 100000, 20) RETURNING id
                """, sanPham, maThu);
        donA = taoDon(maThu);
        dongA = taoDong(donA);
    }

    @AfterEach
    void hoanTacDuLieu() throws SQLException {
        if (connection != null) {
            try (Connection ketNoi = connection) {
                if (!ketNoi.getAutoCommit()) {
                    ketNoi.rollback();
                }
            }
        }
    }

    @Test
    @DisplayName("Flyway V1–V3 tạo đủ 30 bảng nghiệp vụ")
    void flyway() throws SQLException {
        assertEquals(3, docSo("SELECT count(*) FROM flyway_schema_history WHERE version IN ('1', '2', '3') AND success"));
        assertEquals(30, docSo("""
                SELECT count(*) FROM information_schema.tables
                WHERE table_schema = current_schema() AND table_type = 'BASE TABLE' AND table_name <> 'flyway_schema_history'
                """));
    }

    @Test
    @DisplayName("DB-T15: CSDL từ chối phường thuộc tỉnh khác")
    void diaGioi() throws SQLException {
        long tinhKhac = taoTinh(maThu + "-b");
        kiemTraTuChoi("23503", "fk_don_hang_phuong_xa_tinh",
                "UPDATE don_hang SET tinh_thanh_id = ? WHERE id = ?", tinhKhac, donA);
    }

    @Test
    @DisplayName("DB-T16: Thành tiền dòng đơn bắt buộc khớp số lượng và đơn giá")
    void thanhTienDongDon() throws SQLException {
        kiemTraTuChoi("23514", "chk_ctdh_thanh_tien",
                "UPDATE chi_tiet_don_hang SET thanh_tien = 99999 WHERE id = ?", dongA);
    }

    @Test
    @DisplayName("DB-T17: Tổng COD bằng tiền hàng trừ giảm giá cộng phí giao")
    void tongCod() throws SQLException {
        assertEquals(0, docSo("SELECT tien_giam_gia FROM don_hang WHERE id = ?", donA));
        assertEquals(85000, docSo("""
                UPDATE don_hang SET tien_giam_gia = 20000, phi_van_chuyen = 5000, tong_cod = 85000
                WHERE id = ? RETURNING tong_cod
                """, donA));
        kiemTraTuChoi("23514", "chk_don_hang_tong_cod",
                "UPDATE don_hang SET tong_cod = 105000 WHERE id = ?", donA);
        kiemTraTuChoi("23514", "chk_don_hang_tien_giam_gia",
                "UPDATE don_hang SET tien_giam_gia = -1, tong_cod = 105001 WHERE id = ?", donA);
        kiemTraTuChoi("23514", "chk_don_hang_tien_giam_gia",
                "UPDATE don_hang SET tien_giam_gia = 100001, tong_cod = 4999 WHERE id = ?", donA);
    }

    @Test
    @DisplayName("DB-T18: Nhận xét chỉ có ba vị trí ảnh")
    void gioiHanAnhNhanXet() throws SQLException {
        long grant = capQuyenNhanXet(dongA);
        long nhanXet = docSo("""
                INSERT INTO nhan_xet_san_pham (chi_tiet_don_hang_id, quyen_truy_cap_don_hang_id, noi_dung)
                VALUES (?, ?, 'Nhan xet thu') RETURNING id
                """, dongA, grant);
        String themAnh = """
                INSERT INTO anh_nhan_xet (nhan_xet_id, object_key, thu_tu, mime_type, kich_thuoc_bytes)
                VALUES (?, 'anh-thu', ?, 'image/png', 10) RETURNING id
                """;
        for (int viTri = 1; viTri <= 3; viTri++) {
            assertTrue(docSo(themAnh, nhanXet, viTri) > 0);
        }
        kiemTraTuChoi("23514", "chk_anh_nhan_xet_thu_tu", themAnh, nhanXet, 4);
        kiemTraTuChoi("23505", "uq_anh_nhan_xet_order", themAnh, nhanXet, 3);
    }

    @Test
    @DisplayName("DB-T21: Không ghép dòng đơn chéo vào phiếu hoàn")
    void dongHoanCheoDon() throws SQLException {
        long donB = taoDon(maThu + "-b");
        long dongB = taoDong(donB);
        long phieuA = taoPhieuHoan();
        kiemTraTuChoi("23503", "fk_cthh_chi_tiet_don_composite", DONG_HOAN, phieuA, dongB, bienThe, donA);
        kiemTraTuChoi("23503", "fk_cthh_phieu_hoan_composite", DONG_HOAN, phieuA, dongB, bienThe, donB);
    }

    @Test
    @DisplayName("DB-T22: Grant nhận xét chỉ dùng được cho đúng dòng đơn")
    void grantCheoDong() throws SQLException {
        long grantA = capQuyenNhanXet(dongA);
        long dongB = taoDong(taoDon(maThu + "-b"));
        kiemTraTuChoi("23503", "fk_nxsp_grant_ctdh", """
                INSERT INTO nhan_xet_san_pham (chi_tiet_don_hang_id, quyen_truy_cap_don_hang_id, noi_dung)
                VALUES (?, ?, 'Nhan xet thu')
                """, dongB, grantA);
    }

    @Test
    @DisplayName("DB-T23: Không bỏ qua khóa ngoại ghép bằng mã đơn NULL")
    void donHangBatBuocKhiTraHang() throws SQLException {
        kiemTraTuChoi("23502", "don_hang_id", DONG_HOAN, taoPhieuHoan(), dongA, bienThe, null);
    }

    @Test
    @DisplayName("DB-T24: Biểu phí theo địa bàn cùng cấp chỉ có thể tiếp giáp")
    void khongChongLanBieuPhiPhuong() throws SQLException {
        kiemTraTuChoi("23P01", "excl_phi_phuong_xa", PHI_PHUONG, phuong, "2000-01-15", "2000-02-02");
        assertTrue(docSo(PHI_PHUONG, phuong, "2000-02-01", "2000-03-01") > 0);

        String phiTinh = """
                INSERT INTO bang_phi_van_chuyen (loai_quy_tac, pham_vi, tinh_thanh_id, phi,
                    so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den)
                VALUES ('FALLBACK_ZONE', 'TINH', ?, 20000, 1, 2, ?::timestamptz, ?::timestamptz)
                RETURNING id
                """;
        assertTrue(docSo(phiTinh, tinh, "2000-01-01", "2000-02-01") > 0);
        kiemTraTuChoi("23P01", "excl_phi_tinh", phiTinh, tinh, "2000-01-15", "2000-02-02");
        assertTrue(docSo(phiTinh, tinh, "2000-02-01", "2000-03-01") > 0);

        long vung = docSo("SELECT khu_vuc_van_chuyen_id FROM phuong_xa WHERE id = ?", phuong);
        String phiVung = """
                INSERT INTO bang_phi_van_chuyen (loai_quy_tac, pham_vi, khu_vuc_van_chuyen_id, phi,
                    so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den)
                VALUES ('FALLBACK_ZONE', 'VUNG', ?, 30000, 1, 2, ?::timestamptz, ?::timestamptz)
                RETURNING id
                """;
        assertTrue(docSo(phiVung, vung, "2000-01-01", "2000-02-01") > 0);
        kiemTraTuChoi("23P01", "excl_phi_vung", phiVung, vung, "2000-01-15", "2000-02-02");
        assertTrue(docSo(phiVung, vung, "2000-02-01", "2000-03-01") > 0);
    }

    @Test
    @DisplayName("DB-T25: Dấu và nguồn của biến động xuất kho và nhập hoàn phải khớp")
    void soCaiKho() throws SQLException {
        String taoBienDong = """
                INSERT INTO bien_dong_ton_kho (bien_the_san_pham_id, chi_tiet_don_hang_id,
                    loai_bien_dong, so_luong_thay_doi, ton_truoc, ton_sau, khoa_idempotency)
                VALUES (?, ?, 'XUAT_BAN_DON', ?, 20, ?, ?) RETURNING id
                """;
        kiemTraTuChoi("23514", "chk_bdtk_toan_ven", taoBienDong, bienThe, dongA, 1, 21, maThu);
        kiemTraTuChoi("23514", "chk_bdtk_toan_ven", taoBienDong, bienThe, null, -1, 19, maThu);
        assertTrue(docSo(taoBienDong, bienThe, dongA, -1, 19, maThu) > 0);

        long dongHoan = docSo(DONG_HOAN, taoPhieuHoan(), dongA, bienThe, donA);
        String nhapHoan = """
                INSERT INTO bien_dong_ton_kho (bien_the_san_pham_id, chi_tiet_don_hang_id, chi_tiet_hang_hoan_id,
                    loai_bien_dong, so_luong_thay_doi, ton_truoc, ton_sau, khoa_idempotency)
                VALUES (?, ?, ?, 'NHAP_HANG_HOAN_DAT_CHUAN', 1, 19, 20, ?) RETURNING id
                """;
        String maHoan = maThu + "-hoan";
        kiemTraTuChoi("23514", "chk_bdtk_toan_ven", nhapHoan, bienThe, dongA, null, maHoan);
        kiemTraTuChoi("23514", "chk_bdtk_toan_ven", nhapHoan, bienThe, dongA, dongHoan, maHoan);
        assertTrue(docSo(nhapHoan, bienThe, null, dongHoan, maHoan) > 0);
    }

    @Test
    @DisplayName("DB-T26: Tham số bước km, cước dự phòng và thời gian có hiệu lực")
    void thamSoBieuPhi() throws SQLException {
        kiemTraTuChoi("23514", "chk_loai_quy_tac_toan_ven", PHI_KM, null, "2000-01-01", "2000-02-01", true);
        kiemTraTuChoi("23514", "chk_loai_quy_tac_toan_ven", PHI_KM, 0, "2000-01-01", "2000-02-01", true);
        kiemTraTuChoi("23514", "chk_loai_quy_tac_toan_ven",
                "UPDATE bang_phi_van_chuyen SET buoc_nhay_km = 1 WHERE id = ?", phi);
        kiemTraTuChoi("23514", "chk_bang_phi_thoi_gian_hieu_luc", PHI_PHUONG, phuong, "2000-02-01", "2000-02-01");
        assertEquals(0, docSo("SELECT phi FROM bang_phi_van_chuyen WHERE id = ?", phi));
        long phiKm = docSo(PHI_KM, 1, "2000-01-01", "2000-02-01", true);
        kiemTraTuChoi("23514", "chk_loai_quy_tac_toan_ven",
                "UPDATE bang_phi_van_chuyen SET phi_tran = 45500 WHERE id = ?", phiKm);
        kiemTraTuChoi("23514", "chk_loai_quy_tac_toan_ven",
                "UPDATE bang_phi_van_chuyen SET phi_co_so = 11000 WHERE id = ?", phiKm);
        kiemTraTuChoi("23514", "chk_loai_quy_tac_toan_ven",
                "UPDATE bang_phi_van_chuyen SET cuc_ly_co_so_km = NULL WHERE id = ?", phiKm);
    }

    @Test
    @DisplayName("DB-T27: Snapshot đơn khớp phương thức, nguồn và cự ly")
    void snapshotVanChuyen() throws SQLException {
        kiemTraTuChoi("23514", "chk_don_hang_van_chuyen_toan_ven",
                "UPDATE don_hang SET khoang_cach_km = 5 WHERE id = ?", donA);
        kiemTraTuChoi("23502", "nguon_khoang_cach",
                "UPDATE don_hang SET nguon_khoang_cach = NULL WHERE id = ?", donA);
        long phiKm = docSo(PHI_KM, 1, "2000-01-01", "2000-02-01", true);
        String doiSangKm = """
                UPDATE don_hang SET loai_quy_tac_phi = 'KM_STEP', phuong_thuc_tinh_phi = 'GEOAPIFY_KM',
                    nguon_khoang_cach = 'GEOAPIFY_STREET', khoang_cach_km = ?, bang_phi_van_chuyen_id = ?
                WHERE id = ? RETURNING id
                """;
        kiemTraTuChoi("23514", "chk_don_hang_van_chuyen_toan_ven", doiSangKm, null, phiKm, donA);
        kiemTraTuChoi("23503", "fk_don_hang_bang_phi_composite", doiSangKm, 5, phi, donA);
        assertEquals(donA, docSo(doiSangKm, 5, phiKm, donA));
    }

    @Test
    @DisplayName("DB-T29: Chỉ loại trừ cấu hình bước km đang áp dụng và bị chồng lấn")
    void khongChongLanBieuPhiKm() throws SQLException {
        assertTrue(docSo(PHI_KM, 1, "2000-01-01", "2000-02-01", true) > 0);
        kiemTraTuChoi("23P01", "excl_phi_km_step", PHI_KM, 1, "2000-01-15", "2000-02-02", true);
        assertTrue(docSo(PHI_KM, 1, "2000-01-15", "2000-02-02", false) > 0);
        assertTrue(docSo(PHI_KM, 1, "2000-02-01", "2000-03-01", true) > 0);
    }

    private long taoTinh(String ma) throws SQLException {
        return docSo("INSERT INTO tinh_thanh (ma, ten) VALUES (?, 'Tinh thu') RETURNING id", ma);
    }

    private long taoDon(String ma) throws SQLException {
        return docSo("""
                INSERT INTO don_hang (ma_don_hang, khoa_idempotency, hash_yeu_cau, trang_thai,
                    ho_ten_nguoi_nhan, so_dien_thoai, tinh_thanh_id, phuong_xa_id, ten_tinh_snapshot,
                    ten_phuong_xa_snapshot, dia_chi_chi_tiet, bang_phi_van_chuyen_id, loai_quy_tac_phi,
                    nguon_khoang_cach, phuong_thuc_tinh_phi, khu_vuc_van_chuyen_snapshot,
                    tien_hang, phi_van_chuyen, tong_cod, so_ngay_giao_min, so_ngay_giao_max)
                VALUES (?, ?, 'hash-thu', 'CHO_XAC_NHAN', 'Nguoi nhan thu', '0900000000', ?, ?, 'Tinh thu',
                    'Phuong thu', 'Dia chi thu', ?, 'FALLBACK_ZONE', 'FALLBACK', 'FALLBACK_ZONE', 'VUNG-THU',
                    100000, 0, 100000, 1, 2) RETURNING id
                """, ma, ma, tinh, phuong, phi);
    }

    private long taoDong(long donHang) throws SQLException {
        return docSo("""
                INSERT INTO chi_tiet_don_hang (don_hang_id, bien_the_san_pham_id, ten_san_pham_snapshot,
                    ten_bien_the_snapshot, sku_snapshot, so_luong, don_gia, thanh_tien)
                VALUES (?, ?, 'San pham thu', 'Bien the thu', ?, 1, 100000, 100000) RETURNING id
                """, donHang, bienThe, maThu);
    }

    private long taoPhieuHoan() throws SQLException {
        return docSo("""
                INSERT INTO phieu_hoan_hang (don_hang_id, trang_thai)
                VALUES (?, 'CHO_TIEP_NHAN') RETURNING id
                """, donA);
    }

    private long capQuyenNhanXet(long dong) throws SQLException {
        return docSo("""
                INSERT INTO quyen_truy_cap_don_hang (don_hang_id, chi_tiet_don_hang_id, muc_dich, token_hash)
                VALUES (?, ?, 'GUI_NHAN_XET', ?) RETURNING id
                """, donA, dong, maThu);
    }

    private long docSo(String sql, Object... args) throws SQLException {
        try (PreparedStatement statement = cauLenh(sql, args);
             ResultSet rows = statement.executeQuery()) {
            assertTrue(rows.next());
            return rows.getLong(1);
        }
    }

    private void kiemTraTuChoi(String maLoi, String rangBuoc, String sql, Object... args) throws SQLException {
        Savepoint savepoint = connection.setSavepoint();
        try (PreparedStatement statement = cauLenh(sql, args)) {
            PSQLException loi = assertThrows(PSQLException.class, statement::execute);
            assertEquals(maLoi, loi.getSQLState());
            var chiTiet = loi.getServerErrorMessage();
            assertNotNull(chiTiet);
            assertEquals(rangBuoc, "23502".equals(maLoi) ? chiTiet.getColumn() : chiTiet.getConstraint());
        } finally {
            connection.rollback(savepoint);
            connection.releaseSavepoint(savepoint);
        }
    }

    private PreparedStatement cauLenh(String sql, Object... args) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        try {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            return statement;
        } catch (SQLException loi) {
            statement.close();
            throw loi;
        }
    }
}
