import { describe, expect, it } from 'vitest'
import {
  laHangCuaHangXuLy,
  layNhanHangVanChuyen,
  layNhanTrangThaiVanDon,
  layTenDichVuTheoMa,
} from '../src/utils/hangVanChuyen'

describe('Nhãn hiển thị vận chuyển trong chi tiết đơn quản trị', () => {
  it('nhận diện các mã nội bộ và chuyển thành nhãn Cửa hàng xử lý', () => {
    expect(laHangCuaHangXuLy('NOI_BO')).toBe(true)
    expect(laHangCuaHangXuLy('MA_NOI_BO')).toBe(true)
    expect(laHangCuaHangXuLy('')).toBe(true)
    expect(laHangCuaHangXuLy(null)).toBe(true)
    expect(laHangCuaHangXuLy('GHN')).toBe(false)

    expect(layNhanHangVanChuyen('NOI_BO', 'Giao hàng nội bộ NutriDaLat')).toBe('Cửa hàng xử lý')
    expect(layNhanHangVanChuyen('MA_NOI_BO', '')).toBe('Cửa hàng xử lý')
    expect(layNhanHangVanChuyen(null, null)).toBe('Cửa hàng xử lý')
  })

  it('giữ nguyên tên đối tác giao hàng ngoài và chuyển mã trạng thái kỹ thuật sang tiếng Việt', () => {
    expect(layNhanHangVanChuyen('GHN', 'Giao Hàng Nhanh (GHN)')).toBe('Giao Hàng Nhanh (GHN)')
    expect(layNhanHangVanChuyen('GHTK', '')).toBe('GHTK')

    expect(layNhanTrangThaiVanDon(null)).toBe('Chưa tạo vận đơn')
    expect(layNhanTrangThaiVanDon('CHUA_TAO')).toBe('Chưa tạo vận đơn')
    expect(layNhanTrangThaiVanDon('DANG_LUAN_CHUYEN')).toBe('Đang luân chuyển')
    expect(layNhanTrangThaiVanDon('GIAO_THANH_CONG')).toBe('Giao thành công')
    expect(layTenDichVuTheoMa('GHN', '2', 'Tiêu chuẩn')).toBe('Hàng nhẹ (Chuẩn GHN)')
  })
})
