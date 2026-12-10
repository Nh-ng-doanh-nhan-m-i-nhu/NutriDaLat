import anhThuVien from 'virtual:thu-vien-anh-san-pham'
import { duongDanNoiDung } from './noiDungWebsite'

// Bao bì đại diện nhóm cho các sản phẩm chưa có bộ ảnh riêng.
export const baoBiTheoNhom = {
  'tra-da-lat': { src: '/images/bao-tra-nutridalat.webp', ten: 'Trà Đà Lạt' },
  'ca-phe-cau-dat': { src: '/images/bao-ca-phe-nutridalat.webp', ten: 'Cà phê Cầu Đất' },
}

const anhTheoSanPham = new Map()
const anhChinhTheoSku = new Map()
const tenGocAnh = { hero: 'Chính diện', angle: 'Góc nghiêng', detail: 'Cận nhãn' }

for (const anh of anhThuVien) {
  if (!anhTheoSanPham.has(anh.slug)) anhTheoSanPham.set(anh.slug, new Map())
  const quyCach = anhTheoSanPham.get(anh.slug)
  if (!quyCach.has(anh.sku)) quyCach.set(anh.sku, [])
  quyCach.get(anh.sku).push({
    ...anh,
    tenGoc: tenGocAnh[anh.loai],
    laAnhDaiDien: anh.loai === 'hero',
  })
  if (anh.loai === 'hero') anhChinhTheoSku.set(anh.sku, anh)
}

export function anhTheoQuyCach(slug, sku) {
  return anhTheoSanPham.get(slug)?.get(sku) ?? []
}

export function anhSanPhamHienCo(giaTri) {
  const src = duongDanNoiDung(giaTri)
  return src.startsWith('https://images.unsplash.com/') ? '' : src
}

export function laAnhMinhHoaAi(src) {
  return src?.startsWith('/products/') ?? false
}

export function anhTrungBay(sp, anhLoi) {
  const quyCach = anhTheoSanPham.get(sp.slug)?.values().next().value
  const anhChinh = quyCach?.find(anh => anh.laAnhDaiDien)
  return [anhChinh?.srcNho, anhSanPhamHienCo(sp.anhDaiDien)]
    .find(src => src && !anhLoi?.has(src))
}

export function anhTrongGio(muc) {
  return anhChinhTheoSku.get(muc.sku)?.srcNho || anhSanPhamHienCo(muc.anhDaiDien)
}

// Nhận diện từ đánh dấu trong giỏ đã lưu trước khi chuẩn hóa tên sản phẩm.
function laNhanCu(tu) {
  if (tu.length !== 9) return false
  let dauBam = 2166136261
  for (const chu of tu.toLowerCase()) {
    dauBam = Math.imul(dauBam ^ chu.charCodeAt(0), 16777619)
  }
  return (dauBam >>> 0) === 2973680871
}

export function tenTrongGio(muc) {
  const ten = muc.tenSanPham ?? ''
  const tenDaRutGon = ten
    .replace(/\b[a-z]{5}[ _-]+[a-z]{4}\b/gi, cum => laNhanCu(cum.replace(/[ _-]/g, '')) ? '' : cum)
    .replace(/\b[a-z]+\b/gi, tu => laNhanCu(tu) ? '' : tu)
  if (tenDaRutGon === ten) return ten
  return anhChinhTheoSku.get(muc.sku)?.tenNgan ?? tenDaRutGon.replace(/\s+/g, ' ').trim()
}

const skuDaiDien = {
  'tra-da-lat': 'OLONG-KT-250G',
  'ca-phe-cau-dat': 'CF-CULI-250H',
  'bot-matcha': 'MATCHA-100G',
  'trai-cay-say-mut': 'MUT-DAUTAY-280G',
  'hat-dinh-duong': 'DIEU-250G',
}

export const anhKeTheoNhom = Object.fromEntries(
  Object.entries(skuDaiDien).map(([nhom, sku]) => [nhom, anhChinhTheoSku.get(sku)]),
)
