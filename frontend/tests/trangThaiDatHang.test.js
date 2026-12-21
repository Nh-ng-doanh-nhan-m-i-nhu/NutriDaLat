import { expect, it } from 'vitest'
import { layNhomThongBaoDatHang } from '../src/utils/trangThaiDatHang.js'

it.each([
  [null, null],
  [{ phuongThucThanhToan: 'COD' }, 'cod'],
  [{ phuongThucThanhToan: 'VIETQR', trangThaiThanhToan: 'CHO_THANH_TOAN' }, 'cho'],
  [{ phuongThucThanhToan: 'VIETQR', trangThaiThanhToan: 'DA_THANH_TOAN' }, 'da-nhan'],
  [{ phuongThucThanhToan: 'VIETQR', trangThaiThanhToan: 'DA_THANH_TOAN', vietQrThuNghiem: true }, 'thu'],
  [{ phuongThucThanhToan: 'VIETQR', trangThaiThanhToan: 'DA_THANH_TOAN', trangThai: 'DA_HUY' }, 'huy'],
  [{ phuongThucThanhToan: 'VIETQR', trangThaiThanhToan: 'THAT_BAI' }, 'that-bai'],
])('chọn thông báo theo trạng thái thực tế (%j)', (don, nhom) => {
  expect(layNhomThongBaoDatHang(don)).toBe(nhom)
})
