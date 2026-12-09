-- Cập nhật đúng các tên mẫu cũ, giữ các tên đã được chỉnh riêng.
UPDATE san_pham AS sp
SET ten = ten_nutridalat.ten_moi,
    updated_at = CURRENT_TIMESTAMP
FROM (VALUES
    ('granola-sieu-hat-nuong-mat-ong', 'Granola Siêu Hạt Nướng Mật Ong DalatFarm', 'Granola mật ong'),
    ('bot-matcha-pha-che-lam-banh', 'Bột Matcha Pha Chế & Làm Bánh DalatFarm', 'Matcha pha chế'),
    ('ca-phe-sua-dua-hoa-tan', 'Cà Phê Sữa Dừa Hòa Tan DalatFarm', 'Cà phê sữa dừa'),
    ('ca-phe-muoi-hoa-tan-dalatfarm', 'Cà Phê Muối Hòa Tan DalatFarm', 'Cà phê muối'),
    ('ca-phe-espresso-crema-dalatfarm', 'Cà Phê Espresso Crema Dày DalatFarm', 'Cà phê Espresso'),
    ('hat-bi-dalatfarm-rang-cui', 'Hạt Bí DalatFarm Rang Củi Tự Nhiên', 'Hạt bí rang củi'),
    ('mut-vo-buoi-chanh-day', 'Mứt Vỏ Bưởi Chanh Dây DalatFarm', 'Mứt vỏ bưởi chanh dây'),
    ('mit-say-gion-nguyen-mieng', 'Mít Sấy Giòn Nguyên Miếng DalatFarm', 'Mít sấy giòn'),
    ('hong-che-say-deo-tu-nhien', 'Hồng Chẻ Sấy Dẻo Tự Nhiên DalatFarm', 'Hồng chẻ sấy dẻo'),
    ('tra-sua-matcha-latte-hoa-tan', 'Trà Sữa Matcha Latte Hòa Tan DalatFarm', 'Matcha latte'),
    ('hong-tra-hoa-hong-dalatfarm', 'Hồng Trà Hoa Hồng DalatFarm', 'Hồng trà hoa hồng')
) AS ten_nutridalat(slug, ten_cu, ten_moi)
WHERE sp.slug = ten_nutridalat.slug
    AND lower(sp.ten) = lower(ten_nutridalat.ten_cu)
    AND sp.deleted_at IS NULL;
