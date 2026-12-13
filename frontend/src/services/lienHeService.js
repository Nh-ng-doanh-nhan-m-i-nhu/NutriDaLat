import { goiApi } from '@/services/apiClient'

/**
 * Service API cho phân hệ Quản trị Liên hệ khách hàng (FR-041)
 */

export async function layDanhSachLienHe({
  trangThai = '',
  tuKhoa = '',
  trang = 0,
  kichThuoc = 20,
} = {}) {
  const params = new URLSearchParams()
  if (trangThai && trangThai.trim()) {
    params.append('trangThai', trangThai.trim())
  }
  if (tuKhoa && tuKhoa.trim()) {
    params.append('tuKhoa', tuKhoa.trim())
  }
  params.append('trang', String(trang))
  params.append('kichThuoc', String(kichThuoc))

  const queryString = params.toString()
  const duongDan = `/quan-tri/lien-he${queryString ? `?${queryString}` : ''}`
  return await goiApi(duongDan, { method: 'GET' })
}

export async function layChiTietLienHe(id) {
  return await goiApi(`/quan-tri/lien-he/${id}`, { method: 'GET' })
}

export async function capNhatXuLyLienHe(id, { trangThai, ghiChuXuLy, assignedTo }) {
  const body = {
    trangThai,
    ghiChuXuLy: ghiChuXuLy ? ghiChuXuLy.trim() : null,
    ...(assignedTo !== undefined ? { assignedTo } : {}),
  }

  return await goiApi(`/quan-tri/lien-he/${id}`, {
    method: 'PUT',
    body: JSON.stringify(body),
  })
}

export async function layDanhSachNhanSu() {
  try {
    const res = await goiApi('/quan-tri/tai-khoan', { method: 'GET' })
    return res?.duLieu ?? []
  } catch {
    return []
  }
}
