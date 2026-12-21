const API_BASE_URL =
  (import.meta.env?.VITE_API_BASE_URL || '/api/v1').replace(/\/+$/, '')

export class LoiApi extends Error {
  constructor(thongDiep, maTrangThai, maLoi = 'LOI_HE_THONG', chiTiet = null) {
    super(thongDiep)
    this.name = 'LoiApi'
    this.maTrangThai = maTrangThai
    this.maLoi = maLoi
    this.chiTiet = chiTiet
  }
}

export async function goiApi(duongDan, tuyChon = {}) {
  const url = `${API_BASE_URL}${duongDan.startsWith('/') ? duongDan : `/${duongDan}`}`
  const duongDanApi = duongDan.startsWith('/') ? duongDan : `/${duongDan}`
  const laLuongKhach = duongDanApi.startsWith('/khach-hang') || duongDanApi.startsWith('/cong-khai')
  const dangNhap = duongDanApi === '/xac-thuc/dang-nhap-chung'
  const token = !dangNhap && typeof window !== 'undefined'
    ? (laLuongKhach
        ? window.sessionStorage.getItem('nutridalat_customer_token')
        : window.localStorage.getItem('nutridalat_token'))
    : null
  const laFormData = typeof FormData !== 'undefined' && tuyChon.body instanceof FormData
  const headers = {
    Accept: 'application/json',
    ...(tuyChon.body && !laFormData ? { 'Content-Type': 'application/json' } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(tuyChon.headers || {}),
  }

  const phanHoi = await fetch(url, {
    ...tuyChon,
    headers,
    credentials: 'include',
  })

  const loaiNoiDung = phanHoi.headers.get('content-type') || ''
  let duLieu = null
  let vanBanLoi = ''
  if (loaiNoiDung.includes('json')) {
    duLieu = await phanHoi.json().catch(() => null)
  } else if (!phanHoi.ok) {
    vanBanLoi = (await phanHoi.text().catch(() => '')).trim()
  }

  if (!phanHoi.ok) {
    if (phanHoi.status === 401 && token && !duongDanApi.endsWith('/dang-xuat')
        && !duongDanApi.endsWith('/doi-mat-khau') && !duongDanApi.startsWith('/cong-khai/')) {
      window.dispatchEvent(new CustomEvent('nutri:het-phien', { detail: { laLuongKhach, token } }))
    }
    const chiTietServer = duLieu?.thongDiep || duLieu?.detail || duLieu?.message
      || (vanBanLoi && !vanBanLoi.startsWith('<') ? vanBanLoi.slice(0, 200) : '')
    const thongDiep =
      chiTietServer || `Yêu cầu thất bại (HTTP ${phanHoi.status}). Vui lòng kiểm tra kết nối máy chủ hoặc thử lại sau.`
    throw new LoiApi(thongDiep, phanHoi.status, duLieu?.maLoi, duLieu?.chiTiet)
  }

  return duLieu
}

export function dinhDangTienVnd(soTien) {
  const giaTri = Number(soTien)
  if (!Number.isFinite(giaTri) || giaTri < 0) {
    return '0 ₫'
  }
  return `${Math.round(giaTri).toLocaleString('vi-VN')} ₫`
}
