<script setup>
import { ref, onMounted } from 'vue'
import {
  TrendingUp,
  ShoppingBag,
  DollarSign,
  Package,
  Users,
  CheckCircle2,
  XCircle,
  Clock,
  RefreshCw,
  Award,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'

const dangTai = ref(false)
const thongBaoLoi = ref('')
const kyDuocChon = ref('thang')
const duLieuBaoCao = ref(null)

const cacKy = [
  { ma: 'ngay', ten: 'Hôm nay' },
  { ma: 'tuan', ten: '7 ngày qua' },
  { ma: 'thang', ten: 'Tháng này' },
  { ma: 'nam', ten: 'Năm nay' },
]

async function taiBaoCao(ky = kyDuocChon.value) {
  kyDuocChon.value = ky
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const res = await goiApi(`/quan-tri/thong-ke?ky=${ky}`)
    duLieuBaoCao.value = res?.duLieu || null
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải báo cáo thống kê doanh thu'
  } finally {
    dangTai.value = false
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

function dinhDangNgayNgan(chuoiNgay) {
  if (!chuoiNgay) return ''
  const parts = chuoiNgay.split('-')
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}`
  }
  return chuoiNgay
}

function dinhDangGioPhut(isoString) {
  if (!isoString) return ''
  try {
    const d = new Date(isoString)
    return d.toLocaleDateString('vi-VN', {
      day: '2-digit',
      month: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    })
  } catch (e) {
    return isoString
  }
}

onMounted(() => {
  taiBaoCao()
})
</script>

<template>
  <div class="bao-cao-thong-ke">
    <!-- Thanh điều hướng kỳ báo cáo -->
    <div class="card border-0 shadow-sm p-3 mb-4 rounded-3 bg-white">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-2">
          <TrendingUp :size="22" class="text-success" />
          <div>
            <h5 class="fw-bold mb-0 text-success">Báo Cáo Doanh Thu & Thống Kê Bán Hàng</h5>
            <small class="text-muted" v-if="duLieuBaoCao">
              Khoảng thời gian: <strong>{{ duLieuBaoCao.tuNgay }}</strong> đến <strong>{{ duLieuBaoCao.denNgay }}</strong>
            </small>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2">
          <div class="btn-group btn-group-sm" role="group">
            <button
              v-for="k in cacKy"
              :key="k.ma"
              type="button"
              class="btn"
              :class="kyDuocChon === k.ma ? 'btn-success text-white fw-bold' : 'btn-outline-secondary'"
              :disabled="dangTai"
              @click="taiBaoCao(k.ma)"
            >
              {{ k.ten }}
            </button>
          </div>

          <button
            type="button"
            class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1"
            :disabled="dangTai"
            @click="taiBaoCao(kyDuocChon)"
          >
            <RefreshCw :size="15" :class="{ 'spin-animation': dangTai }" />
            <span>Tải lại</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Thông báo lỗi nếu có -->
    <div v-if="thongBaoLoi" class="alert alert-danger mb-4">
      {{ thongBaoLoi }}
    </div>

    <!-- Loading spinner -->
    <div v-if="dangTai" class="text-center py-5">
      <div class="spinner-border text-success" role="status"></div>
      <p class="text-muted mt-2">Đang tổng hợp số liệu doanh thu và đơn hàng...</p>
    </div>

    <!-- Nội dung thống kê khi có dữ liệu -->
    <div v-else-if="duLieuBaoCao">
      <!-- 4 Thẻ KPI chính -->
      <div class="row g-3 mb-4">
        <!-- Doanh thu -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="card h-100 border-0 shadow-sm p-3 rounded-3 the-kpi the-doanh-thu">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-bold">TỔNG DOANH THU</span>
              <div class="bieu-tuong-kpi bg-success-subtle text-success p-2 rounded-circle">
                <DollarSign :size="20" />
              </div>
            </div>
            <div class="fs-4 fw-bold text-success mb-1">
              {{ dinhDangTienVnd(duLieuBaoCao.tongDoanhThu) }}
            </div>
            <div class="small text-muted">
              Đơn vị: VNĐ thực thu từ đơn hoàn thành
            </div>
          </div>
        </div>

        <!-- Tổng đơn hàng -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="card h-100 border-0 shadow-sm p-3 rounded-3 the-kpi">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-bold">TỔNG ĐƠN HÀNG</span>
              <div class="bieu-tuong-kpi bg-primary-subtle text-primary p-2 rounded-circle">
                <ShoppingBag :size="20" />
              </div>
            </div>
            <div class="fs-4 fw-bold text-dark mb-1">
              {{ duLieuBaoCao.tongDonHang }}
            </div>
            <div class="small text-muted">
              {{ duLieuBaoCao.donHoanThanh }} hoàn thành • {{ duLieuBaoCao.donChoXacNhan }} chờ duyệt
            </div>
          </div>
        </div>

        <!-- Sản phẩm đã bán -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="card h-100 border-0 shadow-sm p-3 rounded-3 the-kpi">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-bold">SẢN PHẨM ĐÃ BÁN</span>
              <div class="bieu-tuong-kpi bg-warning-subtle text-warning-emphasis p-2 rounded-circle">
                <Package :size="20" />
              </div>
            </div>
            <div class="fs-4 fw-bold text-dark mb-1">
              {{ duLieuBaoCao.tongSanPhamDaBan }}
            </div>
            <div class="small text-muted">
              Đóng gói đặc sản Đà Lạt chất lượng cao
            </div>
          </div>
        </div>

        <!-- Khách hàng mua sắm -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="card h-100 border-0 shadow-sm p-3 rounded-3 the-kpi">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-bold">KHÁCH HÀNG</span>
              <div class="bieu-tuong-kpi bg-info-subtle text-info p-2 rounded-circle">
                <Users :size="20" />
              </div>
            </div>
            <div class="fs-4 fw-bold text-dark mb-1">
              {{ duLieuBaoCao.soKhachHang }}
            </div>
            <div class="small text-muted">
              Tỷ lệ hủy: {{ duLieuBaoCao.donDaHuy }} đơn ({{ duLieuBaoCao.tongDonHang ? Math.round((duLieuBaoCao.donDaHuy / duLieuBaoCao.tongDonHang) * 100) : 0 }}%)
            </div>
          </div>
        </div>
      </div>

      <!-- Biểu đồ phân bổ doanh thu theo ngày & Trạng thái đơn -->
      <div class="row g-4 mb-4">
        <!-- Biểu đồ cột phân bổ doanh thu -->
        <div class="col-12 col-lg-8">
          <div class="card border-0 shadow-sm p-3 p-md-4 rounded-3 h-100 bg-white">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <div>
                <h6 class="fw-bold mb-1">Biểu Đồ Doanh Thu Theo Ngày</h6>
                <small class="text-muted">Doanh thu thu về từ các đơn hàng hoàn tất</small>
              </div>
              <span class="badge bg-success-subtle text-success">
                Đỉnh: {{ dinhDangTienVnd(duLieuBaoCao.doanhThuCaoNhatNgay) }}
              </span>
            </div>

            <!-- Khung vẽ biểu đồ cột thuần CSS -->
            <div class="khung-bieu-do pt-4 pb-2">
              <div class="truc-bieu-do d-flex align-items-end justify-content-between gap-1">
                <div
                  v-for="item in duLieuBaoCao.bieuDoDoanhThu"
                  :key="item.ngay"
                  class="cot-bao-cao text-center position-relative flex-grow-1"
                >
                  <!-- Tooltip giá trị khi hover -->
                  <div class="chu-thich-hover shadow-sm">
                    <div class="fw-bold">{{ dinhDangTienVnd(item.doanhThu) }}</div>
                    <div class="extra-small">{{ item.soDonHang }} đơn • {{ item.ngay }}</div>
                  </div>

                  <!-- Thanh cột doanh thu -->
                  <div
                    class="thanh-cot mx-auto rounded-top"
                    :style="{ height: Math.max(item.phanTramCot, 6) + '%' }"
                    :class="item.doanhThu > 0 ? 'thanh-co-doanh-thu' : 'thanh-khong-doanh-thu'"
                  ></div>

                  <!-- Nhãn ngày ở chân -->
                  <div class="nhan-ngay text-muted extra-small mt-2 text-truncate">
                    {{ dinhDangNgayNgan(item.ngay) }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Tỷ lệ trạng thái đơn hàng -->
        <div class="col-12 col-lg-4">
          <div class="card border-0 shadow-sm p-3 p-md-4 rounded-3 h-100 bg-white">
            <h6 class="fw-bold mb-3">Tỷ Lệ Xử Lý Đơn Hàng</h6>

            <div class="d-flex flex-column gap-3 mb-4">
              <!-- Hoàn thành -->
              <div>
                <div class="d-flex justify-content-between small mb-1">
                  <span class="text-success fw-bold">Giao thành công</span>
                  <span class="fw-bold">{{ duLieuBaoCao.donHoanThanh }} đơn</span>
                </div>
                <div class="progress" style="height: 8px;">
                  <div
                    class="progress-bar bg-success"
                    :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donHoanThanh / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                  ></div>
                </div>
              </div>

              <!-- Đang xử lý / giao hàng -->
              <div>
                <div class="d-flex justify-content-between small mb-1">
                  <span class="text-primary fw-bold">Đang đóng gói & giao hàng</span>
                  <span class="fw-bold">{{ duLieuBaoCao.donDangXuLy }} đơn</span>
                </div>
                <div class="progress" style="height: 8px;">
                  <div
                    class="progress-bar bg-primary"
                    :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donDangXuLy / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                  ></div>
                </div>
              </div>

              <!-- Chờ xác nhận -->
              <div>
                <div class="d-flex justify-content-between small mb-1">
                  <span class="text-warning-emphasis fw-bold">Chờ gọi điện xác nhận</span>
                  <span class="fw-bold">{{ duLieuBaoCao.donChoXacNhan }} đơn</span>
                </div>
                <div class="progress" style="height: 8px;">
                  <div
                    class="progress-bar bg-warning"
                    :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donChoXacNhan / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                  ></div>
                </div>
              </div>

              <!-- Đã hủy -->
              <div>
                <div class="d-flex justify-content-between small mb-1">
                  <span class="text-danger fw-bold">Đã hủy đơn</span>
                  <span class="fw-bold">{{ duLieuBaoCao.donDaHuy }} đơn</span>
                </div>
                <div class="progress" style="height: 8px;">
                  <div
                    class="progress-bar bg-danger"
                    :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donDaHuy / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                  ></div>
                </div>
              </div>
            </div>

            <div class="p-3 bg-light rounded-3 small">
              <div class="fw-bold text-success mb-1">📌 Đánh giá vận hành:</div>
              <div class="text-muted">
                Tỷ lệ hoàn thành đơn đạt {{ duLieuBaoCao.tongDonHang ? Math.round((duLieuBaoCao.donHoanThanh / duLieuBaoCao.tongDonHang) * 100) : 0 }}%. Hệ thống đóng gói và gọi điện xác nhận vận hành ổn định.
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Top 5 Sản Phẩm Bán Chạy & Đơn Hàng Gần Đây -->
      <div class="row g-4">
        <!-- Top sản phẩm bán chạy -->
        <div class="col-12 col-lg-6">
          <div class="card border-0 shadow-sm p-3 p-md-4 rounded-3 h-100 bg-white">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <h6 class="fw-bold mb-0 d-flex align-items-center gap-2">
                <Award :size="18" class="text-warning" />
                <span>Top 5 Sản Phẩm Bán Chạy Nhất</span>
              </h6>
              <span class="small text-muted">Số lượng bán ra</span>
            </div>

            <div class="table-responsive">
              <table class="table table-hover align-middle mb-0">
                <thead class="table-light small">
                  <tr>
                    <th style="width: 40px;">#</th>
                    <th>Tên sản phẩm</th>
                    <th class="text-center">Số lượng</th>
                    <th class="text-end">Doanh thu</th>
                  </tr>
                </thead>
                <tbody class="small">
                  <tr v-for="(sp, idx) in duLieuBaoCao.topSanPham" :key="sp.sanPhamId">
                    <td>
                      <span
                        class="badge rounded-circle p-1 d-inline-flex align-items-center justify-content-center"
                        style="width: 24px; height: 24px;"
                        :class="idx === 0 ? 'bg-warning text-dark fw-bold' : idx === 1 ? 'bg-secondary text-white' : idx === 2 ? 'bg-bronze text-white' : 'bg-light text-muted'"
                      >
                        {{ idx + 1 }}
                      </span>
                    </td>
                    <td>
                      <div class="fw-bold text-dark">{{ sp.tenSanPham }}</div>
                      <div class="extra-small text-muted">{{ sp.quyCach }}</div>
                    </td>
                    <td class="text-center fw-bold text-success">{{ sp.soLuongBan }} gói/hộp</td>
                    <td class="text-end fw-bold">{{ dinhDangTienVnd(sp.doanhThu) }}</td>
                  </tr>
                  <tr v-if="!duLieuBaoCao.topSanPham || duLieuBaoCao.topSanPham.length === 0">
                    <td colspan="4" class="text-center text-muted py-3">Chưa có dữ liệu sản phẩm trong kỳ</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- Đơn hàng phát sinh gần nhất -->
        <div class="col-12 col-lg-6">
          <div class="card border-0 shadow-sm p-3 p-md-4 rounded-3 h-100 bg-white">
            <h6 class="fw-bold mb-3">Đơn Hàng Gần Đây Trong Kỳ</h6>
            <div class="table-responsive">
              <table class="table table-hover align-middle mb-0">
                <thead class="table-light small">
                  <tr>
                    <th>Mã đơn</th>
                    <th>Người nhận</th>
                    <th class="text-end">Tổng tiền</th>
                    <th class="text-center">Trạng thái</th>
                  </tr>
                </thead>
                <tbody class="small">
                  <tr v-for="don in duLieuBaoCao.donHangGanDay" :key="don.id">
                    <td>
                      <span class="fw-bold font-monospace text-primary">{{ don.maDonHang }}</span>
                      <div class="extra-small text-muted">{{ dinhDangGioPhut(don.createdAt) }}</div>
                    </td>
                    <td>
                      <div class="fw-bold">{{ don.hoTenNguoiNhan }}</div>
                      <div class="extra-small text-muted">{{ don.soDienThoai }}</div>
                    </td>
                    <td class="text-end fw-bold text-dark">{{ dinhDangTienVnd(don.tongCod) }}</td>
                    <td class="text-center">
                      <span class="badge" :class="layMauTrangThai(don.trangThai)">
                        {{ don.trangThai }}
                      </span>
                    </td>
                  </tr>
                  <tr v-if="!duLieuBaoCao.donHangGanDay || duLieuBaoCao.donHangGanDay.length === 0">
                    <td colspan="4" class="text-center text-muted py-3">Chưa có đơn hàng nào</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.the-kpi {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.the-kpi:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08) !important;
}

.the-doanh-thu {
  border-left: 4px solid #244f38 !important;
}

.khung-bieu-do {
  height: 220px;
}

.truc-bieu-do {
  height: 100%;
  border-bottom: 2px solid #e9ecef;
}

.cot-bao-cao {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  cursor: pointer;
}

.thanh-cot {
  width: 65%;
  max-width: 32px;
  min-height: 8px;
  transition: height 0.4s ease, opacity 0.2s ease;
}

.thanh-co-doanh-thu {
  background: linear-gradient(180deg, #2ecc71, #244f38);
}

.thanh-khong-doanh-thu {
  background-color: #e9ecef;
}

.cot-bao-cao:hover .thanh-cot {
  opacity: 0.85;
  filter: brightness(1.1);
}

.chu-thich-hover {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background-color: #212529;
  color: #fff;
  padding: 6px 10px;
  border-radius: 6px;
  font-size: 0.72rem;
  white-space: nowrap;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.2s ease, transform 0.2s ease;
  z-index: 10;
  margin-bottom: 6px;
}

.cot-bao-cao:hover .chu-thich-hover {
  opacity: 1;
  transform: translateX(-50%) translateY(-4px);
}

.extra-small {
  font-size: 0.72rem;
}

.bg-bronze {
  background-color: #cd7f32;
}

.spin-animation {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  100% {
    transform: rotate(360deg);
  }
}
</style>
