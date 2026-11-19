<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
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
} from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'
import { goiApi, dinhDangTienVnd, LoiApi } from '@/services/apiClient'

const router = useRouter()
const gioHangStore = useGioHangStore()

// Dữ liệu biểu mẫu
const hoTen = ref('')
const soDienThoai = ref('')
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
const thongTinBaoGia = ref(null)
const loiBaoGia = ref('')

// Trạng thái đặt hàng
const dangGuiDon = ref(false)
const thongBaoLoi = ref('')
const xungDotGiaCuoc = ref(false)
const phuongThucThanhToan = ref('COD')

// Tính tổng tiền thanh toán cuối cùng
const tongCod = computed(() => {
  const tienHang = gioHangStore.tongTienTamTinh
  const giamGia = gioHangStore.tienGiamVoucher
  const phiShip = thongTinBaoGia.value?.phiVanChuyen ? Number(thongTinBaoGia.value.phiVanChuyen) : 0
  return Math.max(0, tienHang - giamGia) + phiShip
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
    danhSachPhuongXa.value = res?.duLieu || []
  } catch (err) {
    console.error('Lỗi tải danh mục phường/xã:', err)
  } finally {
    dangTaiDiaChi.value = false
  }
}

watch(tinhThanhId, (moi) => {
  phuongXaId.value = ''
  thongTinBaoGia.value = null
  taiDanhSachPhuongXa(moi)
})

watch([phuongXaId, diaChiChiTiet], () => {
  if (tinhThanhId.value && phuongXaId.value) {
    tinhPhiVanChuyen()
  }
})

async function tinhPhiVanChuyen() {
  if (!tinhThanhId.value || !phuongXaId.value) return
  dangTinhCuoc.value = true
  loiBaoGia.value = ''
  xungDotGiaCuoc.value = false
  try {
    const res = await goiApi('/cong-khai/van-chuyen/bao-gia', {
      method: 'POST',
      body: JSON.stringify({
        tinhThanhId: Number(tinhThanhId.value),
        phuongXaId: Number(phuongXaId.value),
        diaChiChiTiet: diaChiChiTiet.value?.trim() || 'Nội thành',
      }),
    })
    thongTinBaoGia.value = res?.duLieu || null
  } catch (err) {
    loiBaoGia.value = err.message || 'Không thể tính cước vận chuyển cho địa chỉ này.'
  } finally {
    dangTinhCuoc.value = false
  }
}

async function xacNhanDatHang() {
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

  try {
    const khoaIdempotency = typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID()
      : `idemp-${Date.now()}-${Math.random().toString(36).substring(2, 9)}`

    const payload = {
      khoaIdempotency,
      hoTenNguoiNhan: hoTen.value.trim(),
      soDienThoai: sdtChuanHoa,
      tinhThanhId: Number(tinhThanhId.value),
      phuongXaId: Number(phuongXaId.value),
      diaChiChiTiet: diaChiChiTiet.value.trim(),
      ghiChuGiaoHang: ghiChuGiaoHang.value.trim(),
      quoteToken: thongTinBaoGia.value.quoteToken,
      tongCodXacNhan: tongCod.value,
      maKhuyenMai: gioHangStore.thongTinVoucher?.maKhuyenMai || null,
      phuongThucThanhToan: phuongThucThanhToan.value,
      danhSachDongHang: gioHangStore.danhSachMuc.map((m) => ({
        bienTheId: m.bienTheId,
        soLuong: m.soLuong,
      })),
    }

    const res = await goiApi('/cong-khai/don-hang', {
      method: 'POST',
      body: JSON.stringify(payload),
    })

    if (res?.duLieu?.maDonHang) {
      // Đặt hàng thành công!
      const billToken = res.duLieu.billToken || ''
      const maDonHang = res.duLieu.maDonHang
      gioHangStore.lamTrongGio()
      gioHangStore.goBoVoucher()

      if (phuongThucThanhToan.value === 'VNPAY') {
        try {
          const vnpayRes = await goiApi('/cong-khai/thanh-toan/vnpay/tao-url', {
            method: 'POST',
            body: JSON.stringify({ maDonHang }),
          })
          if (vnpayRes?.duLieu?.paymentUrl) {
            window.location.href = vnpayRes.duLieu.paymentUrl
            return
          }
        } catch (vnpayErr) {
          console.error('Lỗi chuyển cổng VNPay:', vnpayErr)
        }
      }

      router.push({
        path: '/tra-cuu-don-hang',
        query: {
          token: billToken,
          maDonHang: maDonHang,
          datThanhCong: 'true',
        },
      })
    }
  } catch (err) {
    if (err instanceof LoiApi && err.maTrangThai === 409) {
      xungDotGiaCuoc.value = true
      thongBaoLoi.value = err.message || 'Cước vận chuyển hoặc giá sản phẩm đã được cập nhật lại theo tồn kho thực tế. Vui lòng kiểm tra lại tổng tiền trước khi xác nhận.'
      // Tự động tính cước lại
      await tinhPhiVanChuyen()
    } else {
      thongBaoLoi.value = err.message || 'Không thể tạo đơn hàng. Vui lòng kiểm tra lại thông tin.'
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
  }
})
</script>

