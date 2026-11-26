import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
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
    const vaiTros = nguoiDung.value.vaiTros || []
    if (vaiTros.includes('ADMIN')) return true
    const quyens = nguoiDung.value.quyens || []
    return quyens.includes(maQuyen)
  }

  async function dangNhap(tenDangNhap, matKhau) {
    dangTai.value = true
    try {
      const res = await goiApi('/xac-thuc/dang-nhap', {
        method: 'POST',
        body: JSON.stringify({ tenDangNhap, matKhau }),
      })
      if (res?.duLieu?.token) {
        token.value = res.duLieu.token
        if (typeof localStorage !== 'undefined') {
          localStorage.setItem('nutridalat_token', res.duLieu.token)
        }
        nguoiDung.value = {
          id: res.duLieu.id,
          tenDangNhap: res.duLieu.tenDangNhap,
          hoTen: res.duLieu.hoTen,
          email: res.duLieu.email,
          vaiTros: res.duLieu.vaiTros || [],
          quyens: res.duLieu.quyens || [],
          doiMatKhauLanDau: res.duLieu.doiMatKhauLanDau,
        }
        return res.duLieu
      }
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
    } catch {
      dangXuat()
    }
    return null
  }

  async function dangXuat() {
    const tokenCanThuHoi = token.value
    token.value = ''
    nguoiDung.value = null
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem('nutridalat_token')
    }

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
      localStorage.setItem('nutridalat_user', JSON.stringify(nguoiDung.value))
    }
  }

  return {
    token,
    nguoiDung,
    dangTai,
    daDangNhap,
    laAdmin,
    coQuyen,
    dangNhap,
    layThongTinHienTai,
    dangXuat,
    danhDauDaDoiMatKhauLanDau,
  }
})
