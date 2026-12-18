import { describe, expect, it } from 'vitest'
import { anhKeTheoNhom, anhMinhHoaSanPham, anhSanPhamHienCo, anhTheoQuyCach, anhTrongGio, anhTrungBay } from './baoBi'

describe('Ảnh sản phẩm đã xác minh', () => {
  it('không dùng ảnh cũ hoặc URL chưa xác minh', () => {
    expect(anhSanPhamHienCo('/products/bao-bi-cu.webp')).toBe('')
    expect(anhSanPhamHienCo('https://example.test/bao-bi.webp')).toBe('')
    expect(anhTheoQuyCach('khong-co-anh-da-xac-minh', 'NO-IMAGE')).toEqual([])
  })
  it('giữ thẻ hàng, kệ và ảnh trong giỏ bằng hình minh họa', () => {
    const muc = { slug: 'khong-co-anh-da-xac-minh', sku: 'NO-IMAGE', anhDaiDien: '/products/bao-bi-cu.webp' }
    expect(anhTrungBay(muc)).toBe(anhMinhHoaSanPham)
    expect(anhTrongGio(muc)).toBe(anhMinhHoaSanPham)
    expect(anhKeTheoNhom['tra-da-lat'].srcNho).toBeTruthy()
  })
})
