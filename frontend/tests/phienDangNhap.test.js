import { expect, it, vi } from 'vitest'
import { dichDenNoiBo, quyetDinhTrangDangNhap } from '../src/router/phienDangNhap.js'

const admin = { path: '/admin', fullPath: '/admin?tab=kho', meta: { noiBo: '/admin' } }
const account = { path: '/tai-khoan', meta: { canKhachDangNhap: true } }

it('phiên khách không mở được trang nội bộ', async () => {
  const khach = { token: 'khach', daDangNhap: true, taiHoSo: vi.fn() }
  const nv = { daDangNhap: false }
  expect(await quyetDinhTrangDangNhap(admin, nv, khach)).toEqual({
    name: 'dang-nhap-noi-bo', query: { redirect: '/admin?tab=kho' },
  })
  expect(khach.taiHoSo).not.toHaveBeenCalled()
})

it('phiên quản trị không thay thế phiên khách khi mở tài khoản', async () => {
  const nv = { duongDanNoiBo: '/admin', daDangNhap: true }
  expect(await quyetDinhTrangDangNhap(account, nv, {})).toEqual({
    name: 'dang-nhap', query: { redirect: '/tai-khoan' },
  })
})

it('phân luồng nội bộ theo quyền đã nhận và ưu tiên đổi mật khẩu', async () => {
  const nv = { duongDanNoiBo: '/nv', daDangNhap: true }
  expect(await quyetDinhTrangDangNhap(admin, nv, {})).toBe('/nv')
  expect(await quyetDinhTrangDangNhap(admin, { ...nv, nguoiDung: { doiMatKhauLanDau: true } }, {})).toBe('/doi-mat-khau')
  expect(await quyetDinhTrangDangNhap(admin, { ...nv, duongDanNoiBo: '/admin' }, {})).toBe(true)
})

it('không khôi phục đích bên ngoài hoặc khu vực ngoài quyền', () => {
  expect(dichDenNoiBo('https://example.com', '/admin')).toBe('/admin')
  expect(dichDenNoiBo('/admin?tab=kho', '/nv')).toBe('/nv')
  expect(dichDenNoiBo('/admin?tab=kho', '/admin')).toEqual({ path: '/admin', query: { tab: 'kho' } })
})
