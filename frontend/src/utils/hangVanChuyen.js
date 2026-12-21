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

export function laHangCuaHangXuLy(maHang) {
  const maChuan = String(maHang || 'NOI_BO').trim().toUpperCase()
  return !maChuan || maChuan === 'NOI_BO' || maChuan === 'MA_NOI_BO'
}

export function layNhanHangVanChuyen(maHang, tenHang = '') {
  if (laHangCuaHangXuLy(maHang)) {
    return 'Cửa hàng xử lý'
  }
  const tenSach = String(tenHang || '').trim()
  if (!tenSach || laHangCuaHangXuLy(tenSach)) {
    return String(maHang).trim().toUpperCase()
  }
  return tenSach
}

export const NHAN_TRANG_THAI_VAN_DON = {
  CHUA_TAO: 'Chưa tạo vận đơn',
  DANG_XU_LY: 'Đang xử lý',
  CHO_LAY_HANG: 'Chờ lấy hàng',
  DANG_LUAN_CHUYEN: 'Đang luân chuyển',
  DANG_GIAO: 'Đang giao hàng',
  GIAO_THAT_BAI: 'Giao thất bại',
  DANG_HOAN: 'Đang hoàn hàng',
  GIAO_THANH_CONG: 'Giao thành công',
  DA_HOAN: 'Đã hoàn hàng',
  DA_HUY: 'Đã hủy vận đơn',
}

export function layNhanTrangThaiVanDon(trangThai) {
  const ma = String(trangThai || '').trim()
  if (!ma) return NHAN_TRANG_THAI_VAN_DON.CHUA_TAO
  return NHAN_TRANG_THAI_VAN_DON[ma.toUpperCase()] || ma
}

export function layTenDichVuTheoMa(maHang, maDichVu, fallback = '') {
  const danhSach = layDanhSachDichVuHang(maHang, maDichVu, fallback)
  return danhSach.find(item => item.ma === maDichVu)?.ten || fallback || maDichVu || 'Mặc định'
}
