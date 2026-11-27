<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import {
  CheckCircle2,
  Clock,
  Package,
  Truck,
  AlertCircle,
  Copy,
  Check,
  Share2,
  Phone,
  MapPin,
  Star,
  Search,
  ExternalLink,
  Printer,
  XCircle,
  CreditCard,
  ShieldCheck,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'

const route = useRoute()
const router = useRouter()

const tokenTraCuu = ref(route.query.token || '')
const maDonHangQuery = ref(route.query.maDonHang || '')
const laDatThanhCong = ref(route.query.datThanhCong === 'true' && !route.query.thanhToan)
const quayVeTuVnpay = route.query.thanhToan === 'vnpay'

if (quayVeTuVnpay && !tokenTraCuu.value) {
  try {
    const billDaLuu = JSON.parse(sessionStorage.getItem('nutridalat.vnpay.bill') || 'null')
    if (billDaLuu?.maDonHang === maDonHangQuery.value) tokenTraCuu.value = billDaLuu.billToken
  } catch {
    // Khách có thể tra cứu theo số điện thoại khi trình duyệt không lưu Bill.
  }
}

const donHang = ref(null)
const vietQr = ref(null)
const loiVietQr = ref('')
const dangTaiVietQr = ref(false)
const dangMoPhongVietQr = ref(false)
const loiMoPhongVietQr = ref('')
const daMoPhongVietQr = ref(false)
const choChuyenKhoan = computed(() =>
  donHang.value?.phuongThucThanhToan === 'VIETQR'
  && donHang.value?.trangThaiThanhToan === 'CHO_THANH_TOAN'
  && donHang.value?.trangThai === 'CHO_XAC_NHAN'
)

async function taiVietQr() {
  vietQr.value = null
  loiVietQr.value = ''
  if (!choChuyenKhoan.value || !tokenTraCuu.value) return

  dangTaiVietQr.value = true
  try {
    const ketQua = await goiApi('/cong-khai/thanh-toan/vietqr/ma-qr', {
      method: 'POST',
      body: JSON.stringify({ token: tokenTraCuu.value }),
    })
    vietQr.value = ketQua.duLieu
  } catch (loi) {
    loiVietQr.value = loi.message || 'Chưa thể tải mã VietQR. Vui lòng thử lại.'
  } finally {
    dangTaiVietQr.value = false
  }
}
async function moPhongBaoCoVietQr() {
  if (dangMoPhongVietQr.value || !vietQr.value?.moPhong) return
  dangMoPhongVietQr.value = true
  loiMoPhongVietQr.value = ''
  try {
    await goiApi('/cong-khai/thanh-toan/vietqr/mo-phong-bao-co', {
      method: 'POST',
      body: JSON.stringify({ token: tokenTraCuu.value }),
    })
    daMoPhongVietQr.value = true
    await traCuuDonHang()
  } catch (loi) {
    loiMoPhongVietQr.value = loi.message || 'Chưa mô phỏng được giao dịch.'
  } finally {
    dangMoPhongVietQr.value = false
  }
}

const dangTai = ref(false)
const thongBaoLoi = ref('')
const daSaoChep = ref(false)
const soDienThoaiTraCuu = ref('')
const donHangDaChe = ref(null)
const dangTraCuuSoDienThoai = ref(false)
const loiTraCuuSoDienThoai = ref('')

async function traCuuTheoSoDienThoai() {
  if (dangTraCuuSoDienThoai.value || !soDienThoaiTraCuu.value.trim()) return
  dangTraCuuSoDienThoai.value = true
  donHangDaChe.value = null
  loiTraCuuSoDienThoai.value = ''
  try {
    const phanHoi = await goiApi('/cong-khai/don-hang/tra-cuu-so-dien-thoai', {
      method: 'POST',
      body: JSON.stringify({ soDienThoai: soDienThoaiTraCuu.value.trim() }),
    })
    donHangDaChe.value = phanHoi.duLieu
  } catch (loi) {
    loiTraCuuSoDienThoai.value = loi.message || 'Tra cứu chưa thành công. Vui lòng thử lại.'
  } finally {
    dangTraCuuSoDienThoai.value = false
  }
}

// Trạng thái modal gửi nhận xét (D-03)
const moModalNhanXet = ref(false)
const chiTietNhanXetDuocChon = ref(null)
const soDienThoaiXacMinh = ref('')
const noiDungNhanXet = ref('')
const dangGuiNhanXet = ref(false)
const loiNhanXet = ref('')
const nhanXetThanhCong = ref(false)

// Trạng thái modal hủy đơn hàng (Port từ Fitfood)
const moModalHuy = ref(false)
const lyDoHuy = ref('Đặt nhầm thông tin địa chỉ / sản phẩm')
const dangHuyDon = ref(false)
const thongBaoHuyLoi = ref('')

async function traCuuDonHang() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    let queryParam = ''
    if (tokenTraCuu.value) {
      queryParam = `token=${encodeURIComponent(tokenTraCuu.value)}`
    } else if (maDonHangQuery.value) {
      queryParam = `maDonHang=${encodeURIComponent(maDonHangQuery.value)}`
    } else {
      dangTai.value = false
      return
    }
    const res = await goiApi(`/cong-khai/don-hang/tra-cuu?${queryParam}`)
    if (res?.duLieu) {
      donHang.value = res.duLieu
      await taiVietQr()
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không tìm thấy thông tin đơn hàng.'
  } finally {
    dangTai.value = false
  }
}

