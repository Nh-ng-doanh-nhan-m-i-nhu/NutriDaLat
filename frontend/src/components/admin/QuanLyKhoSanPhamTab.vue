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
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThucStore = useXacThucStore()

const danhSachTonKho = ref([])
const tongSoBienThe = ref(0)
const trangHienTai = ref(0)
const kichThuocTrang = ref(25)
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
    const res = await goiApi(`/quan-tri/ton-kho?trang=${trangHienTai.value}&kichThuoc=${kichThuocTrang.value}`)
    danhSachTonKho.value = res?.duLieu?.content || []
    tongSoBienThe.value = res?.duLieu?.totalElements || 0
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải bảng theo dõi tồn kho'
  } finally {
    dangTai.value = false
  }
}

const danhSachHienThi = computed(() => {
  let list = [...danhSachTonKho.value]

  if (tuKhoa.value.trim()) {
    const kw = tuKhoa.value.trim().toLowerCase()
    list = list.filter((bt) => {
      const sku = bt.sku?.toLowerCase() || ''
      const ten = bt.tenBienThe?.toLowerCase() || ''
      const quyCach = bt.quyCach?.toLowerCase() || ''
      return sku.includes(kw) || ten.includes(kw) || quyCach.includes(kw)
    })
  }

  if (boLocTrangThai.value === 'het-hang') {
    list = list.filter((bt) => bt.soLuongTon <= 0)
  } else if (boLocTrangThai.value === 'sap-het') {
    list = list.filter((bt) => bt.soLuongTon > 0 && bt.soLuongTon <= 10)
  } else if (boLocTrangThai.value === 'con-hang') {
    list = list.filter((bt) => bt.soLuongTon > 10)
  }

  return list
})

function moDialogDieuChinh(bt) {
  bienTheDuocChon.value = bt
  soLuongThayDoi.value = 10
  loaiBienDong.value = 'NHAP_KHO'
  lyDoDieuChinh.value = 'Nhập bổ sung lô hàng mới đóng gói từ Đà Lạt'
  moModalDieuChinh.value = true
}

async function thucHienDieuChinhTonKho() {
  if (!bienTheDuocChon.value) return
  if (!soLuongThayDoi.value || Number(soLuongThayDoi.value) === 0) {
    alert('Số lượng thay đổi phải khác 0')
    return
  }
  if (!lyDoDieuChinh.value.trim()) {
    alert('Vui lòng ghi rõ lý do điều chỉnh để lưu nhật ký kiểm toán')
    return
  }

  dangLuuDieuChinh.value = true
  try {
    await goiApi('/quan-tri/ton-kho/dieu-chinh', {
      method: 'POST',
      body: JSON.stringify({
        bienTheId: bienTheDuocChon.value.id,
        soLuongThayDoi: Number(soLuongThayDoi.value),
        loaiBienDong: loaiBienDong.value,
        lyDo: lyDoDieuChinh.value.trim(),
      }),
    })
    baoThanhCong(`Đã điều chỉnh tồn kho cho SKU ${bienTheDuocChon.value.sku} thành công!`)
    moModalDieuChinh.value = false
    taiDanhSachTonKho()
  } catch (err) {
    alert(err.message || 'Lỗi khi điều chỉnh tồn kho')
  } finally {
    dangLuuDieuChinh.value = false
  }
}

