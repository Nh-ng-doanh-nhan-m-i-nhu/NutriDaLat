// Việc hiện QR không chứng minh cửa hàng đã nhận tiền.
export function layNhomThongBaoDatHang(don) {
  if (!don) return null
  if (don.trangThai === 'DA_HUY') return 'huy'
  if (don.vietQrThuNghiem) return 'thu'
  if (don.phuongThucThanhToan === 'COD') return 'cod'
  if (don.trangThaiThanhToan === 'DA_THANH_TOAN') return 'da-nhan'
  if (don.trangThaiThanhToan === 'THAT_BAI') return 'that-bai'
  return 'cho'
}
