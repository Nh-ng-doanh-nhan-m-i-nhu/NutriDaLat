<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Tag,
  Plus,
  Search,
  CheckCircle2,
  XCircle,
  AlertCircle,
  RefreshCw,
  Edit,
  Trash2,
  ToggleLeft,
  ToggleRight,
  Calendar,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThucStore = useXacThucStore()

const danhSachKhuyenMai = ref([])
const dangTai = ref(false)
const thongBaoLoi = ref('')
const thongBaoThanhCong = ref('')
const tuKhoa = ref('')

// Modal tạo/sửa khuyến mãi
const moModalLuu = ref(false)
const dangLuu = ref(false)
const formMode = ref('tao') // 'tao' hoặc 'sua'
const loaiGiam = ref('PHAN_TRAM') // 'PHAN_TRAM' hoặc 'TIEN_MAT'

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
  if (!tuKhoa.value.trim()) return danhSachKhuyenMai.value
  const kw = tuKhoa.value.trim().toLowerCase()
  return danhSachKhuyenMai.value.filter(
    (k) =>
      k.maKhuyenMai?.toLowerCase().includes(kw) ||
      k.tenKhuyenMai?.toLowerCase().includes(kw) ||
      k.moTa?.toLowerCase().includes(kw)
  )
})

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
  if (!formData.value.maKhuyenMai.trim()) {
    alert('Vui lòng nhập mã khuyến mãi')
    return
  }
  if (!formData.value.tenKhuyenMai.trim()) {
    alert('Vui lòng nhập tên chương trình khuyến mãi')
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
    baoThanhCong(formMode.value === 'tao' ? 'Thêm mới mã khuyến mãi thành công!' : 'Cập nhật mã khuyến mãi thành công!')
    taiDanhSach()
  } catch (err) {
    alert(err.message || 'Lỗi khi lưu mã khuyến mãi')
  } finally {
    dangLuu.value = false
  }
}

async function chuyenTrangThai(item) {
  try {
    await goiApi(`/quan-tri/khuyen-mai/${item.id}/chuyen-trang-thai`, { method: 'POST' })
    taiDanhSach()
  } catch (err) {
    alert(err.message || 'Lỗi khi thay đổi trạng thái')
  }
}

