export const bannerMacDinh = {
  tieuDe: 'Cao nguyên',
  tieuDePhu: 'trong từng món quà',
  moTa: 'Hành trình thưởng thức đặc sản nguyên bản từ đỉnh đồi sương mù Cầu Đất đến thung lũng màu mỡ Đơn Dương.',
}

export function duongDanNoiDung(giaTri) {
  if (typeof giaTri !== 'string') return ''
  if (/^\/(?![/\\])/.test(giaTri) || /^https:\/\//i.test(giaTri)) return giaTri
  return ''
}

export function anhNoiDungHienCo(giaTri) {
  const src = duongDanNoiDung(giaTri)
  if (!src || !URL.canParse(src, 'https://nutridalat.invalid')) return ''
  const { pathname } = new URL(src, 'https://nutridalat.invalid')
  if (/^\/(products\/|images\/(bao-(tra|ca-phe)-nutridalat|rung-cao-nguyen|dac-san-cao-nguyen|tach-tra-cao-nguyen))/i.test(pathname)) return ''
  return src
}