<template>
  <main class="thanh-toan py-5">
    <div class="container">
      <!-- Breadcrumb -->
      <nav aria-label="breadcrumb" class="mb-4">
        <ol class="breadcrumb small">
          <li class="breadcrumb-item">
            <RouterLink to="/" class="text-muted text-decoration-none">Trang chủ</RouterLink>
          </li>
          <li class="breadcrumb-item">
            <RouterLink to="/gio-hang" class="text-muted text-decoration-none">Giỏ hàng</RouterLink>
          </li>
          <li class="breadcrumb-item active text-dark" aria-current="page">
            Đặt hàng COD
          </li>
        </ol>
      </nav>

      <h1 class="h3 fw-bold mb-4 tieu-de-trang">Thông tin giao nhận & Đặt hàng COD</h1>

      <div class="row g-4">
        <!-- Cột Form nhập địa chỉ giao hàng -->
        <div class="col-12 col-lg-7">
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4">
            <h2 class="h5 fw-bold mb-3 d-flex align-items-center gap-2 text-dark">
              <MapPin :size="20" class="text-success" />
              <span>Địa chỉ nhận hàng (Không cần đăng nhập)</span>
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
                  <label class="form-label fw-bold small text-muted">Họ và tên người nhận: *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white text-muted">
                      <User :size="16" />
                    </span>
                    <input
                      v-model="hoTen"
                      type="text"
                      class="form-control"
                      placeholder="Nguyễn Văn A"
                      required
                    />
                  </div>
                </div>

                <!-- Số điện thoại -->
                <div class="col-12 col-md-6">
                  <label class="form-label fw-bold small text-muted">Số điện thoại di động: *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white text-muted">
                      <Phone :size="16" />
                    </span>
                    <input
                      v-model="soDienThoai"
                      type="tel"
                      class="form-control"
                      placeholder="0987654321 (10 chữ số)"
                      maxlength="10"
                      required
                    />
                  </div>
                  <small class="text-muted" style="font-size: 0.72rem;">
                    Bưu tá sẽ gọi số này trước khi giao hàng và nhận tiền COD.
                  </small>
                </div>

                <!-- Tỉnh / Thành phố -->
                <div class="col-12 col-md-6">
                  <label class="form-label fw-bold small text-muted">Tỉnh / Thành phố: *</label>
                  <select
                    v-model="tinhThanhId"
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
                  <label class="form-label fw-bold small text-muted">Phường / Xã: *</label>
                  <select
                    v-model="phuongXaId"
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
                  <label class="form-label fw-bold small text-muted">
                    Địa chỉ chi tiết (Số nhà, tên đường, ngõ xóm): *
                  </label>
                  <input
                    v-model="diaChiChiTiet"
                    type="text"
                    class="form-control"
                    placeholder="VD: 12 Lê Đại Hành, Tổ 3"
                    required
                  />
                </div>

                <!-- Ghi chú giao hàng -->
                <div class="col-12">
                  <label class="form-label fw-bold small text-muted">Ghi chú cho shipper (Tùy chọn):</label>
                  <textarea
                    v-model="ghiChuGiaoHang"
                    class="form-control"
                    rows="2"
                    placeholder="VD: Giao giờ hành chính, gọi trước 15 phút..."
                  ></textarea>
                </div>
              </div>
            </form>
          </div>

          <!-- Phương thức thanh toán (COD & VNPay Sandbox từ Fitfood) -->
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4">
            <h2 class="h6 fw-bold mb-3 d-flex align-items-center gap-2 text-dark">
              <CreditCard :size="18" class="text-success" />
              <span>Phương thức thanh toán</span>
            </h2>

            <div class="d-flex flex-column gap-3">
              <!-- Lựa chọn 1: COD -->
              <div
                :class="['p-3 border rounded-3 cursor-pointer transition-all', phuongThucThanhToan === 'COD' ? 'border-success bg-white shadow-sm' : 'bg-light']"
                @click="phuongThucThanhToan = 'COD'"
              >
                <div class="d-flex align-items-start gap-3">
                  <input
                    type="radio"
                    name="pttt"
                    id="cod"
                    value="COD"
                    v-model="phuongThucThanhToan"
                    class="form-check-input mt-1"
                  />
                  <label for="cod" class="form-check-label w-100 cursor-pointer">
                    <div class="d-flex align-items-center justify-content-between">
                      <span class="fw-bold">Thanh toán tiền mặt khi nhận hàng (COD)</span>
                      <span class="badge bg-success">Phổ biến</span>
                    </div>
                    <small class="text-muted d-block mt-1">
                      Quý khách thanh toán tiền mặt trực tiếp cho bưu tá khi nhận và đồng kiểm kiện hàng đặc sản NutriDaLat.
                    </small>
                  </label>
                </div>
              </div>

              <!-- Lựa chọn 2: VNPay Sandbox -->
              <div
                :class="['p-3 border rounded-3 cursor-pointer transition-all', phuongThucThanhToan === 'VNPAY' ? 'border-primary bg-white shadow-sm' : 'bg-light']"
                @click="phuongThucThanhToan = 'VNPAY'"
              >
                <div class="d-flex align-items-start gap-3">
                  <input
                    type="radio"
                    name="pttt"
                    id="vnpay"
                    value="VNPAY"
                    v-model="phuongThucThanhToan"
                    class="form-check-input mt-1"
                  />
                  <label for="vnpay" class="form-check-label w-100 cursor-pointer">
                    <div class="d-flex align-items-center justify-content-between">
                      <span class="fw-bold text-primary">Thanh toán Online qua VNPAY Sandbox</span>
                      <span class="badge bg-primary">Khuyên dùng</span>
                    </div>
                    <small class="text-muted d-block mt-1">
                      Thanh toán tức thì bảo mật qua quét mã VNPAY-QR, Thẻ ATM nội địa hoặc thẻ Quốc tế (Visa / Mastercard).
                    </small>
                  </label>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Cột Tóm tắt đơn hàng & Cước vận chuyển Real-time -->
        <div class="col-12 col-lg-5">
          <div class="card border-0 shadow-sm card-bo-goc p-4 bg-light position-sticky" style="top: 90px;">
            <h2 class="h5 fw-bold mb-3 tieu-de-trang">Kiểm tra kiện hàng</h2>

            <!-- Danh sách rút gọn các sản phẩm -->
            <div class="d-flex flex-column gap-2 mb-3 max-h-240 overflow-auto pe-1">
              <div
                v-for="item in gioHangStore.danhSachMuc"
                :key="item.bienTheId"
                class="d-flex align-items-center justify-content-between py-2 border-bottom"
              >
                <div class="d-flex align-items-center gap-2">
                  <img
                    :src="item.anhDaiDien || 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=100&q=80'"
                    class="rounded object-fit-cover"
                    style="width: 44px; height: 44px;"
                    alt=""
                  />
                  <div>
                    <div class="fw-bold small text-truncate" style="max-width: 170px;">
                      {{ item.tenSanPham }}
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
              <span class="text-muted">Tổng tiền hàng:</span>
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
                <span>Cước vận chuyển:</span>
              </span>
              <div>
                <span v-if="dangTinhCuoc" class="spinner-border spinner-border-sm text-success" role="status"></span>
                <strong v-else-if="thongTinBaoGia" class="text-success">
                  {{ dinhDangTienVnd(thongTinBaoGia.phiVanChuyen) }}
                </strong>
                <span v-else class="text-muted small fst-italic">Hãy chọn địa chỉ</span>
              </div>
            </div>

            <!-- Ước tính thời gian giao -->
            <div v-if="thongTinBaoGia" class="d-flex align-items-center gap-1 text-muted small mb-2 bg-white p-2 rounded border">
              <Clock :size="14" class="text-success flex-shrink-0" />
              <span>
                Thời gian giao dự kiến: <strong>{{ thongTinBaoGia.soNgayMin }} - {{ thongTinBaoGia.soNgayMax }} ngày làm việc</strong>.
              </span>
            </div>

            <hr class="my-3" />

            <!-- Tổng tiền thanh toán -->
            <div class="d-flex justify-content-between align-items-baseline mb-4">
              <span class="fw-bold">{{ phuongThucThanhToan === 'VNPAY' ? 'Tổng thanh toán VNPay:' : 'Tổng tiền COD nhận hàng:' }}</span>
              <span class="h3 fw-bold text-success mb-0">
                {{ dinhDangTienVnd(tongCod) }}
              </span>
            </div>

            <!-- Nút bấm chốt đơn -->
            <button
              type="button"
              class="btn nut-chinh w-100 py-3 fw-bold d-inline-flex align-items-center justify-content-center gap-2 shadow"
              :disabled="dangGuiDon || dangTinhCuoc || !thongTinBaoGia"
              @click="xacNhanDatHang"
            >
              <span v-if="dangGuiDon" class="spinner-border spinner-border-sm" role="status"></span>
              <CheckCircle2 v-else :size="20" />
              <span v-if="dangGuiDon">Đang xử lý đơn hàng...</span>
              <span v-else-if="phuongThucThanhToan === 'VNPAY'">Thanh Toán VNPay ({{ dinhDangTienVnd(tongCod) }})</span>
              <span v-else>Xác nhận Đặt Hàng COD</span>
            </button>

            <div class="text-center mt-3">
              <small class="text-muted" style="font-size: 0.75rem;">
                Nhân viên chăm sóc khách hàng NutriDaLat sẽ liên hệ qua điện thoại để xác nhận đơn và tiến hành đóng gói.
              </small>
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
</style>
