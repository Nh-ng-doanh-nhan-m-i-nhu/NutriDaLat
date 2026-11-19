import { computed, ref, watch } from 'vue'
import { defineStore } from 'pinia'

/**
 * Quản lý giỏ hàng phía trình duyệt (tạm tính).
 * Lưu ý nghiệp vụ BR-003 / FR-011: giá bán, tồn kho và tổng COD cuối cùng
 * luôn do Backend tính và kiểm tra lại khi tạo đơn hàng.
 */
export const useGioHangStore = defineStore('gioHang', () => {
  let khoiTao = []
  if (typeof localStorage !== 'undefined') {
    try {
      const luuTru = localStorage.getItem('nutridalat_giohang')
      if (luuTru) khoiTao = JSON.parse(luuTru)
    } catch {
      khoiTao = []
    }
  }

  const danhSachMuc = ref(khoiTao)

  if (typeof localStorage !== 'undefined') {
    watch(
      danhSachMuc,
      (val) => {
        try {
          localStorage.setItem('nutridalat_giohang', JSON.stringify(val))
        } catch {
          // ignore
        }
      },
      { deep: true },
    )
  }

  const tongSoLuong = computed(() =>
    danhSachMuc.value.reduce((tong, muc) => tong + muc.soLuong, 0),
  )

  const tongTienTamTinh = computed(() =>
    danhSachMuc.value.reduce((tong, muc) => tong + muc.donGiaTamTinh * muc.soLuong, 0),
  )

  function themBienThe(mucMoi) {
    const soLuongThem = Number(mucMoi?.soLuong)
    const donGia = Number(mucMoi?.donGiaTamTinh)

    if (!mucMoi?.bienTheId || !Number.isInteger(soLuongThem) || soLuongThem <= 0) {
      throw new Error('Số lượng thêm vào giỏ phải là số nguyên dương.')
    }
    if (!Number.isFinite(donGia) || donGia < 0) {
      throw new Error('Đơn giá tạm tính không hợp lệ.')
    }

    const viTri = danhSachMuc.value.findIndex(
      (muc) => muc.bienTheId === mucMoi.bienTheId,
    )

    if (viTri >= 0) {
      danhSachMuc.value[viTri].soLuong += soLuongThem
    } else {
      danhSachMuc.value.push({
        bienTheId: mucMoi.bienTheId,
        sanPhamId: mucMoi.sanPhamId || null,
        tenSanPham: mucMoi.tenSanPham || '',
        tenBienThe: mucMoi.tenBienThe || '',
        sku: mucMoi.sku || '',
        quyCach: mucMoi.quyCach || '',
        donGiaTamTinh: Math.round(donGia),
        soLuong: soLuongThem,
        anhDaiDien: mucMoi.anhDaiDien || '',
      })
    }
  }

  function capNhatSoLuong(bienTheId, soLuongMoi) {
    const giaTri = Number(soLuongMoi)
    if (!Number.isInteger(giaTri) || giaTri <= 0) {
      throw new Error('Số lượng phải là số nguyên dương.')
    }
    const muc = danhSachMuc.value.find((item) => item.bienTheId === bienTheId)
    if (muc) {
      muc.soLuong = giaTri
    }
  }

  function xoaBienThe(bienTheId) {
    danhSachMuc.value = danhSachMuc.value.filter(
      (item) => item.bienTheId !== bienTheId,
    )
  }

  function lamTrongGio() {
    danhSachMuc.value = []
  }

  return {
    danhSachMuc,
    tongSoLuong,
    tongTienTamTinh,
    themBienThe,
    capNhatSoLuong,
    xoaBienThe,
    lamTrongGio,
  }
})
