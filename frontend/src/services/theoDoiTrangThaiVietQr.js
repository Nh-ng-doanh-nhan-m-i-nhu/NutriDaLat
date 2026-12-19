// Only refresh an open bill while the tab is visible. Stop when the card unmounts.
export function theoDoiTrangThaiVietQr({ taiTrangThai, canTai, taiLieu, cuaSo, chuKyMs = 15000 }) {
  let lanGanNhat = -Infinity
  function kiemTra() {
    if (taiLieu.visibilityState !== 'visible' || !canTai()) return
    const bayGio = Date.now()
    if (bayGio - lanGanNhat < 2000) return
    lanGanNhat = bayGio
    taiTrangThai()
  }

  taiLieu.addEventListener('visibilitychange', kiemTra)
  cuaSo.addEventListener('focus', kiemTra)
  const timer = cuaSo.setInterval(kiemTra, chuKyMs)
  return () => {
    cuaSo.clearInterval(timer)
    taiLieu.removeEventListener('visibilitychange', kiemTra)
    cuaSo.removeEventListener('focus', kiemTra)
  }
}
