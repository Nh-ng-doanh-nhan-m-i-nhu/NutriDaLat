import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { useTaiKhoanKhachStore } from './taiKhoanKhach'
import { goiApi } from '@/services/apiClient'

export const useXacThucStore = defineStore('xacThuc', () => {
  const token = ref(typeof localStorage !== 'undefined' ? localStorage.getItem('nutridalat_token') || '' : '')
  const nguoiDung = ref(null)
  const dangTai = ref(false)

  const daDangNhap = computed(() => !!token.value && !!nguoiDung.value)

  const laAdmin = computed(() => {
    if (!nguoiDung.value) return false
    const vaiTros = nguoiDung.value.vaiTros || []
    return vaiTros.includes('ADMIN') || vaiTros.includes('ROLE_ADMIN')
  })

  function coQuyen(maQuyen) {
    if (!nguoiDung.value) return false
    const quyens = nguoiDung.value.quyens || []
    return quyens.includes(maQuyen)
  }

  async function dangNhap(tenDangNhap, matKhau) {
    dangTai.value = true
    try {
      const res = await goiApi('/xac-thuc/dang-nhap-chung', {
        method: 'POST',
        body: JSON.stringify({ tenDangNhap, matKhau }),
      })
      const { loai, phien } = res.duLieu
      if (!phien?.token) throw new Error()
      if (loai === 'KHACH_HANG' && phien.taiKhoan) {
        useTaiKhoanKhachStore().nhanPhien(phien)
      } else if (loai === 'NOI_BO' && Array.isArray(phien.vaiTros)) {
        const { token: moi, ...hoSo } = phien
        token.value = moi
        localStorage.setItem('nutridalat_token', moi)
        nguoiDung.value = hoSo
      } else {
        throw new Error()
      }
      return loai
    } finally {
      dangTai.value = false
    }
  }

  async function layThongTinHienTai() {
    if (!token.value) return null
    try {
      const res = await goiApi('/xac-thuc/thong-tin-ca-nhan')
      if (res?.duLieu) {
        nguoiDung.value = res.duLieu
        return res.duLieu
      }
    } catch (error) {
      if (error.maTrangThai === 401) xoaPhien()
      else throw error
    }
    return null
  }

  function xoaPhien() {
    token.value = ''
    nguoiDung.value = null
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem('nutridalat_token')
      localStorage.removeItem('nutridalat_user')
    }
  }

  async function dangXuat() {
    const tokenCanThuHoi = token.value
    xoaPhien()

    if (tokenCanThuHoi) {
      try {
        await goiApi('/xac-thuc/dang-xuat', {
          method: 'POST',
          headers: { Authorization: `Bearer ${tokenCanThuHoi}` },
        })
      } catch {
        // Phiên phía trình duyệt đã bị xóa; lỗi mạng không thể giữ người dùng đăng nhập tại thiết bị này.
      }
    }
  }

  function danhDauDaDoiMatKhauLanDau(tokenMoi) {
    if (!nguoiDung.value) return
    if (tokenMoi) token.value = tokenMoi
    nguoiDung.value = { ...nguoiDung.value, doiMatKhauLanDau: false }
    if (typeof localStorage !== 'undefined') {
      if (tokenMoi) localStorage.setItem('nutridalat_token', tokenMoi)
    }
  }

  return {
    token,
    nguoiDung,
    dangTai,
    daDangNhap,
    laAdmin,
    xoaPhien,
    duongDanNoiBo: computed(() => {
      if (!daDangNhap.value) return null
      if (nguoiDung.value.doiMatKhauLanDau) return '/doi-mat-khau'
      if (laAdmin.value) return '/admin'
      return nguoiDung.value.vaiTros?.length && nguoiDung.value.quyens?.length ? '/nv' : null
    }),
    coQuyen,
    dangNhap,
    layThongTinHienTai,
    dangXuat,
    danhDauDaDoiMatKhauLanDau,
  }
})
