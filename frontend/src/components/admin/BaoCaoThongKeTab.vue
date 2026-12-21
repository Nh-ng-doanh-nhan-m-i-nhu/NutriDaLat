<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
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
const kyDuocChon = ref('thang-nay')
const duLieuBaoCao = ref(null)
const duLieuTruoc = ref(null)

const cacKy = [
  { ma: 'hom-nay', ten: 'Hôm nay' },
  { ma: 'tuan-nay', ten: '7 ngày qua' },
  { ma: 'thang-nay', ten: 'Tháng này' },
  { ma: 'nam-nay', ten: 'Năm nay' },
]

const viTriKy = computed(() => Math.max(0, cacKy.findIndex(k => k.ma === kyDuocChon.value)))
const dinhDangSo = new Intl.NumberFormat('vi-VN')
function diemBatDau(field) {
  const moi = Number(duLieuBaoCao.value?.[field] || 0)
  const truoc = Number(duLieuTruoc.value?.[field] || 0)
  return moi > 0 ? Math.max(0, Math.min(1, truoc / moi)) : 0
}
const gioVietNam = new Intl.DateTimeFormat('vi-VN', {
  timeZone: 'Asia/Ho_Chi_Minh',
  day: '2-digit',
  month: '2-digit',
  hour: '2-digit',
  minute: '2-digit',
  hourCycle: 'h23',
})
const tyLeHoanThanh = computed(() => {
  const tong = Number(duLieuBaoCao.value?.tongDonHang || 0)
  return tong > 0 ? Math.round(100 * Number(duLieuBaoCao.value?.donHoanThanh || 0) / tong) : null
})
const duongDoanhThu = computed(() => {
  const diem = duLieuBaoCao.value?.bieuDoDoanhThu || []
  if (diem.length < 2) return ''
  const giaTri = diem.map(item => Number(item.doanhThu))
  const lonNhat = Math.max(1, ...giaTri)
  return giaTri.map((v, i) => `${i * 92 / (giaTri.length - 1) + 4},${22 - 18 * v / lonNhat}`).join(' ')
})
let yeuCau
async function taiBaoCao(ky = kyDuocChon.value) {
  yeuCau?.abort()
  const controller = new AbortController()
  yeuCau = controller
  kyDuocChon.value = ky
  dangTai.value = true
  thongBaoLoi.value = ''
  // The server decides all period boundaries using the Vietnam business calendar.
  const thamSo = new URLSearchParams({ ky })
  try {
    const res = await goiApi('/quan-tri/thong-ke?' + thamSo, { signal: controller.signal })
    if (!controller.signal.aborted) {
      duLieuTruoc.value = duLieuBaoCao.value
      duLieuBaoCao.value = res?.duLieu || null
    }
  } catch (err) {
    if (!controller.signal.aborted) {
      duLieuBaoCao.value = null
      thongBaoLoi.value = err.message || 'Không thể tải báo cáo thống kê'
    }
  } finally {
    if (!controller.signal.aborted) dangTai.value = false
  }
}
onBeforeUnmount(() => yeuCau?.abort())

function layClassTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_THANH_TOAN': return 'admin-badge-warning'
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
    case 'CHO_THANH_TOAN': return 'Chờ thanh toán'
    case 'CHO_XAC_NHAN': return 'Chờ duyệt'
    case 'DANG_CHUAN_BI': return 'Đang đóng gói'
    case 'DANG_GIAO': return 'Đang giao'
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
  const ngayVietNam = chuoiNgay.match(/^(\d{2}\/\d{2})\/\d{4}$/)
  if (ngayVietNam) return ngayVietNam[1]
  const parts = chuoiNgay.split('-')
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}`
  }
  return chuoiNgay
}

function dinhDangGioPhut(isoString) {
  if (!isoString) return ''
  try {
    const { hour, minute, day, month } = Object.fromEntries(
      gioVietNam.formatToParts(new Date(isoString)).map(({ type, value }) => [type, value])
    )
    return `${hour}:${minute} ${day}/${month}`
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
            <div v-if="dangTai" class="text-muted small" role="status">Đang tải kỳ báo cáo…</div>
            <div class="text-muted small" v-else-if="duLieuBaoCao">
              Kỳ báo cáo (giờ Việt Nam): <strong>{{ duLieuBaoCao.tuNgay }}</strong> đến <strong>{{ duLieuBaoCao.denNgay }}</strong>
            </div>
            <div class="text-muted small" v-else>
              Tổng hợp hiệu suất kinh doanh đặc sản Đà Lạt theo thời gian thực
            </div>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2 flex-wrap">
          <!-- Bộ nút chọn chu kỳ báo cáo -->
          <div class="admin-button-group ky-bao-cao" role="group" aria-label="Kỳ thống kê" :style="{ '--ky-vi-tri': viTriKy }">
            <span class="chi-bao-ky" aria-hidden="true"></span>
            <button
              v-for="k in cacKy"
              :key="k.ma"
              type="button"
              class="admin-btn-pill"
              :aria-pressed="kyDuocChon === k.ma"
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
    <div v-else-if="duLieuBaoCao" class="noi-dung-bao-cao">
      <!-- 4 Thẻ KPI chính -->
      <div class="row g-3 mb-4">
        <!-- Doanh thu -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100" style="--card-delay: 0ms">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">GIÁ TRỊ ĐƠN TRONG KỲ</span>
              <div class="admin-kpi-icon icon-emerald">
                <DollarSign :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value text-success">
              <span :key="duLieuBaoCao.tongDoanhThu" class="nd-chi-so-hien-thi" :style="{ '--metric-start': diemBatDau('tongDoanhThu') }">{{ dinhDangTienVnd(duLieuBaoCao.tongDoanhThu) }}</span>
            </div>
            <div class="d-flex align-items-center gap-1 text-muted small mt-1">
              <span class="status-dot status-dot-success"></span>
              <span>Các đơn chưa hủy hoặc hoàn</span>
            </div>
            <svg v-if="duongDoanhThu" class="sparkline-doanh-thu" viewBox="0 0 100 26" role="img" aria-label="Giá trị đơn theo các ngày có dữ liệu">
              <polyline :points="duongDoanhThu" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </div>
        </div>

        <!-- Tổng đơn hàng -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100" style="--card-delay: 60ms">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">TỔNG ĐƠN HÀNG</span>
              <div class="admin-kpi-icon icon-blue">
                <ShoppingBag :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value">
              <span :key="duLieuBaoCao.tongDonHang" class="nd-chi-so-hien-thi" :style="{ '--metric-start': diemBatDau('tongDonHang') }">{{ dinhDangSo.format(duLieuBaoCao.tongDonHang) }}</span>
            </div>
            <div class="text-muted small mt-1">
              <strong class="text-success">{{ duLieuBaoCao.donHoanThanh }}</strong> hoàn tất • <strong class="text-warning">{{ duLieuBaoCao.donChoXacNhan }}</strong> chờ duyệt
            </div>
          </div>
        </div>

        <!-- Sản phẩm đã bán -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100" style="--card-delay: 120ms">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">SẢN PHẨM TRONG ĐƠN</span>
              <div class="admin-kpi-icon icon-amber">
                <Package :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value">
              <span :key="duLieuBaoCao.tongSanPhamDaBan" class="nd-chi-so-hien-thi" :style="{ '--metric-start': diemBatDau('tongSanPhamDaBan') }">{{ dinhDangSo.format(duLieuBaoCao.tongSanPhamDaBan) }}</span>
            </div>
            <div class="text-muted small mt-1">
              Số hộp / gói trong đơn chưa hủy hoặc hoàn
            </div>
          </div>
        </div>

        <!-- Khách hàng mua sắm -->
        <div class="col-12 col-sm-6 col-xl-3">
          <div class="admin-kpi-card h-100" style="--card-delay: 180ms">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small fw-semibold">SỐ LƯỢNG KHÁCH HÀNG</span>
              <div class="admin-kpi-icon icon-purple">
                <Users :size="18" />
              </div>
            </div>
            <div class="admin-kpi-value">
              <span :key="duLieuBaoCao.soKhachHang" class="nd-chi-so-hien-thi" :style="{ '--metric-start': diemBatDau('soKhachHang') }">{{ dinhDangSo.format(duLieuBaoCao.soKhachHang) }}</span>
            </div>
            <div class="text-muted small mt-1">
              Tỷ lệ hủy/hoàn: <strong class="text-danger">{{ duLieuBaoCao.donDaHuy }} đơn</strong> ({{ duLieuBaoCao.tongDonHang ? Math.round((duLieuBaoCao.donDaHuy / duLieuBaoCao.tongDonHang) * 100) : 0 }}%)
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
                <h6 class="fw-bold mb-1" style="color: var(--ad-text-heading);">Giá trị đơn hàng theo ngày</h6>
                <div class="text-muted small">Giá trị các đơn chưa hủy hoặc hoàn</div>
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
              <div class="text-muted small mb-4">Tiến độ xử lý đơn trong kỳ</div>

              <div class="vong-hoan-thanh" role="img" :aria-label="dinhDangSo.format(duLieuBaoCao.donHoanThanh) + ' trên ' + dinhDangSo.format(duLieuBaoCao.tongDonHang) + ' đơn giao thành công'">
                <svg viewBox="0 0 100 100" class="vong-ty-le" aria-hidden="true">
                  <circle class="vong-nen" cx="50" cy="50" r="43" fill="none" stroke-width="8" />
                  <circle class="vong-gia-tri" cx="50" cy="50" r="43" fill="none" stroke-width="8" pathLength="100"
                    stroke-dasharray="100" :stroke-dashoffset="100 - (tyLeHoanThanh ?? 0)" transform="rotate(-90 50 50)" stroke-linecap="round" />
                </svg>
                <div class="vong-hoan-thanh-nhan" aria-hidden="true">
                  <strong>{{ tyLeHoanThanh === null ? '—' : tyLeHoanThanh + '%' }}</strong>
                  <small>{{ dinhDangSo.format(duLieuBaoCao.donHoanThanh) }}/{{ dinhDangSo.format(duLieuBaoCao.tongDonHang) }} đơn</small>
                </div>
              </div>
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
                      <span>Đã hủy / hoàn</span>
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
                    <th class="text-end">Giá trị sản phẩm</th>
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
                    <th class="text-end">Tổng giá trị đơn</th>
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

.ky-bao-cao {
  position: relative;
  isolation: isolate;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0;
  width: min(360px, 100%);
  padding: 3px;
}
.ky-bao-cao .admin-btn-pill {
  position: relative;
  z-index: 1;
  padding: .46rem .32rem;
  color: var(--ad-text-muted);
  border-color: transparent;
  background: transparent;
  font-size: .76rem;
}
.ky-bao-cao .admin-btn-pill:is(:hover, [aria-pressed="true"]) {
  background: transparent;
  border-color: transparent;
  color: var(--ad-text-heading);
}
.chi-bao-ky {
  position: absolute;
  z-index: 0;
  top: 3px;
  bottom: 3px;
  left: 3px;
  width: calc((100% - 6px) / 4);
  border-radius: 7px;
  border: 1px solid var(--ad-primary-border);
  background: var(--ad-primary-subtle);
  transform: translateX(calc(var(--ky-vi-tri) * 100%));
  pointer-events: none;
}
.admin-kpi-value {
  font-size: clamp(1.3rem, 2vw, 1.8rem);
  font-weight: 700;
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
  overflow-wrap: anywhere;
}
.sparkline-doanh-thu {
  display: block;
  width: 92px;
  height: 24px;
  color: var(--ad-success-text);
  margin-top: .35rem;
}
.vong-hoan-thanh {
  position: relative;
  width: 132px;
  height: 132px;
  margin: 0 auto 1.15rem;
  display: grid;
  place-items: center;
}
.vong-ty-le { width: 100%; height: 100%; }
.vong-nen { stroke: var(--ad-border-subtle); }
.vong-gia-tri { stroke: var(--ad-success-text); }
.vong-hoan-thanh-nhan { position: absolute; display: grid; gap: .1rem; text-align: center; }
.vong-hoan-thanh-nhan strong { font-size: 1.5rem; color: var(--ad-text-heading); font-variant-numeric: tabular-nums; }
.vong-hoan-thanh-nhan small { color: var(--ad-text-muted); font-size: .75rem; }

@media (prefers-reduced-motion: no-preference) {
  .chi-bao-ky { transition: transform .22s cubic-bezier(.2,.7,.2,1); }
  .vong-gia-tri { transition: stroke-dashoffset .45s ease-out; }
}
@media (prefers-reduced-motion: reduce) {
  .chi-bao-ky, .vong-gia-tri { transition: none; }
  .thanh-cot, .progress-bar, .spin-animation { animation: none; }
}
@media (max-width: 575px) {
  .ky-bao-cao .admin-btn-pill { font-size: .72rem; }
}
.bao-cao-thong-ke .text-success { color: var(--ad-success-text) !important; }
.bao-cao-thong-ke .text-primary { color: var(--ad-info-text) !important; }
.bao-cao-thong-ke .text-warning { color: var(--ad-warning-text) !important; }
.bao-cao-thong-ke .text-danger { color: var(--ad-danger-text) !important; }
</style>
