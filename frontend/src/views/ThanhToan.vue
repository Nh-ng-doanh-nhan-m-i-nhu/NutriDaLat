<script setup>
import { ref, computed, inject, onMounted, watch } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import {
  Truck,
  ShieldCheck,
  CreditCard,
  CheckCircle2,
  AlertCircle,
  ArrowLeft,
  Clock,
  MapPin,
  User,
  Phone,
  FileText,
  ExternalLink,
} from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'
import { anhTrongGio, tenTrongGio } from '@/utils/baoBi'
import { goiApi, dinhDangTienVnd, LoiApi } from '@/services/apiClient'

import { layNhanHangVanChuyen } from '@/utils/hangVanChuyen'

const moBangDangNhap = inject('moBangDangNhap')
const router = useRouter()
const route = useRoute()
const gioHangStore = useGioHangStore()
const taiKhoanKhach = useTaiKhoanKhachStore()

// Dữ liệu biểu mẫu
const hoTen = ref('')
const soDienThoai = ref('')
const emailNhanXacNhan = ref('')
const oEmailNhanXacNhan = ref(null)
const tinhThanhId = ref('')
const phuongXaId = ref('')
const diaChiChiTiet = ref('')
const ghiChuGiaoHang = ref('')

// Danh mục địa giới hành chính
const danhSachTinhThanh = ref([])
const danhSachPhuongXa = ref([])
const dangTaiDiaChi = ref(false)

// Thông tin báo giá vận chuyển Hybrid (M-04, DB-D13, DB-D14)
const dangTinhCuoc = ref(false)
const baoGia = ref(null)
const hangDaChon = ref('')
const loiBaoGia = ref('')
const maLuaChon = (gia) => gia ? [gia.maHangVanChuyen, gia.maDichVuVanChuyen].join(':') : ''
const cacLuaChonVanChuyen = computed(() => baoGia.value?.danhSachLuaChon ?? [])
const thongTinBaoGia = computed(() => cacLuaChonVanChuyen.value.find(gia => maLuaChon(gia) === hangDaChon.value) ?? baoGia.value)
const dongHang = computed(() => gioHangStore.danhSachMuc.map(({ bienTheId, soLuong }) => ({ bienTheId, soLuong })))
let yeuCauDatHangTruoc = null

// Trạng thái đặt hàng
const dangGuiDon = ref(false)
const thongBaoLoi = ref('')
const xungDotGiaCuoc = ref(false)
const phuongThucThanhToan = ref('COD')
const cacCongThanhToan = ref([])
const thanhToanOnline = computed(() => phuongThucThanhToan.value !== 'COD')
const nhanTongThanhToan = computed(() =>
  thanhToanOnline.value ? 'Tổng thanh toán online' : 'Tổng tiền khi nhận hàng',
)
const nhanNutDatHang = computed(() => {
  if (!thanhToanOnline.value) return 'Đặt hàng COD'
  const ten = cacCongThanhToan.value.find(cong => cong.ma === phuongThucThanhToan.value)?.ten
  return ten ? 'Đặt hàng · ' + ten : 'Đặt hàng và tiếp tục thanh toán'
})

// Tính tổng tiền thanh toán cuối cùng
const tongCod = computed(() => {
  const tienHang = gioHangStore.tongTienTamTinh
  const giamGia = gioHangStore.tienGiamVoucher
  const phiShip = thongTinBaoGia.value?.phiVanChuyen ? Number(thongTinBaoGia.value.phiVanChuyen) : 0
  return Math.max(0, tienHang - giamGia) + phiShip
})

// Ghép địa chỉ đầy đủ & Tích hợp Maps API
const tenTinhThanhChon = computed(() => {
  const t = danhSachTinhThanh.value.find(item => item.id === Number(tinhThanhId.value))
  return t ? t.ten : ''
})

const tenPhuongXaChon = computed(() => {
  const p = danhSachPhuongXa.value.find(item => item.id === Number(phuongXaId.value))
  return p ? p.ten : ''
})

const diaChiDayDu = computed(() => {
  const parts = []
  if (diaChiChiTiet.value?.trim()) parts.push(diaChiChiTiet.value.trim())
  if (tenPhuongXaChon.value) parts.push(tenPhuongXaChon.value)
  if (tenTinhThanhChon.value) parts.push(tenTinhThanhChon.value)
  return parts.join(', ')
})

