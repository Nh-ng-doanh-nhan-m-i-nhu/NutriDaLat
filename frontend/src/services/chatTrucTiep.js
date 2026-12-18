// Fetch giữ Bearer token trong header của kết nối nhân viên.
export function theoDoiHopThuChat(layToken, capNhat) {
  const controller = new AbortController()
  const { signal } = controller
  let hen
  async function ketNoi() {
    const token = layToken()
    if (signal.aborted || !token) return
    try {
      const base = (import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/+$/, '')
      const res = await fetch(base + '/quan-tri/chat/truc-tiep', {
        signal, credentials: 'include',
        headers: { Accept: 'text/event-stream', Authorization: 'Bearer ' + token },
      })
      if (res.status === 401 || res.status === 403) return
      if (!res.ok || !res.headers.get('content-type')?.includes('text/event-stream')) {
        throw new Error('Chưa kết nối được hộp thư.')
      }
      const reader = res.body.pipeThrough(new TextDecoderStream()).getReader()
      let boDem = ''
      for (;;) {
        const ketQua = await reader.read()
        if (ketQua.done) break
        boDem += ketQua.value
        const cacSuKien = boDem.split(/\r?\n\r?\n/)
        boDem = cacSuKien.pop()
        if (cacSuKien.some(s => /^event:\s*(san-sang|co-tin-moi)\s*$/m.test(s))) capNhat()
      }
    } catch {
      // Phiên kết nối có thời hạn. Lần kết nối sau đồng bộ từ lịch sử đã lưu.
    }
    if (!signal.aborted) hen = setTimeout(ketNoi, 1800)
  }
  ketNoi()
  return () => {
    clearTimeout(hen)
    controller.abort()
  }
}

export function docMocChat(khoa) {
  try { return JSON.parse(localStorage.getItem(khoa)) || {} } catch { return {} }
}
export function luuMocChat(khoa, duLieu) {
  try { localStorage.setItem(khoa, JSON.stringify(duLieu)) } catch { /* dùng trạng thái trong bộ nhớ */ }
}
