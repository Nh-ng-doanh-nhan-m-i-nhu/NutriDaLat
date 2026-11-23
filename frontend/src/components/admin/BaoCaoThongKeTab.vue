<script setup>
import { ref, onMounted } from 'vue'
import {
  TrendingUp,
  ShoppingBag,
  DollarSign,
  Package,
  Users,
  CheckCircle2,
  AlertCircle,
  Clock,
  RefreshCw,
  Award,
  ArrowUpRight,
  Calendar,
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

function layClassTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'admin-badge-warning'
    case 'DANG_CHUAN_BI': return 'admin-badge-info'
    case 'DANG_GIAO': return 'admin-badge-info'
    case 'GIAO_THANH_CONG': return 'admin-badge-success'
    case 'GIAO_THAT_BAI': return 'admin-badge-warning'
    case 'CHO_HOAN_HANG': return 'admin-badge-warning'
    case 'DA_HOAN_HANG': return 'admin-badge-neutral'
    case 'DA_HUY': return 'admin-badge-error'
    default: return 'admin-badge-neutral'
  }
}

function layNhanTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'Chờ duyệt'
    case 'DANG_CHUAN_BI': return 'Đang đóng gói'
    case 'DANG_GIAO': return 'Đang giao COD'
    case 'GIAO_THANH_CONG': return 'Thành công'
    case 'GIAO_THAT_BAI': return 'Giao thất bại'
    case 'CHO_HOAN_HANG': return 'Chờ hoàn'
    case 'DA_HOAN_HANG': return 'Đã hoàn'
    case 'DA_HUY': return 'Đã hủy'
    default: return trangThai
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
    <!-- Header điều hướng kỳ báo cáo -->
    <div class="admin-card p-3 p-md-4 mb-4">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-3">
          <div class="report-icon-header">
            <TrendingUp :size="24" />
          </div>
          <div>
            <h5 class="fw-bold mb-1" style="color: var(--ad-primary);">Báo Cáo Doanh Thu & Hiệu Quả Bán Hàng</h5>
            <div class="text-muted small" v-if="duLieuBaoCao">
              Dữ liệu chu kỳ: <strong>{{ duLieuBaoCao.tuNgay }}</strong> đến <strong>{{ duLieuBaoCao.denNgay }}</strong>
            </div>
            <div class="text-muted small" v-else>
              Tổng hợp hiệu suất kinh doanh đặc sản Đà Lạt theo thời gian thực
            </div>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2 flex-wrap">
          <!-- Bộ nút chọn chu kỳ báo cáo -->
          <div class="admin-button-group" role="group" aria-label="Kỳ thống kê">
            <button
              v-for="k in cacKy"
              :key="k.ma"
              type="button"
              class="admin-btn-pill"
              :aria-pressed="kyDuocChon === k.ma"
              :disabled="dangTai"
              @click="taiBaoCao(k.ma)"
            >
              {{ k.ten }}
            </button>
          </div>

          <button
            type="button"
            class="admin-btn admin-btn-secondary"
            :disabled="dangTai"
            @click="taiBaoCao(kyDuocChon)"
            title="Tải lại số liệu"
          >
            <RefreshCw :size="15" :class="{ 'spin-animation': dangTai }" />
            <span class="d-none d-sm-inline">Tải lại</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Thông báo lỗi nếu có -->
    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-4 border-0 shadow-sm rounded-3">
      <AlertCircle :size="18" class="text-danger flex-shrink-0" />
      <span class="small fw-semibold">{{ thongBaoLoi }}</span>
    </div>

    <!-- Loading spinner -->
    <div v-if="dangTai" class="text-center py-5">
      <div class="spinner-border spinner-border-sm text-success me-2" role="status"></div>
      <span class="text-muted small">Đang tổng hợp số liệu doanh thu và phân tích đơn hàng...</span>
    </div>

    <!-- Nội dung thống kê khi có dữ liệu -->
    <div v-else-if="duLieuBaoCao">
      <!-- 4 Thẻ KPI chính -->
      <div class="row g-3 mb-4">
        <!-- Doanh thu -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">TỔNG DOANH THU THỰC</span>
              <div class="admin-kpi-icon icon-emerald">
                <DollarSign :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value text-success">
              {{ dinhDangTienVnd(duLieuBaoCao.tongDoanhThu) }}
            </div>
            <div class="d-flex align-items-center gap-1 text-muted small mt-1">
              <span class="status-dot status-dot-success"></span>
              <span>Từ các đơn hoàn thành giao COD</span>
            </div>
          </div>
        </div>

        <!-- Tổng đơn hàng -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">TỔNG ĐƠN HÀNG</span>
              <div class="admin-kpi-icon icon-blue">
                <ShoppingBag :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value">
              {{ duLieuBaoCao.tongDonHang }}
            </div>
            <div class="text-muted small mt-1">
              <strong class="text-success">{{ duLieuBaoCao.donHoanThanh }}</strong> hoàn tất • <strong class="text-warning">{{ duLieuBaoCao.donChoXacNhan }}</strong> chờ duyệt
            </div>
          </div>
        </div>

        <!-- Sản phẩm đã bán -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">SẢN PHẨM ĐÃ XUẤT</span>
              <div class="admin-kpi-icon icon-amber">
                <Package :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value">
              {{ duLieuBaoCao.tongSanPhamDaBan }}
            </div>
            <div class="text-muted small mt-1">
              Hộp / gói đặc sản đóng gói xuất kho
            </div>
          </div>
        </div>

        <!-- Khách hàng mua sắm -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">SỐ LƯỢNG KHÁCH HÀNG</span>
              <div class="admin-kpi-icon icon-purple">
                <Users :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value">
              {{ duLieuBaoCao.soKhachHang }}
            </div>
            <div class="text-muted small mt-1">
              Tỷ lệ hủy: <strong class="text-danger">{{ duLieuBaoCao.donDaHuy }} đơn</strong> ({{ duLieuBaoCao.tongDonHang ? Math.round((duLieuBaoCao.donDaHuy / duLieuBaoCao.tongDonHang) * 100) : 0 }}%)
            </div>
          </div>
        </div>
      </div>

      <!-- Biểu đồ phân bổ doanh thu theo ngày & Tỷ lệ xử lý đơn -->
      <div class="row g-4 mb-4">
        <!-- Biểu đồ cột phân bổ doanh thu -->
        <div class="col-12 col-lg-8">
          <div class="admin-card p-3 p-md-4 h-100">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <div>
                <h6 class="fw-bold mb-1" style="color: var(--ad-text-heading);">Biểu Đồ Doanh Thu Theo Ngày</h6>
                <div class="text-muted small">Doanh thu ghi nhận từ đơn hàng hoàn tất thực tế</div>
              </div>
              <span class="admin-badge admin-badge-success">
                Đỉnh: {{ dinhDangTienVnd(duLieuBaoCao.doanhThuCaoNhatNgay) }}
              </span>
            </div>

            <!-- Khung vẽ biểu đồ cột thuần CSS hiện đại -->
            <div class="khung-bieu-do pt-4 pb-2">
              <div class="truc-bieu-do d-flex align-items-end justify-content-between gap-1.5">
                <div
                  v-for="item in duLieuBaoCao.bieuDoDoanhThu"
                  :key="item.ngay"
                  class="cot-bao-cao text-center position-relative flex-grow-1"
                >
                  <!-- Tooltip giá trị khi hover -->
                  <div class="chu-thich-hover shadow-sm">
                    <div class="fw-bold">{{ dinhDangTienVnd(item.doanhThu) }}</div>
                    <div class="extra-small opacity-75">{{ item.soDonHang }} đơn • {{ item.ngay }}</div>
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
          <div class="admin-card p-3 p-md-4 h-100 d-flex flex-column justify-content-between">
            <div>
              <h6 class="fw-bold mb-1" style="color: var(--ad-text-heading);">Tỷ Lệ Xử Lý Đơn Hàng</h6>
              <div class="text-muted small mb-4">Tiến độ luồng fulfillment từ duyệt đến giao</div>

              <div class="d-flex flex-column gap-3 mb-4">
                <!-- Hoàn thành -->
                <div>
                  <div class="d-flex justify-content-between small mb-1">
                    <span class="text-success fw-bold d-flex align-items-center gap-1.5">
                      <span class="status-dot status-dot-success"></span>
                      <span>Giao thành công</span>
                    </span>
                    <span class="fw-bold">{{ duLieuBaoCao.donHoanThanh }} đơn</span>
                  </div>
                  <div class="progress" style="height: 6px; background-color: var(--ad-border-subtle);">
                    <div
                      class="progress-bar"
                      style="background-color: var(--ad-success-text);"
                      :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donHoanThanh / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                    ></div>
                  </div>
                </div>

                <!-- Đang đóng gói & giao hàng -->
                <div>
                  <div class="d-flex justify-content-between small mb-1">
                    <span class="text-primary fw-bold d-flex align-items-center gap-1.5">
                      <span class="status-dot status-dot-info"></span>
                      <span>Đang đóng gói & giao</span>
                    </span>
                    <span class="fw-bold">{{ duLieuBaoCao.donDangXuLy }} đơn</span>
                  </div>
                  <div class="progress" style="height: 6px; background-color: var(--ad-border-subtle);">
                    <div
                      class="progress-bar"
                      style="background-color: var(--ad-info-text);"
                      :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donDangXuLy / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                    ></div>
                  </div>
                </div>

                <!-- Chờ xác nhận -->
                <div>
                  <div class="d-flex justify-content-between small mb-1">
                    <span class="text-warning fw-bold d-flex align-items-center gap-1.5">
                      <span class="status-dot status-dot-warning"></span>
                      <span>Chờ gọi điện xác nhận</span>
                    </span>
                    <span class="fw-bold">{{ duLieuBaoCao.donChoXacNhan }} đơn</span>
                  </div>
                  <div class="progress" style="height: 6px; background-color: var(--ad-border-subtle);">
                    <div
                      class="progress-bar"
                      style="background-color: var(--ad-warning-text);"
                      :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donChoXacNhan / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                    ></div>
                  </div>
                </div>

                <!-- Đã hủy -->
                <div>
                  <div class="d-flex justify-content-between small mb-1">
                    <span class="text-danger fw-bold d-flex align-items-center gap-1.5">
                      <span class="status-dot status-dot-error"></span>
                      <span>Đã hủy đơn</span>
                    </span>
                    <span class="fw-bold">{{ duLieuBaoCao.donDaHuy }} đơn</span>
                  </div>
                  <div class="progress" style="height: 6px; background-color: var(--ad-border-subtle);">
                    <div
                      class="progress-bar"
                      style="background-color: var(--ad-danger-text);"
                      :style="{ width: (duLieuBaoCao.tongDonHang ? (duLieuBaoCao.donDaHuy / duLieuBaoCao.tongDonHang) * 100 : 0) + '%' }"
                    ></div>
                  </div>
                </div>
              </div>
            </div>

            <div class="p-3 rounded-3 small" style="background-color: var(--ad-primary-subtle); border: 1px solid var(--ad-primary-border);">
              <div class="fw-bold mb-1" style="color: var(--ad-primary);">Đánh giá vận hành chu kỳ:</div>
              <div class="text-muted">
                Tỷ lệ hoàn thành đơn đạt {{ duLieuBaoCao.tongDonHang ? Math.round((duLieuBaoCao.donHoanThanh / duLieuBaoCao.tongDonHang) * 100) : 0 }}%. Quy trình gọi điện chốt đơn COD và đóng gói nông sản diễn ra nhịp nhàng.
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Top 5 Sản Phẩm Bán Chạy & Đơn Hàng Gần Đây -->
      <div class="row g-4">
        <!-- Top sản phẩm bán chạy -->
        <div class="col-12 col-lg-6">
          <div class="admin-card p-3 p-md-4 h-100">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <h6 class="fw-bold mb-0 d-flex align-items-center gap-2" style="color: var(--ad-text-heading);">
                <Award :size="18" class="text-warning" />
                <span>Top 5 Sản Phẩm Bán Chạy Nhất</span>
              </h6>
              <span class="small text-muted">Xếp hạng theo sản lượng</span>
            </div>

            <div class="admin-table-container">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th style="width: 44px;">#</th>
                    <th>Tên sản phẩm & Quy cách</th>
                    <th class="text-center">Số lượng</th>
                    <th class="text-end">Doanh thu</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(sp, idx) in duLieuBaoCao.topSanPham" :key="sp.sanPhamId">
                    <td>
                      <span
                        class="rank-badge"
                        :class="'rank-' + (idx + 1)"
                      >
                        {{ idx + 1 }}
                      </span>
                    </td>
                    <td>
                      <div class="fw-bold" style="color: var(--ad-text-heading);">{{ sp.tenSanPham }}</div>
                      <div class="extra-small text-muted">{{ sp.quyCach }}</div>
                    </td>
                    <td class="text-center fw-bold text-success">{{ sp.soLuongBan }} gói/hộp</td>
                    <td class="text-end fw-bold" style="color: var(--ad-text-heading);">{{ dinhDangTienVnd(sp.doanhThu) }}</td>
                  </tr>
                  <tr v-if="!duLieuBaoCao.topSanPham || duLieuBaoCao.topSanPham.length === 0">
                    <td colspan="4" class="text-center text-muted py-4">Chưa có dữ liệu sản phẩm trong kỳ</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- Đơn hàng phát sinh gần nhất -->
        <div class="col-12 col-lg-6">
          <div class="admin-card p-3 p-md-4 h-100">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <h6 class="fw-bold mb-0" style="color: var(--ad-text-heading);">Đơn Hàng Gần Đây Trong Kỳ</h6>
              <span class="small text-muted">Cập nhật tức thì</span>
            </div>

            <div class="admin-table-container">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th>Mã đơn</th>
                    <th>Khách nhận</th>
                    <th class="text-end">Tổng tiền COD</th>
                    <th class="text-center">Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="don in duLieuBaoCao.donHangGanDay" :key="don.id">
                    <td>
                      <span class="fw-bold" style="color: var(--ad-primary);">{{ don.maDonHang }}</span>
                      <div class="extra-small text-muted">{{ dinhDangGioPhut(don.createdAt) }}</div>
                    </td>
                    <td>
                      <div class="fw-bold" style="color: var(--ad-text-heading);">{{ don.hoTenNguoiNhan }}</div>
                      <div class="extra-small text-muted">{{ don.soDienThoai }}</div>
                    </td>
                    <td class="text-end fw-bold" style="color: var(--ad-text-heading);">{{ dinhDangTienVnd(don.tongCod) }}</td>
                    <td class="text-center">
                      <span class="admin-badge" :class="layClassTrangThai(don.trangThai)">
                        <span class="status-dot"></span>
                        <span>{{ layNhanTrangThai(don.trangThai) }}</span>
                      </span>
                    </td>
                  </tr>
                  <tr v-if="!duLieuBaoCao.donHangGanDay || duLieuBaoCao.donHangGanDay.length === 0">
                    <td colspan="4" class="text-center text-muted py-4">Chưa có đơn hàng nào trong chu kỳ này</td>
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
.report-icon-header {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background-color: var(--ad-primary-subtle);
  color: var(--ad-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.khung-bieu-do {
  height: 220px;
}

.truc-bieu-do {
  height: 100%;
  border-bottom: 2px solid var(--ad-border);
}

.cot-bao-cao {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  cursor: pointer;
}

.thanh-cot {
  width: 60%;
  max-width: 32px;
  min-height: 8px;
  border-radius: 4px 4px 0 0;
  transition: height 0.4s ease, opacity 0.2s ease, transform 0.2s ease;
}

.thanh-co-doanh-thu {
  background: linear-gradient(180deg, #34d399, var(--ad-primary));
}

.thanh-khong-doanh-thu {
  background-color: var(--ad-border-subtle);
}

.cot-bao-cao:hover .thanh-cot {
  opacity: 0.9;
  transform: scaleY(1.03);
}

.chu-thich-hover {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background-color: #1e293b;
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

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  font-size: 0.75rem;
  font-weight: 700;
  background-color: var(--ad-bg);
  color: var(--ad-text-muted);
}

.rank-1 {
  background-color: #fef3c7;
  color: #92400e;
}

.rank-2 {
  background-color: #e2e8f0;
  color: #334155;
}

.rank-3 {
  background-color: #fed7aa;
  color: #9a3412;
}

.extra-small {
  font-size: 0.72rem;
}

.spin-animation {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  100% {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: no-preference) {
  .thanh-cot { transform-origin: center bottom; animation: hien-cot .45s cubic-bezier(.2,.7,.3,1) both; }
  .progress-bar { transform-origin: left; animation: hien-ty-le .45s ease-out both; }
}
@keyframes hien-cot { from { scale: 1 0; } to { scale: 1 1; } }
@keyframes hien-ty-le { from { scale: 0 1; } to { scale: 1 1; } }
@media (prefers-reduced-motion: reduce) {
  .thanh-cot, .progress-bar { transition: none; }
}
</style>
