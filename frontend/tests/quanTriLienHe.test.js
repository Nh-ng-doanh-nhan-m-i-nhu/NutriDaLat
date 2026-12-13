import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useXacThucStore } from '../src/stores/xacThuc'

describe('Quản trị Liên hệ - Phân quyền & Nghiệp vụ (FR-041)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    if (typeof localStorage !== 'undefined' && typeof localStorage.clear === 'function') {
      localStorage.clear()
    }
  })

  it('nhân viên có quyền LIEN_HE_XEM được xem danh sách và chi tiết liên hệ', () => {
    const store = useXacThucStore()
    store.nguoiDung = {
      id: 2,
      tenDangNhap: 'nv_banhang',
      vaiTros: ['NHAN_VIEN_BAN_HANG'],
      quyens: ['LIEN_HE_XEM'],
    }

    expect(store.coQuyen('LIEN_HE_XEM')).toBe(true)
    expect(store.coQuyen('LIEN_HE_XU_LY')).toBe(false)
  })

  it('nhân viên có cả LIEN_HE_XEM và LIEN_HE_XU_LY được quyền xử lý liên hệ', () => {
    const store = useXacThucStore()
    store.nguoiDung = {
      id: 2,
      tenDangNhap: 'nv_banhang',
      vaiTros: ['NHAN_VIEN_BAN_HANG'],
      quyens: ['LIEN_HE_XEM', 'LIEN_HE_XU_LY'],
    }

    expect(store.coQuyen('LIEN_HE_XEM')).toBe(true)
    expect(store.coQuyen('LIEN_HE_XU_LY')).toBe(true)
  })

  it('admin luôn có đầy đủ quyền xem và xử lý liên hệ kể cả khi mảng quyens rỗng', () => {
    const store = useXacThucStore()
    store.nguoiDung = {
      id: 1,
      tenDangNhap: 'admin',
      vaiTros: ['ADMIN'],
      quyens: [],
    }

    expect(store.coQuyen('LIEN_HE_XEM')).toBe(true)
    expect(store.coQuyen('LIEN_HE_XU_LY')).toBe(true)
    expect(store.laAdmin).toBe(true)
  })

  it('kiểm tra phạm vi xử lý liên hệ cho nhân viên và admin', () => {
    const userId = 2

    // Helper mô phỏng hàm coTheXuLyLienHe trong QuanLyLienHeTab.vue
    function coTheXuLy(lh, laAdmin, quyenXuLy, currentUserId) {
      if (!quyenXuLy) return false
      if (laAdmin) return true
      return !lh.assignedTo || lh.assignedTo === currentUserId
    }

    const lhChuaGan = { id: 1, trangThai: 'CHO_XU_LY', assignedTo: null }
    const lhCuaToi = { id: 2, trangThai: 'DANG_XU_LY', assignedTo: 2 }
    const lhCuaNguoiKhac = { id: 3, trangThai: 'DANG_XU_LY', assignedTo: 5 }

    // Nhân viên có quyền xử lý:
    expect(coTheXuLy(lhChuaGan, false, true, userId)).toBe(true)
    expect(coTheXuLy(lhCuaToi, false, true, userId)).toBe(true)
    expect(coTheXuLy(lhCuaNguoiKhac, false, true, userId)).toBe(false) // Không được xử lý của người khác

    // Nhân viên chỉ có quyền xem (không có LIEN_HE_XU_LY):
    expect(coTheXuLy(lhChuaGan, false, false, userId)).toBe(false)

    // Quản trị viên (Admin):
    expect(coTheXuLy(lhCuaNguoiKhac, true, true, 1)).toBe(true)
  })

  it('chỉ Admin mới có quyền mở lại yêu cầu liên hệ đã hoàn tất (DA_XU_LY)', () => {
    function coTheMoLai(trangThai, laAdmin) {
      if (trangThai === 'DA_XU_LY') {
        return laAdmin
      }
      return true
    }

    expect(coTheMoLai('CHO_XU_LY', false)).toBe(true)
    expect(coTheMoLai('DANG_XU_LY', false)).toBe(true)
    expect(coTheMoLai('DA_XU_LY', false)).toBe(false) // Nhân viên không được mở lại
    expect(coTheMoLai('DA_XU_LY', true)).toBe(true)   // Admin được mở lại
  })
})