async function xoaKhuyenMai(item) {
  if (!confirm(`Bạn có chắc muốn xóa mã [${item.maKhuyenMai}]?`)) return
  try {
    await goiApi(`/quan-tri/khuyen-mai/${item.id}`, { method: 'DELETE' })
    baoThanhCong(`Đã xóa mã khuyến mãi ${item.maKhuyenMai}`)
    taiDanhSach()
  } catch (err) {
    alert(err.message || 'Lỗi khi xóa mã')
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
    <!-- Header -->
    <div class="card border-0 shadow-sm p-3 mb-4 rounded-3 bg-white">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-2">
          <Tag :size="22" class="text-success" />
          <div>
            <h5 class="fw-bold mb-0 text-success">Quản Lý Mã Khuyến Mãi & Voucher</h5>
            <small class="text-muted">Chính sách ưu đãi, coupon giảm giá và miễn phí vận chuyển</small>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2">
          <button
            v-if="xacThucStore.laAdmin"
            type="button"
            class="btn btn-sm btn-success d-inline-flex align-items-center gap-1 shadow-sm"
            @click="moFormTaoMoi"
          >
            <Plus :size="16" />
            <span>Tạo mã mới</span>
          </button>

          <button
            type="button"
            class="btn btn-sm btn-outline-secondary d-inline-flex align-items-center gap-1"
            :disabled="dangTai"
            @click="taiDanhSach"
          >
            <RefreshCw :size="15" :class="{ 'spin-animation': dangTai }" />
            <span>Làm mới</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Thông báo -->
    <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center gap-2 mb-3">
      <CheckCircle2 :size="18" />
      <div>{{ thongBaoThanhCong }}</div>
    </div>

    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-3">
      <AlertCircle :size="18" />
      <div>{{ thongBaoLoi }}</div>
    </div>

    <!-- Thanh tìm kiếm -->
    <div class="card border-0 shadow-sm p-3 mb-4 rounded-3 bg-white">
      <div class="input-group">
        <span class="input-group-text bg-white text-muted">
          <Search :size="16" />
        </span>
        <input
          v-model="tuKhoa"
          type="text"
          class="form-control"
          placeholder="Tìm theo mã voucher (VD: NUTRIDALAT10, FREESHIP...), tên chương trình..."
        />
        <button v-if="tuKhoa" class="btn btn-outline-secondary" @click="tuKhoa = ''">Xóa</button>
      </div>
    </div>

    <!-- Bảng danh sách mã khuyến mãi -->
    <div class="card border-0 shadow-sm rounded-3 bg-white overflow-hidden">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light small">
            <tr>
              <th>Mã Voucher</th>
              <th>Tên chương trình</th>
              <th>Mức giảm</th>
              <th>Điều kiện</th>
              <th>Thời gian hiệu lực</th>
              <th class="text-center">Trạng thái</th>
              <th class="text-end" v-if="xacThucStore.laAdmin">Hành động</th>
            </tr>
          </thead>
          <tbody class="small">
            <tr v-for="item in danhSachLoc" :key="item.id">
              <td>
                <span class="badge bg-success-subtle text-success fs-6 font-monospace px-2 py-1 border border-success-subtle">
                  {{ item.maKhuyenMai }}
                </span>
              </td>
              <td>
                <div class="fw-bold text-dark">{{ item.tenKhuyenMai }}</div>
                <div class="extra-small text-muted" v-if="item.moTa">{{ item.moTa }}</div>
              </td>
              <td>
                <div class="fw-bold text-danger" v-if="item.phanTramGiam">
                  Giảm {{ item.phanTramGiam }}%
                  <span class="small text-muted font-normal" v-if="item.giamToiDa">
                    (Tối đa {{ dinhDangTienVnd(item.giamToiDa) }})
                  </span>
                </div>
                <div class="fw-bold text-danger" v-else-if="item.soTienGiam">
                  Giảm {{ dinhDangTienVnd(item.soTienGiam) }}
                </div>
              </td>
              <td>
                <span class="text-muted" v-if="item.donToiThieu">
                  Đơn từ <strong>{{ dinhDangTienVnd(item.donToiThieu) }}</strong>
                </span>
                <span class="text-muted" v-else>Không giới hạn</span>
              </td>
              <td>
                <div class="d-flex align-items-center gap-1">
                  <Calendar :size="13" class="text-muted" />
                  <span>{{ dinhDangNgay(item.ngayBatDau) }} → {{ dinhDangNgay(item.ngayKetThuc) }}</span>
                </div>
              </td>
              <td class="text-center">
                <span
                  class="badge"
                  :class="item.kichHoat && item.hopLeHienTai ? 'bg-success' : 'bg-secondary'"
                >
                  {{ item.kichHoat && item.hopLeHienTai ? 'Đang áp dụng' : (!item.kichHoat ? 'Đã tắt' : 'Hết hạn') }}
                </span>
              </td>
              <td class="text-end" v-if="xacThucStore.laAdmin">
                <div class="btn-group btn-group-sm">
                  <button
                    type="button"
                    class="btn btn-outline-secondary"
                    :title="item.kichHoat ? 'Tắt mã' : 'Bật mã'"
                    @click="chuyenTrangThai(item)"
                  >
                    <ToggleRight v-if="item.kichHoat" :size="15" class="text-success" />
                    <ToggleLeft v-else :size="15" class="text-muted" />
                  </button>
                  <button
                    type="button"
                    class="btn btn-outline-primary"
                    title="Chỉnh sửa"
                    @click="moFormSua(item)"
                  >
                    <Edit :size="14" />
                  </button>
                  <button
                    type="button"
                    class="btn btn-outline-danger"
                    title="Xóa mã"
                    @click="xoaKhuyenMai(item)"
                  >
                    <Trash2 :size="14" />
                  </button>
                </div>
              </td>
            </tr>
            <tr v-if="danhSachLoc.length === 0">
              <td colspan="7" class="text-center text-muted py-4">
                Không tìm thấy mã khuyến mãi nào phù hợp
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Modal Tạo / Sửa Voucher -->
    <div v-if="moModalLuu" class="modal-backdrop fade show"></div>
    <div v-if="moModalLuu" class="modal fade show d-block" tabindex="-1">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg rounded-3">
          <div class="modal-header bg-success text-white">
            <h5 class="modal-title fw-bold">
              {{ formMode === 'tao' ? 'Tạo Mã Khuyến Mãi Mới' : 'Cập Nhật Mã Khuyến Mãi' }}
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="moModalLuu = false"></button>
          </div>
          <div class="modal-body p-4">
            <div class="row g-3">
              <div class="col-12 col-md-6">
                <label class="form-label small fw-bold">Mã Voucher: *</label>
                <input
                  v-model="formData.maKhuyenMai"
                  type="text"
                  class="form-control text-uppercase font-monospace fw-bold"
                  placeholder="VD: CHAOXUAN2026"
                  :disabled="formMode === 'sua'"
                />
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label small fw-bold">Loại giảm giá: *</label>
                <select v-model="loaiGiam" class="form-select">
                  <option value="PHAN_TRAM">Phần trăm (%)</option>
                  <option value="TIEN_MAT">Số tiền cố định (VNĐ)</option>
                </select>
              </div>

              <div class="col-12">
                <label class="form-label small fw-bold">Tên chương trình: *</label>
                <input
                  v-model="formData.tenKhuyenMai"
                  type="text"
                  class="form-control"
                  placeholder="VD: Tri ân khách hàng Đà Lạt"
                />
              </div>

              <div class="col-12">
                <label class="form-label small fw-bold">Mô tả hiển thị cho khách:</label>
                <input
                  v-model="formData.moTa"
                  type="text"
                  class="form-control"
                  placeholder="VD: Áp dụng cho mọi đơn từ 200k"
                />
              </div>

              <div class="col-12 col-md-6" v-if="loaiGiam === 'PHAN_TRAM'">
                <label class="form-label small fw-bold">Phần trăm giảm (%): *</label>
                <input
                  v-model.number="formData.phanTramGiam"
                  type="number"
                  min="1"
                  max="100"
                  class="form-control"
                />
              </div>

              <div class="col-12 col-md-6" v-if="loaiGiam === 'PHAN_TRAM'">
                <label class="form-label small fw-bold">Giảm tối đa (VNĐ):</label>
                <input
                  v-model.number="formData.giamToiDa"
                  type="number"
                  min="0"
                  step="5000"
                  class="form-control"
                  placeholder="Để trống nếu không giới hạn"
                />
              </div>

              <div class="col-12 col-md-6" v-if="loaiGiam === 'TIEN_MAT'">
                <label class="form-label small fw-bold">Số tiền giảm (VNĐ): *</label>
                <input
                  v-model.number="formData.soTienGiam"
                  type="number"
                  min="1000"
                  step="5000"
                  class="form-control"
                />
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label small fw-bold">Đơn hàng tối thiểu (VNĐ):</label>
                <input
                  v-model.number="formData.donToiThieu"
                  type="number"
                  min="0"
                  step="10000"
                  class="form-control"
                />
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label small fw-bold">Ngày bắt đầu: *</label>
                <input
                  v-model="formData.ngayBatDau"
                  type="datetime-local"
                  class="form-control"
                />
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label small fw-bold">Ngày kết thúc: *</label>
                <input
                  v-model="formData.ngayKetThuc"
                  type="datetime-local"
                  class="form-control"
                />
              </div>

              <div class="col-12">
                <div class="form-check form-switch mt-2">
                  <input
                    v-model="formData.kichHoat"
                    class="form-check-input"
                    type="checkbox"
                    id="switchKichHoat"
                  />
                  <label class="form-check-label small fw-bold" for="switchKichHoat">
                    Kích hoạt áp dụng mã ngay lập tức
                  </label>
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer bg-light">
            <button type="button" class="btn btn-outline-secondary" @click="moModalLuu = false">Hủy</button>
            <button
              type="button"
              class="btn btn-success px-4"
              :disabled="dangLuu"
              @click="luuKhuyenMai"
            >
              <span v-if="dangLuu" class="spinner-border spinner-border-sm me-1"></span>
              <span>Lưu mã</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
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
</style>
