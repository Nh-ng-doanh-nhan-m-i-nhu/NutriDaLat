import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { theoDoiTrangThaiVietQr } from '../src/services/theoDoiTrangThaiVietQr'

describe('Theo dõi trạng thái VietQR', () => {
  let doc, win, taiTrangThai, canTai, dung

  beforeEach(() => {
    vi.useFakeTimers()
    doc = Object.assign(new EventTarget(), { visibilityState: 'visible' })
    win = Object.assign(new EventTarget(), { setInterval, clearInterval })
    taiTrangThai = vi.fn()
    canTai = vi.fn(() => true)
    dung = theoDoiTrangThaiVietQr({ taiTrangThai, canTai, taiLieu: doc, cuaSo: win })
  })

  afterEach(() => {
    dung()
    vi.useRealTimers()
  })

  it('làm mới trạng thái khi đang chờ và trang đang mở', () => {
    vi.advanceTimersByTime(15000)
    expect(taiTrangThai).toHaveBeenCalledTimes(1)
    canTai.mockReturnValue(false)
    vi.advanceTimersByTime(30000)
    expect(taiTrangThai).toHaveBeenCalledTimes(1)
  })

  it('không gửi yêu cầu khi tab ẩn; khi quay lại chỉ kiểm tra một lần', () => {
    doc.visibilityState = 'hidden'
    vi.advanceTimersByTime(45000)
    expect(taiTrangThai).not.toHaveBeenCalled()
    doc.visibilityState = 'visible'
    doc.dispatchEvent(new Event('visibilitychange'))
    win.dispatchEvent(new Event('focus'))
    expect(taiTrangThai).toHaveBeenCalledTimes(1)
  })

  it('ngừng kiểm tra khi rời trang', () => {
    dung()
    win.dispatchEvent(new Event('focus'))
    doc.dispatchEvent(new Event('visibilitychange'))
    vi.advanceTimersByTime(30000)
    expect(taiTrangThai).not.toHaveBeenCalled()
  })
})
