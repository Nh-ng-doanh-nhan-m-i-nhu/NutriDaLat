const nhanDanhMuc = {
  'tra-da-lat': 'Trà',
  'ca-phe-cau-dat': 'Cà phê',
  'bot-matcha': 'Bột matcha',
  'trai-cay-say-mut': 'Trái cây sấy',
  'hat-dinh-duong': 'Hạt dinh dưỡng',
}

export function tenDanhMucNgan(slug, ten) {
  return Object.hasOwn(nhanDanhMuc, slug) ? nhanDanhMuc[slug] : ten
}

export function taoSlug(ten) {
  return ten.toLowerCase().normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '')
}
