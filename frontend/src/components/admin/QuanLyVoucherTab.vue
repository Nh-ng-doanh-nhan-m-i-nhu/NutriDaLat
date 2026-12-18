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
  Clock,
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
const boLocTrangThai = ref('TAT_CA')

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

  return boLocTrangThai.value === 'TAT_CA' ? list : list.filter(item => trangThaiVoucher(item) === boLocTrangThai.value)
})

function trangThaiVoucher(item) {
  if (!item.kichHoat) return 'DA_TAT'
  if (item.hopLeHienTai) return 'DANG_AP_DUNG'
  return Date.parse(item.ngayKetThuc) <= Date.now() ? 'HET_HAN' : 'CHUA_BAT_DAU'
}

const nhanTrangThai = {
  DANG_AP_DUNG: 'Đang áp dụng', DA_TAT: 'Đã tắt', HET_HAN: 'Hết hạn', CHUA_BAT_DAU: 'Chưa bắt đầu',
}
const tuyChonLoc = computed(() => [
  { ma: 'TAT_CA', ten: 'Tất cả', soLuong: danhSachKhuyenMai.value.length },
  ...Object.entries(nhanTrangThai).map(([ma, ten]) => ({
    ma, ten, soLuong: danhSachKhuyenMai.value.filter(item => trangThaiVoucher(item) === ma).length,
  })).filter(muc => muc.ma !== 'CHUA_BAT_DAU' || muc.soLuong > 0),
])
const thongKe = [
  { ma: 'TAT_CA', ten: 'Tổng mã', icon: Ticket },
  { ma: 'DANG_AP_DUNG', ten: 'Đang áp dụng', icon: CheckCircle2 },
  { ma: 'DA_TAT', ten: 'Đã tắt', icon: ToggleLeft },
  { ma: 'HET_HAN', ten: 'Hết hạn', icon: Clock },
]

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
    chiThanhVien: false,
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
    chiThanhVien: item.chiThanhVien ?? false,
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
      chiThanhVien: formData.value.chiThanhVien,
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
            class="admin-btn admin-btn-secondary"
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
            class="admin-btn admin-btn-primary"
            @click="moFormTaoMoi"
          >
            <Plus :size="16" />
            <span>Tạo Voucher Mới</span>
          </button>
        </div>
      </div>
    </div>

    <div class="luoi-chi-so-uu-dai mb-4" role="group" aria-label="Thống kê khuyến mãi">
      <button v-for="muc in thongKe" :key="muc.ma" type="button" class="admin-kpi-card chi-so-uu-dai"
        :aria-pressed="boLocTrangThai === muc.ma" @click="boLocTrangThai = muc.ma">
        <span class="d-flex justify-content-between align-items-center gap-2">
          <span>{{ muc.ten }}</span><component :is="muc.icon" :size="17" aria-hidden="true" />
        </span>
        <strong>{{ tuyChonLoc.find(loc => loc.ma === muc.ma)?.soLuong ?? 0 }}</strong>
      </button>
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
          <div class="admin-button-group" role="group" aria-label="Lọc trạng thái khuyến mãi">
            <button v-for="muc in tuyChonLoc" :key="muc.ma" type="button" class="admin-btn-pill"
              :aria-pressed="boLocTrangThai === muc.ma" @click="boLocTrangThai = muc.ma">
              {{ muc.ten }} ({{ muc.soLuong }})
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Bảng danh sách mã khuyến mãi -->
    <div class="admin-table-container">
      <table class="admin-table bang-uu-dai">
        <thead>
          <tr>
            <th>Mã ưu đãi</th>
            <th>Chương trình</th>
            <th>Mức giảm</th>
            <th>Điều kiện đơn</th>
            <th>Hiệu lực</th>
            <th class="text-center">Trạng thái</th>
            <th class="text-end" v-if="xacThucStore.laAdmin">Thao tác</th>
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
              <div class="fw-bold chu-uu-dai">{{ item.tenKhuyenMai }} <small v-if="item.chiThanhVien" class="text-muted">· Khách có tài khoản</small></div>
              <div class="small text-muted text-truncate mt-0.5" v-if="item.moTa">
                {{ item.moTa }}
              </div>
            </td>

            <!-- Mức giảm -->
            <td>
              <div class="fw-bold giam-gia-uu-dai d-flex align-items-center gap-1" v-if="item.phanTramGiam">
                <Percent :size="14" />
                <span>{{ item.phanTramGiam }}%</span>
              </div>
              <div class="fw-bold giam-gia-uu-dai d-flex align-items-center gap-1" v-else-if="item.soTienGiam">
                <Coins :size="14" />
                <span>{{ dinhDangTienVnd(item.soTienGiam) }}</span>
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
                <span>{{ nhanTrangThai[trangThaiVoucher(item)] }}</span>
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
                class="admin-input text-uppercase fw-bold"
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
              <label for="pham-vi-voucher" class="form-label small fw-bold">Đối tượng áp dụng</label>
              <select id="pham-vi-voucher" v-model="formData.chiThanhVien" class="form-select mb-3">
                <option :value="false">Tất cả khách hàng</option>
                <option :value="true">Khách có tài khoản</option>
              </select>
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
          <button type="button" class="admin-btn admin-btn-secondary" @click="moModalLuu = false">Hủy</button>
          <button
            type="button"
            class="admin-btn admin-btn-primary"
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
            <strong class="text-danger">[{{ modalXacNhanXoa.item?.maKhuyenMai }}]</strong>?
          </p>
          <p class="extra-small text-muted mb-0">
            Hành động này không thể hoàn tác. Các đơn hàng cũ đã sử dụng mã này vẫn được giữ nguyên số tiền chiết khấu.
          </p>
        </div>

        <div class="admin-modal-footer">
          <button type="button" class="admin-btn admin-btn-secondary" @click="modalXacNhanXoa.hien = false">Hủy</button>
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
  background-color: var(--ad-primary-subtle);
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
  background-color: var(--ad-primary-subtle);
  color: var(--ad-primary);
  font-size: 0.85rem;
  font-weight: 700;
  border: 1px dashed var(--ad-primary-border);
}

