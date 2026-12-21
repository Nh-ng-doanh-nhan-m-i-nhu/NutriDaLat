<script setup>
import { onBeforeUnmount, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'

const props = defineProps({
  token: { type: String, default: '' },
  maDonCuaToi: { type: String, default: '' },
  trongCheckout: Boolean,
})
const emit = defineEmits(['tai-lai-bill'])
const donHang = ref(null)
const vietQr = ref(null)
const loi = ref('')
const baoSaoChep = ref('')
const dangTai = ref(false)
let yeuCauHienTai
let henKiemTra
const chuKyKiemTraMs = 10_000
const soLanKiemTraToiDa = 24

function lenLichKiemTra(duongDanBill, signal, conLai = soLanKiemTraToiDa) {
  if (signal.aborted || conLai <= 0) return
  henKiemTra = setTimeout(async () => {
    if (signal.aborted) return
    if (document.visibilityState !== 'hidden') {
      try {
        const res = await goiApi(duongDanBill, { signal })
        if (signal.aborted) return
        if (res?.duLieu && !choThanhToan(res.duLieu)) {
          donHang.value = res.duLieu
          vietQr.value = null
          emit('tai-lai-bill')
          return
        }
      } catch {
        // Preserve the last valid result if the connection briefly fails.
      }
    }
    lenLichKiemTra(duongDanBill, signal, conLai - 1)
  }, chuKyKiemTraMs)
}

function choThanhToan(don) {
  return don?.phuongThucThanhToan === 'VIETQR'
    && don.trangThai === 'CHO_XAC_NHAN'
    && don.trangThaiThanhToan === 'CHO_THANH_TOAN'
}

async function taiThanhToan(kiemTraLai = false) {
  clearTimeout(henKiemTra)
  yeuCauHienTai?.abort()
  const controller = new AbortController()
  yeuCauHienTai = controller
  const { signal } = controller
  const billToken = props.token
  donHang.value = null
  vietQr.value = null
  loi.value = ''
  baoSaoChep.value = ''
  dangTai.value = false

  if (!billToken && !props.maDonCuaToi) {
    loi.value = 'Không tìm thấy quyền xem mã thanh toán. Bạn có thể kiểm tra trạng thái bằng số điện thoại đặt hàng.'
    return
  }

  const billCuaToi = props.maDonCuaToi ? `/khach-hang/don-hang/bill/${encodeURIComponent(props.maDonCuaToi)}` : ''
  const duongDanBill = billCuaToi || `/cong-khai/don-hang/tra-cuu?token=${encodeURIComponent(billToken)}`
  dangTai.value = true

  try {
    const bill = await goiApi(duongDanBill, { signal })
    if (signal.aborted) return
    donHang.value = bill.duLieu
    if (!choThanhToan(donHang.value)) {
      if (kiemTraLai) emit('tai-lai-bill')
      return
    }

    const ma = billCuaToi
      ? await goiApi(`${billCuaToi}/vietqr`, { signal })
      : await goiApi('/cong-khai/thanh-toan/vietqr/ma-qr', {
      method: 'POST',
      body: JSON.stringify({ token: billToken }),
      signal,
    })
    if (!signal.aborted) {
      vietQr.value = ma.duLieu
      if (vietQr.value && !vietQr.value.moPhong) lenLichKiemTra(duongDanBill, signal)
    }
  } catch (err) {
    if (!signal.aborted) {
      loi.value = err.maTrangThai === 409
        ? 'Trạng thái đơn vừa thay đổi. Tải lại để xem kết quả mới nhất.'
        : 'Chưa tải được thông tin thanh toán. Nếu đã chuyển tiền, vui lòng không chuyển lại.'
    }
  } finally {
    if (!signal.aborted) dangTai.value = false
  }
}

async function saoChepNoiDung() {
  try {
    await navigator.clipboard.writeText(vietQr.value.noiDungChuyenKhoan)
    baoSaoChep.value = 'Đã sao chép nội dung chuyển khoản.'
  } catch {
    baoSaoChep.value = 'Bạn có thể chọn và sao chép nội dung đã hiển thị.'
  }
}
watch([() => props.token, () => props.maDonCuaToi], () => taiThanhToan(), { immediate: true })
onBeforeUnmount(() => {
  clearTimeout(henKiemTra)
  yeuCauHienTai?.abort()
})
</script>

<template>
  <div v-if="donHang" class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
    <p class="mb-0 text-muted">Mã đơn <strong class="text-dark">{{ donHang.maDonHang }}</strong></p>
    <span v-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" :class="donHang.vietQrThuNghiem ? 'badge text-bg-warning' : 'badge text-bg-success'">{{ donHang.vietQrThuNghiem ? "Thanh toán thử đã cập nhật" : "Đã thanh toán" }}</span>
    <span v-else-if="choThanhToan(donHang)" class="badge text-bg-warning">Chờ thanh toán</span>
  </div>

  <p v-if="dangTai" class="mb-0 text-muted" role="status">Đang tải thông tin thanh toán…</p>
  <p v-else-if="loi" class="alert alert-warning mb-0" role="alert">{{ loi }}</p>

  <template v-else-if="vietQr">
    <p v-if="vietQr.moPhong" class="alert alert-info small">
      Mã QR này chỉ dùng thử. Vui lòng không chuyển tiền.
    </p>
    <p v-else class="mb-3">Quét mã bằng ứng dụng ngân hàng. Nếu đã chuyển khoản, vui lòng không chuyển lại và bấm Kiểm tra trạng thái.</p>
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
        <dt>{{ vietQr.moPhong ? "Mã tham chiếu đơn thử" : "Nội dung chuyển khoản" }}</dt><dd class="mb-0 fw-semibold">{{ vietQr.noiDungChuyenKhoan }}</dd>
        <dd class="mb-0 mt-2"><button type="button" class="btn btn-outline-success btn-sm" @click="saoChepNoiDung">Sao chép nội dung</button></dd>
        <dd v-if="baoSaoChep" class="small mt-2 mb-0" role="status">{{ baoSaoChep }}</dd>
      </dl>
    </div>
  </template>

  <p v-else-if="donHang?.trangThaiThanhToan === 'DA_THANH_TOAN'" class="mb-0">{{ donHang.vietQrThuNghiem ? 'Thanh toán thử đã được cập nhật. Không có giao dịch thật.' : 'Cửa hàng đã ghi nhận thanh toán.' }}</p>
  <p v-else class="mb-0 text-muted">Bạn có thể xem trạng thái hiện tại trong chi tiết đơn hàng.</p>

  <div class="d-flex flex-wrap gap-2 mt-4">
    <button v-if="(token || maDonCuaToi) && (loi || choThanhToan(donHang))" type="button" class="btn btn-outline-success"
      :disabled="dangTai" @click="taiThanhToan(true)">Kiểm tra trạng thái</button>
    <RouterLink v-if="donHang && token && !trongCheckout" class="btn btn-outline-secondary"
      :to="{ name: 'tra-cuu-don-hang', query: { token, datThanhCong: trongCheckout ? 'true' : undefined } }">
      Xem đơn hàng
    </RouterLink>
    <RouterLink v-else-if="!dangTai && !trongCheckout" class="btn btn-outline-secondary"
      :to="{ name: 'tra-cuu-don-hang' }">Tra cứu đơn hàng</RouterLink>
  </div>
</template>
