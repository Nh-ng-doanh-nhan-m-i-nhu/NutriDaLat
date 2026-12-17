<script setup>
import TheThanhToanVietQr from '@/components/TheThanhToanVietQr.vue'
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { ref, onMounted, computed, watch } from 'vue'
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
const maDonCuaToi = computed(() => typeof route.query.donCuaToi === 'string' ? route.query.donCuaToi : '')
const maDonHangQuery = ref(route.query.maDonHang || '')
const laDatThanhCong = computed(() => route.query.datThanhCong === 'true')

const donHang = ref(null)
const tenCongThanhToan = { ZALOPAY: 'ZaloPay (cũ)' }
const quaCongThanhToan = computed(() => Boolean(tenCongThanhToan[donHang.value?.phuongThucThanhToan]))
const choCongThanhToan = computed(() => quaCongThanhToan.value
  && donHang.value.trangThaiThanhToan === 'CHO_THANH_TOAN'
  && donHang.value.trangThai === 'CHO_XAC_NHAN')
const dangKetNoiThanhToan = ref(false)
const phienThanhToan = ref(null)
const thongBaoThanhToan = ref('')
const storagePhienThanhToan = 'nutridalat_bill_dang_thanh_toan'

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

// Trạng thái modal hủy đơn hàng (Port từ Fitfood)
const moModalHuy = ref(false)
const lyDoHuy = ref('Đặt nhầm thông tin địa chỉ / sản phẩm')
const dangHuyDon = ref(false)
const thongBaoHuyLoi = ref('')

async function traCuuDonHang() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    if (maDonCuaToi.value) {
      const res = await goiApi(`/khach-hang/don-hang/bill/${encodeURIComponent(maDonCuaToi.value)}`)
      donHang.value = res.duLieu
      return
    }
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
      if (quaCongThanhToan.value) await taiPhienThanhToan()
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không tìm thấy thông tin đơn hàng.'
  } finally {
    dangTai.value = false
  }
}

async function taiPhienThanhToan() {
  try {
    const res = await goiApi('/cong-khai/thanh-toan/phien', {
      method: 'POST', body: JSON.stringify({ token: tokenTraCuu.value }),
    })
    phienThanhToan.value = res.duLieu
  } catch (err) {
    thongBaoThanhToan.value = err.message || 'Chưa xem được phiên thanh toán.'
  }
}

async function saoChepThamChieu() {
  try {
    await navigator.clipboard.writeText(phienThanhToan.value.thamChieu)
    thongBaoThanhToan.value = 'Đã sao chép mã tham chiếu.'
  } catch {
    thongBaoThanhToan.value = 'Hãy sao chép mã tham chiếu hiển thị trên đơn.'
  }
}

