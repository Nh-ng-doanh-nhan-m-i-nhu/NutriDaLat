-- Chuẩn hóa định danh và các tên mẫu cũ của những sản phẩm đã đối chiếu.
UPDATE san_pham AS sp
SET slug = danh_muc.slug_moi,
    ten = CASE
        WHEN lower(sp.ten) = lower(danh_muc.ten_cu) THEN danh_muc.ten_moi
        ELSE sp.ten
    END,
    updated_at = CURRENT_TIMESTAMP
FROM (VALUES
    ('granola-sieu-hat-nuong-mat-ong', 'granola-sieu-hat-nuong-mat-ong', 'Granola Siêu Hạt Nướng Mật Ong DalatFarm', 'Granola mật ong'),
    ('bot-matcha-pha-che-lam-banh', 'bot-matcha-pha-che-lam-banh', 'Bột Matcha Pha Chế & Làm Bánh DalatFarm', 'Matcha pha chế'),
    ('ca-phe-sua-dua-hoa-tan', 'ca-phe-sua-dua-hoa-tan', 'Cà Phê Sữa Dừa Hòa Tan DalatFarm', 'Cà phê sữa dừa'),
    ('ca-phe-muoi-hoa-tan-dalatfarm', 'ca-phe-muoi-hoa-tan', 'Cà Phê Muối Hòa Tan DalatFarm', 'Cà phê muối'),
    ('ca-phe-espresso-crema-dalatfarm', 'ca-phe-espresso-crema', 'Cà Phê Espresso Crema Dày DalatFarm', 'Cà phê Espresso'),
    ('hat-bi-dalatfarm-rang-cui', 'hat-bi-rang-cui', 'Hạt Bí DalatFarm Rang Củi Tự Nhiên', 'Hạt bí rang củi'),
    ('mut-vo-buoi-chanh-day', 'mut-vo-buoi-chanh-day', 'Mứt Vỏ Bưởi Chanh Dây DalatFarm', 'Mứt vỏ bưởi chanh dây'),
    ('mit-say-gion-nguyen-mieng', 'mit-say-gion-nguyen-mieng', 'Mít Sấy Giòn Nguyên Miếng DalatFarm', 'Mít sấy giòn'),
    ('hong-che-say-deo-tu-nhien', 'hong-che-say-deo-tu-nhien', 'Hồng Chẻ Sấy Dẻo Tự Nhiên DalatFarm', 'Hồng chẻ sấy dẻo'),
    ('tra-sua-matcha-latte-hoa-tan', 'tra-sua-matcha-latte-hoa-tan', 'Trà Sữa Matcha Latte Hòa Tan DalatFarm', 'Matcha latte'),
    ('hong-tra-hoa-hong-dalatfarm', 'hong-tra-hoa-hong', 'Hồng Trà Hoa Hồng DalatFarm', 'Hồng trà hoa hồng')
) AS danh_muc(slug_cu, slug_moi, ten_cu, ten_moi)
WHERE sp.slug IN (danh_muc.slug_cu, danh_muc.slug_moi)
    AND sp.deleted_at IS NULL
    AND (sp.slug <> danh_muc.slug_moi OR lower(sp.ten) = lower(danh_muc.ten_cu));
