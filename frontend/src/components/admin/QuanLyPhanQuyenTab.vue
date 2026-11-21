<template>
  <div class="quan-ly-phan-quyen">
    <!-- 1. Header & Quick Overview -->
    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <div>
        <div class="d-flex align-items-center gap-2">
          <h2 class="h4 fw-bold mb-0 text-pine d-flex align-items-center gap-2">
            <Shield :size="24" class="text-accent" />
            <span>Ma Trận Phân Quyền RBAC</span>
          </h2>
          <span class="badge bg-pine text-white px-2.5 py-1 rounded-pill small">
            33 Quyền Nguyên Tử
          </span>
        </div>
        <p class="text-muted small mb-0 mt-1">
          Thiết lập quyền truy cập chi tiết theo ma trận chức năng V2.1 REV2 và nguyên tắc đặc quyền tối thiểu (Least Privilege).
        </p>
      </div>

      <div class="d-flex align-items-center gap-2">
        <button
          @click="taiDuLieu"
          class="btn btn-outline-secondary btn-sm d-flex align-items-center gap-1.5 shadow-sm rounded-3 px-3 py-2"
          :disabled="dangTai"
          title="Tải lại ma trận quyền"
        >
          <RotateCw :size="15" :class="{ 'spin-anim': dangTai }" />
          <span class="d-none d-sm-inline">Làm mới</span>
        </button>

        <button
          @click="luuPhanQuyen"
          class="btn btn-nutridalat btn-sm d-flex align-items-center gap-1.5 shadow-sm rounded-3 px-3.5 py-2 fw-semibold"
          :disabled="dangLuu || !coThayDoi"
        >
          <span v-if="dangLuu" class="spinner-border spinner-border-sm"></span>
          <Save v-else :size="16" />
          <span>Lưu Ma Trận Quyền</span>
          <span v-if="coThayDoi" class="badge bg-warning text-dark ms-1 rounded-pill x-small">
            Đã sửa
          </span>
        </button>
      </div>
    </div>

    <!-- 2. Thẻ Chọn Vai Trò (Role Cards) -->
    <div class="row g-3 mb-4">
      <div
        v-for="vt in danhSachVaiTro"
        :key="vt.id"
        class="col-12 col-sm-6 col-lg-3"
      >
        <div
          class="card role-card border rounded-4 p-3 h-100 cursor-pointer transition-all"
          :class="vaiTroDangChon?.id === vt.id ? 'role-card-active shadow-sm' : 'border-light-subtle shadow-2xs'"
          @click="chonVaiTro(vt)"
        >
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span
              class="badge rounded-pill px-2.5 py-1 x-small fw-semibold"
              :class="getBadgeRoleClass(vt.ma)"
            >
              {{ vt.ma }}
            </span>
            <span class="small fw-bold text-pine">
              {{ demSoQuyenCuaVaiTro(vt.id) }} / {{ danhSachTatCaQuyen.length }}
            </span>
          </div>

          <h3 class="h6 fw-bold mb-1 text-pine">{{ vt.ten }}</h3>
          <p class="text-muted x-small mb-2 text-truncate-2" style="min-height: 2.2rem;">
            {{ vt.moTa || 'Chưa có mô tả' }}
          </p>

          <div class="progress" style="height: 6px;">
            <div
              class="progress-bar"
              :class="getProgressBarClass(vt.ma)"
              role="progressbar"
              :style="{ width: tinhPhanTramQuyen(vt.id) + '%' }"
            ></div>
          </div>
        </div>
      </div>
    </div>

    <!-- 3. Thanh Công Cụ & Bộ Lọc Phân Hệ -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
      <div class="card-body p-3">
        <!-- Phân hệ Pills -->
        <div class="d-flex flex-wrap gap-1.5 pb-2.5 mb-2.5 border-bottom">
          <button
            class="btn btn-sm rounded-pill px-3 py-1 fw-medium"
            :class="phanHeDangChon === '' ? 'btn-pine text-white' : 'btn-light text-muted'"
            @click="phanHeDangChon = ''"
          >
            Tất cả phân hệ ({{ danhSachTatCaQuyen.length }})
          </button>
          <button
            v-for="ph in danhSachPhanHe"
            :key="ph"
            class="btn btn-sm rounded-pill px-3 py-1 fw-medium"
            :class="phanHeDangChon === ph ? 'btn-pine text-white' : 'btn-light text-muted'"
            @click="phanHeDangChon = ph"
          >
            {{ ph }} ({{ demSoQuyenTheoPhanHe(ph) }})
          </button>
        </div>

        <!-- Tìm kiếm & Thao tác nhanh -->
        <div class="row g-2 align-items-center">
          <div class="col-12 col-md-6">
            <div class="input-group input-group-sm">
              <span class="input-group-text bg-light border-end-0 text-muted">
                <Search :size="15" />
              </span>
              <input
                v-model="tuKhoaTimKiem"
                type="text"
                class="form-control bg-light border-start-0"
                placeholder="Tìm kiếm theo mã quyền hoặc tên chức năng..."
              />
              <button
                v-if="tuKhoaTimKiem"
                @click="tuKhoaTimKiem = ''"
                class="btn btn-light border"
                type="button"
              >
                <X :size="14" />
              </button>
            </div>
          </div>

          <div class="col-12 col-md-6 d-flex justify-content-md-end gap-2">
            <button
              @click="chonTatCaTrongPhanHe"
              class="btn btn-outline-primary btn-sm rounded-3 px-2.5 py-1.5 d-flex align-items-center gap-1 x-small fw-semibold"
              :disabled="vaiTroDangChon?.ma === 'ADMIN'"
            >
              <CheckSquare :size="14" />
              <span>Bật tất cả mục hiển thị</span>
            </button>
            <button
              @click="boChonTatCaTrongPhanHe"
              class="btn btn-outline-danger btn-sm rounded-3 px-2.5 py-1.5 d-flex align-items-center gap-1 x-small fw-semibold"
              :disabled="vaiTroDangChon?.ma === 'ADMIN'"
            >
              <Square :size="14" />
              <span>Bỏ chọn tất cả mục hiển thị</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 4. Thông báo Toast / Feedback -->
    <div v-if="thongBao.noiDung" class="alert alert-dismissible fade show rounded-3 p-3 mb-4 shadow-sm" :class="thongBao.loai === 'success' ? 'alert-success border-success' : 'alert-danger border-danger'">
      <div class="d-flex align-items-center gap-2">
        <CheckCircle2 v-if="thongBao.loai === 'success'" :size="18" />
        <AlertTriangle v-else :size="18" />
        <span>{{ thongBao.noiDung }}</span>
      </div>
      <button type="button" class="btn-close" @click="thongBao.noiDung = ''"></button>
    </div>

    <!-- 5. Bảng Ma Trận Phân Quyền Chi Tiết -->
    <div class="card border-0 shadow-sm rounded-4 overflow-hidden mb-4">
      <div class="card-header bg-white border-bottom p-3.5 d-flex align-items-center justify-content-between">
        <div class="d-flex align-items-center gap-2">
          <Sliders :size="18" class="text-pine" />
          <span class="fw-bold text-pine">
            Cấu hình quyền cho vai trò: <strong class="text-accent">{{ vaiTroDangChon?.ten }}</strong>
          </span>
          <span class="badge bg-light text-secondary border font-monospace x-small">
            {{ vaiTroDangChon?.ma }}
          </span>
        </div>
        <div class="small text-muted">
          Đang cấp <strong>{{ tapQuyenDangChon.size }}</strong> / {{ danhSachTatCaQuyen.length }} quyền
        </div>
      </div>

      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="bg-light text-muted small text-uppercase">
            <tr>
              <th scope="col" class="ps-3 py-3" style="width: 180px;">Phân Hệ</th>
              <th scope="col" class="py-3" style="width: 260px;">Quyền Nguyên Tử</th>
              <th scope="col" class="py-3">Mô Tả & Quy Tắc An Ninh</th>
              <th scope="col" class="pe-3 py-3 text-center" style="width: 140px;">Cấp Quyền</th>
            </tr>
          </thead>
          <tbody>
            <!-- Loading -->
            <tr v-if="dangTai" v-for="n in 5" :key="n">
              <td colspan="4" class="py-4 text-center">
                <div class="placeholder-glow">
                  <span class="placeholder col-12 rounded"></span>
                </div>
              </td>
            </tr>

            <!-- Empty -->
            <tr v-else-if="danhSachQuyenHienThi.length === 0">
              <td colspan="4" class="py-5 text-center text-muted">
                <Shield :size="40" class="text-secondary opacity-50 mb-2" />
                <p class="mb-0 fw-medium">Không tìm thấy quyền nào phù hợp với bộ lọc</p>
              </td>
            </tr>

            <!-- Permission Rows -->
            <tr
              v-else
              v-for="q in danhSachQuyenHienThi"
              :key="q.id"
              :class="{ 'table-active-row': tapQuyenDangChon.has(q.id) }"
            >
              <td class="ps-3">
                <span class="badge bg-light text-dark border px-2 py-1 x-small fw-semibold">
                  {{ q.phanHe }}
                </span>
              </td>
              <td>
                <div class="fw-semibold text-pine">{{ q.ten }}</div>
                <div class="d-flex align-items-center gap-1.5 mt-0.5">
                  <span class="badge bg-pine-subtle text-pine border border-pine-subtle x-small font-monospace">
                    {{ q.ma }}
                  </span>
                </div>
              </td>
              <td>
                <div class="small text-dark">{{ q.moTa }}</div>
                <div class="x-small text-muted mt-0.5 d-flex align-items-center gap-1">
                  <Info :size="12" class="text-secondary" />
                  <span>{{ layGhiChuAnNinh(q.ma) }}</span>
                </div>
              </td>
              <td class="pe-3 text-center">
                <div class="form-check form-switch d-inline-block">
                  <input
                    class="form-check-input switch-perm"
                    type="checkbox"
                    role="switch"
                    :checked="tapQuyenDangChon.has(q.id)"
                    :disabled="vaiTroDangChon?.ma === 'ADMIN'"
                    @change="toggleQuyen(q.id)"
                    :title="vaiTroDangChon?.ma === 'ADMIN' ? 'Admin luôn có toàn bộ 33 quyền' : 'Bật/tắt quyền này'"
                  />
                </div>
                <div
                  class="x-small fw-semibold mt-0.5"
                  :class="tapQuyenDangChon.has(q.id) ? 'text-success' : 'text-muted'"
                >
                  {{ tapQuyenDangChon.has(q.id) ? 'Đã cấp' : 'Chưa cấp' }}
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Shield,
  Sliders,
  Search,
  X,
  RotateCw,
  Save,
  CheckSquare,
  Square,
  CheckCircle2,
  AlertTriangle,
  Info,
} from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'

