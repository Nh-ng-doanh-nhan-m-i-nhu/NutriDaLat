<script setup>
import { onBeforeUnmount, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'

const props = defineProps({
  token: { type: String, default: '' },
  trongCheckout: Boolean,
})
const donHang = ref(null)
const vietQr = ref(null)
const loi = ref('')
const dangTai = ref(false)
let yeuCauHienTai

function choThanhToan(don) {
  return don?.phuongThucThanhToan === 'VIETQR'
    && don.trangThai === 'CHO_XAC_NHAN'
    && don.trangThaiThanhToan === 'CHO_THANH_TOAN'
}

async function taiThanhToan() {
  yeuCauHienTai?.abort()
  const controller = new AbortController()
  yeuCauHienTai = controller
  const { signal } = controller
  const billToken = props.token
  donHang.value = null
  vietQr.value = null
  loi.value = ''
  dangTai.value = false

  if (!billToken) {
    loi.value = 'Không tìm thấy quyền xem mã thanh toán. Bạn có thể kiểm tra trạng thái bằng số điện thoại đặt hàng.'
    return
  }

  const duongDanBill = `/cong-khai/don-hang/tra-cuu?token=${encodeURIComponent(billToken)}`
  dangTai.value = true

  try {
    const bill = await goiApi(duongDanBill, { signal })
    if (signal.aborted) return
    donHang.value = bill.duLieu
    if (!choThanhToan(donHang.value)) return

    const ma = await goiApi('/cong-khai/thanh-toan/vietqr/ma-qr', {
      method: 'POST',
      body: JSON.stringify({ token: billToken }),
      signal,
    })
    if (!signal.aborted) vietQr.value = ma.duLieu
  } catch (err) {
    if (!signal.aborted) {
      loi.value = err.maTrangThai === 409
        ? 'Trạng thái đơn vừa thay đổi. Tải lại để xem kết quả mới nhất.'
        : err.message || 'Chưa thể tải thông tin thanh toán.'
    }
  } finally {
    if (!signal.aborted) dangTai.value = false
  }
}

watch(() => props.token, taiThanhToan, { immediate: true })
onBeforeUnmount(() => yeuCauHienTai?.abort())
</script>

<template>
  <div v-if="donHang" class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
    <p class="mb-0 text-muted">Mã đơn <strong class="text-dark">{{ donHang.maDonHang }}</strong></p>
    <span v-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" class="badge text-bg-success">Đã thanh toán</span>
    <span v-else-if="choThanhToan(donHang)" class="badge text-bg-warning">Chờ thanh toán</span>
  </div>

  <p v-if="dangTai" class="mb-0 text-muted" role="status">Đang tải thông tin thanh toán…</p>
  <p v-else-if="loi" class="alert alert-warning mb-0" role="alert">{{ loi }}</p>

  <template v-else-if="vietQr">
    <p v-if="vietQr.moPhong" class="alert alert-info small">
      Đây là mã QR thử nghiệm. Quản trị viên có thể dùng số tiền bên dưới để xác nhận đơn demo.
    </p>
    <p v-else class="mb-3">Quét mã bằng ứng dụng ngân hàng. Đơn sẽ được xác nhận sau khi cửa hàng nhận tiền.</p>
    <div class="d-flex flex-wrap align-items-center justify-content-center gap-4">
      <img :src="vietQr.anhQr" width="240" height="240" class="img-fluid border rounded-3"
        :alt="vietQr.moPhong ? 'Mã QR thử nghiệm' : 'Mã VietQR thanh toán đơn hàng'" />
      <dl class="mb-0 small">
        <dt>Cửa hàng</dt><dd>{{ vietQr.thuongHieu }}</dd>
        <template v-if="!vietQr.moPhong">
          <dt>Ngân hàng</dt><dd>{{ vietQr.nganHang }}</dd>
          <dt>Chủ tài khoản</dt><dd>{{ vietQr.tenChuTaiKhoan }}</dd>
          <dt>Số tài khoản</dt><dd>{{ vietQr.soTaiKhoan }}</dd>
        </template>
        <dt>Số tiền</dt><dd class="fs-5 fw-bold text-success">{{ dinhDangTienVnd(vietQr.soTien) }}</dd>
        <dt>Nội dung chuyển khoản</dt><dd class="mb-0 fw-semibold">{{ vietQr.noiDungChuyenKhoan }}</dd>
      </dl>
    </div>
  </template>

  <p v-else-if="donHang?.trangThaiThanhToan === 'DA_THANH_TOAN'" class="mb-0">Cửa hàng đã ghi nhận thanh toán.</p>
  <p v-else class="mb-0 text-muted">Bạn có thể xem trạng thái hiện tại trong chi tiết đơn hàng.</p>

  <div v-if="trongCheckout && vietQr" class="mt-4">
    <p class="small text-muted mb-2">
      {{ vietQr.moPhong ? 'Bấm Thanh toán để xem Bill của đơn thử.' : 'Sau khi chuyển khoản, bấm Thanh toán để mở Bill.' }}
    </p>
    <RouterLink class="btn btn-success w-100 fw-bold py-2"
      :to="{ name: 'tra-cuu-don-hang', query: { token, datThanhCong: 'true' } }">
      Thanh toán
    </RouterLink>
  </div>
  <div v-else class="d-flex flex-wrap gap-2 mt-4">
    <button v-if="token && (loi || choThanhToan(donHang))" type="button" class="btn btn-outline-success"
      :disabled="dangTai" @click="taiThanhToan">Kiểm tra trạng thái</button>
    <RouterLink v-if="donHang && token" class="btn btn-outline-secondary"
      :to="{ name: 'tra-cuu-don-hang', query: { token, datThanhCong: trongCheckout ? 'true' : undefined } }">
      Xem đơn hàng
    </RouterLink>
    <RouterLink v-else-if="!dangTai" class="btn btn-outline-secondary"
      :to="{ name: 'tra-cuu-don-hang' }">Tra cứu đơn hàng</RouterLink>
  </div>
</template>
