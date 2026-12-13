-- SHA-256 nhận diện đúng định danh và tên mẫu cũ, giữ nguyên tên do cửa hàng đặt.
UPDATE san_pham AS sp
SET slug = danh_muc.slug_moi,
    ten = CASE
        WHEN encode(sha256(convert_to(translate(sp.ten, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ',
            'abcdefghijklmnopqrstuvwxyz'), 'UTF8')), 'hex') = danh_muc.ten_cu_sha256 THEN danh_muc.ten_moi
        ELSE sp.ten
    END,
    updated_at = CURRENT_TIMESTAMP
FROM (VALUES
    (NULL, 'granola-sieu-hat-nuong-mat-ong', '19b05492c877b1536b53f532718a065956f0e6f2366a170f010e9f9037baf9e1', 'Granola mật ong'),
    (NULL, 'bot-matcha-pha-che-lam-banh', 'dd884336075f685807f6d4b455b3fbf61d52472ac8d397f365874e9f82aed178', 'Matcha pha chế'),
    (NULL, 'ca-phe-sua-dua-hoa-tan', '0b4b1ba3ff00d3bf4f9ccca628eb8e09ea47eb4c2b5a1b39d1b593561f4c1d37', 'Cà phê sữa dừa'),
    ('55968a7f5b5c848414820a27c3d6b12af254b6408ca177265c799bf300a54f4a', 'ca-phe-muoi-hoa-tan', '2744b577dc4bda140d28b7886267aa2b5033bda9fbe27e38152c80a23f6a65c7', 'Cà phê muối'),
    ('03fb7df366c1479dcf0e8888dd970d5c896de8b6a59259f9e1767d111449bc47', 'ca-phe-espresso-crema', 'c7aa75f465c08e9d68e7e9adee9550b1ba723f9f42f6efc18c7dbe8f3a0734fd', 'Cà phê Espresso'),
    ('939a53e628ccbbeb7890eae42c9ae8603c717d2a15069d9b09d3c19d07bfa2de', 'hat-bi-rang-cui', '31b993ce925dae5b4cad99427bd8196b55701a55b6bbd99519e3a830292217dc', 'Hạt bí rang củi'),
    (NULL, 'mut-vo-buoi-chanh-day', 'c5bd207a418054b981138346a76c45060440b585f1600a8ad9513caa64923533', 'Mứt vỏ bưởi chanh dây'),
    (NULL, 'mit-say-gion-nguyen-mieng', '673c20d0a90d9a2fc6d3334392bdf96feb6c39ad6882acbff78671ee8af42487', 'Mít sấy giòn'),
    (NULL, 'hong-che-say-deo-tu-nhien', 'e37ec337be117ca77049fa8d6eb6086736aca8f44be0a2e09199696ba129b091', 'Hồng chẻ sấy dẻo'),
    (NULL, 'tra-sua-matcha-latte-hoa-tan', '901f18f1f34159e9a9ad01eefc501a97a0c2c52ce706a93be46ec541457ab0e6', 'Matcha latte'),
    ('602475ff70da9fcfb19c629ae9c0dd28ae7edf9b1a1342599bf40cbf12b99354', 'hong-tra-hoa-hong', 'fa88ddcd135b1e2812fe798d9fd0ee0359b8db8d21690b6b22710ef6f7a7f9aa', 'Hồng trà hoa hồng'),
    ('8131f7c7b24245187d41fe2aa7bdc4c66f20b6e1f1831928d84c0a714140deba', 'bot-matcha-nguyen-chat-da-lat', '1501317ee3ee578287d9dc142fc0613f684f1646de2c8a0dc4df852271e40fbb', 'Bột Matcha Nguyên Chất Đà Lạt')
) AS danh_muc(slug_cu_sha256, slug_moi, ten_cu_sha256, ten_moi)
WHERE (sp.slug = danh_muc.slug_moi
    OR encode(sha256(convert_to(sp.slug, 'UTF8')), 'hex') = danh_muc.slug_cu_sha256)
    AND sp.deleted_at IS NULL
    AND (sp.slug <> danh_muc.slug_moi OR encode(sha256(convert_to(translate(sp.ten, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ',
            'abcdefghijklmnopqrstuvwxyz'), 'UTF8')), 'hex') = danh_muc.ten_cu_sha256);

UPDATE anh_san_pham AS anh
SET alt_text = 'Hũ bột Matcha NutriDaLat'
FROM san_pham AS sp
WHERE sp.id = anh.san_pham_id AND sp.slug = 'bot-matcha-nguyen-chat-da-lat'
    AND sp.deleted_at IS NULL AND anh.object_key = '/images/sp-matcha-1.jpg'
    AND encode(sha256(convert_to(translate(anh.alt_text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ',
        'abcdefghijklmnopqrstuvwxyz'), 'UTF8')), 'hex') = '496cdfedc404752ac2ec4fdcd9c332835c0eba80737913695a707d4b50b26708';