// State dữ liệu
const danhSachVaiTro = ref([])
const danhSachTatCaQuyen = ref([])
const vaiTroDangChon = ref(null)
const tapQuyenDangChon = ref(new Set())
const tapQuyenGoc = ref(new Set())

const dangTai = ref(false)
const dangLuu = ref(false)

// Bộ lọc
const tuKhoaTimKiem = ref('')
const phanHeDangChon = ref('')

// Thông báo
const thongBao = ref({
  noiDung: '',
  loai: 'success',
})

// Kiểm tra có thay đổi chưa lưu
const coThayDoi = computed(() => {
  if (tapQuyenDangChon.value.size !== tapQuyenGoc.value.size) return true
  for (const id of tapQuyenDangChon.value) {
    if (!tapQuyenGoc.value.has(id)) return true
  }
  return false
})

// Danh sách các phân hệ duy nhất
const danhSachPhanHe = computed(() => {
  const setPh = new Set()
  danhSachTatCaQuyen.value.forEach((q) => {
    if (q.phanHe) setPh.add(q.phanHe)
  })
  return Array.from(setPh)
})

// Danh sách quyền hiển thị sau lọc
const danhSachQuyenHienThi = computed(() => {
  return danhSachTatCaQuyen.value.filter((q) => {
    // Lọc theo phân hệ
    if (phanHeDangChon.value && q.phanHe !== phanHeDangChon.value) {
      return false
    }

    // Lọc theo từ khóa
    if (tuKhoaTimKiem.value && tuKhoaTimKiem.value.trim()) {
      const kw = tuKhoaTimKiem.value.toLowerCase().trim()
      const matchMa = q.ma?.toLowerCase().includes(kw)
      const matchTen = q.ten?.toLowerCase().includes(kw)
      const matchMoTa = q.moTa?.toLowerCase().includes(kw)
      if (!matchMa && !matchTen && !matchMoTa) return false
    }

    return true
  })
})

