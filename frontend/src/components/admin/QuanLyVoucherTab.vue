<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Tag,
  Plus,
  Search,
  CheckCircle2,
  AlertCircle,
  RefreshCw,
  Edit,
  Trash2,
  ToggleLeft,
  ToggleRight,
  Calendar,
  X,
  Ticket,
  Percent,
  Coins,
  AlertTriangle,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThucStore = useXacThucStore()

const danhSachKhuyenMai = ref([])
const dangTai = ref(false)
const thongBaoLoi = ref('')
const thongBaoThanhCong = ref('')
const tuKhoa = ref('')
const boLocTrangThai = ref('TAT_CA') // 'TAT_CA', 'DANG_AP_DUNG', 'DA_TAT'

// Modal tạo/sửa khuyến mãi
const moModalLuu = ref(false)
const dangLuu = ref(false)
const formMode = ref('tao') // 'tao' hoặc 'sua'
const loaiGiam = ref('PHAN_TRAM') // 'PHAN_TRAM' hoặc 'TIEN_MAT'
const loiModal = ref('')

// Modal xác nhận xóa
const modalXacNhanXoa = ref({
  hien: false,
  item: null,
  dangXoa: false,
})

const formData = ref({
  id: null,
  maKhuyenMai: '',
  tenKhuyenMai: '',
  moTa: '',
  phanTramGiam: 10,
  soTienGiam: null,
  donToiThieu: 100000,
  giamToiDa: 50000,
  ngayBatDau: '',
  ngayKetThuc: '',
  kichHoat: true,
})

const danhSachLoc = computed(() => {
  let list = danhSachKhuyenMai.value

  // Lọc theo từ khóa
  if (tuKhoa.value.trim()) {
    const kw = tuKhoa.value.trim().toLowerCase()
    list = list.filter(
      (k) =>
        k.maKhuyenMai?.toLowerCase().includes(kw) ||
        k.tenKhuyenMai?.toLowerCase().includes(kw) ||
        k.moTa?.toLowerCase().includes(kw)
    )
  }

  // Lọc theo trạng thái
  if (boLocTrangThai.value === 'DANG_AP_DUNG') {
    list = list.filter((k) => k.kichHoat && k.hopLeHienTai)
  } else if (boLocTrangThai.value === 'DA_TAT') {
    list = list.filter((k) => !k.kichHoat || !k.hopLeHienTai)
  }

  return list
})

// Thống kê nhanh
const tongSoVoucher = computed(() => danhSachKhuyenMai.value.length)
const voucherDangApDung = computed(() => danhSachKhuyenMai.value.filter(k => k.kichHoat && k.hopLeHienTai).length)
const voucherDaTat = computed(() => danhSachKhuyenMai.value.filter(k => !k.kichHoat || !k.hopLeHienTai).length)

async function taiDanhSach() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const res = await goiApi('/quan-tri/khuyen-mai')
    danhSachKhuyenMai.value = res?.duLieu || []
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải danh sách mã khuyến mãi'
  } finally {
    dangTai.value = false
  }
}

function moFormTaoMoi() {
  formMode.value = 'tao'
  loaiGiam.value = 'PHAN_TRAM'
  loiModal.value = ''
  const now = new Date()
  const sau30Ngay = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000)

  formData.value = {
    id: null,
    maKhuyenMai: '',
    tenKhuyenMai: '',
    moTa: '',
    phanTramGiam: 10,
    soTienGiam: 30000,
    donToiThieu: 100000,
    giamToiDa: 50000,
    ngayBatDau: now.toISOString().slice(0, 16),
    ngayKetThuc: sau30Ngay.toISOString().slice(0, 16),
    kichHoat: true,
  }
  moModalLuu.value = true
}

function moFormSua(item) {
  formMode.value = 'sua'
  loaiGiam.value = item.phanTramGiam != null && item.phanTramGiam > 0 ? 'PHAN_TRAM' : 'TIEN_MAT'
  loiModal.value = ''
  formData.value = {
    id: item.id,
    maKhuyenMai: item.maKhuyenMai,
    tenKhuyenMai: item.tenKhuyenMai,
    moTa: item.moTa || '',
    phanTramGiam: item.phanTramGiam || 10,
    soTienGiam: item.soTienGiam || 30000,
    donToiThieu: item.donToiThieu || 0,
    giamToiDa: item.giamToiDa || null,
    ngayBatDau: item.ngayBatDau ? item.ngayBatDau.slice(0, 16) : '',
    ngayKetThuc: item.ngayKetThuc ? item.ngayKetThuc.slice(0, 16) : '',
    kichHoat: item.kichHoat ?? true,
  }
  moModalLuu.value = true
}

