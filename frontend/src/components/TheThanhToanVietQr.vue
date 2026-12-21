<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'
import { theoDoiTrangThaiVietQr } from '@/services/theoDoiTrangThaiVietQr'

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
const dangKiemTra = ref(false)
const loiKiemTra = ref('')
let yeuCauHienTai
let yeuCauTrangThai
let dungTheoDoi

function choThanhToan(don) {
  return don?.phuongThucThanhToan === 'VIETQR'
    && don.trangThai === 'CHO_XAC_NHAN'
    && don.trangThaiThanhToan === 'CHO_THANH_TOAN'
}

function duongDanDocBill() {
  if (props.maDonCuaToi) return `/khach-hang/don-hang/bill/${encodeURIComponent(props.maDonCuaToi)}`
  return `/cong-khai/don-hang/tra-cuu?token=${encodeURIComponent(props.token)}`
}

async function taiThanhToan() {
  yeuCauHienTai?.abort()
  yeuCauTrangThai?.abort()
  dangKiemTra.value = false
  loiKiemTra.value = ''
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
  const duongDanBill = duongDanDocBill()
  dangTai.value = true

  try {
    const bill = await goiApi(duongDanBill, { signal })
    if (signal.aborted) return
    donHang.value = bill.duLieu
    if (!choThanhToan(donHang.value)) return

    const ma = billCuaToi
      ? await goiApi(`${billCuaToi}/vietqr`, { signal })
      : await goiApi('/cong-khai/thanh-toan/vietqr/ma-qr', {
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

async function kiemTraTrangThai(thuCong = false) {
  if (dangTai.value || dangKiemTra.value) return
  if (!choThanhToan(donHang.value) || !vietQr.value) {
    if (thuCong) await taiThanhToan()
    return
  }

  const controller = new AbortController()
  yeuCauTrangThai = controller
  const { signal } = controller
  dangKiemTra.value = true

  try {
    // Read the server's bill; never treat scanning the QR as proof of payment.
    const { duLieu } = await goiApi(duongDanDocBill(), { signal })
    if (signal.aborted || !duLieu) return
    donHang.value = duLieu
    loiKiemTra.value = ''
    if (!choThanhToan(duLieu)) {
      vietQr.value = null
      emit('tai-lai-bill')
    }
  } catch (err) {
    if (!signal.aborted && thuCong) loiKiemTra.value = err.message || 'Chưa thể kiểm tra lại trạng thái.'
  } finally {
    if (!signal.aborted) dangKiemTra.value = false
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
onMounted(() => {
  dungTheoDoi = theoDoiTrangThaiVietQr({
    taiTrangThai: kiemTraTrangThai,
    canTai: () => !!vietQr.value && choThanhToan(donHang.value) && !dangTai.value && !dangKiemTra.value,
    taiLieu: document,
    cuaSo: window,
  })
})
onBeforeUnmount(() => {
  dungTheoDoi?.()
  yeuCauHienTai?.abort()
  yeuCauTrangThai?.abort()
})
</script>

<template>
  <div v-if="donHang" class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
    <p class="mb-0 text-muted">Mã đơn <strong class="text-dark">{{ donHang.maDonHang }}</strong></p>
    <span v-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" class="badge text-bg-success">{{ donHang.vietQrThuNghiem ? "Đã đối soát thử" : "Đã thanh toán" }}</span>
    <span v-else-if="choThanhToan(donHang)" class="badge text-bg-warning">Chờ thanh toán</span>
  </div>

  <p v-if="dangTai" class="mb-0 text-muted" role="status">Đang tải thông tin thanh toán…</p>
  <p v-else-if="loi" class="alert alert-warning mb-0" role="alert">{{ loi }}</p>

  <template v-else-if="vietQr">
    <p v-if="vietQr.moPhong" class="alert alert-info small">
      Mã QR chỉ dùng thử. Vui lòng không chuyển tiền. Quản trị viên có thể đối soát bằng số tiền hiển thị và mã giao dịch thử.
    </p>
    <p v-else class="mb-3">Quét mã bằng ứng dụng ngân hàng. Sau khi chuyển khoản, bạn có thể quay lại trang này. Trạng thái chỉ đổi sau khi cửa hàng đối soát.</p>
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

  <p v-else-if="donHang?.trangThaiThanhToan === 'DA_THANH_TOAN'" class="mb-0">{{ donHang.vietQrThuNghiem ? 'Cửa hàng đã hoàn tất đối soát thử.' : 'Cửa hàng đã ghi nhận thanh toán.' }}</p>
  <p v-else class="mb-0 text-muted">Bạn có thể xem trạng thái hiện tại trong chi tiết đơn hàng.</p>

  <p v-if="loiKiemTra" class="text-danger small mt-3 mb-0" role="status">{{ loiKiemTra }}</p>
  <div class="d-flex flex-wrap gap-2 mt-4">
    <button v-if="(token || maDonCuaToi) && (loi || choThanhToan(donHang))" type="button" class="btn btn-outline-success"
      :disabled="dangTai || dangKiemTra" @click="kiemTraTrangThai(true)">{{ dangKiemTra ? 'Đang kiểm tra…' : 'Kiểm tra trạng thái' }}</button>
    <RouterLink v-if="donHang && token && !trongCheckout" class="btn btn-outline-secondary"
      :to="{ name: 'tra-cuu-don-hang', query: { token, datThanhCong: trongCheckout ? 'true' : undefined } }">
      Xem đơn hàng
    </RouterLink>
    <RouterLink v-else-if="!dangTai && !trongCheckout" class="btn btn-outline-secondary"
      :to="{ name: 'tra-cuu-don-hang' }">Tra cứu đơn hàng</RouterLink>
  </div>
</template>
