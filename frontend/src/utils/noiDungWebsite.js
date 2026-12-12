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