async function luuKhuyenMai() {
  loiModal.value = ''
  if (!formData.value.maKhuyenMai.trim()) {
    loiModal.value = 'Vui lòng nhập mã khuyến mãi (VD: NUTRIDALAT10)'
    return
  }
  if (!formData.value.tenKhuyenMai.trim()) {
    loiModal.value = 'Vui lòng nhập tên chương trình ưu đãi'
    return
  }
  if (!formData.value.ngayBatDau || !formData.value.ngayKetThuc) {
    loiModal.value = 'Vui lòng chọn thời gian bắt đầu và kết thúc hiệu lực'
    return
  }

  dangLuu.value = true
  try {
    const payload = {
      id: formData.value.id,
      maKhuyenMai: formData.value.maKhuyenMai.trim().toUpperCase(),
      tenKhuyenMai: formData.value.tenKhuyenMai.trim(),
      moTa: formData.value.moTa.trim(),
      phanTramGiam: loaiGiam.value === 'PHAN_TRAM' ? formData.value.phanTramGiam : null,
      soTienGiam: loaiGiam.value === 'TIEN_MAT' ? formData.value.soTienGiam : null,
      donToiThieu: formData.value.donToiThieu,
      giamToiDa: loaiGiam.value === 'PHAN_TRAM' ? formData.value.giamToiDa : null,
      ngayBatDau: new Date(formData.value.ngayBatDau).toISOString(),
      ngayKetThuc: new Date(formData.value.ngayKetThuc).toISOString(),
      kichHoat: formData.value.kichHoat,
    }

    await goiApi('/quan-tri/khuyen-mai', {
      method: 'POST',
      body: JSON.stringify(payload),
    })

    moModalLuu.value = false
    baoThanhCong(formMode.value === 'tao' ? 'Đã tạo mã khuyến mãi thành công!' : 'Đã cập nhật mã khuyến mãi thành công!')
    taiDanhSach()
  } catch (err) {
    loiModal.value = err.message || 'Lỗi khi lưu mã khuyến mãi'
  } finally {
    dangLuu.value = false
  }
}

async function chuyenTrangThai(item) {
  try {
    await goiApi(`/quan-tri/khuyen-mai/${item.id}/chuyen-trang-thai`, { method: 'POST' })
    baoThanhCong(item.kichHoat ? `Đã tạm dừng mã ${item.maKhuyenMai}` : `Đã kích hoạt mã ${item.maKhuyenMai}`)
    taiDanhSach()
  } catch (err) {
    thongBaoLoi.value = err.message || 'Lỗi khi thay đổi trạng thái mã'
  }
}

function yeuCauXoaKhuyenMai(item) {
  modalXacNhanXoa.value = {
    hien: true,
    item: item,
    dangXoa: false,
  }
}

async function thucHienXoaKhuyenMai() {
  if (!modalXacNhanXoa.value.item) return
  modalXacNhanXoa.value.dangXoa = true
  const item = modalXacNhanXoa.value.item
  try {
    await goiApi(`/quan-tri/khuyen-mai/${item.id}`, { method: 'DELETE' })
    modalXacNhanXoa.value.hien = false
    baoThanhCong(`Đã xóa thành công mã khuyến mãi ${item.maKhuyenMai}`)
    taiDanhSach()
  } catch (err) {
    thongBaoLoi.value = err.message || 'Lỗi khi xóa mã khuyến mãi'
    modalXacNhanXoa.value.hien = false
  }
}

function baoThanhCong(msg) {
  thongBaoThanhCong.value = msg
  setTimeout(() => {
    thongBaoThanhCong.value = ''
  }, 4000)
}

function dinhDangNgay(iso) {
  if (!iso) return ''
  try {
    const d = new Date(iso)
    return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
  } catch (e) {
    return iso
  }
}

onMounted(() => {
  taiDanhSach()
})
</script>

