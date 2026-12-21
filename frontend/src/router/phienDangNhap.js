export function dichDenNoiBo(redirect, duongDan) {
  if (typeof redirect !== 'string' || !['/admin', '/nv'].includes(duongDan)) return duongDan
  const [path, query = ''] = redirect.split('?')
  const choPhep = duongDan === '/admin' ? ['/admin', '/admin/don-hang', '/quan-tri/don-hang'] : ['/nv', '/nv/don-hang']
  if (!choPhep.includes(path)) return duongDan
  const tab = new URLSearchParams(query).get('tab')
  return { path: duongDan, query: tab && /^[a-z0-9-]{1,40}$/.test(tab) ? { tab } : {} }
}

export function dichDenKhach(redirect) {
  return ['/thanh-toan', '/gio-hang', '/don-hang-cua-toi', '/tai-khoan'].includes(redirect)
    ? redirect : '/tai-khoan'
}

export async function quyetDinhTrangDangNhap(to, nv, khach) {
  const canNoiBo = Boolean(to.meta.noiBo || to.meta.chiCanDangNhap)
  if (canNoiBo || to.meta.dangNhapNoiBo) {
    const dangNhapNoiBo = { name: 'dang-nhap-noi-bo', query: { redirect: to.fullPath } }
    try {
      if (nv.token && !nv.daDangNhap) await nv.layThongTinHienTai()
    } catch {
      if (canNoiBo) return dangNhapNoiBo
    }
    if (nv.nguoiDung?.doiMatKhauLanDau) return to.meta.chiCanDangNhap || '/doi-mat-khau'
    if (canNoiBo) {
      if (!nv.duongDanNoiBo) return dangNhapNoiBo
      return to.meta.noiBo === nv.duongDanNoiBo || nv.duongDanNoiBo
    }
    return nv.duongDanNoiBo ? dichDenNoiBo(to.query.redirect, nv.duongDanNoiBo) : true
  }

  const dangNhapKhach = { name: 'dang-nhap', query: { redirect: to.path } }
  try {
    if (khach.token && !khach.daDangNhap) await khach.taiHoSo()
  } catch {
    if (to.meta.canKhachDangNhap) return dangNhapKhach
  }
  if (to.meta.canKhachDangNhap && !khach.daDangNhap) return dangNhapKhach
  if (to.name === 'dang-nhap' && khach.daDangNhap) return dichDenKhach(to.query.redirect)
  return true
}
