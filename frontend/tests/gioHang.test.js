import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useGioHangStore } from '../src/stores/gioHang'
import { dinhDangTienVnd } from '../src/services/apiClient'

describe('useGioHangStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('cong don so luong va tinh dung tong tien tam tinh', () => {
    const store = useGioHangStore()
    store.themBienThe({
      bienTheId: 101,
      tenSanPham: 'Trà Ô Long Cầu Đất',
      tenBienThe: 'Hộp 200g',
      sku: 'TRA-OL-200',
      donGiaTamTinh: 185000,
      soLuong: 2,
    })
    store.themBienThe({
      bienTheId: 101,
      donGiaTamTinh: 185000,
      soLuong: 1,
    })

    expect(store.tongSoLuong).toBe(3)
    expect(store.tongTienTamTinh).toBe(555000)
  })

  it('tu choi so luong khong phai so nguyen duong', () => {
    const store = useGioHangStore()
    expect(() =>
      store.themBienThe({
        bienTheId: 102,
        donGiaTamTinh: 100000,
        soLuong: 0,
      }),
    ).toThrow()

    expect(() =>
      store.themBienThe({
        bienTheId: 102,
        donGiaTamTinh: 100000,
        soLuong: -2,
      }),
    ).toThrow()
  })

  it('cap nhat va xoa bien the chinh xac', () => {
    const store = useGioHangStore()
    store.themBienThe({
      bienTheId: 201,
      donGiaTamTinh: 120000,
      soLuong: 1,
    })
    store.capNhatSoLuong(201, 4)
    expect(store.tongTienTamTinh).toBe(480000)

    store.xoaBienThe(201)
    expect(store.danhSachMuc).toHaveLength(0)
    expect(store.tongSoLuong).toBe(0)
  })
})

describe('dinhDangTienVnd', () => {
  it('dinh dang so tien VND hop le va xu ly gia tri am an toan', () => {
    expect(dinhDangTienVnd(185000)).toContain('185')
    expect(dinhDangTienVnd(-50)).toBe('0 ₫')
  })
})
