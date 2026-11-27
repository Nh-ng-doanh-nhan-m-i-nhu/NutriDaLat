import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useXacThucStore } from '../src/stores/xacThuc'

describe('useXacThucStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    if (typeof localStorage !== 'undefined' && typeof localStorage.clear === 'function') {
      localStorage.clear()
    }
  })

  it('khoi tao chua dang nhap', () => {
    const store = useXacThucStore()
    expect(store.daDangNhap).toBe(false)
    expect(store.token).toBe('')
    expect(store.nguoiDung).toBeNull()
  })

  it('kiem tra coQuyen cho ADMIN va nhan vien co quyen phu hop', () => {
    const store = useXacThucStore()

    // ADMIN có mọi quyền
    store.nguoiDung = {
      id: 1,
      tenDangNhap: 'admin',
      vaiTros: ['ADMIN'],
      quyens: [],
    }
    expect(store.coQuyen('DON_HANG_XAC_NHAN')).toBe(true)
    expect(store.coQuyen('TON_KHO_DIEU_CHINH')).toBe(true)

    // Nhân viên chỉ có quyền trong danh mục
    store.nguoiDung = {
      id: 2,
      tenDangNhap: 'nv_banhang',
      vaiTros: ['NHAN_VIEN_BAN_HANG'],
      quyens: ['DON_HANG_XEM', 'DON_HANG_XAC_NHAN'],
    }
    expect(store.coQuyen('DON_HANG_XAC_NHAN')).toBe(true)
    expect(store.coQuyen('TON_KHO_DIEU_CHINH')).toBe(false)
  })

  it('dangXuat xoa toan bo thong tin phien', () => {
    const store = useXacThucStore()
    store.token = 'test-token'
    store.nguoiDung = { id: 1, tenDangNhap: 'admin' }

    store.dangXuat()
    expect(store.token).toBe('')
    expect(store.nguoiDung).toBeNull()
    expect(store.daDangNhap).toBe(false)
  })
})