async function xuLyCongThanhToan(taoPhien) {
  if (!tokenTraCuu.value || dangKetNoiThanhToan.value) return
  dangKetNoiThanhToan.value = true
  thongBaoThanhToan.value = ''
  try {
    const res = await goiApi(taoPhien ? '/cong-khai/thanh-toan/tao-phien' : '/cong-khai/thanh-toan/doi-soat', {
      method: 'POST',
      body: JSON.stringify({ token: tokenTraCuu.value }),
    })
    if (taoPhien) {
      sessionStorage.setItem(storagePhienThanhToan, tokenTraCuu.value)
      const lienKet = document.createElement('a')
      lienKet.href = res.duLieu.lienKet
      lienKet.rel = 'noreferrer'
      lienKet.click()
    } else {
      await traCuuDonHang()
      if (choCongThanhToan.value) thongBaoThanhToan.value = 'Cổng thanh toán chưa báo giao dịch hoàn tất.'
    }
  } catch (err) {
    thongBaoThanhToan.value = err.message || 'Chưa thể kết nối cổng thanh toán.'
  } finally {
    dangKetNoiThanhToan.value = false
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

const nhanMocDonHang = {
  CHO_XAC_NHAN: 'Đã đặt hàng',
  DANG_CHUAN_BI: 'Đã xác nhận đơn',
  DANG_GIAO: 'Đã bàn giao vận chuyển',
  GIAO_THANH_CONG: 'Đã giao hàng',
  GIAO_THAT_BAI: 'Giao hàng thất bại',
  CHO_HOAN_HANG: 'Chờ hàng hoàn về kho',
  DA_HOAN_HANG: 'Đã tiếp nhận hàng hoàn',
  DA_HUY: 'Đã hủy đơn',
}
const dinhDangMocThoiGian = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short', timeStyle: 'short', timeZone: 'Asia/Ho_Chi_Minh',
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

onMounted(async () => {
  const tuCongThanhToan = route.query.tuCongThanhToan === '1'
  if (tuCongThanhToan) {
    try {
      tokenTraCuu.value = sessionStorage.getItem(storagePhienThanhToan) || ''
      sessionStorage.removeItem(storagePhienThanhToan)
    } catch {
      tokenTraCuu.value = ''
    }
    await router.replace({ name: 'tra-cuu-don-hang', query: { token: tokenTraCuu.value || undefined } })
  }
  if (tokenTraCuu.value || maDonCuaToi.value) await traCuuDonHang()
  if (tuCongThanhToan && choCongThanhToan.value) await xuLyCongThanhToan(false)
})
watch(maDonCuaToi, (ma) => {
  donHang.value = null
  if (ma) traCuuDonHang()
})
</script>

<template>
  <main class="tra-cuu-bill py-5">
    <div class="container" style="max-width: 900px;">
      <div class="dau-trang-noi-dung khong-in"><h1 class="tieu-de-cua-hang">Tra cứu đơn hàng</h1></div>
      <!-- Banner chúc mừng nếu vừa đặt xong -->
      <div
        v-if="laDatThanhCong && donHang"
        class="alert alert-success d-flex align-items-center gap-3 p-4 card-bo-goc shadow-sm mb-4"
        role="alert"
      >
        <CheckCircle2 :size="40" class="text-success flex-shrink-0" />
        <div>
          <template v-if="quaCongThanhToan">
            <h2 class="h5 fw-bold mb-1 text-success">Đã ghi nhận đơn hàng</h2>
            <p class="mb-0 small text-muted">Bạn có thể thanh toán và theo dõi kết quả ở bên dưới.</p>
          </template>
          <template v-else-if="donHang.phuongThucThanhToan === 'VIETQR'">
            <h2 class="h5 fw-bold mb-1 text-success">Đặt hàng thành công</h2>
            <p v-if="donHang.vietQrThuNghiem" class="mb-0 small text-muted">
              {{ donHang.trangThaiThanhToan === 'DA_THANH_TOAN'
                ? 'Đơn thử đã được đối soát. Bạn có thể theo dõi tiến trình giao hàng bên dưới.'
                : 'Đơn thử đã được ghi nhận. Bạn có thể xem mã QR thử nghiệm ở mục Đơn hàng của bạn.' }}
            </p>
            <p v-else-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" class="mb-0 small text-muted">
              NutriDaLat đã ghi nhận thanh toán VietQR. Bạn có thể theo dõi tiến trình giao hàng bên dưới.
            </p>
            <p v-else class="mb-0 small text-muted">
              NutriDaLat đã ghi nhận đơn hàng. Cửa hàng sẽ xác nhận thanh toán sau khi đối soát khoản chuyển VietQR.
            </p>
          </template>
          <template v-else>
            <h2 class="h5 fw-bold mb-1 text-success">
              Đặt hàng thành công · Thanh toán khi nhận hàng
            </h2>
            <p class="mb-0 small text-muted">
              Cảm ơn quý khách đã tin chọn đặc sản NutriDaLat. Đơn hàng của bạn đã được ghi nhận trên hệ thống,
              NutriDaLat sẽ chuẩn bị hàng. Bạn có thể theo dõi tiến trình giao bên dưới.
            </p>
          </template>
        </div>
      </div>

      <section v-if="!donHang && !tokenTraCuu && !maDonCuaToi" class="card bang-tra-cuu p-4 mb-4">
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
        <section v-if="donHang.lichSuXuLy?.length" class="p-4 bg-light border-bottom" aria-labelledby="lich-su-xu-ly">
          <h2 id="lich-su-xu-ly" class="h6 mb-3">Tiến trình đơn hàng</h2>
          <ol class="moc-don-hang mb-0">
            <li v-for="(moc, viTri) in donHang.lichSuXuLy" :key="`${moc.trangThai}-${moc.thoiDiem}`"
              class="d-flex flex-wrap justify-content-between align-items-baseline column-gap-3 small pb-2"
              :aria-current="viTri === donHang.lichSuXuLy.length - 1 && moc.trangThai === donHang.trangThai ? 'step' : undefined">
              <span>{{ nhanMocDonHang[moc.trangThai] || layTenTrangThai(moc.trangThai) }}</span>
              <time class="text-muted text-nowrap" :datetime="moc.thoiDiem">{{ dinhDangMocThoiGian.format(new Date(moc.thoiDiem)) }}</time>
            </li>
          </ol>
        </section>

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
              v-if="tokenTraCuu && !maDonCuaToi"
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

          <div v-if="donHang.ghiNhanVanDonAt" class="p-3 bg-light card-bo-goc mb-3">
            <h3 class="h6 mb-2">Vận đơn trên biên nhận</h3>
            <p class="small mb-1">{{ donHang.tenHangTrenBienNhan }} · <strong>{{ donHang.maVanDonTrenBienNhan }}</strong></p>
            <time class="small text-muted" :datetime="donHang.ghiNhanVanDonAt">{{ dinhDangMocThoiGian.format(new Date(donHang.ghiNhanVanDonAt)) }}</time>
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
                </tr>
              </tbody>
            </table>
          </div>

          <!-- Tóm tắt thanh toán, Voucher & Phương thức thanh toán -->
          <section class="bg-light p-3 card-bo-goc" aria-labelledby="don-hang-cua-ban">
            <h2 id="don-hang-cua-ban" class="h5 mb-3">Đơn hàng của bạn</h2>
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
                {{ tenCongThanhToan[donHang.phuongThucThanhToan]
                  || ({ VIETQR: donHang.vietQrThuNghiem ? 'VietQR thử nghiệm' : 'Thanh toán online qua VietQR', VNPAY: 'VNPay (cũ)' })[donHang.phuongThucThanhToan]
                  || 'Thanh toán khi nhận hàng (COD)' }}
                <span v-if="donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" class="badge bg-success ms-1">{{ donHang.vietQrThuNghiem ? "Đã đối soát thử" : "Đã thanh toán" }}</span>
                <span v-else-if="donHang.phuongThucThanhToan === 'COD'" class="badge bg-warning text-dark ms-1">Thu tiền khi nhận hàng</span>
                <span v-else class="badge bg-warning text-dark ms-1">{{ donHang.trangThaiThanhToan === 'THAT_BAI' ? 'Giao dịch thất bại hoặc hết hạn' : 'Chờ xác nhận' }}</span>
              </span>
            </div>

            <p v-if="donHang.thoiDiemXacNhanThanhToan" class="small text-muted text-end mb-2">
              {{ donHang.vietQrThuNghiem ? 'Đối soát thử lúc' : 'Ghi nhận thanh toán lúc' }}
              <time :datetime="donHang.thoiDiemXacNhanThanhToan">{{ dinhDangMocThoiGian.format(new Date(donHang.thoiDiemXacNhanThanhToan)) }}</time>
            </p>
            <hr class="my-2" />
            <div class="d-flex justify-content-between align-items-baseline">
              <span class="fw-bold h6 mb-0">Tổng tiền đơn hàng</span>
              <span class="h4 fw-bold text-success mb-0">{{ dinhDangTienVnd(donHang.tongCod) }}</span>
            </div>
            <p v-if="['CHO_HOAN_HANG', 'DA_HOAN_HANG'].includes(donHang.trangThai) && donHang.phuongThucThanhToan !== 'COD' && donHang.trangThaiThanhToan === 'DA_THANH_TOAN'" class="small mt-3 mb-0">
              Hoàn tiền chưa được ghi nhận. Vui lòng liên hệ cửa hàng để biết tình trạng xử lý.
            </p>
            <div v-if="donHang.phuongThucThanhToan === 'VIETQR' && (tokenTraCuu || maDonCuaToi)" class="mt-3 pt-3 border-top khong-in">
              <TheThanhToanVietQr :token="tokenTraCuu" :ma-don-cua-toi="maDonCuaToi" trong-checkout @tai-lai-bill="traCuuDonHang" />
            </div>
            <div v-else-if="quaCongThanhToan && tokenTraCuu" class="mt-3 pt-3 border-top khong-in">
              <h3 class="h6">Thanh toán ZaloPay</h3>
              <template v-if="phienThanhToan">
                <p class="mb-2">Mã tham chiếu <strong>{{ phienThanhToan.thamChieu }}</strong>
                  <button type="button" class="btn btn-outline-success btn-sm ms-2" @click="saoChepThamChieu">Sao chép mã</button>
                </p>
                <p v-if="phienThanhToan.trangThai === 'HET_HAN'" class="alert alert-warning py-2">Phiên đã hết hạn. Kiểm tra trạng thái nếu bạn đã trả tiền.</p>
                <p v-else-if="phienThanhToan.trangThai === 'THAT_BAI'" class="alert alert-warning py-2">Cổng báo giao dịch chưa thành công.</p>
                <p v-else-if="phienThanhToan.trangThai === 'DA_THANH_TOAN'" class="text-success">Cổng đã xác nhận thanh toán.</p>
                <p v-else-if="!phienThanhToan.coTheThanhToan" class="text-muted">Cổng thanh toán chưa khả dụng cho đơn này.</p>
                <div class="d-flex flex-wrap gap-2">
                  <button v-if="phienThanhToan.coTheThanhToan" type="button" class="btn nut-chinh"
                    :disabled="dangKetNoiThanhToan" @click="xuLyCongThanhToan(true)">Tiếp tục đến ZaloPay</button>
                  <button v-if="phienThanhToan.coTheDoiSoat" type="button" class="btn btn-outline-success"
                    :disabled="dangKetNoiThanhToan" @click="xuLyCongThanhToan(false)">Kiểm tra thanh toán</button>
                </div>
              </template>
              <button v-else type="button" class="btn btn-outline-success btn-sm" @click="taiPhienThanhToan">Tải lại thông tin phiên</button>
              <p v-if="thongBaoThanhToan" class="small text-muted mt-3 mb-0" role="status">{{ thongBaoThanhToan }}</p>
            </div>
          </section>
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

.moc-don-hang {
  border-inline-start: 2px solid var(--bs-border-color);
  list-style: none;
  padding-inline-start: 0.9rem;
}
.moc-don-hang li[aria-current="step"] {
  font-weight: 700;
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
  .btn {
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