const diaChiDayDuHopLe = computed(() => {
  return Boolean(tinhThanhId.value && phuongXaId.value && diaChiChiTiet.value?.trim().length >= 3)
})

async function taiDanhSachTinhThanh() {
  dangTaiDiaChi.value = true
  try {
    const res = await goiApi('/cong-khai/van-chuyen/tinh-thanh')
    danhSachTinhThanh.value = res?.duLieu || []
  } catch (err) {
    console.error('Lỗi tải danh mục tỉnh/thành:', err)
  } finally {
    dangTaiDiaChi.value = false
  }
}

async function taiDanhSachPhuongXa(tinhId) {
  if (!tinhId) {
    danhSachPhuongXa.value = []
    phuongXaId.value = ''
    return
  }
  dangTaiDiaChi.value = true
  try {
    const res = await goiApi(`/cong-khai/van-chuyen/phuong-xa?tinhThanhId=${tinhId}`)
    if (tinhId === tinhThanhId.value) danhSachPhuongXa.value = res?.duLieu || []
  } catch (err) {
    console.error('Lỗi tải danh mục phường/xã:', err)
  } finally {
    dangTaiDiaChi.value = false
  }
}

watch(tinhThanhId, (moi) => {
  cacLanBaoGia++
  danhSachPhuongXa.value = []
  phuongXaId.value = ''
  dangTinhCuoc.value = false
  baoGia.value = null
  hangDaChon.value = ''
  loiBaoGia.value = ''
  taiDanhSachPhuongXa(moi)
})

let cacLanBaoGia = 0
watch([phuongXaId, diaChiChiTiet, phuongThucThanhToan, dongHang], (_, __, onCleanup) => {
  cacLanBaoGia++
  baoGia.value = null
  loiBaoGia.value = ''
  dangTinhCuoc.value = Boolean(tinhThanhId.value && phuongXaId.value && diaChiDayDuHopLe.value && dongHang.value.length)
  if (!dangTinhCuoc.value) return
  const henGio = setTimeout(tinhPhiVanChuyen, 350)
  onCleanup(() => clearTimeout(henGio))
})

async function tinhPhiVanChuyen() {
  if (!diaChiDayDuHopLe.value || !dongHang.value.length) return
  const lanNay = ++cacLanBaoGia
  dangTinhCuoc.value = true
  loiBaoGia.value = ''
  try {
    const res = await goiApi('/cong-khai/van-chuyen/bao-gia', {
      method: 'POST',
      body: JSON.stringify({
        tinhThanhId: Number(tinhThanhId.value),
        phuongXaId: Number(phuongXaId.value),
        diaChiChiTiet: diaChiChiTiet.value.trim(),
        phuongThucThanhToan: phuongThucThanhToan.value,
        danhSachDongHang: dongHang.value,
      }),
    })
    if (lanNay !== cacLanBaoGia) return
    baoGia.value = res?.duLieu || null
    if (!cacLuaChonVanChuyen.value.some(gia => maLuaChon(gia) === hangDaChon.value)) {
      hangDaChon.value = maLuaChon(baoGia.value)
    }
  } catch (err) {
    if (lanNay === cacLanBaoGia) loiBaoGia.value = 'Chưa tính được phí giao hàng. Hãy kiểm tra địa chỉ hoặc thử lại.'
  } finally {
    if (lanNay === cacLanBaoGia) dangTinhCuoc.value = false
  }
}