function saoChepLienKet() {
  const url = new URL('/tra-cuu-don-hang', window.location.origin)
  if (tokenTraCuu.value) url.searchParams.set('token', tokenTraCuu.value)
  navigator.clipboard.writeText(url.toString())
  daSaoChep.value = true
  setTimeout(() => {
    daSaoChep.value = false
  }, 2500)
}

function inHoaDon() {
  window.print()
}

function moFormNhanXet(dongHang) {
  chiTietNhanXetDuocChon.value = dongHang
  soDienThoaiXacMinh.value = ''
  noiDungNhanXet.value = ''
  loiNhanXet.value = ''
  nhanXetThanhCong.value = false
  moModalNhanXet.value = true
}

async function guiNhanXet() {
  loiNhanXet.value = ''
  if (!soDienThoaiXacMinh.value.trim()) {
    loiNhanXet.value = 'Vui lòng nhập số điện thoại nhận hàng 10 chữ số để xác minh danh tính người mua (D-03).'
    return
  }
  if (!noiDungNhanXet.value.trim() || noiDungNhanXet.value.trim().length < 10) {
    loiNhanXet.value = 'Nội dung nhận xét phải có ít nhất 10 ký tự.'
    return
  }

  dangGuiNhanXet.value = true
  try {
    await goiApi('/cong-khai/nhan-xet', {
      method: 'POST',
      body: JSON.stringify({
        tokenNhanXet: chiTietNhanXetDuocChon.value.reviewToken,
        chiTietDonHangId: chiTietNhanXetDuocChon.value.chiTietDonHangId,
        soDienThoai: soDienThoaiXacMinh.value.trim(),
        noiDung: noiDungNhanXet.value.trim(),
        danhSachAnh: [],
      }),
    })
    nhanXetThanhCong.value = true
    setTimeout(() => {
      moModalNhanXet.value = false
      traCuuDonHang()
    }, 2000)
  } catch (err) {
    loiNhanXet.value = err.message || 'Không thể gửi nhận xét. Vui lòng kiểm tra lại số điện thoại.'
  } finally {
    dangGuiNhanXet.value = false
  }
}

async function xacNhanHuyDon() {
  if (!donHang.value?.maDonHang) return
  dangHuyDon.value = true
  thongBaoHuyLoi.value = ''
  try {
    await goiApi('/cong-khai/don-hang/huy', {
      method: 'POST',
      body: JSON.stringify({
        maDonHang: donHang.value.maDonHang,
        soDienThoai: '',
        lyDo: lyDoHuy.value,
      }),
    })
    moModalHuy.value = false
    await traCuuDonHang()
  } catch (err) {
    thongBaoHuyLoi.value = err.message || 'Không thể hủy đơn hàng.'
  } finally {
    dangHuyDon.value = false
  }
}

const buocHienTai = computed(() => {
  if (!donHang.value) return 1
  switch (donHang.value.trangThai) {
    case 'CHO_XAC_NHAN': return 1
    case 'DANG_CHUAN_BI': return 2
    case 'DANG_GIAO': return 3
    case 'GIAO_THANH_CONG': return 4
    case 'DA_HUY': return -1
    default: return 2
  }
})

