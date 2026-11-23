<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Package,
  Search,
  Filter,
  Plus,
  Edit,
  Trash2,
  RefreshCw,
  AlertTriangle,
  CheckCircle2,
  ArrowUpDown,
  Layers,
  Archive,
  AlertCircle,
  Eye,
  Sliders,
  Check,
  X,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThucStore = useXacThucStore()

const danhSachTonKho = ref([])
const tongSoBienThe = ref(0)
const dangTai = ref(false)
const thongBaoLoi = ref('')
const thongBaoThanhCong = ref('')

const tuKhoa = ref('')
const boLocTrangThai = ref('tat-ca') // 'tat-ca', 'sap-het', 'het-hang', 'con-hang'

// Danh sách danh mục để lọc và tạo sản phẩm
const danhSachDanhMuc = ref([])

// Modal Điều Chỉnh Tồn Kho (DB-T01, FR-030)
const moModalDieuChinh = ref(false)
const bienTheDuocChon = ref(null)
const soLuongThayDoi = ref(10)
const loaiBienDong = ref('NHAP_KHO') // 'NHAP_KHO', 'XUAT_KHO', 'KIEM_KE', 'HU_HONG'
const lyDoDieuChinh = ref('')
const dangLuuDieuChinh = ref(false)

// Modal Tạo Sản Phẩm Mới (FR-028)
const moModalTaoSanPham = ref(false)
const dangTaoSanPham = ref(false)
const formSanPham = ref({
  danhMucId: null,
  ten: '',
  slug: '',
  moTaNgan: '',
  moTa: '',
  trangThai: 'CONG_KHAI',
})

// Modal Tạo Biến Thể Mới (FR-029)
const moModalTaoBienThe = ref(false)
const dangTaoBienThe = ref(false)
const formBienThe = ref({
  sanPhamId: null,
  sku: '',
  tenBienThe: '',
  quyCach: 'Hộp 250g',
  giaBan: 95000,
  soLuongTon: 50,
})

function tuDongTaoSlug() {
  if (!formSanPham.value.ten) return
  formSanPham.value.slug = formSanPham.value.ten
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[đĐ]/g, 'd')
    .replace(/[^a-z0-9\s-]/g, '')
    .trim()
    .replace(/\s+/g, '-')
}

function baoThanhCong(msg) {
  thongBaoThanhCong.value = msg
  setTimeout(() => {
    thongBaoThanhCong.value = ''
  }, 3500)
}

async function taiDanhMuc() {
  try {
    const res = await goiApi('/cong-khai/danh-muc')
    danhSachDanhMuc.value = res?.duLieu || []
    if (danhSachDanhMuc.value.length > 0 && !formSanPham.value.danhMucId) {
      formSanPham.value.danhMucId = danhSachDanhMuc.value[0].id
    }
  } catch (err) {
    console.warn('Lỗi tải danh mục:', err)
  }
}

async function taiDanhSachTonKho() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const res = await goiApi('/quan-tri/ton-kho?page=0&size=100')
    danhSachTonKho.value = res?.duLieu?.content || []
    tongSoBienThe.value = res?.duLieu?.totalElements || danhSachTonKho.value.length
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải sổ cái tồn kho.'
  } finally {
    dangTai.value = false
  }
}

const danhSachHienThi = computed(() => {
  let kq = danhSachTonKho.value

  if (tuKhoa.value.trim()) {
    const kw = tuKhoa.value.trim().toLowerCase()
    kq = kq.filter(
      (b) =>
        b.sku?.toLowerCase().includes(kw) ||
        b.tenBienThe?.toLowerCase().includes(kw) ||
        b.quyCach?.toLowerCase().includes(kw)
    )
  }

  if (boLocTrangThai.value === 'sap-het') {
    kq = kq.filter((b) => b.soLuongTon > 0 && b.soLuongTon <= 10)
  } else if (boLocTrangThai.value === 'het-hang') {
    kq = kq.filter((b) => b.soLuongTon <= 0)
  } else if (boLocTrangThai.value === 'con-hang') {
    kq = kq.filter((b) => b.soLuongTon > 10)
  }

  return kq
})

