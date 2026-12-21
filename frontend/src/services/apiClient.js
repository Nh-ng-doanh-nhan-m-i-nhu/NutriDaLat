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
  const dangNhap = ['/xac-thuc/dang-nhap-chung', '/xac-thuc/dang-nhap', '/khach-hang/dang-nhap'].includes(duongDanApi)
  const token = !dangNhap && typeof window !== 'undefined'
    ? (laLuongKhach
        ? window.sessionStorage.getItem('nutridalat_customer_token')
        : window.localStorage.getItem('nutridalat_token'))
    : null
  const headers = {
    Accept: 'application/json',
    ...(tuyChon.body ? { 'Content-Type': 'application/json' } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(tuyChon.headers || {}),
  }

  const phanHoi = await fetch(url, {
    ...tuyChon,
    headers,
    credentials: 'include',
  })

  const loaiNoiDung = phanHoi.headers.get('content-type') || ''
  const duLieu = loaiNoiDung.includes('application/json')
    ? await phanHoi.json()
    : null

  if (!phanHoi.ok) {
    if (phanHoi.status === 401 && token && !duongDanApi.endsWith('/dang-xuat')
        && !duongDanApi.endsWith('/doi-mat-khau') && !duongDanApi.startsWith('/cong-khai/')) {
      window.dispatchEvent(new CustomEvent('nutri:het-phien', { detail: { laLuongKhach, token } }))
    }
    const thongDiep =
      duLieu?.thongDiep || 'Không thể kết nối tới máy chủ. Vui lòng thử lại sau.'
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