const coTheHuy = computed(() => {
  if (!donHang.value) return false
  return donHang.value.trangThai === 'CHO_XAC_NHAN' && donHang.value.trangThaiThanhToan !== 'DA_THANH_TOAN'
})

function layMauTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'bg-secondary'
    case 'DANG_CHUAN_BI': return 'bg-info text-dark'
    case 'DANG_GIAO': return 'bg-primary'
    case 'GIAO_THANH_CONG': return 'bg-success'
    case 'GIAO_THAT_BAI': return 'bg-warning text-dark'
    case 'CHO_HOAN_HANG': return 'bg-warning text-dark'
    case 'DA_HOAN_HANG': return 'bg-dark'
    case 'DA_HUY': return 'bg-danger'
    default: return 'bg-secondary'
  }
}

function layTenTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'Chờ nhân viên gọi xác nhận'
    case 'DANG_CHUAN_BI': return 'Đang chuẩn bị đóng gói tại kho'
    case 'DANG_GIAO': return 'Đang vận chuyển giao bưu tá'
    case 'GIAO_THANH_CONG': return 'Giao hàng thành công'
    case 'GIAO_THAT_BAI': return 'Giao hàng thất bại'
    case 'CHO_HOAN_HANG': return 'Đang chuyển hoàn về kho'
    case 'DA_HOAN_HANG': return 'Đã tiếp nhận hàng hoàn kho'
    case 'DA_HUY': return 'Đơn hàng đã hủy'
    default: return trangThai || 'Không xác định'
  }
}

onMounted(() => {
  if (tokenTraCuu.value) traCuuDonHang()
})
</script>