async function thucHienTaoSanPham() {
  if (!formSanPham.value.ten || !formSanPham.value.slug) {
    alert('Vui lòng nhập tên và slug sản phẩm')
    return
  }

  dangTaoSanPham.value = true
  try {
    const res = await goiApi('/quan-tri/san-pham', {
      method: 'POST',
      body: JSON.stringify(formSanPham.value),
    })
    baoThanhCong(`Đã tạo sản phẩm "${res.duLieu.ten}" thành công!`)
    moModalTaoSanPham.value = false
    formSanPham.value.ten = ''
    formSanPham.value.slug = ''
    formSanPham.value.moTaNgan = ''
    formSanPham.value.moTa = ''
    taiDanhSachTonKho()
  } catch (err) {
    alert(err.message || 'Lỗi tạo sản phẩm')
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
    <!-- Banner cảnh báo & thông báo -->
    <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center gap-2 mb-3 shadow-sm">
      <CheckCircle2 :size="18" />
      <div>{{ thongBaoThanhCong }}</div>
    </div>

    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-3 shadow-sm">
      <AlertCircle :size="18" />
      <div>{{ thongBaoLoi }}</div>
    </div>

    <!-- Thanh chỉ số tổng quan kho nhanh -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-sm-6 col-xl-3">
        <div class="card border-0 shadow-sm p-3 card-bo-goc h-100 bg-white">
          <div class="d-flex align-items-center justify-content-between mb-1">
            <span class="text-muted small fw-medium">Tổng Quy Cách / SKU</span>
            <div class="p-2 rounded-3 bg-success-subtle text-success">
              <Package :size="20" />
            </div>
          </div>
          <div class="h4 fw-bold text-dark mb-0">{{ tongSoBienThe }}</div>
          <small class="text-muted extra-small">Các quy cách đóng gói đặc sản</small>
        </div>
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <div class="card border-0 shadow-sm p-3 card-bo-goc h-100 bg-white">
          <div class="d-flex align-items-center justify-content-between mb-1">
            <span class="text-muted small fw-medium">Đủ Tồn Kho An Toàn</span>
            <div class="p-2 rounded-3 bg-primary-subtle text-primary">
              <CheckCircle2 :size="20" />
            </div>
          </div>
          <div class="h4 fw-bold text-success mb-0">
            {{ danhSachTonKho.filter((b) => b.soLuongTon > 10).length }}
          </div>
          <small class="text-muted extra-small">Tồn > 10 gói sẵn sàng xuất kho</small>
        </div>
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <div class="card border-0 shadow-sm p-3 card-bo-goc h-100 bg-white">
          <div class="d-flex align-items-center justify-content-between mb-1">
            <span class="text-muted small fw-medium">Cảnh Báo Sắp Hết Hàng</span>
            <div class="p-2 rounded-3 bg-warning-subtle text-warning-emphasis">
              <AlertTriangle :size="20" />
            </div>
          </div>
          <div class="h4 fw-bold text-warning mb-0">
            {{ danhSachTonKho.filter((b) => b.soLuongTon > 0 && b.soLuongTon <= 10).length }}
          </div>
          <small class="text-muted extra-small">Tồn từ 1 - 10 gói, cần đóng gói thêm</small>
        </div>
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <div class="card border-0 shadow-sm p-3 card-bo-goc h-100 bg-white">
          <div class="d-flex align-items-center justify-content-between mb-1">
            <span class="text-muted small fw-medium">Hết Hàng Trong Kho</span>
            <div class="p-2 rounded-3 bg-danger-subtle text-danger">
              <Archive :size="20" />
            </div>
          </div>
          <div class="h4 fw-bold text-danger mb-0">
            {{ danhSachTonKho.filter((b) => b.soLuongTon <= 0).length }}
          </div>
          <small class="text-muted extra-small">Tồn = 0 (Website tự hiện Tạm hết)</small>
        </div>
      </div>
    </div>

    <!-- Thanh công cụ tìm kiếm & tác vụ kho -->
    <div class="card border-0 shadow-sm card-bo-goc p-3 mb-4 bg-white">
      <div class="d-flex align-items-center justify-content-between gap-3 flex-wrap">
        <div class="d-flex align-items-center gap-2 flex-grow-1" style="max-width: 480px;">
          <div class="input-group">
            <span class="input-group-text bg-white text-muted">
              <Search :size="16" />
            </span>
            <input
              v-model="tuKhoa"
              type="text"
              class="form-control"
              placeholder="Tìm theo SKU, tên sản phẩm, quy cách..."
            />
          </div>
        </div>

        <div class="d-flex align-items-center gap-2 flex-wrap">
          <!-- Lọc trạng thái tồn kho -->
          <select v-model="boLocTrangThai" class="form-select form-select-sm w-auto">
            <option value="tat-ca">Tất cả tồn kho</option>
            <option value="con-hang">Còn hàng dồi dào (>10)</option>
            <option value="sap-het">Sắp hết hàng (1-10)</option>
            <option value="het-hang">Đã hết hàng (=0)</option>
          </select>

          <button
            type="button"
            class="btn btn-outline-secondary btn-sm d-inline-flex align-items-center gap-1"
            title="Làm mới bảng tồn kho"
            @click="taiDanhSachTonKho"
          >
            <RefreshCw :size="15" :class="{ 'spin-anim': dangTai }" />
            <span>Làm mới</span>
          </button>

          <!-- Nút thêm sản phẩm mới (chỉ Admin) -->
          <button
            v-if="xacThucStore.laAdmin"
            type="button"
            class="btn nut-chinh btn-sm d-inline-flex align-items-center gap-1"
            @click="moModalTaoSanPham = true"
          >
            <Plus :size="16" />
            <span>Thêm sản phẩm</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Bảng Dữ Liệu Tồn Kho Thực Tế (BR-011 Bảo Mật Nội Bộ) -->
    <div class="card border-0 shadow-sm card-bo-goc overflow-hidden bg-white">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light small">
            <tr>
              <th style="width: 130px;">Mã SKU</th>
              <th>Tên sản phẩm / Biến thể</th>
              <th>Quy cách đóng gói</th>
              <th class="text-end">Giá bán niêm yết</th>
              <th class="text-center" style="width: 140px;">Tồn kho thực tế</th>
              <th class="text-center">Trạng thái web</th>
              <th class="text-center" style="width: 140px;">Thao tác kho</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="dangTai">
              <td colspan="7" class="text-center py-5">
                <div class="spinner-border spinner-border-sm text-success" role="status"></div>
                <span class="ms-2 small text-muted">Đang truy vấn số dư kho an toàn...</span>
              </td>
            </tr>
            <tr v-else-if="danhSachHienThi.length === 0">
              <td colspan="7" class="text-center py-5 text-muted">
                Không tìm thấy dữ liệu quy cách sản phẩm phù hợp.
              </td>
            </tr>
            <tr v-for="bt in danhSachHienThi" :key="bt.id">
              <td>
                <span class="font-monospace fw-bold text-dark px-2 py-1 rounded bg-light border">
                  {{ bt.sku }}
                </span>
              </td>
              <td>
                <strong class="d-block text-dark">{{ bt.tenBienThe }}</strong>
                <small class="text-muted">ID biến thể: #{{ bt.id }}</small>
              </td>
              <td>
                <span class="badge bg-secondary-subtle text-dark border">
                  {{ bt.quyCach || 'Tiêu chuẩn' }}
                </span>
              </td>
              <td class="text-end fw-bold text-success">
                {{ dinhDangTienVnd(bt.giaBan) }}
              </td>
              <td class="text-center">
                <span
                  class="badge px-3 py-2 rounded-pill fs-6"
                  :class="{
                    'bg-danger text-white': bt.soLuongTon <= 0,
                    'bg-warning text-dark': bt.soLuongTon > 0 && bt.soLuongTon <= 10,
                    'bg-success text-white': bt.soLuongTon > 10,
                  }"
                >
                  {{ bt.soLuongTon }} gói
                </span>
              </td>
              <td class="text-center">
                <span v-if="bt.soLuongTon > 0" class="badge bg-success-subtle text-success">
                  Còn hàng
                </span>
                <span v-else class="badge bg-warning-subtle text-warning-emphasis">
                  Tạm hết hàng
                </span>
              </td>
              <td class="text-center">
                <button
                  type="button"
                  class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1 py-1 px-2"
                  style="font-size: 0.75rem;"
                  title="Điều chỉnh số lượng tồn kho"
                  @click="moDialogDieuChinh(bt)"
                >
                  <Sliders :size="14" />
                  <span>Chỉnh kho</span>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Modal Điều Chỉnh Tồn Kho (DB-T01 Bi-quan Lock & Audit) -->
    <div
      v-if="moModalDieuChinh"
      class="modal fade show d-block"
      tabindex="-1"
      style="background-color: rgba(0, 0, 0, 0.55); backdrop-filter: blur(4px);"
    >
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content card-bo-goc p-4 border-0 shadow-2xl">
          <div class="d-flex align-items-center justify-content-between pb-3 border-bottom mb-3">
            <h3 class="h5 fw-bold text-success mb-0 d-flex align-items-center gap-2">
              <Sliders :size="20" />
              <span>Điều chỉnh số lượng tồn kho</span>
            </h3>
            <button type="button" class="btn-close" @click="moModalDieuChinh = false"></button>
          </div>

          <div v-if="bienTheDuocChon" class="p-3 bg-light rounded-3 mb-3 small">
            <div><strong>Sản phẩm:</strong> {{ bienTheDuocChon.tenBienThe }} ({{ bienTheDuocChon.quyCach }})</div>
            <div><strong>SKU:</strong> <span class="font-monospace">{{ bienTheDuocChon.sku }}</span></div>
            <div><strong>Tồn hiện tại:</strong> <span class="fw-bold text-success fs-6">{{ bienTheDuocChon.soLuongTon }}</span> gói</div>
          </div>

          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Loại nghiệp vụ biến động:</label>
            <select v-model="loaiBienDong" class="form-select">
              <option value="NHAP_KHO">Nhập kho lô mới từ xưởng Đà Lạt</option>
              <option value="XUAT_KHO">Xuất kho bán sỉ / trưng bày showroom</option>
              <option value="KIEM_KE">Điều chỉnh sau kiểm kê định kỳ</option>
              <option value="HU_HONG">Xuất hủy hàng móp méo / cận hạn</option>
            </select>
          </div>

          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">
              Số lượng thay đổi (dương để tăng, âm để giảm): *
            </label>
            <input
              v-model.number="soLuongThayDoi"
              type="number"
              class="form-control fw-bold"
              placeholder="VD: +20 hoặc -5"
              required
            />
            <small class="text-muted extra-small">
              Tồn kho sau điều chỉnh: <strong>{{ (bienTheDuocChon?.soLuongTon || 0) + Number(soLuongThayDoi || 0) }}</strong> gói.
            </small>
          </div>

          <div class="mb-4">
            <label class="form-label small fw-bold text-muted">Lý do điều chỉnh (Audit Log bắt buộc): *</label>
            <input
              v-model="lyDoDieuChinh"
              type="text"
              class="form-control"
              placeholder="Ghi rõ số biên bản / lý do thực tế..."
              required
            />
          </div>

          <div class="d-flex justify-content-end gap-2">
            <button type="button" class="btn btn-outline-secondary" @click="moModalDieuChinh = false">
              Hủy
            </button>
            <button
              type="button"
              class="btn nut-chinh px-4"
              :disabled="dangLuuDieuChinh"
              @click="thucHienDieuChinhTonKho"
            >
              <span v-if="dangLuuDieuChinh" class="spinner-border spinner-border-sm me-1"></span>
              <span>Lưu sổ cái kho</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Tạo Sản Phẩm Mới (FR-028) -->
    <div
      v-if="moModalTaoSanPham"
      class="modal fade show d-block"
      tabindex="-1"
      style="background-color: rgba(0, 0, 0, 0.55); backdrop-filter: blur(4px);"
    >
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content card-bo-goc p-4 border-0 shadow-2xl">
          <div class="d-flex align-items-center justify-content-between pb-3 border-bottom mb-3">
            <h3 class="h5 fw-bold text-success mb-0 d-flex align-items-center gap-2">
              <Plus :size="20" />
              <span>Thêm sản phẩm đặc sản mới</span>
            </h3>
            <button type="button" class="btn-close" @click="moModalTaoSanPham = false"></button>
          </div>

          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Danh mục phân loại: *</label>
            <select v-model="formSanPham.danhMucId" class="form-select">
              <option v-for="dm in danhSachDanhMuc" :key="dm.id" :value="dm.id">
                {{ dm.ten }}
              </option>
            </select>
          </div>

          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Tên sản phẩm: *</label>
            <input
              v-model="formSanPham.ten"
              type="text"
              class="form-control"
              placeholder="VD: Cà phê Arabica Cầu Đất túi lọc..."
              @input="tuDongTaoSlug"
              required
            />
          </div>

          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Đường dẫn tĩnh (Slug): *</label>
            <input
              v-model="formSanPham.slug"
              type="text"
              class="form-control font-monospace"
              placeholder="ca-phe-arabica-cau-dat-tui-loc"
              required
            />
          </div>

          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Mô tả ngắn:</label>
            <textarea
              v-model="formSanPham.moTaNgan"
              class="form-control"
              rows="2"
              placeholder="Mô tả tóm tắt 1-2 câu về vị hương và nguồn gốc..."
            ></textarea>
          </div>

          <div class="d-flex justify-content-end gap-2">
            <button type="button" class="btn btn-outline-secondary" @click="moModalTaoSanPham = false">
              Hủy
            </button>
            <button
              type="button"
              class="btn nut-chinh px-4"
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
  </div>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.extra-small {
  font-size: 0.75rem;
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: #ffffff;
}

.nut-chinh:hover:not(:disabled) {
  background-color: var(--mau-xanh-dam);
  color: #ffffff;
}

.spin-anim {
  animation: xoayVong 0.8s linear infinite;
}

@keyframes xoayVong {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* ==========================================================================
   DARK MODE ADAPTATION (BẢO VỆ TƯƠNG PHẢN & TRẢI NGHIỆM NGƯỜI DÙNG)
   ========================================================================== */
:global([data-theme='dark']) .text-pine,
:global(.che-do-toi) .text-pine {
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .card,
:global(.che-do-toi) .card {
  background-color: #172a1f !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
  color: #f1f5f9 !important;
}

:global([data-theme='dark']) .table,
:global(.che-do-toi) .table {
  color: #e2e8f0 !important;
}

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

:global([data-theme='dark']) .modal-content,
:global(.che-do-toi) .modal-content {
  background-color: #172a1f !important;
  color: #f1f5f9 !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}
</style>
