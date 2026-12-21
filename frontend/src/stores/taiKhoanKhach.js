import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { goiApi } from '@/services/apiClient'

const TEN_KHOA_TOKEN = 'nutridalat_customer_token'

export const useTaiKhoanKhachStore = defineStore('taiKhoanKhach', () => {
  const token = ref(typeof window !== 'undefined' ? window.sessionStorage.getItem(TEN_KHOA_TOKEN) || '' : '')
  const taiKhoan = ref(null)
  const dangTai = ref(false)
  const daDangNhap = computed(() => Boolean(token.value && taiKhoan.value))

  function luuToken(value) {
    token.value = value || ''
    if (typeof window !== 'undefined') {
      if (value) window.sessionStorage.setItem(TEN_KHOA_TOKEN, value)
      else window.sessionStorage.removeItem(TEN_KHOA_TOKEN)
    }
  }

  async function dangKy(duLieu) {
    const res = await goiApi('/khach-hang/dang-ky', { method: 'POST', body: JSON.stringify(duLieu) })
    return res?.duLieu
  }

  async function dangNhap(dinhDanh, matKhau) {
    const res = await goiApi('/khach-hang/dang-nhap', {
      method: 'POST',
      body: JSON.stringify({ dinhDanh, matKhau }),
    })
    if (!res?.duLieu?.token || !res.duLieu.taiKhoan) throw new Error('Phiên khách hàng không hợp lệ.')
    nhanPhien(res.duLieu)
  }

  function nhanPhien(phien) {
    luuToken(phien.token)
    taiKhoan.value = phien.taiKhoan
  }

  async function taiHoSo() {
    if (!token.value) return null
    try {
      const res = await goiApi('/khach-hang/ho-so')
      taiKhoan.value = res?.duLieu || null
      return taiKhoan.value
    } catch (error) {
      if (error.maTrangThai === 401) xoaPhien()
      throw error
    }
  }

  async function capNhatHoSo(duLieu) {
    const res = await goiApi('/khach-hang/ho-so', { method: 'PUT', body: JSON.stringify(duLieu) })
    if (res?.duLieu?.token) luuToken(res.duLieu.token)
    taiKhoan.value = res?.duLieu?.taiKhoan || null
    return taiKhoan.value
  }

  async function dangXuat() {
    try {
      if (token.value) await goiApi('/khach-hang/dang-xuat', { method: 'POST' })
    } catch {
      // Đăng xuất trên thiết bị ngay cả khi máy chủ tạm mất kết nối.
    } finally {
      xoaPhien()
    }
  }

  function xoaPhien() {
    luuToken('')
    taiKhoan.value = null
  }

  return { token, taiKhoan, xoaPhien, dangTai, daDangNhap, dangKy, dangNhap, nhanPhien, taiHoSo, capNhatHoSo, dangXuat }
})
