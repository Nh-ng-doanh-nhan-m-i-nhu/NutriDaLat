<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import {
  Mail,
  Search,
  RotateCw,
  Clock,
  CheckCircle2,
  AlertCircle,
  HelpCircle,
  Eye,
  Check,
  X,
  Phone,
  User,
  ShieldCheck,
  Users,
  ChevronLeft,
  ChevronRight,
  Filter,
  ArrowRight,
  Send,
  MessageSquare,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import {
  layDanhSachLienHe,
  layChiTietLienHe,
  capNhatXuLyLienHe,
  layDanhSachNhanSu,
  laLienHeDaKhoa,
  choPhepChonTrangThaiLienHe,
} from '@/services/lienHeService'

const xacThucStore = useXacThucStore()

// Quyền hạn người dùng hiện tại
const coQuyenXem = computed(() => xacThucStore.laAdmin || xacThucStore.coQuyen('LIEN_HE_XEM'))
const coQuyenXuLy = computed(() => xacThucStore.laAdmin || xacThucStore.coQuyen('LIEN_HE_XU_LY'))
const laAdmin = computed(() => xacThucStore.laAdmin)
const currentUserId = computed(() => xacThucStore.nguoiDung?.id)

// Trạng thái dữ liệu danh sách
const danhSachLienHe = ref([])
const tongSoBanGhi = ref(0)
const tongSoTrang = ref(0)
const trangHienTai = ref(0)
const kichThuocTrang = ref(20)

// Trạng thái giao diện
const dangTai = ref(false)
const dangXuLyLuu = ref(false)
const thongBaoLoi = ref('')
const thongBaoThanhCong = ref('')

// Bộ lọc & Tìm kiếm
const locTrangThai = ref('')
const tuKhoaTimKiem = ref('')
let timerTimKiem = null

// Danh sách nhân sự nội bộ (Dành cho Admin phân công)
const danhSachNhanSu = ref([])

// Modal chi tiết & Xử lý
const moModalChiTiet = ref(false)
const lienHeChiTiet = ref(null)
const dangTaiChiTiet = ref(false)
const formXuLy = ref({
  trangThai: 'CHO_XU_LY',
  ghiChuXuLy: '',
  assignedTo: null,
})
const loiModal = ref('')
const thanhCongModal = ref('')
const moXacNhanChuyenTrangThai = ref(false)

// Thống kê nhanh KPI
const soChoXuLy = computed(() => {
  return danhSachLienHe.value.filter((lh) => lh.trangThai === 'CHO_XU_LY').length
})
const soDangXuLy = computed(() => {
  return danhSachLienHe.value.filter((lh) => lh.trangThai === 'DANG_XU_LY').length
})
const soDaXuLy = computed(() => {
  return danhSachLienHe.value.filter((lh) => lh.trangThai === 'DA_XU_LY').length
})

// Kiểm tra quyền thao tác trên một liên hệ cụ thể
function coTheXuLyLienHe(lh) {
  if (!coQuyenXuLy.value) return false
  if (laAdmin.value) return true
  // Nhân viên: được xử lý liên hệ chưa gán hoặc đã gán cho chính mình
  return !lh.assignedTo || lh.assignedTo === currentUserId.value
}

// Kiểm tra yêu cầu liên hệ đã hoàn tất & bị khóa chỉnh sửa chưa
const daHoanTatVaKhoa = computed(() => laLienHeDaKhoa(lienHeChiTiet.value))

// Kiểm tra xem có đang chuyển tiến lên trạng thái mới khác trạng thái hiện tại không
const dangChuyenTrangThaiMoi = computed(() => {
  if (!lienHeChiTiet.value) return false
  return formXuLy.value.trangThai !== lienHeChiTiet.value.trangThai
})

// Tải danh sách liên hệ từ API
async function taiDanhSach(trang = 0) {
  if (!coQuyenXem.value) {
    thongBaoLoi.value = 'Bạn không có quyền xem thông tin liên hệ (LIEN_HE_XEM).'
    return
  }

  dangTai.value = true
  thongBaoLoi.value = ''
  trangHienTai.value = trang

  try {
    const res = await layDanhSachLienHe({
      trangThai: locTrangThai.value,
      tuKhoa: tuKhoaTimKiem.value,
      trang: trangHienTai.value,
      kichThuoc: kichThuocTrang.value,
    })

    if (res?.thanhCong && res?.duLieu) {
      danhSachLienHe.value = res.duLieu.content || []
      tongSoBanGhi.value = res.duLieu.totalElements || 0
      tongSoTrang.value = res.duLieu.totalPages || 0
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải danh sách liên hệ. Vui lòng thử lại.'
  } finally {
    dangTai.value = false
  }
}

// Xử lý tìm kiếm debounce
function khiNhapTuKhoa() {
  clearTimeout(timerTimKiem)
  timerTimKiem = setTimeout(() => {
    taiDanhSach(0)
  }, 400)
}

function khiThayDoiLocTrangThai(tt) {
  locTrangThai.value = tt
  taiDanhSach(0)
}

function lamMoiDuLieu() {
  thongBaoThanhCong.value = ''
  thongBaoLoi.value = ''
  taiDanhSach(trangHienTai.value)
}

// Tải danh sách nhân sự (Admin)
async function taiNhanSu() {
  if (laAdmin.value) {
    danhSachNhanSu.value = await layDanhSachNhanSu()
  }
}

// Mở Modal xem chi tiết & xử lý
async function xemChiTiet(lh) {
  loiModal.value = ''
  thanhCongModal.value = ''
  moModalChiTiet.value = true
  dangTaiChiTiet.value = true
  lienHeChiTiet.value = null

  try {
    const res = await layChiTietLienHe(lh.id)
    if (res?.thanhCong && res?.duLieu) {
      lienHeChiTiet.value = res.duLieu
      formXuLy.value = {
        trangThai: res.duLieu.trangThai || 'CHO_XU_LY',
        ghiChuXuLy: res.duLieu.ghiChuXuLy || '',
        assignedTo: res.duLieu.assignedTo || null,
      }
    }
  } catch (err) {
    loiModal.value = err.message || 'Không thể tải chi tiết yêu cầu liên hệ.'
  } finally {
    dangTaiChiTiet.value = false
  }
}

function dongModalChiTiet() {
  moXacNhanChuyenTrangThai.value = false
  moModalChiTiet.value = false
  lienHeChiTiet.value = null
  loiModal.value = ''
  thanhCongModal.value = ''
}

// Kiểm tra điều kiện hợp lệ trước khi lưu hoặc mở hộp thoại xác nhận chuyển trạng thái
function yeuCauLuuXuLy() {
  if (!lienHeChiTiet.value || dangXuLyLuu.value) return
  if (!coTheXuLyLienHe(lienHeChiTiet.value)) {
    loiModal.value = 'Bạn không có quyền cập nhật yêu cầu liên hệ này.'
    return
  }

  if (daHoanTatVaKhoa.value) {
    loiModal.value = 'Liên hệ này đã hoàn tất xử lý và đã được khóa, không thể chỉnh sửa.'
    return
  }

  if (!choPhepChonTrangThaiLienHe(lienHeChiTiet.value.trangThai, formXuLy.value.trangThai)) {
    loiModal.value = 'Không thể chuyển lùi trạng thái xử lý liên hệ.'
    return
  }

  if (dangChuyenTrangThaiMoi.value) {
    loiModal.value = ''
    thanhCongModal.value = ''
    moXacNhanChuyenTrangThai.value = true
    return
  }

  thucHienLuuXuLy()
}

// Lưu cập nhật xử lý
async function thucHienLuuXuLy() {
  if (!lienHeChiTiet.value) return
  moXacNhanChuyenTrangThai.value = false

  if (!coTheXuLyLienHe(lienHeChiTiet.value)) {
    loiModal.value = 'Bạn không có quyền cập nhật yêu cầu liên hệ này.'
    return
  }
  if (daHoanTatVaKhoa.value) {
    loiModal.value = 'Liên hệ này đã hoàn tất xử lý và đã được khóa, không thể chỉnh sửa.'
    return
  }
  if (!choPhepChonTrangThaiLienHe(lienHeChiTiet.value.trangThai, formXuLy.value.trangThai)) {
    loiModal.value = 'Không thể chuyển lùi trạng thái xử lý liên hệ.'
    return
  }

  dangXuLyLuu.value = true
  loiModal.value = ''
  thanhCongModal.value = ''

  try {
    const payload = {
      trangThai: formXuLy.value.trangThai,
      ghiChuXuLy: formXuLy.value.ghiChuXuLy,
    }

    // Chỉ Admin mới được gửi assignedTo khác null/thay đổi
    if (laAdmin.value) {
      payload.assignedTo = formXuLy.value.assignedTo ? Number(formXuLy.value.assignedTo) : null
    }

    const res = await capNhatXuLyLienHe(lienHeChiTiet.value.id, payload)
    if (res?.thanhCong && res?.duLieu) {
      lienHeChiTiet.value = res.duLieu
      formXuLy.value.trangThai = res.duLieu.trangThai
      formXuLy.value.ghiChuXuLy = res.duLieu.ghiChuXuLy || ''
      formXuLy.value.assignedTo = res.duLieu.assignedTo || null
      thanhCongModal.value = 'Đã cập nhật tiến độ xử lý liên hệ thành công!'

      // Tự động làm mới danh sách ngoài
      taiDanhSach(trangHienTai.value)
    }
  } catch (err) {
    loiModal.value = err.message || 'Cập nhật xử lý thất bại. Vui lòng kiểm tra lại.'
  } finally {
    dangXuLyLuu.value = false
  }
}

// Định dạng ngày giờ chuẩn Việt Nam
function dinhDangNgayGio(chuoiNgay) {
  if (!chuoiNgay) return '—'
  try {
    const d = new Date(chuoiNgay)
    return new Intl.DateTimeFormat('vi-VN', {
      hour: '2-digit',
      minute: '2-digit',
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    }).format(d)
  } catch {
    return chuoiNgay
  }
}

// Cấu hình nhãn và class trạng thái
function nhanTrangThai(tt) {
  switch (tt) {
    case 'CHO_XU_LY':
      return { ten: 'Chờ xử lý', class: 'admin-badge-warning' }
    case 'DANG_XU_LY':
      return { ten: 'Đang xử lý', class: 'admin-badge-info' }
    case 'DA_XU_LY':
      return { ten: 'Đã xử lý', class: 'admin-badge-success' }
    default:
      return { ten: tt || 'Chưa rõ', class: 'admin-badge-secondary' }
  }
}

onMounted(() => {
  taiDanhSach(0)
  taiNhanSu()
})
</script>

<template>
  <div class="quan-ly-lien-he-tab">
    <!-- 1. Header & Actions -->
    <div class="admin-card p-3 p-md-4 mb-4">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-3">
          <div class="header-icon-box">
            <Mail :size="24" />
          </div>
          <div>
            <div class="d-flex align-items-center gap-2">
              <h5 class="fw-bold mb-0" style="color: var(--ad-primary);">
                Quản Lý Liên Hệ & CSKH
              </h5>
              <span class="admin-badge admin-badge-success">
                {{ tongSoBanGhi }} yêu cầu
              </span>
            </div>
            <div class="text-muted small mt-1">
              Tiếp nhận, xử lý thắc mắc đặc sản, khảo sát cước vận chuyển và chăm sóc khách hàng
            </div>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2">
          <button
            @click="lamMoiDuLieu"
            class="admin-btn admin-btn-secondary"
            :disabled="dangTai"
            title="Tải lại danh sách"
          >
            <RotateCw :size="15" :class="{ 'spin-anim': dangTai }" />
            <span class="d-none d-sm-inline">Làm mới</span>
          </button>
        </div>
      </div>
    </div>

    <!-- 2. Thống kê nhanh Metric Cards -->
    <div class="row g-3 mb-4">
      <div class="col-6 col-lg-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">TỔNG LIÊN HỆ</span>
            <div class="admin-kpi-icon icon-blue">
              <Mail :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value">{{ tongSoBanGhi }}</div>
          <div class="text-muted small mt-1">Khách gửi qua website</div>
        </div>
      </div>

      <div class="col-6 col-lg-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">CHỜ XỬ LÝ</span>
            <div class="admin-kpi-icon icon-amber">
              <Clock :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value text-warning">{{ soChoXuLy }}</div>
          <div class="text-muted small mt-1">Cần phản hồi sớm</div>
        </div>
      </div>

      <div class="col-6 col-lg-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">ĐANG XỬ LÝ</span>
            <div class="admin-kpi-icon icon-blue">
              <MessageSquare :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value text-primary">{{ soDangXuLy }}</div>
          <div class="text-muted small mt-1">Đang tư vấn khách</div>
        </div>
      </div>

      <div class="col-6 col-lg-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-semibold">ĐÃ HOÀN TẤT</span>
            <div class="admin-kpi-icon icon-emerald">
              <CheckCircle2 :size="18" />
            </div>
          </div>
          <div class="admin-kpi-value text-success">{{ soDaXuLy }}</div>
          <div class="text-muted small mt-1">Đã giải quyết xong</div>
        </div>
      </div>
    </div>

    <!-- 3. Bộ lọc & Tìm kiếm -->
    <div class="admin-card p-3 mb-4">
      <div class="row g-2 align-items-center">
        <!-- Ô tìm kiếm từ khóa -->
        <div class="col-12 col-md-5">
          <div class="position-relative">
            <input
              type="text"
              class="admin-form-input ps-5 pe-3"
              placeholder="Tìm theo họ tên, SĐT, email, chủ đề..."
              v-model="tuKhoaTimKiem"
              @input="khiNhapTuKhoa"
            />
            <Search
              :size="16"
              class="position-absolute text-muted"
              style="left: 14px; top: 50%; transform: translateY(-50%); pointer-events: none;"
            />
          </div>
        </div>

        <!-- Bộ nút lọc trạng thái -->
        <div class="col-12 col-md-7">
          <div class="d-flex align-items-center justify-content-md-end flex-wrap gap-2">
            <button
              type="button"
              class="admin-btn-pill"
              :class="{ 'active': locTrangThai === '' }"
              @click="khiThayDoiLocTrangThai('')"
            >
              Tất cả ({{ tongSoBanGhi }})
            </button>
            <button
              type="button"
              class="admin-btn-pill"
              :class="{ 'active': locTrangThai === 'CHO_XU_LY' }"
              @click="khiThayDoiLocTrangThai('CHO_XU_LY')"
            >
              Chờ xử lý
            </button>
            <button
              type="button"
              class="admin-btn-pill"
              :class="{ 'active': locTrangThai === 'DANG_XU_LY' }"
              @click="khiThayDoiLocTrangThai('DANG_XU_LY')"
            >
              Đang xử lý
            </button>
            <button
              type="button"
              class="admin-btn-pill"
              :class="{ 'active': locTrangThai === 'DA_XU_LY' }"
              @click="khiThayDoiLocTrangThai('DA_XU_LY')"
            >
              Đã xử lý
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Thông báo lỗi hoặc thành công -->
    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-4" role="alert">
      <AlertCircle :size="18" class="flex-shrink-0" />
      <div>{{ thongBaoLoi }}</div>
    </div>
    <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert">
      <CheckCircle2 :size="18" class="flex-shrink-0" />
      <div>{{ thongBaoThanhCong }}</div>
    </div>

    <!-- 4. Danh sách Liên hệ (Table) -->
    <div class="admin-card p-0 mb-4 overflow-hidden">
      <!-- Loading indicator -->
      <div v-if="dangTai" class="p-5 text-center text-muted">
        <RotateCw :size="24" class="spin-anim mb-2 text-success" />
        <p class="mb-0">Đang tải danh sách liên hệ...</p>
      </div>

      <!-- Empty state khi không có dữ liệu -->
      <div v-else-if="danhSachLienHe.length === 0" class="p-5 text-center text-muted">
        <div class="mb-3">
          <Mail :size="48" style="opacity: 0.3;" />
        </div>
        <h6 class="fw-bold text-dark">Chưa có yêu cầu liên hệ nào</h6>
        <p class="small text-muted mb-3">
          {{ tuKhoaTimKiem || locTrangThai ? 'Không tìm thấy liên hệ khớp với tiêu chí lọc.' : 'Hiện tại chưa có khách hàng nào gửi tin nhắn liên hệ.' }}
        </p>
        <button
          v-if="tuKhoaTimKiem || locTrangThai"
          @click="locTrangThai = ''; tuKhoaTimKiem = ''; taiDanhSach(0);"
          class="admin-btn admin-btn-secondary"
        >
          Xóa bộ lọc
        </button>
      </div>

      <!-- Bảng dữ liệu liên hệ -->
      <div v-else class="table-responsive">
        <table class="admin-table table mb-0 align-middle">
          <thead>
            <tr>
              <th style="width: 70px;" class="text-center">#</th>
              <th style="min-width: 180px;">Khách hàng</th>
              <th style="min-width: 240px;">Chủ đề & Nội dung</th>
              <th style="width: 140px;">Thời gian gửi</th>
              <th style="width: 160px;">Phụ trách</th>
              <th style="width: 130px;" class="text-center">Trạng thái</th>
              <th style="width: 120px;" class="text-end pe-4">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="item in danhSachLienHe"
              :key="item.id"
              :class="{ 'table-active': item.assignedTo === currentUserId }"
            >
              <td class="text-center fw-bold text-muted">#{{ item.id }}</td>

              <!-- Thông tin người gửi -->
              <td>
                <div class="fw-bold text-dark">{{ item.hoTen }}</div>
                <div class="text-muted small d-flex align-items-center gap-1 mt-1">
                  <span>{{ item.thongTinLienHe }}</span>
                </div>
              </td>

              <!-- Chủ đề & Tóm tắt -->
              <td>
                <div class="fw-semibold text-dark text-truncate" style="max-width: 280px;" :title="item.chuDe">
                  {{ item.chuDe }}
                </div>
                <div class="text-muted small text-truncate mt-1" style="max-width: 280px;" :title="item.noiDung">
                  {{ item.noiDung }}
                </div>
              </td>

              <!-- Thời gian gửi -->
              <td class="small text-muted">
                {{ dinhDangNgayGio(item.createdAt) }}
              </td>

              <!-- Nhân viên phụ trách -->
              <td>
                <div v-if="item.assignedTo" class="d-flex align-items-center gap-1">
                  <span class="badge bg-light text-dark border">
                    {{ item.tenNhanVienXuLy || 'Nhân viên #' + item.assignedTo }}
                  </span>
                  <span v-if="item.assignedTo === currentUserId" class="badge bg-success-subtle text-success extra-small">
                    Của tôi
                  </span>
                </div>
                <span v-else class="text-muted small fst-italic">
                  Chưa phân công
                </span>
              </td>

              <!-- Trạng thái -->
              <td class="text-center">
                <span class="admin-badge" :class="nhanTrangThai(item.trangThai).class">
                  {{ nhanTrangThai(item.trangThai).ten }}
                </span>
              </td>

              <!-- Nút Thao tác -->
              <td class="text-end pe-4">
                <button
                  type="button"
                  class="admin-btn admin-btn-sm admin-btn-secondary"
                  @click="xemChiTiet(item)"
                  title="Xem và xử lý liên hệ"
                >
                  <Eye :size="14" />
                  <span>Chi tiết</span>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Phân trang -->
      <div
        v-if="tongSoTrang > 1"
        class="d-flex align-items-center justify-content-between p-3 border-top bg-light flex-wrap gap-2"
      >
        <span class="small text-muted">
          Hiển thị trang <strong>{{ trangHienTai + 1 }}</strong> / <strong>{{ tongSoTrang }}</strong> (Tổng {{ tongSoBanGhi }} yêu cầu)
        </span>
        <div class="d-flex align-items-center gap-1">
          <button
            class="admin-btn admin-btn-sm admin-btn-secondary"
            :disabled="trangHienTai === 0 || dangTai"
            @click="taiDanhSach(trangHienTai - 1)"
          >
            <ChevronLeft :size="14" />
            <span>Trước</span>
          </button>
          <button
            class="admin-btn admin-btn-sm admin-btn-secondary"
            :disabled="trangHienTai >= tongSoTrang - 1 || dangTai"
            @click="taiDanhSach(trangHienTai + 1)"
          >
            <span>Sau</span>
            <ChevronRight :size="14" />
          </button>
        </div>
      </div>
    </div>

    <!-- 5. Modal Chi Tiết & Xử Lý Liên Hệ (FR-041) -->
    <div v-if="moModalChiTiet" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 680px;">
        <div class="admin-modal-header d-flex align-items-center justify-content-between border-bottom pb-3">
          <div class="d-flex align-items-center gap-2">
            <Mail :size="20" class="text-success" />
            <h5 class="h6 fw-bold mb-0 text-heading">
              Chi Tiết Yêu Cầu Liên Hệ #{{ lienHeChiTiet?.id }}
            </h5>
          </div>
          <button type="button" class="btn-close" @click="dongModalChiTiet" :disabled="dangXuLyLuu"></button>
        </div>

        <div class="admin-modal-body py-3">
          <!-- Loading khi tải chi tiết -->
          <div v-if="dangTaiChiTiet" class="p-4 text-center text-muted">
            <RotateCw :size="20" class="spin-anim mb-2 text-success" />
            <p class="mb-0 small">Đang nạp chi tiết liên hệ...</p>
          </div>

          <div v-else-if="lienHeChiTiet">
            <!-- Thông báo modal -->
            <div v-if="loiModal" class="alert alert-danger small py-2 px-3 mb-3 d-flex align-items-center gap-2">
              <AlertCircle :size="15" class="flex-shrink-0" />
              <span>{{ loiModal }}</span>
            </div>
            <div v-if="thanhCongModal" class="alert alert-success small py-2 px-3 mb-3 d-flex align-items-center gap-2">
              <CheckCircle2 :size="15" class="flex-shrink-0" />
              <span>{{ thanhCongModal }}</span>
            </div>

            <!-- Khối 1: Thông tin khách hàng & Yêu cầu -->
            <div class="bg-light p-3 rounded-3 mb-3 border">
              <div class="row g-2">
                <div class="col-12 col-sm-6">
                  <span class="text-muted extra-small d-block">NGƯỜI GỬI</span>
                  <strong class="text-dark">{{ lienHeChiTiet.hoTen }}</strong>
                </div>
                <div class="col-12 col-sm-6">
                  <span class="text-muted extra-small d-block">THÔNG TIN LIÊN HỆ</span>
                  <strong class="text-dark">{{ lienHeChiTiet.thongTinLienHe }}</strong>
                </div>
                <div class="col-12 mt-2">
                  <span class="text-muted extra-small d-block">CHỦ ĐỀ LIÊN HỆ</span>
                  <strong class="text-dark">{{ lienHeChiTiet.chuDe }}</strong>
                </div>
                <div class="col-12 mt-2">
                  <span class="text-muted extra-small d-block">NỘI DUNG YÊU CẦU</span>
                  <div class="p-2 bg-white rounded border text-dark mt-1" style="white-space: pre-wrap; font-size: 0.9rem;">
                    {{ lienHeChiTiet.noiDung }}
                  </div>
                </div>
                <div class="col-12 col-sm-6 mt-2">
                  <span class="text-muted extra-small d-block">THỜI GIAN TIẾP NHẬN</span>
                  <span class="small text-muted">{{ dinhDangNgayGio(lienHeChiTiet.createdAt) }}</span>
                </div>
                <div class="col-12 col-sm-6 mt-2">
                  <span class="text-muted extra-small d-block">THỜI GIAN HOÀN TẤT</span>
                  <span class="small text-muted">{{ dinhDangNgayGio(lienHeChiTiet.resolvedAt) }}</span>
                </div>
              </div>
            </div>

            <!-- Khối 2: Cập nhật xử lý (FR-041) -->
            <div class="border-top pt-3">
              <h6 class="fw-bold text-dark mb-3 d-flex align-items-center gap-2">
                <ShieldCheck :size="18" class="text-success" />
                <span>Tiến Độ & Biên Bản Xử Lý</span>
              </h6>

              <!-- Cảnh báo nếu không có quyền xử lý -->
              <div v-if="!coTheXuLyLienHe(lienHeChiTiet)" class="alert alert-warning small py-2 px-3 mb-3">
                <AlertCircle :size="14" class="me-1" />
                <span>Bạn đang ở chế độ <strong>Chỉ xem</strong>. Liên hệ này do nhân viên khác phụ trách hoặc bạn chưa được cấp quyền LIEN_HE_XU_LY.</span>
              </div>

              <!-- Cảnh báo nếu đã hoàn tất DA_XU_LY -> khóa hoàn toàn -->
              <div v-if="daHoanTatVaKhoa" class="alert alert-info small py-2 px-3 mb-3">
                <CheckCircle2 :size="14" class="me-1" />
                <span>Liên hệ này đã hoàn tất xử lý và đã được khóa. Không thể thay đổi trạng thái, phân công hay ghi chú nữa.</span>
              </div>

              <div class="row g-3">
                <!-- Chọn trạng thái -->
                <div class="col-12 col-sm-6 d-flex flex-column">
                  <label for="lh-trang-thai" class="form-label d-block w-100 small fw-bold text-dark mb-1">
                    Trạng thái xử lý <span class="text-danger">*</span>
                  </label>
                  <select
                    id="lh-trang-thai"
                    v-model="formXuLy.trangThai"
                    class="admin-select w-100 d-block"
                    :disabled="daHoanTatVaKhoa || !coTheXuLyLienHe(lienHeChiTiet)"
                  >
                    <option
                      value="CHO_XU_LY"
                      :disabled="!choPhepChonTrangThaiLienHe(lienHeChiTiet.trangThai, 'CHO_XU_LY')"
                    >
                      Chờ xử lý
                    </option>
                    <option
                      value="DANG_XU_LY"
                      :disabled="!choPhepChonTrangThaiLienHe(lienHeChiTiet.trangThai, 'DANG_XU_LY')"
                    >
                      Đang xử lý
                    </option>
                    <option
                      value="DA_XU_LY"
                      :disabled="!choPhepChonTrangThaiLienHe(lienHeChiTiet.trangThai, 'DA_XU_LY')"
                    >
                      Đã xử lý (Hoàn tất)
                    </option>
                  </select>
                </div>

                <!-- Phân công nhân viên (Chỉ Admin mới có quyền chọn) -->
                <div class="col-12 col-sm-6 d-flex flex-column">
                  <label for="lh-phu-trach" class="form-label d-block w-100 small fw-bold text-dark mb-1">
                    Phân công phụ trách
                  </label>
                  <select
                    v-if="laAdmin"
                    id="lh-phu-trach"
                    v-model="formXuLy.assignedTo"
                    class="admin-select w-100 d-block"
                    :disabled="daHoanTatVaKhoa || !coTheXuLyLienHe(lienHeChiTiet)"
                  >
                    <option :value="null">-- Chưa phân công --</option>
                    <option
                      v-for="ns in danhSachNhanSu"
                      :key="ns.id"
                      :value="ns.id"
                    >
                      {{ ns.nhanHienThi || (ns.hoTen && ns.tenDangNhap ? `${ns.hoTen} (${ns.tenDangNhap})` : (ns.hoTen || ns.tenDangNhap)) }}
                    </option>
                  </select>
                  <div v-else class="admin-input w-100 bg-light text-muted d-flex align-items-center">
                    {{ lienHeChiTiet.tenNhanVienXuLy || (lienHeChiTiet.assignedTo ? 'Nhân viên #' + lienHeChiTiet.assignedTo : 'Tự động gán cho bạn khi xử lý') }}
                  </div>
                </div>

                <!-- Ghi chú xử lý -->
                <div class="col-12 khoi-ghi-chu-xu-ly">
                  <label for="lh-ghi-chu" class="form-label d-block w-100 small fw-bold text-dark mb-1">
                    Ghi chú xử lý / Biên bản tư vấn
                  </label>
                  <textarea
                    id="lh-ghi-chu"
                    v-model="formXuLy.ghiChuXuLy"
                    rows="4"
                    class="admin-input w-100 d-block"
                    placeholder="Nhập nội dung tư vấn, phản hồi cho khách hàng qua điện thoại/email hoặc ghi chú nội bộ..."
                    maxlength="3000"
                    :disabled="daHoanTatVaKhoa || !coTheXuLyLienHe(lienHeChiTiet)"
                  ></textarea>
                  <div class="ghi-chu-dem-ky-tu small text-muted mt-1 w-100">
                    <span>Tối đa 3.000 ký tự (không dùng thẻ HTML nguy hiểm)</span>
                    <span>{{ formXuLy.ghiChuXuLy?.length || 0 }}/3000</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="admin-modal-footer d-flex align-items-center justify-content-end gap-2 border-top pt-3">
          <button
            type="button"
            class="admin-btn admin-btn-secondary"
            @click="dongModalChiTiet"
            :disabled="dangXuLyLuu"
          >
            Đóng
          </button>
          <button
            v-if="coTheXuLyLienHe(lienHeChiTiet) && !daHoanTatVaKhoa"
            type="button"
            class="admin-btn admin-btn-primary"
            @click="yeuCauLuuXuLy"
            :disabled="dangXuLyLuu"
          >
            <RotateCw v-if="dangXuLyLuu" :size="15" class="spin-anim" />
            <Check v-else :size="15" />
            <span>Lưu Xử Lý</span>
          </button>
        </div>
      </div>
    </div>

    <!-- 6. Modal Xác Nhận Chuyển Trạng Thái Một Chiều -->
    <div v-if="moXacNhanChuyenTrangThai" class="admin-modal-backdrop" style="z-index: 1070;">
      <div class="admin-modal-card" style="max-width: 440px;">
        <div class="admin-modal-header d-flex align-items-center justify-content-between border-bottom pb-3">
          <h5 class="h6 fw-bold mb-0 text-heading">Xác nhận chuyển trạng thái</h5>
          <button type="button" class="btn-close" @click="moXacNhanChuyenTrangThai = false" :disabled="dangXuLyLuu"></button>
        </div>
        <div class="admin-modal-body py-3">
          <p class="small text-dark mb-0">
            Xác nhận chuyển trạng thái liên hệ sang
            <strong>{{ nhanTrangThai(formXuLy.trangThai).ten }}</strong>?
            {{
              formXuLy.trangThai === 'DA_XU_LY'
                ? 'Sau khi xác nhận sẽ khóa hoàn toàn yêu cầu liên hệ, không thể chỉnh sửa hay quay lại trạng thái trước đó.'
                : 'Sau khi xác nhận sẽ không thể quay lại trạng thái trước đó.'
            }}
          </p>
        </div>
        <div class="admin-modal-footer d-flex align-items-center justify-content-end gap-2 border-top pt-3">
          <button
            type="button"
            class="admin-btn admin-btn-secondary btn-sm"
            @click="moXacNhanChuyenTrangThai = false"
            :disabled="dangXuLyLuu"
          >
            Hủy bỏ
          </button>
          <button
            type="button"
            class="admin-btn admin-btn-primary btn-sm"
            @click="thucHienLuuXuLy"
            :disabled="dangXuLyLuu"
          >
            <Check :size="14" />
            <span>Xác nhận lưu</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.quan-ly-lien-he-tab {
  animation: fadeIn 0.25s ease-in-out;
}

.header-icon-box {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: var(--ad-primary-subtle, #e8f5e9);
  color: var(--ad-primary, #2e7d32);
}

.admin-btn-pill {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.82rem;
  font-weight: 500;
  border: 1px solid var(--ad-border, #dee2e6);
  background: transparent;
  color: var(--ad-text-muted, #6c757d);
  cursor: pointer;
  transition: all 0.2s;
}

.admin-btn-pill:hover {
  background: var(--ad-bg-hover, #f8f9fa);
  color: var(--ad-text-heading, #212529);
}

.admin-btn-pill.active {
  background: var(--ad-primary, #2e7d32);
  color: #fff;
  border-color: var(--ad-primary, #2e7d32);
}

.admin-badge-warning {
  background: #fff3cd;
  color: #856404;
}

.admin-badge-info {
  background: #cff4fc;
  color: #055160;
}

.admin-badge-success {
  background: #d1e7dd;
  color: #0f5132;
}

.admin-badge-secondary {
  background: #e2e3e5;
  color: #41464b;
}

.extra-small {
  font-size: 0.72rem;
}

.admin-modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1060;
  padding: 1rem;
}

.admin-modal-card {
  background: var(--ad-card-bg, #fff);
  border-radius: 12px;
  width: 100%;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
}

.admin-modal-header,
.admin-modal-footer {
  padding: 1rem 1.25rem;
}

.admin-modal-body {
  padding: 1rem 1.25rem;
  overflow-y: auto;
}

.khoi-ghi-chu-xu-ly {
  display: flex;
  flex-direction: column;
  width: 100%;
}

.khoi-ghi-chu-xu-ly label,
.khoi-ghi-chu-xu-ly textarea {
  display: block;
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}

.khoi-ghi-chu-xu-ly .ghi-chu-dem-ky-tu {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.5rem;
  width: 100%;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(4px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
