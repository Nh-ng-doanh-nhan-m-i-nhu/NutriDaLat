import { anhNoiDungHienCo } from './noiDungWebsite'

export function anhTrungBay(sp, anhLoi) {
  const src = anhSanPhamHienCo(sp.anhDaiDien)
  return src && !anhLoi?.has(src) ? src : undefined
}

export function anhTrongGio(muc) {
  return anhSanPhamHienCo(muc.anhDaiDien)
}

export function anhSanPhamHienCo(giaTri) {
  const src = anhNoiDungHienCo(giaTri)
  return src.startsWith('https://images.unsplash.com/') ? '' : src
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
  return tenDaRutGon.replace(/\s+/g, ' ').trim()
}