function demSoQuyenTheoPhanHe(ph) {
  return danhSachTatCaQuyen.value.filter((q) => q.phanHe === ph).length
}

function demSoQuyenCuaVaiTro(vaiTroId) {
  const vt = danhSachVaiTro.value.find((v) => v.id === vaiTroId)
  if (!vt) return 0
  // Nếu là vai trò đang chọn thì dùng tập hiện tại
  if (vaiTroDangChon.value && vaiTroDangChon.value.id === vaiTroId) {
    return tapQuyenDangChon.value.size
  }
  return vt.quyens ? vt.quyens.length : 0
}

function tinhPhanTramQuyen(vaiTroId) {
  const tong = danhSachTatCaQuyen.value.length
  if (tong === 0) return 0
  const sl = demSoQuyenCuaVaiTro(vaiTroId)
  return Math.round((sl / tong) * 100)
}

function chonVaiTro(vt) {
  vaiTroDangChon.value = vt
  const setQ = new Set((vt.quyens || []).map((q) => q.id))
  tapQuyenDangChon.value = new Set(setQ)
  tapQuyenGoc.value = new Set(setQ)
}

function toggleQuyen(quyenId) {
  if (vaiTroDangChon.value?.ma === 'ADMIN') return

  const s = new Set(tapQuyenDangChon.value)
  if (s.has(quyenId)) {
    s.delete(quyenId)
  } else {
    s.add(quyenId)
  }
  tapQuyenDangChon.value = s
}

