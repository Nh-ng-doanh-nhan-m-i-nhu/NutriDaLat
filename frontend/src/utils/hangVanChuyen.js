export const DICH_VU_THEO_HANG = {
  NOI_BO: [
    { ma: 'TIEU_CHUAN', ten: 'Giao hàng tiêu chuẩn NutriDaLat' },
    { ma: 'NHANH_NOI_TINH', ten: 'Giao nhanh nội tỉnh Lâm Đồng' },
  ],
  GHN: [
    { ma: '2', ten: 'Hàng nhẹ (Chuẩn GHN)' },
    { ma: '5', ten: 'Hàng nặng (GHN)' },
  ],
  GHTK: [
    { ma: 'ROAD', ten: 'Giao chuẩn đường bộ GHTK' },
    { ma: 'FLY', ten: 'Giao nhanh đường bay GHTK' },
  ],
}

export function layDanhSachDichVuHang(maHang, maDichVuHienTai = '', tenDichVuHienTai = '') {
  const maChuan = String(maHang || 'NOI_BO').trim().toUpperCase()
  const danhSach = [...(DICH_VU_THEO_HANG[maChuan] || [])]
  if (maDichVuHienTai && !danhSach.some(item => item.ma === maDichVuHienTai)) {
    danhSach.unshift({
      ma: maDichVuHienTai,
      ten: tenDichVuHienTai || maDichVuHienTai,
    })
  }
  return danhSach
}

export function layTenDichVuTheoMa(maHang, maDichVu, fallback = '') {
  const danhSach = layDanhSachDichVuHang(maHang, maDichVu, fallback)
  return danhSach.find(item => item.ma === maDichVu)?.ten || fallback || maDichVu || 'Mặc định'
}