<template>
  <div class="quan-ly-voucher">
    <!-- Tiêu đề & Nút hành động -->
    <div class="admin-card p-3 p-md-4 mb-4">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-3">
          <div class="voucher-icon-header">
            <Ticket :size="24" />
          </div>
          <div>
            <h5 class="fw-bold mb-1" style="color: var(--ad-primary);">Quản Lý Mã Khuyến Mãi & Voucher</h5>
            <div class="text-muted small">Chính sách ưu đãi, coupon chiết khấu và kích cầu giỏ hàng đặc sản Đà Lạt</div>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2">
          <button
            type="button"
            class="admin-btn-ghost"
            :disabled="dangTai"
            @click="taiDanhSach"
            title="Làm mới danh sách"
          >
            <RefreshCw :size="15" :class="{ 'spin-animation': dangTai }" />
            <span class="d-none d-sm-inline">Làm mới</span>
          </button>

          <button
            v-if="xacThucStore.laAdmin"
            type="button"
            class="admin-btn-primary"
            @click="moFormTaoMoi"
          >
            <Plus :size="16" />
            <span>Tạo Voucher Mới</span>
          </button>
        </div>
      </div>
    </div>

    <!-- 3 Thẻ KPI tóm tắt chính sách ưu đãi -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-md-4">
        <div
          class="admin-kpi-card cursor-pointer"
          :class="{ 'kpi-active': boLocTrangThai === 'TAT_CA' }"
          @click="boLocTrangThai = 'TAT_CA'"
        >
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">TỔNG MÃ KHUYẾN MÃI</span>
            <div class="admin-kpi-icon icon-emerald">
              <Ticket :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value">{{ tongSoVoucher }}</div>
          <div class="text-muted small mt-1">Toàn bộ chương trình đã thiết lập</div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div
          class="admin-kpi-card cursor-pointer"
          :class="{ 'kpi-active': boLocTrangThai === 'DANG_AP_DUNG' }"
          @click="boLocTrangThai = 'DANG_AP_DUNG'"
        >
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">ĐANG HIỆU LỰC</span>
            <div class="admin-kpi-icon icon-emerald">
              <CheckCircle2 :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value text-success">{{ voucherDangApDung }}</div>
          <div class="text-muted small mt-1">Khách hàng có thể nhập tại giỏ hàng</div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div
          class="admin-kpi-card cursor-pointer"
          :class="{ 'kpi-active': boLocTrangThai === 'DA_TAT' }"
          @click="boLocTrangThai = 'DA_TAT'"
        >
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">HẾT HẠN / TẠM DỪNG</span>
            <div class="admin-kpi-icon icon-amber">
              <AlertCircle :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value text-muted">{{ voucherDaTat }}</div>
          <div class="text-muted small mt-1">Đã tắt kích hoạt hoặc quá hạn</div>
        </div>
      </div>
    </div>

    <!-- Thông báo nổi bật -->
    <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center gap-2 mb-4 border-0 shadow-sm rounded-3">
      <CheckCircle2 :size="18" class="text-success flex-shrink-0" />
      <span class="small fw-semibold">{{ thongBaoThanhCong }}</span>
    </div>

    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-4 border-0 shadow-sm rounded-3">
      <AlertCircle :size="18" class="text-danger flex-shrink-0" />
      <span class="small fw-semibold">{{ thongBaoLoi }}</span>
    </div>

    <!-- Thanh tìm kiếm & bộ lọc nhanh -->
    <div class="admin-card p-3 mb-4">
      <div class="row g-3 align-items-center">
        <div class="col-12 col-md-6">
          <div class="position-relative">
            <Search :size="16" class="position-absolute text-muted" style="left: 12px; top: 12px;" />
            <input
              v-model="tuKhoa"
              type="text"
              class="admin-input ps-5"
              placeholder="Tìm theo mã voucher (VD: NUTRIDALAT10, FREESHIP...), tên chương trình..."
            />
            <button
              v-if="tuKhoa"
              type="button"
              class="btn btn-sm btn-link position-absolute text-muted p-0 text-decoration-none"
              style="right: 12px; top: 10px;"
              @click="tuKhoa = ''"
            >
              <X :size="16" />
            </button>
          </div>
        </div>

        <div class="col-12 col-md-6 d-flex align-items-center justify-content-md-end gap-2 flex-wrap">
          <button
            type="button"
            class="admin-btn-pill"
            :class="{ active: boLocTrangThai === 'TAT_CA' }"
            @click="boLocTrangThai = 'TAT_CA'"
          >
            Tất cả ({{ tongSoVoucher }})
          </button>
          <button
            type="button"
            class="admin-btn-pill"
            :class="{ active: boLocTrangThai === 'DANG_AP_DUNG' }"
            @click="boLocTrangThai = 'DANG_AP_DUNG'"
          >
            Đang áp dụng ({{ voucherDangApDung }})
          </button>
          <button
            type="button"
            class="admin-btn-pill"
            :class="{ active: boLocTrangThai === 'DA_TAT' }"
            @click="boLocTrangThai = 'DA_TAT'"
          >
            Đã tắt / Hết hạn ({{ voucherDaTat }})
          </button>
        </div>
      </div>
    </div>

    <!-- Bảng danh sách mã khuyến mãi -->
    <div class="admin-table-container">
      <table class="admin-table">
        <thead>
          <tr>
            <th style="min-width: 140px;">Mã Voucher</th>
            <th style="min-width: 220px;">Tên chương trình & Mô tả</th>
            <th style="min-width: 160px;">Mức chiết khấu</th>
            <th style="min-width: 150px;">Điều kiện đơn</th>
            <th style="min-width: 180px;">Hiệu lực</th>
            <th class="text-center" style="min-width: 120px;">Trạng thái</th>
            <th class="text-end" style="min-width: 130px;" v-if="xacThucStore.laAdmin">Thao tác</th>
          </tr>
        </thead>
        <tbody>
          <!-- Loading -->
          <tr v-if="dangTai">
            <td colspan="7" class="text-center py-5 text-muted">
              <div class="spinner-border spinner-border-sm text-success me-2"></div>
              <span>Đang tải danh sách voucher khuyến mãi...</span>
            </td>
          </tr>

          <!-- Empty -->
          <tr v-else-if="danhSachLoc.length === 0">
            <td colspan="7" class="text-center py-5 text-muted">
              <Ticket :size="36" class="text-muted opacity-50 mb-2" />
              <div class="fw-semibold">Không tìm thấy mã khuyến mãi nào phù hợp</div>
              <div class="small text-muted mt-1">Thử đổi từ khóa hoặc bộ lọc trạng thái</div>
            </td>
          </tr>

          <!-- Data rows -->
          <tr v-else v-for="item in danhSachLoc" :key="item.id">
            <!-- Mã voucher -->
            <td>
              <div class="voucher-code-badge">
                <Ticket :size="13" class="me-1 opacity-75" />
                <span>{{ item.maKhuyenMai }}</span>
              </div>
            </td>

            <!-- Tên & Mô tả -->
            <td>
              <div class="fw-bold" style="color: var(--ad-text-primary);">{{ item.tenKhuyenMai }}</div>
              <div class="small text-muted text-truncate mt-0.5" style="max-width: 260px;" v-if="item.moTa">
                {{ item.moTa }}
              </div>
            </td>

            <!-- Mức giảm -->
            <td>
              <div class="fw-bold text-danger d-flex align-items-center gap-1" v-if="item.phanTramGiam">
                <Percent :size="14" />
                <span>Giảm {{ item.phanTramGiam }}%</span>
              </div>
              <div class="fw-bold text-danger d-flex align-items-center gap-1" v-else-if="item.soTienGiam">
                <Coins :size="14" />
                <span>Giảm {{ dinhDangTienVnd(item.soTienGiam) }}</span>
              </div>
              <div class="extra-small text-muted" v-if="item.giamToiDa">
                Tối đa: {{ dinhDangTienVnd(item.giamToiDa) }}
              </div>
            </td>

            <!-- Điều kiện -->
            <td>
              <div class="small" v-if="item.donToiThieu">
                Đơn từ <span class="fw-semibold">{{ dinhDangTienVnd(item.donToiThieu) }}</span>
              </div>
              <div class="small text-muted" v-else>
                Không giới hạn đơn
              </div>
            </td>

            <!-- Thời gian -->
            <td>
              <div class="d-flex align-items-center gap-1 small text-muted">
                <Calendar :size="13" class="flex-shrink-0" />
                <span>{{ dinhDangNgay(item.ngayBatDau) }} → {{ dinhDangNgay(item.ngayKetThuc) }}</span>
              </div>
            </td>

            <!-- Trạng thái -->
            <td class="text-center">
              <span
                class="admin-badge"
                :class="item.kichHoat && item.hopLeHienTai ? 'admin-badge-success' : 'admin-badge-neutral'"
              >
                <span class="status-dot"></span>
                <span>{{ item.kichHoat && item.hopLeHienTai ? 'Đang áp dụng' : (!item.kichHoat ? 'Đã tắt' : 'Hết hạn') }}</span>
              </span>
            </td>

            <!-- Hành động -->
            <td class="text-end" v-if="xacThucStore.laAdmin">
              <div class="d-inline-flex align-items-center gap-1">
                <button
                  type="button"
                  class="btn-action-icon"
                  :title="item.kichHoat ? 'Tạm tắt mã voucher' : 'Kích hoạt lại mã voucher'"
                  @click="chuyenTrangThai(item)"
                >
                  <ToggleRight v-if="item.kichHoat" :size="18" class="text-success" />
                  <ToggleLeft v-else :size="18" class="text-muted" />
                </button>
                <button
                  type="button"
                  class="btn-action-icon"
                  title="Chỉnh sửa chính sách"
                  @click="moFormSua(item)"
                >
                  <Edit :size="15" />
                </button>
                <button
                  type="button"
                  class="btn-action-icon btn-action-danger"
                  title="Xóa mã khuyến mãi"
                  @click="yeuCauXoaKhuyenMai(item)"
                >
                  <Trash2 :size="15" />
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal Tạo / Sửa Voucher -->
    <div v-if="moModalLuu" class="admin-modal-backdrop" @click.self="moModalLuu = false">
      <div class="admin-modal-card" style="max-width: 580px;">
        <div class="admin-modal-header">
          <div class="d-flex align-items-center gap-2">
            <Ticket :size="20" style="color: var(--ad-primary);" />
            <h5 class="fw-bold mb-0">
              {{ formMode === 'tao' ? 'Tạo Mã Khuyến Mãi Mới' : 'Cập Nhật Mã Khuyến Mãi' }}
            </h5>
          </div>
          <button type="button" class="btn-close" @click="moModalLuu = false"></button>
        </div>

        <div class="admin-modal-body">
          <div v-if="loiModal" class="alert alert-danger d-flex align-items-center gap-2 py-2 px-3 mb-3 small rounded-3">
            <AlertCircle :size="16" class="flex-shrink-0" />
            <span>{{ loiModal }}</span>
          </div>

          <div class="row g-3">
            <div class="col-12 col-md-6">
              <label class="form-label small fw-bold">Mã Voucher <span class="text-danger">*</span></label>
              <input
                v-model="formData.maKhuyenMai"
                type="text"
                class="admin-input text-uppercase font-monospace fw-bold"
                placeholder="VD: NUTRIDALAT10"
                :disabled="formMode === 'sua'"
              />
              <div class="extra-small text-muted mt-1">Viết hoa liền không dấu, ký tự A-Z, 0-9</div>
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-bold">Hình thức chiết khấu <span class="text-danger">*</span></label>
              <select v-model="loaiGiam" class="admin-input">
                <option value="PHAN_TRAM">Phần trăm chiết khấu (%)</option>
                <option value="TIEN_MAT">Số tiền cố định (VNĐ)</option>
              </select>
            </div>

            <div class="col-12">
              <label class="form-label small fw-bold">Tên chương trình ưu đãi <span class="text-danger">*</span></label>
              <input
                v-model="formData.tenKhuyenMai"
                type="text"
                class="admin-input"
                placeholder="VD: Tri ân khách hàng thân thiết Cao Nguyên"
              />
            </div>

            <div class="col-12">
              <label class="form-label small fw-bold">Mô tả hiển thị trên giỏ hàng</label>
              <input
                v-model="formData.moTa"
                type="text"
                class="admin-input"
                placeholder="VD: Áp dụng cho mọi đơn đặc sản từ 200.000đ"
              />
            </div>

            <div class="col-12 col-md-6" v-if="loaiGiam === 'PHAN_TRAM'">
              <label class="form-label small fw-bold">Phần trăm giảm (%) <span class="text-danger">*</span></label>
              <input
                v-model.number="formData.phanTramGiam"
                type="number"
                min="1"
                max="100"
                class="admin-input"
              />
            </div>

            <div class="col-12 col-md-6" v-if="loaiGiam === 'PHAN_TRAM'">
              <label class="form-label small fw-bold">Mức giảm tối đa (VNĐ)</label>
              <input
                v-model.number="formData.giamToiDa"
                type="number"
                min="0"
                step="5000"
                class="admin-input"
                placeholder="Để trống nếu không giới hạn"
              />
            </div>

            <div class="col-12 col-md-6" v-if="loaiGiam === 'TIEN_MAT'">
              <label class="form-label small fw-bold">Số tiền giảm (VNĐ) <span class="text-danger">*</span></label>
              <input
                v-model.number="formData.soTienGiam"
                type="number"
                min="1000"
                step="5000"
                class="admin-input"
              />
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-bold">Đơn hàng tối thiểu (VNĐ)</label>
              <input
                v-model.number="formData.donToiThieu"
                type="number"
                min="0"
                step="10000"
                class="admin-input"
              />
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-bold">Ngày bắt đầu hiệu lực <span class="text-danger">*</span></label>
              <input
                v-model="formData.ngayBatDau"
                type="datetime-local"
                class="admin-input"
              />
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-bold">Ngày kết thúc hiệu lực <span class="text-danger">*</span></label>
              <input
                v-model="formData.ngayKetThuc"
                type="datetime-local"
                class="admin-input"
              />
            </div>

            <div class="col-12">
              <div class="form-check form-switch mt-1">
                <input
                  v-model="formData.kichHoat"
                  class="form-check-input"
                  type="checkbox"
                  id="switchKichHoat"
                />
                <label class="form-check-label small fw-semibold" for="switchKichHoat">
                  Kích hoạt áp dụng mã ngay lập tức trên hệ thống
                </label>
              </div>
            </div>
          </div>
        </div>

        <div class="admin-modal-footer">
          <button type="button" class="admin-btn-ghost" @click="moModalLuu = false">Hủy</button>
          <button
            type="button"
            class="admin-btn-primary"
            :disabled="dangLuu"
            @click="luuKhuyenMai"
          >
            <span v-if="dangLuu" class="spinner-border spinner-border-sm me-1"></span>
            <span>{{ formMode === 'tao' ? 'Tạo Voucher' : 'Cập Nhật Voucher' }}</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Modal Xác Nhận Xóa Voucher (Non-blocking) -->
    <div v-if="modalXacNhanXoa.hien" class="admin-modal-backdrop" @click.self="modalXacNhanXoa.hien = false">
      <div class="admin-modal-card" style="max-width: 440px;">
        <div class="admin-modal-header">
          <div class="d-flex align-items-center gap-2 text-danger">
            <AlertTriangle :size="20" />
            <h6 class="fw-bold mb-0">Xác Nhận Xóa Voucher</h6>
          </div>
          <button type="button" class="btn-close" @click="modalXacNhanXoa.hien = false"></button>
        </div>

        <div class="admin-modal-body">
          <p class="small mb-2">
            Bạn có chắc chắn muốn xóa vĩnh viễn mã khuyến mãi
            <strong class="text-danger font-monospace">[{{ modalXacNhanXoa.item?.maKhuyenMai }}]</strong>?
          </p>
          <p class="extra-small text-muted mb-0">
            Hành động này không thể hoàn tác. Các đơn hàng cũ đã sử dụng mã này vẫn được giữ nguyên số tiền chiết khấu.
          </p>
        </div>

        <div class="admin-modal-footer">
          <button type="button" class="admin-btn-ghost" @click="modalXacNhanXoa.hien = false">Hủy</button>
          <button
            type="button"
            class="btn btn-sm btn-danger px-3 py-1.5 fw-semibold d-inline-flex align-items-center gap-1 rounded-2"
            :disabled="modalXacNhanXoa.dangXoa"
            @click="thucHienXoaKhuyenMai"
          >
            <span v-if="modalXacNhanXoa.dangXoa" class="spinner-border spinner-border-sm"></span>
            <span>Xác nhận xóa</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.voucher-icon-header {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background-color: var(--ad-primary-light);
  color: var(--ad-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.voucher-code-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 6px;
  background-color: var(--ad-primary-light);
  color: var(--ad-primary);
  font-family: monospace;
  font-size: 0.85rem;
  font-weight: 700;
  border: 1px dashed var(--ad-border-focus);
}

.kpi-active {
  border-color: var(--ad-primary) !important;
  box-shadow: 0 0 0 1px var(--ad-primary) !important;
}

.btn-action-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  border: 1px solid var(--ad-border);
  background: var(--ad-surface);
  color: var(--ad-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-action-icon:hover {
  background: var(--ad-bg);
  color: var(--ad-text-primary);
  border-color: var(--ad-border-focus);
}

.btn-action-danger:hover {
  background: var(--ad-error-bg);
  color: var(--ad-error);
  border-color: var(--ad-error);
}

.extra-small {
  font-size: 0.72rem;
}

.cursor-pointer {
  cursor: pointer;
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
