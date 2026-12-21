import { afterEach, describe, expect, it, vi } from 'vitest'
import BaoCaoThongKeTab from '../src/components/admin/BaoCaoThongKeTab.vue'
import { goiApi } from '../src/services/apiClient'

vi.mock('vue', async (importOriginal) => ({
  ...await importOriginal(),
  onMounted: vi.fn(),
  onBeforeUnmount: vi.fn(),
  useSSRContext: () => ({ modules: new Set() }),
}))

vi.mock('../src/services/apiClient', () => ({
  goiApi: vi.fn(),
  dinhDangTienVnd: vi.fn(),
}))

afterEach(() => {
  vi.useRealTimers()
  vi.clearAllMocks()
})

describe('Báo cáo theo lịch Việt Nam', () => {
  it.each([
    ['2026-12-20T16:59:59.999Z', '14/12/2026', '20/12/2026'],
    ['2026-12-20T17:00:00.000Z', '15/12/2026', '21/12/2026'],
  ])('để máy chủ xác định trọn kỳ 7 ngày tại %s', async (now, tuNgay, denNgay) => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date(now))
    goiApi.mockResolvedValue({ duLieu: { tuNgay, denNgay } })
    const tab = BaoCaoThongKeTab.setup({}, { expose() {} })

    const ky = tab.cacKy.find(item => item.ten === '7 ngày qua')
    expect(ky.ma).toBe('tuan-nay')
    await tab.taiBaoCao(ky.ma)

    expect(goiApi).toHaveBeenCalledWith('/quan-tri/thong-ke?ky=tuan-nay', {
      signal: expect.any(AbortSignal),
    })
    expect(tab.duLieuBaoCao.value).toEqual({ tuNgay, denNgay })
    expect(tab.kyDuocChon.value).toBe('tuan-nay')
  })

  it('hiển thị giờ đơn hàng ở hai phía mốc nửa đêm theo Việt Nam', () => {
    const tab = BaoCaoThongKeTab.setup({}, { expose() {} })
    const truocNuaDem = tab.dinhDangGioPhut('2026-12-20T16:59:59Z')
    const dungNuaDem = tab.dinhDangGioPhut('2026-12-20T17:00:00Z')

    expect(truocNuaDem).toContain('20/12')
    expect(truocNuaDem).toContain('23:59')
    expect(dungNuaDem).toContain('21/12')
    expect(dungNuaDem).toContain('00:00')
    expect(tab.dinhDangNgayNgan('21/12/2026')).toBe('21/12')
  })
})
