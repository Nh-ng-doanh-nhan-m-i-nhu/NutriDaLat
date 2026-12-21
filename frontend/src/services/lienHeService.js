import { goiApi } from '@/services/apiClient'

/**
 * Service API và quy tắc trạng thái cho phân hệ Quản trị Liên hệ khách hàng (FR-041)
 */

export const THU_TU_TRANG_THAI_LIEN_HE = {
  CHO_XU_LY: 0,
  DANG_XU_LY: 1,
  DA_XU_LY: 2,
}

export function laLienHeDaKhoa(lienHe) {
  return lienHe?.trangThai === 'DA_XU_LY'
}

export function choPhepChonTrangThaiLienHe(trangThaiHienTai, trangThaiMucTieu) {
  if (!trangThaiHienTai || !(trangThaiHienTai in THU_TU_TRANG_THAI_LIEN_HE)) {
    return trangThaiMucTieu in THU_TU_TRANG_THAI_LIEN_HE
  }
  if (!(trangThaiMucTieu in THU_TU_TRANG_THAI_LIEN_HE)) {
    return false
  }
  if (trangThaiHienTai === 'DA_XU_LY') {
    return trangThaiMucTieu === 'DA_XU_LY'
  }
  return THU_TU_TRANG_THAI_LIEN_HE[trangThaiMucTieu] >= THU_TU_TRANG_THAI_LIEN_HE[trangThaiHienTai]
}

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

const VAI_TRO_NOI_BO_HOP_LE = new Set([
  'ADMIN',
  'NHAN_VIEN_BAN_HANG',
  'NHAN_VIEN_KHO',
  'NHAN_VIEN_GIAO_HANG',
  'QUAN_LY_KHO',
])

function laTaiKhoanNoiBoHopLe(taiKhoan) {
  if (!taiKhoan || taiKhoan.id == null || taiKhoan.dangHoatDong === false) {
    return false
  }
  const vaiTros = Array.isArray(taiKhoan.vaiTros) ? taiKhoan.vaiTros : []
  if (vaiTros.length === 0) {
    return true
  }
  const maVaiTros = vaiTros
    .map((vt) => (typeof vt === 'string' ? vt : vt?.ma || ''))
    .map((ma) => ma.trim().toUpperCase())
    .filter(Boolean)
  if (maVaiTros.length === 0) {
    return true
  }
  if (maVaiTros.some((ma) => ma === 'KHACH_HANG' || ma === 'ROLE_KHACH_HANG')) {
    return false
  }
  return maVaiTros.some((ma) => VAI_TRO_NOI_BO_HOP_LE.has(ma))
}

export function chuanHoaDanhSachNhanSu(duLieu) {
  const mangGoc = Array.isArray(duLieu)
    ? duLieu
    : Array.isArray(duLieu?.content)
      ? duLieu.content
      : Array.isArray(duLieu?.danhSach)
        ? duLieu.danhSach
        : []

  return mangGoc
    .filter(laTaiKhoanNoiBoHopLe)
    .map((ns) => {
      const hoTen = String(ns.hoTen || ns.tenHienThi || ns.fullName || ns.ten || '').trim()
      const tenDangNhap = String(ns.tenDangNhap || ns.username || ns.email || '').trim()
      const nhanHienThi = hoTen && tenDangNhap
        ? `${hoTen} (${tenDangNhap})`
        : (hoTen || tenDangNhap || `Nhân viên #${ns.id}`)
      return {
        ...ns,
        hoTen,
        tenDangNhap,
        nhanHienThi,
      }
    })
    .filter((ns) => ns.hoTen || ns.tenDangNhap)
}

export async function layDanhSachNhanSu() {
  try {
    const res = await goiApi('/quan-tri/tai-khoan?trangThai=ACTIVE&kichThuoc=50', { method: 'GET' })
    return chuanHoaDanhSachNhanSu(res?.duLieu)
  } catch {
    return []
  }
}