<template>
  <main class="tra-cuu-bill py-5">
    <div class="container" style="max-width: 900px;">
      <div class="dau-trang-noi-dung khong-in"><h1 class="tieu-de-cua-hang">Tra cứu đơn hàng</h1></div>
      <!-- Banner chúc mừng nếu vừa đặt xong -->
      <div
        v-if="laDatThanhCong"
        class="alert alert-success d-flex align-items-center gap-3 p-4 card-bo-goc shadow-sm mb-4"
        role="alert"
      >
        <CheckCircle2 :size="40" class="text-success flex-shrink-0" />
        <div>
          <h2 class="h5 fw-bold mb-1 text-success">
            Đặt hàng thành công — Giao hàng & Đồng kiểm tận nơi (COD)!
          </h2>
          <p class="mb-0 small text-muted">
            Cảm ơn quý khách đã tin chọn đặc sản NutriDaLat. Đơn hàng của bạn đã được ghi nhận trên hệ thống,
            NutriDaLat sẽ đóng gói cẩn thận từ nông trại Đà Lạt và giao hàng tận nơi. Quý khách hoàn toàn được kiểm tra hàng trước khi thanh toán.
          </p>
        </div>
      </div>

      <section v-if="!donHang && !tokenTraCuu" class="card bang-tra-cuu p-4 mb-4">
        <h2 class="h6 fw-semibold mb-2">Tra cứu bằng số điện thoại</h2>
        <p class="text-muted small mb-3">Nhập số điện thoại đặt hàng để xem trạng thái. Thông tin cá nhân được che khi tra cứu.</p>
        <form class="input-group" @submit.prevent="traCuuTheoSoDienThoai">
          <input v-model="soDienThoaiTraCuu" aria-label="Số điện thoại đặt hàng" type="tel"
            class="form-control" placeholder="Số điện thoại đặt hàng" maxlength="30" required />
          <button class="btn nut-chinh px-4" type="submit" :disabled="dangTraCuuSoDienThoai">
            {{ dangTraCuuSoDienThoai ? 'Đang tra cứu…' : 'Tra cứu' }}
          </button>
        </form>
        <p v-if="loiTraCuuSoDienThoai" class="alert alert-danger mt-3 mb-0" role="alert">{{ loiTraCuuSoDienThoai }}</p>
        <div v-if="donHangDaChe" class="mt-3" aria-live="polite">
          <p v-if="!donHangDaChe.length" class="text-muted mb-0">Không tìm thấy đơn hàng phù hợp.</p>
          <article v-for="(don, index) in donHangDaChe" :key="index" class="border rounded-3 p-3 mb-2">
            <div class="d-flex flex-wrap justify-content-between gap-2 mb-2">
              <strong>{{ don.maDonHang }}</strong>
              <span class="badge" :class="layMauTrangThai(don.trangThai)">{{ layTenTrangThai(don.trangThai) }}</span>
            </div>
            <p class="small text-muted mb-0">Người nhận {{ don.hoTenNguoiNhan }} · Số điện thoại {{ don.soDienThoai }} · Địa chỉ {{ don.diaChi }}</p>
          </article>
        </div>
      </section>

      <div v-if="quayVeTuVnpay && tokenTraCuu && donHang" class="alert alert-info d-flex flex-wrap align-items-center justify-content-between gap-2">
        <span v-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'">VNPay đã xác nhận thanh toán.</span>
        <span v-else-if="donHang.trangThaiThanhToan === 'THAT_BAI'">Giao dịch VNPay chưa thành công.</span>
        <span v-else>Đang chờ VNPay xác nhận thanh toán.</span>
        <button v-if="donHang.trangThaiThanhToan === 'CHO_THANH_TOAN'" type="button"
          class="btn btn-outline-success btn-sm" @click="traCuuDonHang">Tải trạng thái</button>
      </div>

      <p v-if="daMoPhongVietQr && donHang?.trangThaiThanhToan === 'DA_THANH_TOAN'"
        class="alert alert-success" role="status">
        Đã mô phỏng thanh toán VietQR. Đơn đã chuyển sang Đang chuẩn bị.
      </p>
      <section v-if="choChuyenKhoan && tokenTraCuu" class="card card-bo-goc p-4 mb-4 khong-in">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
          <h2 class="h5 fw-bold mb-0">Thanh toán NutriDaLat</h2>
          <button class="btn btn-outline-success btn-sm" :disabled="dangTai" @click="traCuuDonHang">
            Tải trạng thái
          </button>
        </div>
        <p v-if="!vietQr?.moPhong" class="small text-muted">Đơn đang chờ cửa hàng đối soát tiền chuyển khoản.</p>
        <p v-if="dangTaiVietQr" role="status" class="text-muted mb-0">Đang tải mã thanh toán…</p>
        <p v-else-if="loiVietQr" role="alert" class="alert alert-warning mb-0">
          {{ loiVietQr }}
          <button class="btn btn-sm btn-outline-success ms-2" @click="taiVietQr">Thử lại</button>
        </p>
        <div v-else-if="vietQr?.moPhong">
          <p class="small mb-2">
            Chế độ thử nghiệm · Số tiền mô phỏng <strong>{{ dinhDangTienVnd(vietQr.soTien) }}</strong>
          </p>
          <p class="small text-muted">Bấm nút bên dưới để mô phỏng tiền về tài khoản trên local.</p>
          <button type="button" class="btn btn-success btn-sm" :disabled="dangMoPhongVietQr"
            @click="moPhongBaoCoVietQr">
            {{ dangMoPhongVietQr ? 'Đang mô phỏng…' : 'Mô phỏng nhận tiền VietQR' }}
          </button>
          <p v-if="loiMoPhongVietQr" role="alert" class="small text-danger mt-2 mb-0">{{ loiMoPhongVietQr }}</p>
        </div>
        <div v-else-if="vietQr" class="d-flex flex-wrap align-items-center gap-4">
          <img :src="vietQr.anhQr" width="216" height="216" class="img-fluid border rounded-3" alt="Mã VietQR chuyển khoản cho đơn hàng" />
          <dl class="mb-0 small">
            <dt>Ngân hàng</dt><dd>{{ vietQr.nganHang }}</dd>
            <dt>Chủ tài khoản</dt><dd>{{ vietQr.tenChuTaiKhoan }}</dd>
            <dt>Số tài khoản</dt><dd>{{ vietQr.soTaiKhoan }}</dd>
            <dt>Số tiền</dt><dd>{{ dinhDangTienVnd(vietQr.soTien) }}</dd>
            <dt>Nội dung chuyển khoản</dt><dd class="mb-0 fw-semibold">{{ vietQr.noiDungChuyenKhoan }}</dd>
          </dl>
        </div>
      </section>

      <!-- Loading spinner -->
      <div v-if="dangTai" class="text-center py-5">
        <div class="spinner-border text-success" role="status"></div>
        <p class="text-muted mt-2">Đang tải phiếu giao hàng...</p>
      </div>

      <!-- Lỗi không tìm thấy -->
      <div v-else-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 card-bo-goc">
        <AlertCircle :size="20" />
        <div>{{ thongBaoLoi }}</div>
      </div>

      <!-- Giao diện Phiếu giao hàng & Tiến trình (Bill Công Khai) -->
      <div v-else-if="donHang" class="card border-0 shadow-sm card-bo-goc overflow-hidden">
        <!-- Tiến trình Timeline Stepper (Port từ Fitfood) -->
        <div v-if="buocHienTai > 0" class="p-4 bg-light border-bottom">
          <div class="small fw-bold text-muted mb-3 text-uppercase" style="letter-spacing: 0.5px;">
            Tiến trình vận đơn đặc sản
          </div>
          <div class="stepper-wrapper d-flex justify-content-between position-relative">
            <div class="stepper-line position-absolute top-50 start-0 w-100 translate-middle-y"></div>
            
            <div :class="['stepper-item text-center position-relative bg-light px-2', buocHienTai >= 1 ? 'active' : '']">
              <div class="stepper-circle mx-auto mb-2 d-flex align-items-center justify-content-center">
                1
              </div>
              <div class="small fw-bold">Đặt hàng</div>
              <div class="text-muted" style="font-size: 0.7rem;">Chờ xác nhận</div>
            </div>

            <div :class="['stepper-item text-center position-relative bg-light px-2', buocHienTai >= 2 ? 'active' : '']">
              <div class="stepper-circle mx-auto mb-2 d-flex align-items-center justify-content-center">
                2
              </div>
              <div class="small fw-bold">Đóng gói</div>
              <div class="text-muted" style="font-size: 0.7rem;">Kho Đà Lạt</div>
            </div>

            <div :class="['stepper-item text-center position-relative bg-light px-2', buocHienTai >= 3 ? 'active' : '']">
              <div class="stepper-circle mx-auto mb-2 d-flex align-items-center justify-content-center">
                3
              </div>
              <div class="small fw-bold">Đang giao</div>
              <div class="text-muted" style="font-size: 0.7rem;">Bưu tá vận chuyển</div>
            </div>

            <div :class="['stepper-item text-center position-relative bg-light px-2', buocHienTai >= 4 ? 'active' : '']">
              <div class="stepper-circle mx-auto mb-2 d-flex align-items-center justify-content-center">
                4
              </div>
              <div class="small fw-bold">Hoàn thành</div>
              <div class="text-muted" style="font-size: 0.7rem;">Đã nhận hàng</div>
            </div>
          </div>
        </div>

        <div v-else class="alert alert-danger m-3 mb-0 d-flex align-items-center gap-2">
          <XCircle :size="20" />
          <span>Đơn hàng này hiện đã bị hủy.</span>
        </div>

        <!-- Header của Bill & Các nút thao tác -->
        <div class="p-4 bg-white border-bottom d-flex align-items-center justify-content-between flex-wrap gap-3">
          <div>
            <span class="text-muted small d-block">Mã hóa đơn / Vận đơn:</span>
            <span class="h4 fw-bold text-success mb-0">{{ donHang.maDonHang }}</span>
          </div>
          <div class="d-flex align-items-center gap-2 flex-wrap">
            <span class="badge py-2 px-3 rounded-pill" :class="layMauTrangThai(donHang.trangThai)">
              {{ layTenTrangThai(donHang.trangThai) }}
            </span>

            <button
              type="button"
              class="btn btn-sm btn-outline-secondary d-inline-flex align-items-center gap-1"
              @click="saoChepLienKet"
            >
              <Check v-if="daSaoChep" :size="15" class="text-success" />
              <Share2 v-else :size="15" />
              <span>{{ daSaoChep ? 'Đã sao chép' : 'Chia sẻ' }}</span>
            </button>

            <!-- Nút In Hóa Đơn (Port từ Fitfood) -->
            <button
              type="button"
              class="btn btn-sm btn-outline-dark d-inline-flex align-items-center gap-1"
              @click="inHoaDon"
            >
              <Printer :size="15" />
              <span>In hóa đơn</span>
            </button>

            <!-- Nút Khách Hủy Đơn Hàng (Port từ Fitfood) -->
            <button
              v-if="coTheHuy"
              type="button"
              class="btn btn-sm btn-outline-danger d-inline-flex align-items-center gap-1"
              @click="moModalHuy = true"
            >
              <XCircle :size="15" />
              <span>Hủy đơn</span>
            </button>
          </div>
        </div>

        <div class="p-4" id="vung-in-hoa-don">
          <!-- Logo & Tiêu đề in hóa đơn (Chỉ hiện khi in) -->
          <div class="chi-hien-khi-in mb-4 border-bottom pb-3">
            <div class="d-flex justify-content-between align-items-center">
              <div>
                <LogoNutriDaLat bien-the="in" class="logo-phieu-in" />
                <div class="small text-muted">Kho hàng: Phường 10, TP. Đà Lạt, Tỉnh Lâm Đồng</div>
                <div class="small text-muted">Hotline: 0388.880.701 | Website: nutridalat.vn</div>
              </div>
              <div class="text-end">
                <h2 class="h5 fw-bold mb-0">HÓA ĐƠN BÁN LẺ & PHIẾU ĐÓNG GÓI</h2>
                <div class="small text-muted">Mã đơn: {{ donHang.maDonHang }}</div>
              </div>
            </div>
          </div>

          <!-- Thông tin giao hàng & Bảo mật SĐT (D-02, SEC-013) -->
          <div class="row g-3 mb-4">
            <div class="col-12 col-md-6">
              <div class="p-3 bg-light card-bo-goc h-100">
                <span class="text-muted small d-block mb-1">Người nhận hàng:</span>
                <div class="fw-bold text-dark">{{ donHang.hoTenNguoiNhan }}</div>
                <!-- SĐT che bảo mật 098***1234 -->
                <div class="small text-muted d-flex align-items-center gap-1 mt-1">
                  <Phone :size="14" />
                  <span>{{ donHang.soDienThoaiMasked }}</span>
                  <small class="badge bg-secondary-subtle text-secondary" style="font-size: 0.65rem;">
                    Bảo mật D-02
                  </small>
                </div>
              </div>
            </div>

            <div class="col-12 col-md-6">
              <div class="p-3 bg-light card-bo-goc h-100">
                <span class="text-muted small d-block mb-1">Địa chỉ giao kiện hàng:</span>
                <div class="small text-dark d-flex align-items-start gap-1">
                  <MapPin :size="16" class="text-success flex-shrink-0 mt-1" />
                  <span>{{ donHang.diaChiDayDu }}</span>
                </div>
                <div v-if="donHang.ghiChuGiaoHang" class="small text-muted mt-2 fst-italic">
                  "{{ donHang.ghiChuGiaoHang }}"
                </div>
              </div>
            </div>
          </div>

          <!-- Chi tiết các dòng hàng -->
          <h3 class="h6 fw-bold mb-3">Kiện hàng đặc sản ({{ donHang.danhSachDongHang?.length || 0 }} món):</h3>
          <div class="table-responsive mb-4">
            <table class="table table-bordered align-middle">
              <thead class="table-light small">
                <tr>
                  <th>Sản phẩm / Biến thể</th>
                  <th class="text-center" style="width: 100px;">Quy cách</th>
                  <th class="text-center" style="width: 80px;">Số lượng</th>
                  <th class="text-end" style="width: 120px;">Đơn giá</th>
                  <th class="text-end" style="width: 130px;">Thành tiền</th>
                  <th v-if="donHang.trangThai === 'GIAO_THANH_CONG'" class="text-center khong-in" style="width: 130px;">Đánh giá</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in donHang.danhSachDongHang" :key="item.chiTietDonHangId">
                  <td>
                    <div class="fw-bold">{{ item.tenSanPham }}</div>
                    <small class="text-muted">{{ item.tenBienThe }} (SKU: {{ item.sku }})</small>
                  </td>
                  <td class="text-center small">{{ item.quyCach || '—' }}</td>
                  <td class="text-center fw-bold">{{ item.soLuong }}</td>
                  <td class="text-end">{{ dinhDangTienVnd(item.donGia) }}</td>
                  <td class="text-end fw-bold text-dark">{{ dinhDangTienVnd(item.thanhTien) }}</td>
                  <!-- Nút nhận xét 24h nếu có reviewToken (BR-008, D-03) -->
                  <td v-if="donHang.trangThai === 'GIAO_THANH_CONG'" class="text-center khong-in">
                    <button
                      v-if="item.reviewToken"
                      type="button"
                      class="btn btn-sm nut-chinh py-1 px-2 d-inline-flex align-items-center gap-1"
                      style="font-size: 0.75rem;"
                      @click="moFormNhanXet(item)"
                    >
                      <Star :size="12" />
                      <span>Đánh giá 24h</span>
                    </button>
                    <span v-else class="badge bg-light text-muted border" style="font-size: 0.7rem;">
                      Đã đánh giá / Hết hạn
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <!-- Tóm tắt thanh toán, Voucher & Phương thức thanh toán -->
          <div class="bg-light p-3 card-bo-goc">
            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Tiền hàng:</span>
              <span>{{ dinhDangTienVnd(donHang.tienHang) }}</span>
            </div>

            <div v-if="donHang.maKhuyenMai && donHang.tienGiamGia > 0" class="d-flex justify-content-between mb-2 text-danger">
              <span>Mã ưu đãi đã dùng ({{ donHang.maKhuyenMai }}):</span>
              <strong>-{{ dinhDangTienVnd(donHang.tienGiamGia) }}</strong>
            </div>

            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Phí vận chuyển:</span>
              <span>{{ dinhDangTienVnd(donHang.phiVanChuyen) }}</span>
            </div>

            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Hình thức thanh toán:</span>
              <span class="fw-bold">
                {{ ({ VIETQR: 'VietQR', VNPAY: 'VNPay' })[donHang.phuongThucThanhToan] || 'Thanh toán khi nhận hàng (COD)' }}
                <span v-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" class="badge bg-success ms-1">Đã thanh toán</span>
                <span v-else-if="donHang.phuongThucThanhToan === 'COD'" class="badge bg-warning text-dark ms-1">Thu tiền khi nhận hàng</span>
                <span v-else class="badge bg-warning text-dark ms-1">{{ donHang.trangThaiThanhToan === 'THAT_BAI' ? 'Giao dịch thất bại' : 'Chờ xác nhận' }}</span>
              </span>
            </div>

            <hr class="my-2" />
            <div class="d-flex justify-content-between align-items-baseline">
              <span class="fw-bold h6 mb-0">Tổng tiền đơn hàng</span>
              <span class="h4 fw-bold text-success mb-0">{{ dinhDangTienVnd(donHang.tongCod) }}</span>
            </div>
          </div>
        </div>

        <div class="p-3 bg-white border-top text-center text-muted small khong-in">
          Đơn hàng được bảo mật và theo dõi bởi hệ thống NutriDaLat. Cảm ơn quý khách!
        </div>
      </div>

      <!-- Modal Hủy Đơn Hàng (Port từ Fitfood) -->
      <div
        v-if="moModalHuy"
        class="modal fade show d-block"
        tabindex="-1"
        style="background-color: rgba(0, 0, 0, 0.5);"
      >
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content card-bo-goc p-4">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <h3 class="h5 fw-bold mb-0 text-danger">Hủy đơn hàng #{{ donHang?.maDonHang }}</h3>
              <button type="button" class="btn-close" @click="moModalHuy = false"></button>
            </div>

            <p class="small text-muted mb-3">
              Quý khách chỉ có thể tự hủy đơn khi đơn hàng đang ở trạng thái <strong>Chờ nhân viên xác nhận</strong> và chưa xuất kho.
            </p>

            <div v-if="thongBaoHuyLoi" class="alert alert-danger small py-2 mb-3">
              {{ thongBaoHuyLoi }}
            </div>

            <div class="mb-3">
              <label class="form-label small fw-bold text-muted">Lý do hủy đơn: *</label>
              <select v-model="lyDoHuy" class="form-select">
                <option value="Đặt nhầm thông tin địa chỉ / số điện thoại">Đặt nhầm thông tin địa chỉ / số điện thoại</option>
                <option value="Muốn thay đổi hoặc chọn thêm đặc sản khác">Muốn thay đổi hoặc chọn thêm đặc sản khác</option>
                <option value="Thay đổi kế hoạch, không còn nhu cầu mua">Thay đổi kế hoạch, không còn nhu cầu mua</option>
                <option value="Thời gian giao hàng không phù hợp">Thời gian giao hàng không phù hợp</option>
                <option value="Lý do khác">Lý do khác</option>
              </select>
            </div>

            <div class="d-flex justify-content-end gap-2 pt-2">
              <button type="button" class="btn btn-outline-secondary px-3" @click="moModalHuy = false">
                Đóng
              </button>
              <button
                type="button"
                class="btn btn-danger px-4 fw-bold"
                :disabled="dangHuyDon"
                @click="xacNhanHuyDon"
              >
                <span v-if="dangHuyDon" class="spinner-border spinner-border-sm me-1"></span>
                Xác nhận hủy đơn
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Gửi Đánh Giá Sản Phẩm 24h (D-03 Phương án 2) -->
      <div
        v-if="moModalNhanXet"
        class="modal fade show d-block"
        tabindex="-1"
        style="background-color: rgba(0, 0, 0, 0.5);"
      >
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content card-bo-goc p-4">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <h3 class="h5 fw-bold mb-0 text-success">Đánh giá sản phẩm đã mua</h3>
              <button type="button" class="btn-close" @click="moModalNhanXet = false"></button>
            </div>

            <p class="small text-muted mb-3">
              Đánh giá cho sản phẩm: <strong>{{ chiTietNhanXetDuocChon?.tenSanPham }}</strong> ({{ chiTietNhanXetDuocChon?.tenBienThe }})
            </p>

            <div v-if="nhanXetThanhCong" class="alert alert-success d-flex align-items-center gap-2">
              <CheckCircle2 :size="20" />
              <span>Gửi nhận xét thành công! Cảm ơn bạn đã phản hồi.</span>
            </div>

            <div v-else>
              <div v-if="loiNhanXet" class="alert alert-danger small py-2 mb-3">
                {{ loiNhanXet }}
              </div>

              <!-- Xác minh SĐT người mua (D-03 Phương án 2) -->
              <div class="mb-3">
                <label class="form-label small fw-bold text-muted">
                  Xác minh số điện thoại nhận hàng: *
                </label>
                <input
                  v-model="soDienThoaiXacMinh"
                  type="tel"
                  class="form-control"
                  placeholder="Nhập đúng số điện thoại của đơn này (VD: 0987654321)"
                  maxlength="10"
                />
                <small class="text-muted" style="font-size: 0.72rem;">
                  Để chống nhận xét ảo, hệ thống yêu cầu xác minh đúng số điện thoại đặt đơn.
                </small>
              </div>

              <!-- Nội dung nhận xét -->
              <div class="mb-3">
                <label class="form-label small fw-bold text-muted">
                  Nội dung đánh giá, cảm nhận về chất lượng đặc sản: *
                </label>
                <textarea
                  v-model="noiDungNhanXet"
                  class="form-control"
                  rows="3"
                  placeholder="Chia sẻ trải nghiệm về hương vị, độ tươi ngon, quy cách đóng gói..."
                ></textarea>
              </div>

              <div class="d-flex justify-content-end gap-2">
                <button type="button" class="btn btn-outline-secondary px-3" @click="moModalNhanXet = false">
                  Hủy
                </button>
                <button
                  type="button"
                  class="btn nut-chinh px-4 fw-bold"
                  :disabled="dangGuiNhanXet"
                  @click="guiNhanXet"
                >
                  <span v-if="dangGuiNhanXet" class="spinner-border spinner-border-sm me-1"></span>
                  Gửi nhận xét 24h
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.tieu-de-trang {
  color: var(--mau-xanh-thong);
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
}

.nut-chinh:hover {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

/* Stepper Timeline */
.stepper-line {
  height: 3px;
  background-color: #dee2e6;
  z-index: 1;
}

.stepper-item {
  z-index: 2;
  flex: 1;
}

.stepper-circle {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #dee2e6;
  color: #6c757d;
  font-weight: bold;
  font-size: 0.85rem;
  transition: all 0.3s;
}

.stepper-item.active .stepper-circle {
  background-color: var(--mau-xanh-thong);
  color: white;
}

.stepper-item.active .small {
  color: var(--mau-xanh-thong);
}

/* Ẩn các thành phần khi in */
.chi-hien-khi-in {
  display: none;
}

@media print {
  body {
    background: white !important;
    color: black !important;
  }
  .khong-in,
  header,
  footer,
  .btn,
  .stepper-wrapper {
    display: none !important;
  }
  .chi-hien-khi-in {
    display: block !important;
  }
  .card {
    border: none !important;
    box-shadow: none !important;
  }
}

.logo-phieu-in { margin: 9.5px; }
</style>