async function xacNhanDatHang() {
  if (dangGuiDon.value || dangTinhCuoc.value) return
  thongBaoLoi.value = ''
  xungDotGiaCuoc.value = false

  // Kiểm tra giỏ hàng
  if (gioHangStore.danhSachMuc.length === 0) {
    thongBaoLoi.value = 'Giỏ hàng đang trống. Vui lòng chọn sản phẩm trước khi thanh toán.'
    return
  }

  // Validate họ tên
  if (!hoTen.value.trim()) {
    thongBaoLoi.value = 'Vui lòng nhập họ và tên người nhận hàng.'
    return
  }

  // Validate số điện thoại (Chuẩn 10 chữ số Việt Nam)
  const phoneRegex = /^(03|05|07|08|09)\d{8}$/
  const sdtChuanHoa = soDienThoai.value.trim().replace(/\s+/g, '')
  if (!phoneRegex.test(sdtChuanHoa)) {
    thongBaoLoi.value = 'Số điện thoại không hợp lệ. Vui lòng nhập số điện thoại di động 10 chữ số (VD: 0987654321).'
    return
  }

  if (oEmailNhanXacNhan.value && !oEmailNhanXacNhan.value.checkValidity()) {
    oEmailNhanXacNhan.value.reportValidity()
    return
  }

  // Validate địa chỉ
  if (!tinhThanhId.value || !phuongXaId.value || !diaChiChiTiet.value.trim()) {
    thongBaoLoi.value = 'Vui lòng chọn Tỉnh/Thành, Phường/Xã và nhập địa chỉ chi tiết số nhà, tên đường.'
    return
  }

  // Validate Quote token
  if (!thongTinBaoGia.value?.quoteToken) {
    thongBaoLoi.value = 'Chưa nhận được báo giá cước vận chuyển hợp lệ. Vui lòng đợi tính cước xong.'
    return
  }

  dangGuiDon.value = true
  const laThanhVien = taiKhoanKhach.daDangNhap

  try {
    const payload = {
      hoTenNguoiNhan: hoTen.value.trim(),
      soDienThoai: sdtChuanHoa,
      emailNhanXacNhan: emailNhanXacNhan.value.trim() || undefined,
      tinhThanhId: Number(tinhThanhId.value),
      phuongXaId: Number(phuongXaId.value),
      diaChiChiTiet: diaChiChiTiet.value.trim(),
      ghiChuGiaoHang: ghiChuGiaoHang.value.trim(),
      quoteToken: thongTinBaoGia.value.quoteToken,
      tongCodXacNhan: tongCod.value,
      maKhuyenMai: gioHangStore.thongTinVoucher?.maKhuyenMai || null,
      phuongThucThanhToan: phuongThucThanhToan.value,
      danhSachDongHang: dongHang.value,
    }
    const noiDung = JSON.stringify(payload)
    if (yeuCauDatHangTruoc?.noiDung !== noiDung) {
      const khoa = globalThis.crypto?.randomUUID?.() ?? `idemp-${Date.now()}-${Math.random().toString(36).slice(2)}`
      yeuCauDatHangTruoc = { noiDung, khoa }
    }

    const res = await goiApi('/cong-khai/don-hang', {
      method: 'POST',
      body: JSON.stringify({ ...payload, khoaIdempotency: yeuCauDatHangTruoc.khoa }),
    })

    if (res?.duLieu?.maDonHang) {
      // Đặt hàng thành công!
      const billToken = res.duLieu.billToken || ''
      const maDonHang = res.duLieu.maDonHang
      await router.push({
        name: 'tra-cuu-don-hang',
        query: laThanhVien
          ? { donCuaToi: maDonHang, datThanhCong: 'true' }
          : { token: billToken || undefined, maDonHang, datThanhCong: 'true' },
      })
      gioHangStore.lamTrongGio()
      gioHangStore.goBoVoucher()
    }
  } catch (err) {
    if (err instanceof LoiApi && err.maTrangThai === 409) {
      xungDotGiaCuoc.value = true
      thongBaoLoi.value = 'Giá hoặc tình trạng hàng vừa thay đổi. Vui lòng kiểm tra lại giỏ hàng và tổng tiền trước khi đặt.'
      // Tự động tính cước lại
      await tinhPhiVanChuyen()
    } else {
      thongBaoLoi.value = 'Chưa thể đặt hàng. Vui lòng kiểm tra thông tin, rồi thử lại.'
    }
  } finally {
    dangGuiDon.value = false
  }
}

onMounted(() => {
  if (gioHangStore.danhSachMuc.length === 0) {
    router.replace('/gio-hang')
  } else {
    taiDanhSachTinhThanh()
    goiApi('/cong-khai/thanh-toan/phuong-thuc')
      .then((res) => { cacCongThanhToan.value = res.duLieu || [] })
      .catch(() => { cacCongThanhToan.value = [] })
  }
})
</script>

