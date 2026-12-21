-- Mã thanh toán riêng và định danh giao dịch SePay v2 cho đơn VietQR mới.
-- Các đơn cũ giữ toàn bộ dữ liệu và quy tắc đối soát hiện hữu.
ALTER TABLE don_hang
    ADD COLUMN vietqr_ma_thanh_toan VARCHAR(25),
    ADD COLUMN vietqr_phat_hanh_at TIMESTAMPTZ,
    ADD COLUMN vietqr_so_tien_yeu_cau NUMERIC(14, 0),
    ADD COLUMN vietqr_tien_te VARCHAR(3),
    ADD COLUMN vietqr_sepay_giao_dich_id UUID,
    ADD CONSTRAINT uq_vietqr_ma_thanh_toan UNIQUE (vietqr_ma_thanh_toan),
    ADD CONSTRAINT uq_vietqr_sepay_giao_dich UNIQUE (vietqr_sepay_giao_dich_id),
    ADD CONSTRAINT chk_vietqr_yeu_cau_thanh_toan CHECK (
        (vietqr_ma_thanh_toan IS NULL AND vietqr_phat_hanh_at IS NULL
            AND vietqr_so_tien_yeu_cau IS NULL AND vietqr_tien_te IS NULL)
        OR (phuong_thuc_thanh_toan = 'VIETQR'
            AND vietqr_ma_thanh_toan IS NOT NULL
            AND vietqr_ma_thanh_toan ~ '^NDLP[0123456789ABCDEFGHJKMNPQRSTVWXYZ]{21}$'
            AND vietqr_phat_hanh_at IS NOT NULL AND vietqr_phat_hanh_at >= created_at
            AND vietqr_so_tien_yeu_cau IS NOT NULL AND vietqr_so_tien_yeu_cau > 0
            AND vietqr_so_tien_yeu_cau = tong_cod
            AND vietqr_tien_te IS NOT NULL AND vietqr_tien_te = 'VND')
    ),
    ADD CONSTRAINT chk_vietqr_sepay_giao_dich CHECK (
        (vietqr_sepay_giao_dich_id IS NULL OR
            (phuong_thuc_thanh_toan = 'VIETQR' AND vietqr_ma_giao_dich IS NOT NULL AND vietqr_xac_nhan_at IS NOT NULL))
        AND (vietqr_ma_thanh_toan IS NULL OR vietqr_xac_nhan_at IS NULL OR vietqr_sepay_giao_dich_id IS NOT NULL)
    );

-- Không cấp mã mới cho đơn đã tồn tại; không đổi yêu cầu đã phát hành hoặc UUID đã tiêu thụ.
CREATE FUNCTION bao_ve_vietqr_intent() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF (OLD.vietqr_ma_thanh_toan IS NULL AND NEW.vietqr_ma_thanh_toan IS NOT NULL)
       OR (OLD.vietqr_ma_thanh_toan IS NOT NULL AND
           ROW(OLD.vietqr_ma_thanh_toan, OLD.vietqr_phat_hanh_at, OLD.vietqr_so_tien_yeu_cau,
               OLD.vietqr_tien_te, OLD.vietqr_ngan_hang, OLD.vietqr_so_tai_khoan, OLD.tong_cod)
           IS DISTINCT FROM
           ROW(NEW.vietqr_ma_thanh_toan, NEW.vietqr_phat_hanh_at, NEW.vietqr_so_tien_yeu_cau,
               NEW.vietqr_tien_te, NEW.vietqr_ngan_hang, NEW.vietqr_so_tai_khoan, NEW.tong_cod))
       OR (OLD.vietqr_sepay_giao_dich_id IS NOT NULL AND
           ROW(OLD.vietqr_sepay_giao_dich_id, OLD.vietqr_ma_giao_dich, OLD.vietqr_xac_nhan_at)
           IS DISTINCT FROM
           ROW(NEW.vietqr_sepay_giao_dich_id, NEW.vietqr_ma_giao_dich, NEW.vietqr_xac_nhan_at)) THEN
        RAISE EXCEPTION USING ERRCODE = '23514', MESSAGE = 'VietQR payment binding is immutable';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_bao_ve_vietqr_intent
    BEFORE UPDATE ON don_hang FOR EACH ROW EXECUTE FUNCTION bao_ve_vietqr_intent();