function chonTatCaTrongPhanHe() {
  if (vaiTroDangChon.value?.ma === 'ADMIN') return
  const s = new Set(tapQuyenDangChon.value)
  danhSachQuyenHienThi.value.forEach((q) => s.add(q.id))
  tapQuyenDangChon.value = s
}

function boChonTatCaTrongPhanHe() {
  if (vaiTroDangChon.value?.ma === 'ADMIN') return
  const s = new Set(tapQuyenDangChon.value)
  danhSachQuyenHienThi.value.forEach((q) => s.delete(q.id))
  tapQuyenDangChon.value = s
}

function getBadgeRoleClass(ma) {
  switch (ma) {
    case 'ADMIN':
      return 'bg-purple text-white'
    case 'NHAN_VIEN_BAN_HANG':
      return 'bg-pine text-white'
    case 'NHAN_VIEN_KHO':
      return 'bg-amber text-dark'
    case 'NHAN_VIEN_GIAO_HANG':
      return 'bg-info text-white'
    default:
      return 'bg-secondary text-white'
  }
}

function getProgressBarClass(ma) {
  switch (ma) {
    case 'ADMIN':
      return 'bg-purple'
    case 'NHAN_VIEN_BAN_HANG':
      return 'bg-pine'
    case 'NHAN_VIEN_KHO':
      return 'bg-amber'
    case 'NHAN_VIEN_GIAO_HANG':
      return 'bg-info'
    default:
      return 'bg-secondary'
  }
}