<template>
  <main class="thanh-toan py-5">
    <div class="container">
      <div class="dau-trang-noi-dung">
        <nav class="buoc-mua-hang" aria-label="Các bước đặt hàng">
          <RouterLink to="/san-pham">Đặc sản</RouterLink><span aria-hidden="true">/</span>
          <RouterLink to="/gio-hang">Giỏ hàng</RouterLink><span aria-hidden="true">/</span>
          <span aria-current="step">Thanh toán</span>
        </nav>
        <h1 class="tieu-de-cua-hang mb-2">Thanh toán</h1>
        <p class="mo-ta-cua-hang">Điền thông tin giao hàng và chọn phương thức thanh toán.</p>
        <p v-if="!taiKhoanKhach.daDangNhap" class="small mb-0">
          Bạn có thể mua hàng không cần tài khoản.
          <button type="button" class="btn btn-link align-baseline p-0 border-0 text-success"
            aria-controls="bang-dang-nhap" @click="moBangDangNhap($event.currentTarget)">
            Đăng nhập hoặc đăng ký
          </button> để lưu đơn vào tài khoản.
        </p>
      </div>

      <div class="row g-4">
        <!-- Cột Form nhập địa chỉ giao hàng -->
        <div class="col-12 col-lg-7">
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4">
            <h2 class="h5 fw-bold mb-3 d-flex align-items-center gap-2 text-dark">
              <MapPin :size="20" class="text-success" />
              <span>Thông tin giao hàng</span>
            </h2>

            <!-- Thông báo lỗi tổng quát nếu có -->
            <div
              v-if="thongBaoLoi"
              class="alert d-flex align-items-start gap-2 mb-4 card-bo-goc"
              :class="xungDotGiaCuoc ? 'alert-warning' : 'alert-danger'"
              role="alert"
            >
              <AlertCircle :size="20" class="flex-shrink-0 mt-1" />
              <div>
                <strong>{{ xungDotGiaCuoc ? 'Cập nhật giá cước:' : 'Lỗi đặt hàng:' }}</strong>
                <p class="mb-0 small">{{ thongBaoLoi }}</p>
              </div>
            </div>

            <form @submit.prevent="xacNhanDatHang">
              <div class="row g-3">
                <!-- Họ tên -->
                <div class="col-12 col-md-6">
                  <label class="form-label fw-semibold small" for="ten-nhan-hang">Họ và tên người nhận *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white text-muted">
                      <User :size="16" />
                    </span>
                    <input
                      v-model="hoTen"
                      id="ten-nhan-hang"
                      autocomplete="shipping name"
                      type="text"
                      class="form-control"
                      placeholder="Nguyễn Văn A"
                      required
                    />
                  </div>
                </div>

                <!-- Số điện thoại -->
                <div class="col-12 col-md-6">
                  <label class="form-label fw-semibold small" for="dien-thoai-nhan-hang">Số điện thoại *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white text-muted">
                      <Phone :size="16" />
                    </span>
                    <input
                      v-model="soDienThoai"
                      id="dien-thoai-nhan-hang"
                      autocomplete="shipping tel"
                      type="tel"
                      class="form-control"
                      placeholder="0987654321 (10 chữ số)"
                      maxlength="10"
                      required
                    />
                  </div>
                  <small class="text-muted" style="font-size: 0.72rem;">
                    Bưu tá sẽ gọi số này trước khi giao hàng.
                  </small>
                </div>

                <div class="col-12">
                  <label class="form-label fw-semibold small" for="email-nhan-xac-nhan">Email nhận xác nhận (không bắt buộc)</label>
                  <input id="email-nhan-xac-nhan" ref="oEmailNhanXacNhan" v-model="emailNhanXacNhan"
                    type="email" autocomplete="email" maxlength="254" class="form-control" />
                </div>

                <!-- Tỉnh / Thành phố -->
                <div class="col-12 col-md-6">
                  <label class="form-label fw-semibold small" for="tinh-nhan-hang">Tỉnh / thành phố *</label>
                  <select
                    v-model="tinhThanhId"
                    id="tinh-nhan-hang"
                    class="form-select"
                    :disabled="dangTaiDiaChi"
                    required
                  >
                    <option value="" disabled>-- Chọn Tỉnh / Thành phố --</option>
                    <option
                      v-for="t in danhSachTinhThanh"
                      :key="t.id"
                      :value="t.id"
                    >
                      {{ t.ten }}
                    </option>
                  </select>
                </div>

                <!-- Phường / Xã -->
                <div class="col-12 col-md-6">
                  <label class="form-label fw-semibold small" for="xa-nhan-hang">Phường / xã *</label>
                  <select
                    v-model="phuongXaId"
                    id="xa-nhan-hang"
                    class="form-select"
                    :disabled="!tinhThanhId || dangTaiDiaChi"
                    required
                  >
                    <option value="" disabled>
                      {{ tinhThanhId ? '-- Chọn Phường / Xã --' : '-- Hãy chọn Tỉnh trước --' }}
                    </option>
                    <option
                      v-for="px in danhSachPhuongXa"
                      :key="px.id"
                      :value="px.id"
                    >
                      {{ px.ten }}
                    </option>
                  </select>
                </div>

                <!-- Địa chỉ chi tiết -->
                <div class="col-12">
                  <label class="form-label fw-semibold small" for="dia-chi-nhan-hang">
                    Số nhà, tên đường *
                  </label>
                  <input
                    v-model="diaChiChiTiet"
                    id="dia-chi-nhan-hang"
                    autocomplete="shipping address-line1"
                    type="text"
                    class="form-control"
                    placeholder="VD: 12 Lê Đại Hành, Tổ 3"
                    required
                  />
                </div>

                <!-- Ghi chú giao hàng -->
                <div class="col-12">
                  <label class="form-label fw-semibold small" for="ghi-chu-giao-hang">Ghi chú giao hàng (tùy chọn)</label>
                  <textarea
                    v-model="ghiChuGiaoHang"
                    id="ghi-chu-giao-hang"
                    class="form-control"
                    rows="2"
                    placeholder="VD: Giao giờ hành chính, gọi trước 15 phút..."
                  ></textarea>
                </div>

                <!-- Địa chỉ được kiểm tra trước khi gửi đơn -->
                <div v-if="diaChiDayDuHopLe" class="col-12">
                  <div class="p-3 rounded-3 border bg-light shadow-2xs mt-2">
                    <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-2">
                      <div class="d-flex align-items-center gap-2 small fw-bold text-success">
                        <MapPin :size="16" />
                        <span>Kiểm tra địa chỉ giao hàng</span>
                      </div>
                      <a
                        :href="`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(diaChiDayDu)}`"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="extra-small text-success text-decoration-none d-inline-flex align-items-center gap-1"
                      >
                        <span>Xem trên Google Maps</span>
                        <ExternalLink :size="12" />
                      </a>
                    </div>

                    <div class="small text-muted">
                      <strong>Giao đến:</strong> <span class="text-dark fw-medium">{{ diaChiDayDu }}</span>
                    </div>

                    <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mt-2 extra-small text-muted">
                      <span>Đóng gói tại Hải Phòng</span>
                      <span v-if="thongTinBaoGia?.maHangVanChuyen === 'NOI_BO'" class="text-success fw-semibold">Được đồng kiểm hàng trước khi thanh toán COD</span>
                    </div>
                  </div>
                </div>
              </div>
            </form>
          </div>

          <!-- Phương thức thanh toán (Mặc định COD 100% đồng kiểm) -->
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4">
            <h2 class="h6 fw-bold mb-3 d-flex align-items-center gap-2 text-dark">
              <Truck :size="18" class="text-success" />
              <span>Phương thức thanh toán & Giao nhận</span>
            </h2>

            <div class="p-3 border border-success rounded-3 bg-white shadow-sm">
              <div class="d-flex align-items-start gap-3">
                <input
                  type="radio"
                  name="pttt"
                  id="cod"
                  value="COD"
                  v-model="phuongThucThanhToan"
                  class="form-check-input mt-1"
                  checked
                />
                <label for="cod" class="form-check-label w-100 cursor-pointer">
                  <div class="d-flex align-items-center justify-content-between flex-wrap gap-2">
                    <span class="fw-bold text-success fs-6">Thanh toán khi nhận hàng (COD)</span>
                    <span v-if="thongTinBaoGia?.maHangVanChuyen === 'NOI_BO'" class="badge bg-success-subtle text-success border border-success">Đồng kiểm</span>
                  </div>
                  <p class="text-muted small mb-2 mt-1">
                    Thanh toán cho nhân viên giao hàng khi nhận kiện. Điều kiện đồng kiểm tùy theo dịch vụ vận chuyển.
                  </p>
                  <div class="d-flex flex-wrap gap-3 pt-2 border-top border-light-subtle extra-small text-muted">
                    <span v-if="thongTinBaoGia?.maHangVanChuyen === 'NOI_BO'" class="d-inline-flex align-items-center gap-1 text-success fw-medium">
                      <CheckCircle2 :size="14" /> Kiểm tra hàng trước khi trả tiền
                    </span>
                    <span class="d-inline-flex align-items-center gap-1 text-success fw-medium">
                      <CheckCircle2 :size="14" /> Đóng gói chống sốc tiêu chuẩn
                    </span>
                    <span class="d-inline-flex align-items-center gap-1 text-success fw-medium">
                      <CheckCircle2 :size="14" /> Đổi trả miễn phí nếu hư hỏng
                    </span>
                  </div>
                </label>
              </div>
            </div>
            <fieldset v-if="cacCongThanhToan.length" class="mt-4">
              <legend class="h6 fw-semibold mb-2">Thanh toán online</legend>
              <div v-for="cong in cacCongThanhToan" :key="cong.ma" class="p-3 mb-2 border rounded-3 bg-white">
              <div class="d-flex align-items-start gap-3">
                <input :id="cong.ma.toLowerCase()" v-model="phuongThucThanhToan" type="radio"
                  name="pttt" :value="cong.ma" class="form-check-input mt-1" />
                <label :for="cong.ma.toLowerCase()" class="form-check-label w-100 cursor-pointer">
                  <span class="fw-bold text-success fs-6">{{ cong.ten }}</span>
                  <span class="d-block small text-muted mt-1">
                    {{ cong.moPhong ? 'Mã QR chỉ dùng thử. Vui lòng không chuyển tiền.'
                      : cong.ma === 'VIETQR' ? 'Dùng ứng dụng ngân hàng để chuyển khoản theo số tiền và mã đơn.'
                      : 'Hoàn tất giao dịch trên cổng thanh toán đã chọn.' }}
                  </span>
                </label>
              </div>
              </div>
            </fieldset>
          </div>
        </div>

        <!-- Cột tóm tắt đơn hàng và thanh toán -->
        <div class="col-12 col-lg-5">
          <div class="card card-bo-goc p-4 khoi-thanh-toan-don">
            <h2 class="mb-3">Đơn hàng của bạn</h2>
            <div>

            <!-- Danh sách rút gọn các sản phẩm -->
            <div class="d-flex flex-column gap-2 mb-3 max-h-240 overflow-auto pe-1">
              <div
                v-for="item in gioHangStore.danhSachMuc"
                :key="item.bienTheId"
                class="d-flex align-items-center justify-content-between py-2 border-bottom"
              >
                <div class="d-flex align-items-center gap-2">
                  <img
                    v-if="anhTrongGio(item)"
                    :src="anhTrongGio(item)"
                    class="rounded object-fit-cover"
                    style="width: 44px; height: 44px;"
                    alt=""
                  />
                  <div>
                    <div class="fw-bold small text-truncate" style="max-width: 170px;">
                      {{ tenTrongGio(item) }}
                    </div>
                    <small class="text-muted d-block" style="font-size: 0.72rem;">
                      {{ item.tenBienThe }} &times; {{ item.soLuong }}
                    </small>
                  </div>
                </div>
                <span class="fw-bold small">
                  {{ dinhDangTienVnd(item.donGiaTamTinh * item.soLuong) }}
                </span>
              </div>
            </div>

            <!-- Tóm tắt chi phí -->
            <div class="d-flex justify-content-between mb-2 small">
              <span class="text-muted">Tiền hàng</span>
              <strong>{{ dinhDangTienVnd(gioHangStore.tongTienTamTinh) }}</strong>
            </div>

            <!-- Giảm giá Voucher -->
            <div v-if="gioHangStore.tienGiamVoucher > 0" class="d-flex justify-content-between mb-2 small text-danger">
              <span>Mã giảm giá ({{ gioHangStore.thongTinVoucher?.maKhuyenMai }}):</span>
              <strong>-{{ dinhDangTienVnd(gioHangStore.tienGiamVoucher) }}</strong>
            </div>

            <!-- Cước vận chuyển Hybrid -->
            <div class="d-flex justify-content-between align-items-center mb-2 small">
              <span class="text-muted d-flex align-items-center gap-1">
                <Truck :size="15" />
                <span>Phí giao hàng</span>
              </span>
              <div>
                <span v-if="dangTinhCuoc" class="spinner-border spinner-border-sm text-success" role="status"></span>
                <strong v-else-if="thongTinBaoGia" class="text-success">
                  {{ dinhDangTienVnd(thongTinBaoGia.phiVanChuyen) }}
                </strong>
                <span v-else class="text-muted small fst-italic">Hãy chọn địa chỉ</span>
              </div>
            </div>

            <div v-if="taiKhoanKhach.daDangNhap && cacLuaChonVanChuyen.length > 1" class="mb-3">
              <label for="checkout-hang-van-chuyen" class="form-label small fw-semibold">Đơn vị vận chuyển</label>
              <select id="checkout-hang-van-chuyen" v-model="hangDaChon" class="form-select form-select-sm" :disabled="dangGuiDon || dangTinhCuoc">
                <option v-for="gia in cacLuaChonVanChuyen" :key="maLuaChon(gia)" :value="maLuaChon(gia)">
                  {{ layNhanHangVanChuyen(gia.maHangVanChuyen, gia.tenHangVanChuyen) }} · {{ dinhDangTienVnd(gia.phiVanChuyen) }} · {{ gia.soNgayMin }}–{{ gia.soNgayMax }} ngày
                </option>
              </select>
            </div>
            <p v-else-if="thongTinBaoGia?.tenHangVanChuyen" class="small text-muted mb-2">
              {{ taiKhoanKhach.daDangNhap ? layNhanHangVanChuyen(thongTinBaoGia.maHangVanChuyen, thongTinBaoGia.tenHangVanChuyen) : 'Cửa hàng chọn đơn vị giao hàng' }}
              <span v-if="thongTinBaoGia.nguonKhoangCach !== 'API_HANG'"> · Theo biểu phí cửa hàng</span>
            </p>
            <div v-if="loiBaoGia" class="small mb-2" role="alert">
              <p class="text-danger mb-1">{{ loiBaoGia }}</p>
              <button type="button" class="btn btn-sm nut-phu" :disabled="dangTinhCuoc" @click="tinhPhiVanChuyen">Tính lại phí</button>
            </div>

            <!-- Ước tính thời gian giao -->
            <div v-if="thongTinBaoGia" class="d-flex align-items-center gap-1 text-muted small mb-2 bg-white p-2 rounded border">
              <Clock :size="14" class="text-success flex-shrink-0" />
              <span>
                {{ thongTinBaoGia.maHangVanChuyen === 'GHTK' ? 'Cửa hàng ước tính' : 'Thời gian giao dự kiến' }}
                <strong>{{ thongTinBaoGia.soNgayMin }}–{{ thongTinBaoGia.soNgayMax }} {{ thongTinBaoGia.maHangVanChuyen === 'GHTK' ? 'ngày' : 'ngày làm việc' }}</strong>.
              </span>
            </div>

            <hr class="my-3" />

            <!-- Tổng tiền thanh toán -->
            <div class="d-flex justify-content-between align-items-baseline mb-4">
              <span class="fw-bold">{{ nhanTongThanhToan }}</span>
              <span class="h3 fw-bold text-success mb-0">
                {{ dinhDangTienVnd(tongCod) }}
              </span>
            </div>

            <!-- Nút bấm chốt đơn -->
            <button
              type="button"
              class="btn nut-chinh w-100 py-3 fw-bold d-inline-flex align-items-center justify-content-center gap-2"
              :disabled="dangGuiDon || dangTinhCuoc || !thongTinBaoGia"
              @click="xacNhanDatHang"
            >
              <span v-if="dangGuiDon" class="spinner-border spinner-border-sm" role="status"></span>
              <CheckCircle2 v-else :size="20" />
              <span v-if="dangGuiDon">Đang xử lý đơn hàng...</span>
              <span v-else>{{ nhanNutDatHang }}</span>
            </button>

            <div class="text-center mt-3">
              <small class="text-muted" style="font-size: 0.75rem;">
                {{ phuongThucThanhToan === 'VIETQR'
                  ? 'Mã chuyển khoản sẽ có trong phần Đơn hàng của bạn sau khi đặt.'
                  : thanhToanOnline ? 'Bạn sẽ nhận được liên kết thanh toán sau khi tạo đơn.'
                  : 'Nhân viên NutriDaLat sẽ liên hệ qua điện thoại để xác nhận đơn.' }}
              </small>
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

.nut-chinh:hover:not(:disabled) {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

.cursor-pointer {
  cursor: pointer;
}

.max-h-240 {
  max-height: 240px;
}

.thanh-toan { background: #fcfaf4; }
.thanh-toan .form-control, .thanh-toan .form-select { border-color:#bfc9be; }
.thanh-toan .form-control:focus, .thanh-toan .form-select:focus { border-color:#4a7655; box-shadow:0 0 0 3px #244f381a; }

.thanh-toan .anh-san-pham-checkout { width: 56px !important; height: 56px !important; object-fit: contain !important; background: var(--nen-the); }
</style>