.luoi-chi-so-uu-dai { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: .85rem; }
.chi-so-uu-dai { cursor: pointer; font-family: var(--font-chinh); text-align: left; color: var(--ad-text-muted); font-size: .85rem; }
.chi-so-uu-dai strong { display: block; margin-top: .35rem; font-size: 1.45rem; color: var(--ad-text-heading); }
.chi-so-uu-dai[aria-pressed="true"] { border-color: var(--ad-primary-border); background: var(--ad-primary-subtle); color: var(--ad-text-heading); }
.bang-uu-dai { min-width: 850px; table-layout: fixed; }
.bang-uu-dai :is(th, td) { padding-inline: .8rem; }
.bang-uu-dai th:nth-child(2) { width: 22%; }
.bang-uu-dai th:nth-child(7) { width: 120px; }
.bang-uu-dai th:nth-child(6) { width: 112px; }
.chu-uu-dai { color: var(--ad-text-heading); overflow-wrap: anywhere; }
.giam-gia-uu-dai { color: var(--ad-success-text); white-space: nowrap; }
.giam-gia-uu-dai svg { flex-shrink: 0; }
@media (max-width: 767px) { .luoi-chi-so-uu-dai { grid-template-columns: repeat(2, minmax(0, 1fr)); } }

.btn-action-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  border: 1px solid var(--ad-border);
  background: var(--ad-surface);
  color: var(--ad-text-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-action-icon:hover {
  background: var(--ad-bg);
  color: var(--ad-text-heading);
  border-color: var(--ad-primary-border);
}

.btn-action-danger:hover {
  background: var(--ad-danger-bg);
  color: var(--ad-danger-text);
  border-color: var(--ad-danger-text);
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
