import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { useXacThucStore } from '../src/stores/xacThuc'
import { useTaiKhoanKhachStore } from '../src/stores/taiKhoanKhach'

function taoLuuTru() {
  const duLieu = new Map()
  return { getItem: (k) => duLieu.get(k) ?? null, setItem: (k, v) => duLieu.set(k, v), removeItem: (k) => duLieu.delete(k) }
}

beforeEach(() => {
  const localStorage = taoLuuTru()
  vi.stubGlobal('localStorage', localStorage)
  vi.stubGlobal('window', { localStorage, sessionStorage: taoLuuTru() })
  setActivePinia(createPinia())
})
afterEach(() => vi.unstubAllGlobals())

function giaLapPhanHoi(duLieu) {
  const fetch = vi.fn().mockResolvedValue(new Response(JSON.stringify({ duLieu }), {
    status: 200, headers: { 'content-type': 'application/json' },
  }))
  vi.stubGlobal('fetch', fetch)
  return fetch
}

it('form nội bộ gửi tên đăng nhập và chỉ lưu phiên nội bộ', async () => {
  const fetch = giaLapPhanHoi({ token: 'test-nv', vaiTros: ['ADMIN'], quyens: [] })
  window.sessionStorage.setItem('nutridalat_customer_token', 'phien-khach-cu')
  await useXacThucStore().dangNhap('nhanvien', 'mat-khau-thu')
  const [[url, options]] = fetch.mock.calls
  expect(url).toMatch(/\/xac-thuc\/dang-nhap$/)
  expect(options.headers).not.toHaveProperty('Authorization')
  expect(JSON.parse(options.body)).toEqual({ tenDangNhap: 'nhanvien', matKhau: 'mat-khau-thu' })
  expect(useXacThucStore().duongDanNoiBo).toBe('/admin')
  expect(window.sessionStorage.getItem('nutridalat_customer_token')).toBe('phien-khach-cu')
})

it('form khách gửi định danh khách hàng và chỉ lưu phiên khách', async () => {
  const fetch = giaLapPhanHoi({ token: 'test-khach', taiKhoan: { id: 10 } })
  localStorage.setItem('nutridalat_token', 'phien-nv-cu')
  await useTaiKhoanKhachStore().dangNhap('khach@example.test', 'mat-khau-thu')
  const [[url, options]] = fetch.mock.calls
  expect(url).toMatch(/\/khach-hang\/dang-nhap$/)
  expect(options.headers).not.toHaveProperty('Authorization')
  expect(JSON.parse(options.body)).toEqual({ dinhDanh: 'khach@example.test', matKhau: 'mat-khau-thu' })
  expect(useTaiKhoanKhachStore().daDangNhap).toBe(true)
  expect(localStorage.getItem('nutridalat_token')).toBe('phien-nv-cu')
})

it('từ chối phản hồi sai loại phiên', async () => {
  giaLapPhanHoi({ token: 'test-khach', taiKhoan: { id: 10 } })
  await expect(useXacThucStore().dangNhap('khach', 'mat-khau-thu')).rejects.toThrow()
  expect(localStorage.getItem('nutridalat_token')).toBeNull()
})