function moDialogDieuChinh(bienThe) {
  bienTheDuocChon.value = bienThe
  soLuongThayDoi.value = 10
  loaiBienDong.value = 'NHAP_KHO'
  lyDoDieuChinh.value = 'Nhập bổ sung lô mới từ xưởng chế biến Đà Lạt'
  moModalDieuChinh.value = true
}

async function thucHienDieuChinhTonKho() {
  if (!bienTheDuocChon.value) return
  if (soLuongThayDoi.value === 0) {
    thongBaoLoi.value = 'Số lượng thay đổi phải khác 0'
    return
  }
  if (!lyDoDieuChinh.value.trim()) {
    thongBaoLoi.value = 'Vui lòng ghi rõ lý do điều chỉnh để lưu nhật ký kiểm toán'
    return
  }

  dangLuuDieuChinh.value = true
  try {
    await goiApi(`/quan-tri/ton-kho/${bienTheDuocChon.value.id}/dieu-chinh`, {
      method: 'POST',
      body: JSON.stringify({
        soLuongThayDoi: soLuongThayDoi.value,
        loaiBienDong: loaiBienDong.value,
        lyDo: lyDoDieuChinh.value.trim(),
      }),
    })
    baoThanhCong(`Điều chỉnh tồn kho cho [${bienTheDuocChon.value.sku}] thành công! Đã ghi sổ cái BR-011.`)
    moModalDieuChinh.value = false
    taiDanhSachTonKho()
  } catch (err) {
    thongBaoLoi.value = err.message || 'Lỗi khi điều chỉnh tồn kho'
  } finally {
    dangLuuDieuChinh.value = false
  }
}

async function thucHienTaoSanPham() {
  if (!formSanPham.value.ten || !formSanPham.value.slug) {
    thongBaoLoi.value = 'Vui lòng nhập tên và slug sản phẩm'
    return
  }
  dangTaoSanPham.value = true
  try {
    const res = await goiApi('/quan-tri/san-pham', {
      method: 'POST',
      body: JSON.stringify(formSanPham.value),
    })
    baoThanhCong(`Tạo sản phẩm [${res?.duLieu?.ten}] thành công!`)
    moModalTaoSanPham.value = false
    taiDanhSachTonKho()
  } catch (err) {
    thongBaoLoi.value = err.message || 'Lỗi tạo sản phẩm'
  } finally {
    dangTaoSanPham.value = false
  }
}

onMounted(() => {
  taiDanhMuc()
  taiDanhSachTonKho()
})
</script>