function layGhiChuAnNinh(maQuyen) {
  switch (maQuyen) {
    case 'DON_HANG_XAC_NHAN':
      return 'Yêu cầu khóa bi quan DB-T01 và kiểm tra khả dụng tồn kho'
    case 'TON_KHO_DIEU_CHINH':
      return 'Bắt buộc ghi sổ cái biến động kho BR-011 và lưu audit log'
    case 'DON_HANG_XU_LY_HOAN':
      return 'Kiểm định chất lượng hàng hoàn trước khi nhập kho theo D-06'
    case 'PHI_VAN_CHUYEN_CAU_HINH':
      return 'Chỉ dành cho quản trị cấp cao AUTH-014; có hiệu lực toàn sàn'
    case 'DON_HANG_HUY':
      return 'Tự động hoàn trả tồn kho theo quy tắc BR-018'
    case 'BILL_HO_TRO_TRUY_CAP':
      return 'Cấp token xem hóa đơn điện tử cho khách hàng tra cứu (FR-051)'
    default:
      return 'Ghi nhận audit trail đầy đủ vào nhat_ky_hoat_dong'
  }
}

// API Calls
async function taiDuLieu() {
  dangTai.value = true
  try {
    const [resRoles, resPerms] = await Promise.all([
      goiApi('/quan-tri/vai-tro'),
      goiApi('/quan-tri/quyen'),
    ])

    if (resPerms.thanhCong && resPerms.duLieu) {
      danhSachTatCaQuyen.value = resPerms.duLieu
    }

    if (resRoles.thanhCong && resRoles.duLieu) {
      danhSachVaiTro.value = resRoles.duLieu
      // Chọn vai trò đầu tiên nếu chưa chọn
      if (!vaiTroDangChon.value && resRoles.duLieu.length > 0) {
        chonVaiTro(resRoles.duLieu[0])
      } else if (vaiTroDangChon.value) {
        const found = resRoles.duLieu.find((v) => v.id === vaiTroDangChon.value.id)
        if (found) chonVaiTro(found)
      }
    }
  } catch (err) {
    thongBao.value = {
      noiDung: 'Lỗi tải ma trận quyền: ' + (err.message || 'Lỗi kết nối'),
      loai: 'danger',
    }
  } finally {
    dangTai.value = false
  }
}

async function luuPhanQuyen() {
  if (!vaiTroDangChon.value) return

  dangLuu.value = true
  try {
    const quyenIds = Array.from(tapQuyenDangChon.value)
    const res = await goiApi(`/quan-tri/vai-tro/${vaiTroDangChon.value.id}/quyen`, {
      method: 'PUT',
      body: JSON.stringify({ quyenIds }),
    })

    if (res.thanhCong) {
      thongBao.value = {
        noiDung: `Đã lưu thành công ${quyenIds.length} quyền cho vai trò ${vaiTroDangChon.value.ten}!`,
        loai: 'success',
      }
      // Cập nhật lại vai trò trong danh sách
      if (res.duLieu) {
        const idx = danhSachVaiTro.value.findIndex((v) => v.id === res.duLieu.id)
        if (idx !== -1) {
          danhSachVaiTro.value[idx] = res.duLieu
          chonVaiTro(res.duLieu)
        }
      }
    } else {
      thongBao.value = {
        noiDung: res.thongDiep || 'Lưu ma trận quyền thất bại',
        loai: 'danger',
      }
    }
  } catch (err) {
    thongBao.value = {
      noiDung: err.message || 'Lỗi hệ thống khi lưu phân quyền',
      loai: 'danger',
    }
  } finally {
    dangLuu.value = false
  }
}

onMounted(() => {
  taiDuLieu()
})
</script>

