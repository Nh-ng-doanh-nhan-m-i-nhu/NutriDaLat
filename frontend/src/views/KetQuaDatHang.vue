<script setup>
import { ref, onMounted, watch } from 'vue'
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
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'

const route = useRoute()
const router = useRouter()

const tokenTraCuu = ref(route.query.token || '')
const maDonHangQuery = ref(route.query.maDonHang || '')
const laDatThanhCong = ref(route.query.datThanhCong === 'true')

const donHang = ref(null)
const dangTai = ref(false)
const thongBaoLoi = ref('')
const daSaoChep = ref(false)

// Trạng thái modal gửi nhận xét (D-03)
const moModalNhanXet = ref(false)
const chiTietNhanXetDuocChon = ref(null)
const soDienThoaiXacMinh = ref('')
const noiDungNhanXet = ref('')
const dangGuiNhanXet = ref(false)
const loiNhanXet = ref('')
const nhanXetThanhCong = ref(false)

async function traCuuDonHang(token) {
  if (!token) return
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const res = await goiApi(`/cong-khai/don-hang/tra-cuu?token=${encodeURIComponent(token)}`)
    if (res?.duLieu) {
      donHang.value = res.duLieu
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không tìm thấy thông tin đơn hàng hoặc liên kết đã hết hiệu lực.'
  } finally {
    dangTai.value = false
  }
}

function saoChepLienKet() {
  const url = window.location.href
  navigator.clipboard.writeText(url)
  daSaoChep.value = true
  setTimeout(() => {
    daSaoChep.value = false
  }, 2500)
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
      // Tải lại bill để cập nhật token đã tiêu thụ
      traCuuDonHang(tokenTraCuu.value)
    }, 2000)
  } catch (err) {
    loiNhanXet.value = err.message || 'Không thể gửi nhận xét. Vui lòng kiểm tra lại số điện thoại.'
  } finally {
    dangGuiNhanXet.value = false
  }
}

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
  if (tokenTraCuu.value) {
    traCuuDonHang(tokenTraCuu.value)
  }
})
</script>

<template>
  <main class="tra-cuu-bill py-5">
    <div class="container" style="max-width: 850px;">
      <!-- Banner chúc mừng nếu vừa đặt xong -->
      <div
        v-if="laDatThanhCong"
        class="alert alert-success d-flex align-items-center gap-3 p-4 card-bo-goc shadow-sm mb-4"
        role="alert"
      >
        <CheckCircle2 :size="36" class="text-success flex-shrink-0" />
        <div>
          <h2 class="h5 fw-bold mb-1 text-success">Đặt hàng COD thành công!</h2>
          <p class="mb-0 small text-muted">
            Cảm ơn quý khách đã tin chọn đặc sản NutriDaLat. Nhân viên bán hàng sẽ gọi điện thoại xác nhận đơn
            và tiến hành xuất kho trong thời gian sớm nhất.
          </p>
        </div>
      </div>

      <!-- Ô tìm kiếm token nếu chưa có trong URL -->
      <div v-if="!tokenTraCuu" class="card border-0 shadow-sm card-bo-goc p-4 mb-4">
        <h2 class="h5 fw-bold mb-2 text-dark">Tra cứu phiếu giao hàng (Bill)</h2>
        <p class="text-muted small mb-3">
          Nhập mã bảo mật Token được cung cấp khi bạn đặt hàng thành công để xem chi tiết đơn.
        </p>
        <div class="input-group">
          <input
            v-model="tokenTraCuu"
            type="text"
            class="form-control"
            placeholder="Dán mã Token tra cứu (32 bytes hex)..."
            @keyup.enter="traCuuDonHang(tokenTraCuu)"
          />
          <button
            class="btn nut-chinh px-4"
            type="button"
            :disabled="!tokenTraCuu"
            @click="traCuuDonHang(tokenTraCuu)"
          >
            Tra cứu
          </button>
        </div>
      </div>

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

      <!-- Giao diện Phiếu giao hàng (Bill Công Khai) -->
      <div v-else-if="donHang" class="card border-0 shadow-sm card-bo-goc overflow-hidden">
        <!-- Header của Bill -->
        <div class="p-4 bg-light border-bottom d-flex align-items-center justify-content-between flex-wrap gap-3">
          <div>
            <span class="text-muted small d-block">Mã đơn hàng:</span>
            <span class="h4 fw-bold text-success mb-0">{{ donHang.maDonHang }}</span>
          </div>
          <div class="d-flex align-items-center gap-2">
            <span class="badge py-2 px-3 rounded-pill" :class="layMauTrangThai(donHang.trangThai)">
              {{ layTenTrangThai(donHang.trangThai) }}
            </span>
            <button
              type="button"
              class="btn btn-sm btn-outline-secondary d-inline-flex align-items-center gap-1"
              @click="saoChepLienKet"
            >
              <Check v-if="daSaoChep" :size="16" class="text-success" />
              <Share2 v-else :size="16" />
              <span>{{ daSaoChep ? 'Đã sao chép' : 'Chia sẻ' }}</span>
            </button>
          </div>
        </div>

        <div class="p-4">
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
                  <th v-if="donHang.trangThai === 'GIAO_THANH_CONG'" class="text-center" style="width: 130px;">Đánh giá</th>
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
                  <td v-if="donHang.trangThai === 'GIAO_THANH_CONG'" class="text-center">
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

          <!-- Tóm tắt thanh toán COD -->
          <div class="bg-light p-3 card-bo-goc">
            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Tiền hàng:</span>
              <span>{{ dinhDangTienVnd(donHang.tienHang) }}</span>
            </div>
            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Phí vận chuyển:</span>
              <span>{{ dinhDangTienVnd(donHang.phiVanChuyen) }}</span>
            </div>
            <hr class="my-2" />
            <div class="d-flex justify-content-between align-items-baseline">
              <span class="fw-bold h6 mb-0">Tổng tiền thu hộ (COD):</span>
              <span class="h4 fw-bold text-success mb-0">{{ dinhDangTienVnd(donHang.tongCod) }}</span>
            </div>
          </div>
        </div>

        <div class="p-3 bg-white border-top text-center text-muted small">
          Đơn hàng được bảo vệ bởi hệ thống Antigravity NutriDaLat. Cảm ơn quý khách!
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
                  placeholder="Hương vị thơm ngon, đóng gói cẩn thận, trà rất đậm đà..."
                ></textarea>
              </div>

              <div class="d-flex justify-content-end gap-2">
                <button
                  type="button"
                  class="btn btn-outline-secondary"
                  @click="moModalNhanXet = false"
                >
                  Hủy
                </button>
                <button
                  type="button"
                  class="btn nut-chinh px-4"
                  :disabled="dangGuiNhanXet"
                  @click="guiNhanXet"
                >
                  <span v-if="dangGuiNhanXet" class="spinner-border spinner-border-sm me-1"></span>
                  <span>Gửi nhận xét</span>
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

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
}

.nut-chinh:hover:not(:disabled) {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}
</style>