<template>
  <div class="quan-ly-kho-san-pham">
    <!-- Heading phong cách NutriDaLat Xem Thử -->
    <div class="admin-heading mb-4">
      <div>
        <div class="d-flex align-items-center gap-2 mb-1">
          <span class="cat-overline">KHO HÀNG & QUY CÁCH</span>
          <span class="live-tag">● TỒN KHO THỜI GIAN THỰC</span>
        </div>
        <h1>Danh mục sản phẩm & Tồn kho</h1>
        <p>Quản lý quy cách đóng gói, định mức an toàn và điều chỉnh xuất nhập kho theo chuẩn D-06.</p>
      </div>
      <div class="d-flex align-items-center gap-2">
        <button
          v-if="xacThucStore.coQuyen('SAN_PHAM_THEM')"
          type="button"
          class="admin-btn admin-btn-primary btn-shine admin-btn-sm"
          @click="moModalTaoSanPham = true"
        >
          <Plus :size="15" />
          <span>Thêm sản phẩm</span>
        </button>
        <button
          type="button"
          class="admin-btn admin-btn-secondary admin-btn-sm"
          :disabled="dangTai"
          @click="taiDanhSachTonKho"
        >
          <RefreshCw :size="14" :class="{ 'spin-anim': dangTai }" />
          <span>Làm mới</span>
        </button>
      </div>
    </div>

    <!-- Banner thông báo -->
    <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center justify-content-between p-3 rounded-3 shadow-sm mb-3">
      <div class="d-flex align-items-center gap-2">
        <CheckCircle2 :size="18" class="text-success" />
        <span class="small fw-medium">{{ thongBaoThanhCong }}</span>
      </div>
      <button type="button" class="btn-close btn-close-sm" @click="thongBaoThanhCong = ''"></button>
    </div>

    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center justify-content-between p-3 rounded-3 shadow-sm mb-3">
      <div class="d-flex align-items-center gap-2">
        <AlertCircle :size="18" class="text-danger" />
        <span class="small">{{ thongBaoLoi }}</span>
      </div>
      <button type="button" class="btn-close btn-close-sm" @click="thongBaoLoi = ''"></button>
    </div>

    <!-- 4 Thẻ KPI Kho chuẩn NutriDaLat Xem Thử -->
    <div class="admin-kpis">
      <div class="kpi">
        <div class="kpi-top">
          <span>Tổng SKU quy cách</span>
          <span class="kpi-icon" style="background-color: var(--ad-primary-subtle); color: var(--ad-primary);">
            <Package :size="18" />
          </span>
        </div>
        <strong>{{ tongSoBienThe }}</strong>
        <small>Quy cách đóng gói đặc sản Đà Lạt</small>
      </div>

      <div class="kpi">
        <div class="kpi-top">
          <span>Đủ tồn an toàn</span>
          <span class="kpi-icon" style="background-color: var(--ad-success-bg); color: var(--ad-success-text);">
            <CheckCircle2 :size="18" />
          </span>
        </div>
        <strong style="color: var(--ad-success-text);">
          {{ danhSachTonKho.filter((b) => b.soLuongTon > 10).length }}
        </strong>
        <small>Tồn &gt; 10 gói, sẵn sàng xuất kho</small>
      </div>

      <div class="kpi">
        <div class="kpi-top">
          <span>Cảnh báo sắp hết</span>
          <span class="kpi-icon" style="background-color: var(--ad-warning-bg); color: var(--ad-warning-text);">
            <AlertTriangle :size="18" />
          </span>
        </div>
        <strong style="color: var(--ad-warning-text);">
          {{ danhSachTonKho.filter((b) => b.soLuongTon > 0 && b.soLuongTon <= 10).length }}
        </strong>
        <small>Tồn 1 - 10 gói, cần đóng gói thêm</small>
      </div>

      <div class="kpi">
        <div class="kpi-top">
          <span>Hết hàng trong kho</span>
          <span class="kpi-icon" style="background-color: var(--ad-danger-bg); color: var(--ad-danger-text);">
            <Archive :size="18" />
          </span>
        </div>
        <strong style="color: var(--ad-danger-text);">
          {{ danhSachTonKho.filter((b) => b.soLuongTon <= 0).length }}
        </strong>
        <small>Tồn = 0 (Website tự hiện Tạm hết)</small>
      </div>
    </div>

    <!-- Thanh công cụ tìm kiếm & tác vụ kho -->
    <div class="admin-card p-3 mb-4">
      <div class="d-flex align-items-center justify-content-between gap-3 flex-wrap">
        <div class="d-flex align-items-center gap-2 flex-grow-1" style="max-width: 480px;">
          <div class="position-relative w-100">
            <input
              v-model="tuKhoa"
              type="text"
              class="admin-input ps-5"
              placeholder="Tìm theo SKU, tên sản phẩm, quy cách..."
            />
            <Search :size="16" class="position-absolute text-muted" style="left: 14px; top: 50%; transform: translateY(-50%);" />
            <button
              v-if="tuKhoa"
              type="button"
              class="btn btn-sm btn-link text-muted position-absolute p-0"
              style="right: 12px; top: 50%; transform: translateY(-50%);"
              @click="tuKhoa = ''"
            >
              <X :size="14" />
            </button>
          </div>
        </div>

        <div class="d-flex align-items-center gap-2 flex-wrap">
          <!-- Filter pills -->
          <div class="btn-group btn-group-sm" role="group">
            <button
              type="button"
              class="admin-btn admin-btn-sm"
              :class="boLocTrangThai === 'tat-ca' ? 'admin-btn-primary' : 'admin-btn-secondary'"
              @click="boLocTrangThai = 'tat-ca'"
            >
              Tất cả ({{ danhSachTonKho.length }})
            </button>
            <button
              type="button"
              class="admin-btn admin-btn-sm"
              :class="boLocTrangThai === 'sap-het' ? 'admin-btn-primary' : 'admin-btn-secondary'"
              @click="boLocTrangThai = 'sap-het'"
            >
              Sắp hết ({{ danhSachTonKho.filter((b) => b.soLuongTon > 0 && b.soLuongTon <= 10).length }})
            </button>
            <button
              type="button"
              class="admin-btn admin-btn-sm"
              :class="boLocTrangThai === 'het-hang' ? 'admin-btn-primary' : 'admin-btn-secondary'"
              @click="boLocTrangThai = 'het-hang'"
            >
              Hết hàng ({{ danhSachTonKho.filter((b) => b.soLuongTon <= 0).length }})
            </button>
          </div>

          <button
            type="button"
            class="admin-btn admin-btn-secondary admin-btn-sm"
            :disabled="dangTai"
            title="Tải lại số dư kho"
            @click="taiDanhSachTonKho"
          >
            <RefreshCw :size="14" :class="{ 'spin-anim': dangTai }" />
            <span>Tải lại</span>
          </button>

          <button
            v-if="xacThucStore.coQuyen('SAN_PHAM_TAO')"
            type="button"
            class="admin-btn admin-btn-primary admin-btn-sm"
            @click="moModalTaoSanPham = true"
          >
            <Plus :size="15" />
            <span>Thêm sản phẩm mới</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Bảng danh sách tồn kho & SKU -->
    <div class="admin-table-container">
      <div class="table-responsive">
        <table class="admin-table">
          <thead>
            <tr>
              <th style="width: 130px;">Mã SKU</th>
              <th>Tên Biến Thể & Sản Phẩm</th>
              <th style="width: 140px;">Quy Cách</th>
              <th class="text-end" style="width: 130px;">Giá Bán</th>
              <th class="text-center" style="width: 130px;">Số Dư Kho</th>
              <th class="text-center" style="width: 140px;">Trạng Thái</th>
              <th class="text-center" style="width: 140px;">Tác Vụ Kho</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="dangTai">
              <td colspan="7" class="text-center py-5 text-muted">
                <div class="spinner-border spinner-border-sm text-success" role="status"></div>
                <span class="ms-2 small">Đang truy vấn số dư sổ cái kho an toàn...</span>
              </td>
            </tr>
            <tr v-else-if="danhSachHienThi.length === 0">
              <td colspan="7" class="text-center py-5 text-muted">
                <Package :size="36" class="text-secondary opacity-50 mb-2 d-block mx-auto" />
                <div class="fw-medium text-heading">Không tìm thấy dữ liệu quy cách sản phẩm phù hợp</div>
                <p class="extra-small text-muted mb-0">Thử thay đổi từ khóa hoặc bộ lọc trạng thái kho</p>
              </td>
            </tr>
            <tr v-for="bt in danhSachHienThi" :key="bt.id">
              <td>
                <span class="font-monospace fw-semibold text-heading small px-2 py-1 rounded" style="background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
                  {{ bt.sku }}
                </span>
              </td>
              <td>
                <strong class="d-block text-heading small">{{ bt.tenBienThe }}</strong>
                <span class="extra-small text-muted">ID biến thể: #{{ bt.id }}</span>
              </td>
              <td>
                <span class="admin-badge admin-badge-neutral">
                  {{ bt.quyCach || 'Tiêu chuẩn' }}
                </span>
              </td>
              <td class="text-end fw-bold text-success small">
                {{ dinhDangTienVnd(bt.giaBan) }}
              </td>
              <td class="text-center">
                <span
                  class="admin-badge fw-bold"
                  :class="{
                    'admin-badge-danger': bt.soLuongTon <= 0,
                    'admin-badge-warning': bt.soLuongTon > 0 && bt.soLuongTon <= 10,
                    'admin-badge-success': bt.soLuongTon > 10,
                  }"
                >
                  {{ bt.soLuongTon }} gói
                </span>
              </td>
              <td class="text-center">
                <span v-if="bt.soLuongTon > 10" class="admin-badge admin-badge-success">
                  <span class="admin-dot bg-success"></span>
                  <span>Sẵn sàng xuất</span>
                </span>
                <span v-else-if="bt.soLuongTon > 0" class="admin-badge admin-badge-warning">
                  <span class="admin-dot bg-warning"></span>
                  <span>Sắp hết</span>
                </span>
                <span v-else class="admin-badge admin-badge-danger">
                  <span class="admin-dot bg-danger"></span>
                  <span>Tạm hết</span>
                </span>
              </td>
              <td class="text-center">
                <button
                  type="button"
                  class="admin-btn admin-btn-secondary admin-btn-sm"
                  title="Điều chỉnh số lượng tồn kho (BR-011)"
                  @click="moDialogDieuChinh(bt)"
                >
                  <Sliders :size="13" />
                  <span>Chỉnh kho</span>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Modal Điều Chỉnh Tồn Kho (DB-T01 Bi-quan Lock & Audit) -->
    <div v-if="moModalDieuChinh" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 520px;">
        <div class="admin-modal-header">
          <div class="d-flex align-items-center gap-2">
            <Sliders :size="18" class="text-success" />
            <h5 class="h6 fw-bold text-heading mb-0">Điều chỉnh số lượng tồn kho</h5>
          </div>
          <button type="button" class="btn-close" @click="moModalDieuChinh = false"></button>
        </div>

        <div class="admin-modal-body">
          <div v-if="bienTheDuocChon" class="p-3 rounded-3 mb-3 small" style="background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
            <div><strong>Sản phẩm:</strong> {{ bienTheDuocChon.tenBienThe }} ({{ bienTheDuocChon.quyCach }})</div>
            <div><strong>SKU:</strong> <span class="font-monospace">{{ bienTheDuocChon.sku }}</span></div>
            <div class="mt-1">
              <strong>Tồn hiện tại:</strong>
              <span class="fw-bold text-success fs-6 ms-1">{{ bienTheDuocChon.soLuongTon }}</span> gói
            </div>
          </div>

          <div class="mb-3">
            <label class="admin-label">Loại nghiệp vụ biến động:</label>
            <select v-model="loaiBienDong" class="admin-select">
              <option value="NHAP_KHO">Nhập kho lô mới từ xưởng Đà Lạt</option>
              <option value="XUAT_KHO">Xuất kho bán sỉ / trưng bày showroom</option>
              <option value="KIEM_KE">Điều chỉnh sau kiểm kê định kỳ</option>
              <option value="HU_HONG">Xuất hủy hàng móp méo / cận hạn</option>
            </select>
          </div>

          <div class="mb-3">
            <label class="admin-label">
              Số lượng biến động (+ tăng thêm, - giảm bớt): <span class="text-danger">*</span>
            </label>
            <input
              v-model.number="soLuongThayDoi"
              type="number"
              class="admin-input font-monospace fw-bold"
              placeholder="VD: 10 hoặc -5"
            />
            <div class="form-text extra-small text-muted mt-1">
              Số tồn mới sau ghi sổ:
              <strong>{{ (bienTheDuocChon?.soLuongTon || 0) + Number(soLuongThayDoi || 0) }}</strong> gói
            </div>
          </div>

          <div class="mb-2">
            <label class="admin-label">Lý do điều chỉnh (Lưu sổ kiểm toán BR-011): <span class="text-danger">*</span></label>
            <textarea
              v-model="lyDoDieuChinh"
              class="admin-input"
              rows="2"
              placeholder="VD: Nhập thêm 50 hộp từ xưởng chế biến Ga Đà Lạt..."
            ></textarea>
          </div>
        </div>

        <div class="admin-modal-footer">
          <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="moModalDieuChinh = false">Hủy</button>
          <button
            type="button"
            class="admin-btn admin-btn-primary admin-btn-sm"
            :disabled="dangLuuDieuChinh"
            @click="thucHienDieuChinhTonKho"
          >
            <span v-if="dangLuuDieuChinh" class="spinner-border spinner-border-sm me-1"></span>
            <span>Ghi sổ kho</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Modal Tạo Sản Phẩm Mới (FR-028) -->
    <div v-if="moModalTaoSanPham" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 600px;">
        <div class="admin-modal-header">
          <div class="d-flex align-items-center gap-2">
            <Package :size="18" class="text-success" />
            <h5 class="h6 fw-bold text-heading mb-0">Thêm sản phẩm đặc sản mới</h5>
          </div>
          <button type="button" class="btn-close" @click="moModalTaoSanPham = false"></button>
        </div>

        <div class="admin-modal-body">
          <div class="row g-3">
            <div class="col-12 col-md-6">
              <label class="admin-label">Danh mục đặc sản <span class="text-danger">*</span></label>
              <select v-model="formSanPham.danhMucId" class="admin-select">
                <option v-for="dm in danhSachDanhMuc" :key="dm.id" :value="dm.id">
                  {{ dm.ten }}
                </option>
              </select>
            </div>

            <div class="col-12 col-md-6">
              <label class="admin-label">Trạng thái phát hành</label>
              <select v-model="formSanPham.trangThai" class="admin-select">
                <option value="CONG_KHAI">Công khai trên website</option>
                <option value="AN">Ẩn nội bộ (nháp)</option>
              </select>
            </div>

            <div class="col-12">
              <label class="admin-label">Tên sản phẩm đặc sản <span class="text-danger">*</span></label>
              <input
                v-model="formSanPham.ten"
                type="text"
                class="admin-input"
                placeholder="VD: Cà Phê Arabica Cầu Đất Rang Mộc"
                @input="tuDongTaoSlug"
              />
            </div>

            <div class="col-12">
              <label class="admin-label">Đường dẫn thân thiện (Slug) <span class="text-danger">*</span></label>
              <input
                v-model="formSanPham.slug"
                type="text"
                class="admin-input font-monospace extra-small"
                placeholder="ca-phe-arabica-cau-dat-rang-moc"
              />
            </div>

            <div class="col-12">
              <label class="admin-label">Mô tả ngắn</label>
              <input
                v-model="formSanPham.moTaNgan"
                type="text"
                class="admin-input"
                placeholder="VD: Cà phê đặc sản Cầu Đất hái chín 100%, rang mộc nguyên chất..."
              />
            </div>

            <div class="col-12">
              <label class="admin-label">Chi tiết câu chuyện sản phẩm</label>
              <textarea
                v-model="formSanPham.moTa"
                class="admin-input"
                rows="3"
                placeholder="Nguồn gốc từ nông trại độ cao 1600m..."
              ></textarea>
            </div>
          </div>
        </div>

        <div class="admin-modal-footer">
          <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="moModalTaoSanPham = false">Hủy bỏ</button>
          <button
            type="button"
            class="admin-btn admin-btn-primary admin-btn-sm"
            :disabled="dangTaoSanPham"
            @click="thucHienTaoSanPham"
          >
            <span v-if="dangTaoSanPham" class="spinner-border spinner-border-sm me-1"></span>
            <span>Tạo sản phẩm</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.extra-small {
  font-size: 0.75rem;
}

.spin-anim {
  animation: xoayVong 0.8s linear infinite;
}

@keyframes xoayVong {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