<style scoped>
.quan-ly-phan-quyen {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.text-pine {
  color: #244F38;
}

.text-accent {
  color: #E5A93C;
}

.btn-pine {
  background-color: #244F38 !important;
  color: #ffffff !important;
  border: none;
}

.bg-pine {
  background-color: #244F38 !important;
}

.bg-pine-subtle {
  background-color: rgba(36, 79, 56, 0.12) !important;
}

.border-pine-subtle {
  border-color: rgba(36, 79, 56, 0.25) !important;
}

.bg-purple {
  background-color: #7C3AED !important;
}

.bg-amber {
  background-color: #F59E0B !important;
}

.btn-nutridalat {
  background-color: #244F38;
  color: #ffffff;
  border: none;
  transition: all 0.2s ease;
}

.btn-nutridalat:hover:not(:disabled) {
  background-color: #1b3d2b;
  color: #ffffff;
}

.btn-nutridalat:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.role-card {
  border-width: 2px !important;
  transition: all 0.2s ease;
}

.role-card:hover {
  transform: translateY(-2px);
  border-color: #244F38 !important;
}

.role-card-active {
  border-color: #244F38 !important;
  background-color: rgba(36, 79, 56, 0.04);
}

.cursor-pointer {
  cursor: pointer;
}

.spin-anim {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.x-small {
  font-size: 0.75rem;
}

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.table-active-row {
  background-color: rgba(36, 79, 56, 0.02);
}

.switch-perm {
  cursor: pointer;
  width: 2.2em;
  height: 1.15em;
}

.switch-perm:checked {
  background-color: #10B981;
  border-color: #10B981;
}

.switch-perm:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

/* ==========================================================================
   DARK MODE ADAPTATION (BẢO VỆ TƯƠNG PHẢN & TRẢI NGHIỆM NGƯỜI DÙNG)
   ========================================================================== */
:global([data-theme='dark']) .text-pine,
:global(.che-do-toi) .text-pine {
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .bg-pine-subtle,
:global(.che-do-toi) .bg-pine-subtle {
  background-color: rgba(52, 211, 153, 0.15) !important;
  color: #6ee7b7 !important;
}

:global([data-theme='dark']) .border-pine-subtle,
:global(.che-do-toi) .border-pine-subtle {
  border-color: rgba(52, 211, 153, 0.3) !important;
}

:global([data-theme='dark']) .card,
:global(.che-do-toi) .card {
  background-color: #172a1f !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
  color: #f1f5f9 !important;
}

:global([data-theme='dark']) .card-header,
:global(.che-do-toi) .card-header {
  background-color: #172a1f !important;
  border-bottom-color: rgba(255, 255, 255, 0.08) !important;
  color: #f1f5f9 !important;
}

:global([data-theme='dark']) .role-card,
:global(.che-do-toi) .role-card {
  background-color: #172a1f !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #f1f5f9 !important;
}

:global([data-theme='dark']) .role-card-active,
:global(.che-do-toi) .role-card-active {
  background-color: rgba(52, 211, 153, 0.1) !important;
  border-color: #34d399 !important;
}

:global([data-theme='dark']) .table,
:global(.che-do-toi) .table {
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .table thead,
:global(.che-do-toi) .table thead,
:global([data-theme='dark']) .table thead th,
:global(.che-do-toi) .table thead th {
  background-color: #111d15 !important;
  color: #94a3b8 !important;
  border-bottom-color: rgba(255, 255, 255, 0.08) !important;
}

:global([data-theme='dark']) .table tbody td,
:global(.che-do-toi) .table tbody td {
  border-bottom-color: rgba(255, 255, 255, 0.05) !important;
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .table-hover > tbody > tr:hover,
:global(.che-do-toi) .table-hover > tbody > tr:hover {
  background-color: rgba(255, 255, 255, 0.03) !important;
}

:global([data-theme='dark']) .table-active-row,
:global(.che-do-toi) .table-active-row {
  background-color: rgba(52, 211, 153, 0.04) !important;
}

:global([data-theme='dark']) .form-control,
:global([data-theme='dark']) .form-select,
:global(.che-do-toi) .form-control,
:global(.che-do-toi) .form-select {
  background-color: #111d15 !important;
  border-color: #244f38 !important;
  color: #f8fafc !important;
}

:global([data-theme='dark']) .bg-light,
:global(.che-do-toi) .bg-light {
  background-color: #111d15 !important;
  color: #e2e8f0 !important;
}
</style>
