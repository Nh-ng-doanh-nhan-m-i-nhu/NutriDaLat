import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

/**
 * Quan ly gio hang phia trinh duyet (tam tinh).
 * Luu y nghiep vu BR-003 / FR-011: gia ban, ton kho va tong COD cuoi cung
 * luon do Backend tinh va kiem tra lai khi tao don hang.
 */
export const useGioHangStore = defineStore('gioHang', () => {
  const danhSachMuc = ref([])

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
        tenSanPham: mucMoi.tenSanPham || '',
        tenBienThe: mucMoi.tenBienThe || '',
        sku: mucMoi.sku || '',
        donGiaTamTinh: Math.round(donGia),
        soLuong: soLuongThem,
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
