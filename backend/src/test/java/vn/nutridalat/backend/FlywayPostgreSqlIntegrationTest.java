package vn.nutridalat.backend;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.postgresql.util.PSQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import vn.nutridalat.backend.service.DonHangService;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate giaoDich;

    @Autowired
    private DonHangService donHangService;

    private Connection connection;
    private String maThu;
    private boolean duLieuDaCommit;
    private long vung;
    private long danhMuc;
    private long sanPham;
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
        vung = docSo("INSERT INTO khu_vuc_van_chuyen (ma_vung, ten_vung) VALUES (?, 'Vung thu') RETURNING id", maThu);
        tinh = taoTinh(maThu);
        phuong = docSo("""
                INSERT INTO phuong_xa (tinh_thanh_id, khu_vuc_van_chuyen_id, ma, ten)
                VALUES (?, ?, ?, 'Phuong thu') RETURNING id
                """, tinh, vung, maThu);
        phi = docSo(PHI_PHUONG, phuong, "2000-01-01", "2000-02-01");

        danhMuc = docSo("INSERT INTO danh_muc (ten, slug) VALUES ('Danh muc thu', ?) RETURNING id", maThu);
        sanPham = docSo("""
                INSERT INTO san_pham (danh_muc_id, ten, slug, trang_thai)
                VALUES (?, 'San pham thu', ?, 'CONG_KHAI') RETURNING id
                """, danhMuc, maThu);
        bienThe = taoBienThe(maThu, 20);
        donA = taoDon(maThu);
        dongA = taoDong(donA);
    }

    @AfterEach
    void hoanTacDuLieu() throws SQLException {
        if (connection != null) {
            try (Connection ketNoi = connection) {
                if (!ketNoi.getAutoCommit()) {
                    ketNoi.rollback();
                    if (duLieuDaCommit) {
                        xoaDuLieuDaCommit();
                        ketNoi.commit();
                    }
                }
            }
        }
    }

    @Test
    @DisplayName("Flyway V1–V9 và V20 tạo đủ 35 bảng nghiệp vụ")
    void flyway() throws SQLException {
        assertEquals(10, docSo("""
                SELECT count(*) FROM flyway_schema_history
                WHERE version IN ('1', '2', '3', '4', '5', '6', '7', '8', '9', '20') AND success
                """));
        assertEquals(35, docSo("""
                SELECT count(*) FROM information_schema.tables
                WHERE table_schema = current_schema() AND table_type = 'BASE TABLE' AND table_name <> 'flyway_schema_history'
                """));
    }

    @Test
    @DisplayName("Chuẩn hóa tên và slug cũ mà vẫn giữ sản phẩm và quy cách")
    void chuanHoaTenSanPham() throws SQLException, IOException, NoSuchAlgorithmException {
        String script = "R__chuan_hoa_ten_san_pham_nutridalat.sql";
        assertEquals(1, docSo("SELECT count(*) FROM flyway_schema_history WHERE script = ? AND success", script));
        String slugCu = "hong-tra-hoa-hong-mau-cu";
        String slugMoi = "hong-tra-hoa-hong";
        String tenCu = "Hồng Trà Hoa Hồng Mẫu Cũ";
        chaySql("UPDATE san_pham SET ten = ?, slug = ? WHERE id = ?", tenCu, slugCu, sanPham);

        String themSanPham = """
                INSERT INTO san_pham (danh_muc_id, ten, slug, trang_thai, deleted_at)
                VALUES (?, ?, ?, 'CONG_KHAI', ?)
                """;
        chaySql(themSanPham, danhMuc, "Cà phê muối phiên bản cửa hàng", "ca-phe-muoi-hoa-tan-mau-cu", null);
        chaySql(themSanPham, danhMuc, tenCu, maThu + "-ngoai-danh-muc", null);
        chaySql(themSanPham, danhMuc, "Hạt bí lưu trữ", "hat-bi-rang-cui-mau-cu",
                java.time.OffsetDateTime.now());
        chaySql(themSanPham, danhMuc, "Granola Mẫu Cũ", "granola-sieu-hat-nuong-mat-ong", null);

        String noiDung = new ClassPathResource("db/migration/" + script).getContentAsString(StandardCharsets.UTF_8)
                .replace("602475ff70da9fcfb19c629ae9c0dd28ae7edf9b1a1342599bf40cbf12b99354",
                        sha256("hong-tra-hoa-hong-mau-cu"))
                .replace("55968a7f5b5c848414820a27c3d6b12af254b6408ca177265c799bf300a54f4a",
                        sha256("ca-phe-muoi-hoa-tan-mau-cu"))
                .replace("939a53e628ccbbeb7890eae42c9ae8603c717d2a15069d9b09d3c19d07bfa2de",
                        sha256("hat-bi-rang-cui-mau-cu"))
                .replace("fa88ddcd135b1e2812fe798d9fd0ee0359b8db8d21690b6b22710ef6f7a7f9aa",
                        sha256("hồng trà hoa hồng mẫu cũ"))
                .replace("19b05492c877b1536b53f532718a065956f0e6f2366a170f010e9f9037baf9e1",
                        sha256("granola mẫu cũ"));
        var tepThu = new EncodedResource(new ByteArrayResource(noiDung.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        ScriptUtils.executeSqlScript(connection, tepThu);
        ScriptUtils.executeSqlScript(connection, tepThu);

        assertEquals(1, docSo("SELECT count(*) FROM san_pham WHERE id = ? AND slug = ? AND ten = ?",
                sanPham, slugMoi, "Hồng trà hoa hồng"));
        assertEquals(0, docSo("SELECT count(*) FROM san_pham WHERE slug = ?", slugCu));
        assertEquals(1, docSo("SELECT count(*) FROM san_pham WHERE slug = ? AND ten = ?",
                "granola-sieu-hat-nuong-mat-ong", "Granola mật ong"));
        assertEquals(1, docSo("SELECT count(*) FROM bien_the_san_pham WHERE id = ? AND san_pham_id = ?",
                bienThe, sanPham));
        assertEquals(1, docSo("SELECT count(*) FROM san_pham WHERE slug = ? AND ten = ?",
                "ca-phe-muoi-hoa-tan", "Cà phê muối phiên bản cửa hàng"));
        assertEquals(1, docSo("SELECT count(*) FROM san_pham WHERE slug = ? AND ten = ?",
                maThu + "-ngoai-danh-muc", tenCu));
        assertEquals(1, docSo("SELECT count(*) FROM san_pham WHERE slug = ? AND ten = ? AND deleted_at IS NOT NULL",
                "hat-bi-rang-cui-mau-cu", "Hạt bí lưu trữ"));
    }

    private static String sha256(String value) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void phienVaMaGiaoDichOnlinePhaiDuyNhat() throws SQLException {
        String capNhatPhien = """
                UPDATE don_hang SET phuong_thuc_thanh_toan = 'ZALOPAY',
                    thanh_toan_ma_phien = ?, thanh_toan_trang_thai = 'CHO_THANH_TOAN' WHERE id = ?
                """;
        long donA = taoDon(maThu + "-online-a");
        long donB = taoDon(maThu + "-online-b");
        chaySql(capNhatPhien, maThu + "-phien-a", donA);
        kiemTraTuChoi("23505", "uq_thanh_toan_ma_phien", capNhatPhien, maThu + "-phien-a", donB);
        chaySql(capNhatPhien, maThu + "-phien-b", donB);
        String xacNhan = """
                UPDATE don_hang SET thanh_toan_trang_thai = 'DA_THANH_TOAN',
                    thanh_toan_ma_giao_dich = ?, thanh_toan_xac_nhan_at = now() WHERE id = ?
                """;
        chaySql(xacNhan, maThu + "-giao-dich", donA);
        kiemTraTuChoi("23505", "uq_thanh_toan_ma_giao_dich", xacNhan, maThu + "-giao-dich", donB);
    }

    @Test
    @DisplayName("Đơn vãng lai giữ chủ đơn rỗng; đơn đã xác thực có thể gắn tài khoản")
    void donHangVangLaiVaDonCoTaiKhoanKhach() throws SQLException {
        assertEquals(1, docSo("""
                SELECT count(*) FROM don_hang
                WHERE id = ? AND tai_khoan_khach_hang_id IS NULL
                """, donA));

        long taiKhoanKhach = docSo("""
                INSERT INTO tai_khoan_khach_hang (email, so_dien_thoai, mat_khau_hash, ho_ten)
                VALUES (?, ?, 'test-only-hash', 'Khach thu')
                RETURNING id
                """, maThu + "@example.test", "0900000000");

        assertEquals(taiKhoanKhach, docSo("""
                UPDATE don_hang SET tai_khoan_khach_hang_id = ?
                WHERE id = ? RETURNING tai_khoan_khach_hang_id
                """, taiKhoanKhach, donA));
    }

    @Test
    @DisplayName("Email nội bộ trùng sau khi chuẩn hóa bị PostgreSQL từ chối")
    void emailTaiKhoanDuyNhat() throws SQLException {
        String themTaiKhoan = """
                INSERT INTO tai_khoan_noi_bo (ten_dang_nhap, mat_khau_hash, ho_ten, email)
                VALUES (?, 'test-only', 'Tài khoản kiểm thử', ?)
                """;
        String email = maThu + "@example.test";
        chaySql(themTaiKhoan, maThu + "-email-a", email);
        kiemTraTuChoi("23505", "uq_tai_khoan_email_lower", themTaiKhoan,
                maThu + "-email-b", " " + email.toUpperCase(java.util.Locale.ROOT) + " ");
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

    @Test
    @DisplayName("DB-T01: Hai giao dịch xác nhận cùng đơn chỉ xuất kho một lần")
    void xacNhanCungDonDongThoi() throws Exception {
        long actor = nhanVienBanHang();
        congBoDuLieuThu();

        Runnable xacNhan = () -> donHangService.xacNhanDonHang(donA, actor);
        kiemTraMotGiaoDichThanhCong(chayDongThoi(xacNhan, xacNhan), "không ở trạng thái Chờ xác nhận");

        assertEquals("DANG_CHUAN_BI", trangThai(donA));
        assertEquals(19, tonKho(bienThe));
        assertEquals(1, demBienDong("XUAT_BAN_DON"));
        assertEquals(1, demLichSu(donA, "XAC_NHAN_DON"));
    }

    @Test
    @DisplayName("DB-T02: Hai đơn tranh tồn một biến thể chỉ xác nhận được một đơn")
    void xacNhanHaiDonTranhCungBienThe() throws Exception {
        long actor = nhanVienBanHang();
        long donB = taoDon(maThu + "-b");
        taoDong(donB);
        chaySql("UPDATE bien_the_san_pham SET so_luong_ton = 30 WHERE id = ?", bienThe);
        chaySql("UPDATE don_hang SET tien_hang = 1600000, tong_cod = 1600000 WHERE id IN (?, ?)", donA, donB);
        chaySql("""
                UPDATE chi_tiet_don_hang SET so_luong = 16, thanh_tien = 1600000
                WHERE don_hang_id IN (?, ?)
                """, donA, donB);
        congBoDuLieuThu();

        var ketQua = chayDongThoi(() -> donHangService.xacNhanDonHang(donA, actor),
                () -> donHangService.xacNhanDonHang(donB, actor));
        kiemTraMotGiaoDichThanhCong(ketQua, "không đủ tồn kho");

        assertEquals(14, tonKho(bienThe));
        assertEquals(1, demBienDong("XUAT_BAN_DON"));
        assertEquals(1, demLichSu(donA, "XAC_NHAN_DON") + demLichSu(donB, "XAC_NHAN_DON"));
        assertTrue(List.of(trangThai(donA), trangThai(donB)).containsAll(List.of("DANG_CHUAN_BI", "CHO_XAC_NHAN")));
    }

    @Test
    @DisplayName("DB-T03: Một dòng thiếu hàng thì giữ nguyên toàn bộ tồn kho và trạng thái đơn")
    void xacNhanDonCoDongThieuTon() throws SQLException {
        long actor = nhanVienBanHang();
        long bienTheThieu = taoBienThe(maThu + "-thieu", 11);
        taoDong(donA, bienTheThieu, maThu + "-thieu", 12);
        chaySql("UPDATE don_hang SET tien_hang = 1300000, tong_cod = 1300000 WHERE id = ?", donA);
        congBoDuLieuThu();

        var loi = assertThrows(IllegalStateException.class, () -> donHangService.xacNhanDonHang(donA, actor));
        assertTrue(loi.getMessage().contains("không đủ tồn kho"));
        assertEquals("CHO_XAC_NHAN", trangThai(donA));
        assertEquals(20, tonKho(bienThe));
        assertEquals(11, tonKho(bienTheThieu));
        assertEquals(0, demBienDong("XUAT_BAN_DON"));
        assertEquals(0, demLichSu(donA, "XAC_NHAN_DON"));
    }

    @Test
    @DisplayName("DB-T05: Hai giao dịch hủy cùng đơn đã xác nhận chỉ hoàn tồn một lần")
    void huyCungDonDongThoi() throws Exception {
        long actor = nhanVienBanHang();
        congBoDuLieuThu();
        donHangService.xacNhanDonHang(donA, actor);
        assertEquals(19, tonKho(bienThe));

        Runnable huyDon = () -> donHangService.huyDonHang(donA, "Ly do thu", actor, "NHAN_VIEN");
        kiemTraMotGiaoDichThanhCong(chayDongThoi(huyDon, huyDon), "ở trạng thái DA_HUY");

        assertEquals("DA_HUY", trangThai(donA));
        assertEquals(20, tonKho(bienThe));
        assertEquals(1, demBienDong("XUAT_BAN_DON"));
        assertEquals(1, demBienDong("HOAN_TRA_DON_HUY"));
        assertEquals(1, demLichSu(donA, "HUY_DON"));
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
        return taoDong(donHang, bienThe, maThu, 1);
    }

    private long taoDong(long donHang, long bienTheId, String sku, int soLuong) throws SQLException {
        return docSo("""
                INSERT INTO chi_tiet_don_hang (don_hang_id, bien_the_san_pham_id, ten_san_pham_snapshot,
                    ten_bien_the_snapshot, sku_snapshot, so_luong, don_gia, thanh_tien)
                VALUES (?, ?, 'San pham thu', 'Bien the thu', ?, ?, 100000, ?) RETURNING id
                """, donHang, bienTheId, sku, soLuong, 100000L * soLuong);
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

    private long taoBienThe(String sku, int ton) throws SQLException {
        return docSo("""
                INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, gia_ban, so_luong_ton)
                VALUES (?, ?, 'Bien the thu', 100000, ?) RETURNING id
                """, sanPham, sku, ton);
    }

    private long nhanVienBanHang() throws SQLException {
        return docSo("SELECT id FROM tai_khoan_noi_bo WHERE ten_dang_nhap = 'nv_banhang'");
    }

    private void congBoDuLieuThu() throws SQLException {
        connection.commit();
        duLieuDaCommit = true;
    }

    private void xoaDuLieuDaCommit() throws SQLException {
        chaySql("""
                DELETE FROM bien_dong_ton_kho WHERE bien_the_san_pham_id IN (
                    SELECT id FROM bien_the_san_pham WHERE san_pham_id = ?
                )
                """, sanPham);
        chaySql("DELETE FROM don_hang WHERE khoa_idempotency IN (?, ?)", maThu, maThu + "-b");
        chaySql("DELETE FROM bien_the_san_pham WHERE san_pham_id = ?", sanPham);
        chaySql("DELETE FROM san_pham WHERE id = ?", sanPham);
        chaySql("DELETE FROM danh_muc WHERE id = ?", danhMuc);
        chaySql("DELETE FROM bang_phi_van_chuyen WHERE id = ?", phi);
        chaySql("DELETE FROM phuong_xa WHERE id = ?", phuong);
        chaySql("DELETE FROM tinh_thanh WHERE id = ?", tinh);
        chaySql("DELETE FROM khu_vuc_van_chuyen WHERE id = ?", vung);
    }

    private long tonKho(long bienTheId) throws SQLException {
        return docSo("SELECT so_luong_ton FROM bien_the_san_pham WHERE id = ?", bienTheId);
    }

    private String trangThai(long donHangId) {
        return jdbcTemplate.queryForObject("SELECT trang_thai FROM don_hang WHERE id = ?", String.class, donHangId);
    }

    private long demBienDong(String loaiBienDong) throws SQLException {
        return docSo("""
                SELECT count(*) FROM bien_dong_ton_kho b
                JOIN bien_the_san_pham bt ON bt.id = b.bien_the_san_pham_id
                WHERE bt.san_pham_id = ? AND b.loai_bien_dong = ?
                """, sanPham, loaiBienDong);
    }

    private long demLichSu(long donHangId, String hanhDong) throws SQLException {
        return docSo("SELECT count(*) FROM lich_su_don_hang WHERE don_hang_id = ? AND hanh_dong = ?", donHangId, hanhDong);
    }

    private List<KetQuaGiaoDich> chayDongThoi(Runnable viecDau, Runnable viecHai) throws Exception {
        var batDau = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var dau = executor.submit(() -> chayTrongGiaoDich(batDau, viecDau));
            var hai = executor.submit(() -> chayTrongGiaoDich(batDau, viecHai));
            var ketQuaDau = dau.get(20, TimeUnit.SECONDS);
            var ketQuaHai = hai.get(20, TimeUnit.SECONDS);
            assertNotEquals(ketQuaDau.pid(), ketQuaHai.pid(), "Hai giao dịch phải dùng hai kết nối PostgreSQL");
            return List.of(ketQuaDau, ketQuaHai);
        }
    }

    private KetQuaGiaoDich chayTrongGiaoDich(CyclicBarrier batDau, Runnable thaoTac) {
        return giaoDich.execute(status -> {
            int pid = jdbcTemplate.queryForObject("SELECT pg_backend_pid()", Integer.class);
            jdbcTemplate.execute("SET LOCAL lock_timeout = '8s'");
            choCaHaiGiaoDich(batDau);
            try {
                thaoTac.run();
                return new KetQuaGiaoDich(pid, null);
            } catch (IllegalStateException tuChoi) {
                status.setRollbackOnly();
                return new KetQuaGiaoDich(pid, tuChoi.getMessage());
            }
        });
    }

    private void choCaHaiGiaoDich(CyclicBarrier batDau) {
        try {
            batDau.await(8, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Giao dịch kiểm thử bị gián đoạn", ex);
        } catch (BrokenBarrierException | TimeoutException ex) {
            throw new AssertionError("Hai giao dịch không bắt đầu trong thời hạn kiểm thử", ex);
        }
    }

    private void kiemTraMotGiaoDichThanhCong(List<KetQuaGiaoDich> ketQua, String lyDoTuChoi) {
        var lyDo = ketQua.stream().map(KetQuaGiaoDich::lyDoTuChoi).filter(Objects::nonNull).toList();
        assertEquals(1, lyDo.size(), "Phải có đúng một giao dịch bị từ chối");
        assertTrue(lyDo.getFirst().contains(lyDoTuChoi), () -> "Lý do từ chối thực tế: " + lyDo.getFirst());
    }

    private record KetQuaGiaoDich(int pid, String lyDoTuChoi) {
    }

    private void chaySql(String sql, Object... args) throws SQLException {
        try (PreparedStatement statement = cauLenh(sql, args)) {
            statement.executeUpdate();
        }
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
