import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useXacThucStore } from '../src/stores/xacThuc'

describe('useXacThucStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    if (typeof localStorage !== 'undefined') {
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

    // Chỉ hiện thao tác khi có quyền tương ứng trong phản hồi máy chủ.
    store.nguoiDung = {
      id: 1,
      tenDangNhap: 'admin',
      vaiTros: ['ADMIN'],
      quyens: ['DON_HANG_XAC_NHAN', 'TON_KHO_DIEU_CHINH'],
    }
    expect(store.coQuyen('DON_HANG_XAC_NHAN')).toBe(true)
    expect(store.coQuyen('TON_KHO_DIEU_CHINH')).toBe(true)

    store.nguoiDung.quyens = []
    expect(store.coQuyen('TON_KHO_DIEU_CHINH')).toBe(false)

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

  it('Ưu tiên đổi mật khẩu và không đồng nhất nhân viên kho với quản lý kho', () => {
    const store = useXacThucStore()
    store.token = 'test-token'
    store.nguoiDung = { vaiTros: ['NHAN_VIEN_KHO'], quyens: ['TON_KHO_XEM'], doiMatKhauLanDau: true }
    expect(store.duongDanNoiBo).toBe('/doi-mat-khau')
    store.nguoiDung.doiMatKhauLanDau = false
    expect(store.duongDanNoiBo).toBe('/nv')
    expect(store.laAdmin).toBe(false)
    store.nguoiDung.quyens = []
    expect(store.duongDanNoiBo).toBeNull()
    store.nguoiDung.vaiTros = ['ADMIN']
    expect(store.duongDanNoiBo).toBe('/admin')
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
