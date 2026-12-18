<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Package,
  Search,
  RefreshCw,
  AlertTriangle,
  CheckCircle2,
  Archive,
  AlertCircle,
  Sliders,
  History,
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
const bienTheXemLichSu = ref(null)
const lichSuKho = ref(null)
const dangTaiLichSu = ref(false)
const loiLichSu = ref('')
let lanTaiLichSu = 0

const nhanBienDong = {
  XUAT_BAN_DON: 'Xuất bán theo đơn',
  HOAN_TRA_DON_HUY: 'Hoàn tồn do hủy đơn',
  NHAP_HANG_HOAN_DAT_CHUAN: 'Nhập hàng hoàn đạt chuẩn',
  NHAP_KHO_MOI: 'Nhập kho',
  XUAT_HU_HONG: 'Xuất hàng hỏng',
  DIEU_CHINH_KIEM_KE: 'Điều chỉnh kiểm kê',
}
const dinhDangThoiGianKho = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short', timeStyle: 'short', timeZone: 'Asia/Ho_Chi_Minh',
})

async function taiLichSuKho(trang = 0) {
  const lanNay = ++lanTaiLichSu
  dangTaiLichSu.value = true
  loiLichSu.value = ''
  try {
    const { duLieu } = await goiApi(`/quan-tri/ton-kho/${bienTheXemLichSu.value.id}/lich-su?trang=${trang}`)
    if (lanNay === lanTaiLichSu) lichSuKho.value = duLieu
  } catch (err) {
    if (lanNay === lanTaiLichSu) loiLichSu.value = err.message || 'Không tải được lịch sử tồn kho.'
  } finally {
    if (lanNay === lanTaiLichSu) dangTaiLichSu.value = false
  }
}

function dongMoLichSuKho(bienThe) {
  if (bienTheXemLichSu.value?.id === bienThe.id) {
    lanTaiLichSu++
    bienTheXemLichSu.value = null
    return
  }
  bienTheXemLichSu.value = bienThe
  lichSuKho.value = null
  taiLichSuKho()
}

const boLocTrangThai = ref('tat-ca') // 'tat-ca', 'sap-het', 'het-hang', 'con-hang'

// Modal Điều Chỉnh Tồn Kho (DB-T01, FR-030)
const moModalDieuChinh = ref(false)
const bienTheDuocChon = ref(null)
const soLuongThayDoi = ref(10)
const loaiBienDong = ref('NHAP_KHO_MOI')
const lyDoDieuChinh = ref('')
const dangLuuDieuChinh = ref(false)
const loiDieuChinh = ref('')

function baoThanhCong(msg) {
  thongBaoThanhCong.value = msg
  setTimeout(() => {
    thongBaoThanhCong.value = ''
  }, 3500)
}

async function taiDanhSachTonKho() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const ds = []
    let trang = 0
    let tongTrang = 1
    while (trang < tongTrang) {
      const res = await goiApi('/quan-tri/ton-kho?trang=' + trang + '&kichThuoc=100')
      ds.push(...(res.duLieu?.content ?? []))
      tongTrang = res.duLieu?.totalPages ?? 0
      trang++
    }
    danhSachTonKho.value = ds
    tongSoBienThe.value = ds.length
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
  loaiBienDong.value = 'NHAP_KHO_MOI'
  lyDoDieuChinh.value = ''
  loiDieuChinh.value = ''
  moModalDieuChinh.value = true
}

async function thucHienDieuChinhTonKho() {
  if (!bienTheDuocChon.value) return
  if (!Number.isInteger(soLuongThayDoi.value) || soLuongThayDoi.value === 0) {
    loiDieuChinh.value = 'Nhập số lượng nguyên khác 0.'
    return
  }
  if (loaiBienDong.value === 'NHAP_KHO_MOI' && soLuongThayDoi.value < 0) {
    loiDieuChinh.value = 'Số lượng nhập kho phải lớn hơn 0.'
    return
  }
  if (loaiBienDong.value === 'XUAT_HU_HONG' && soLuongThayDoi.value > 0) {
    loiDieuChinh.value = 'Nhập số âm khi xuất hủy.'
    return
  }
  if (!lyDoDieuChinh.value.trim()) {
    loiDieuChinh.value = 'Nhập lý do điều chỉnh tồn kho.'
    return
  }

  dangLuuDieuChinh.value = true
  loiDieuChinh.value = ''
  try {
    await goiApi('/quan-tri/ton-kho/dieu-chinh', {
      method: 'POST',
      body: JSON.stringify({
        bienTheId: bienTheDuocChon.value.id,
        soLuongThayDoi: soLuongThayDoi.value,
        loaiBienDong: loaiBienDong.value,
        lyDo: lyDoDieuChinh.value.trim(),
      }),
    })
    baoThanhCong(`Điều chỉnh tồn kho cho [${bienTheDuocChon.value.sku}] thành công! Đã ghi sổ cái BR-011.`)
    moModalDieuChinh.value = false
    taiDanhSachTonKho()
    if (bienTheXemLichSu.value?.id === bienTheDuocChon.value.id) taiLichSuKho()
  } catch (err) {
    loiDieuChinh.value = err.message || 'Không thể điều chỉnh tồn kho.'
  } finally {
    dangLuuDieuChinh.value = false
  }
}

onMounted(() => {
  taiDanhSachTonKho()
})
</script>

<template>
  <div class="quan-ly-kho-san-pham">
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

    <!-- Thanh chỉ số tổng quan kho nhanh -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-sm-6 col-xl-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-medium">Tổng Quy Cách / SKU</span>
            <div class="admin-kpi-icon" style="background-color: var(--ad-success-bg); color: var(--ad-success-text);">
              <Package :size="20" />
            </div>
          </div>
          <div class="h3 fw-bold text-heading mb-1">{{ tongSoBienThe }}</div>
          <span class="text-muted extra-small">Quy cách đóng gói đặc sản Đà Lạt</span>
        </div>
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-medium">Đủ Tồn Kho An Toàn</span>
            <div class="admin-kpi-icon" style="background-color: var(--ad-info-bg); color: var(--ad-info-text);">
              <CheckCircle2 :size="20" />
            </div>
          </div>
          <div class="h3 fw-bold mb-1" style="color: var(--ad-success-text);">
            {{ danhSachTonKho.filter((b) => b.soLuongTon > 10).length }}
          </div>
          <span class="text-muted extra-small">Tồn > 10 gói, sẵn sàng xuất kho</span>
        </div>
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-medium">Cảnh Báo Sắp Hết Hàng</span>
            <div class="admin-kpi-icon" style="background-color: var(--ad-warning-bg); color: var(--ad-warning-text);">
              <AlertTriangle :size="20" />
            </div>
          </div>
          <div class="h3 fw-bold mb-1" style="color: var(--ad-warning-text);">
            {{ danhSachTonKho.filter((b) => b.soLuongTon > 0 && b.soLuongTon <= 10).length }}
          </div>
          <span class="text-muted extra-small">Tồn từ 1 - 10 gói, cần đóng gói thêm</span>
        </div>
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <div class="admin-kpi-card h-100">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <span class="text-muted small fw-medium">Hết Hàng Trong Kho</span>
            <div class="admin-kpi-icon" style="background-color: var(--ad-danger-bg); color: var(--ad-danger-text);">
              <Archive :size="20" />
            </div>
          </div>
          <div class="h3 fw-bold mb-1" style="color: var(--ad-danger-text);">
            {{ danhSachTonKho.filter((b) => b.soLuongTon <= 0).length }}
          </div>
          <span class="text-muted extra-small">Tồn = 0 (Website tự hiện Tạm hết)</span>
        </div>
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
          <div class="admin-button-group" role="group" aria-label="Lọc tồn kho">
            <button
              type="button"
              class="admin-btn-pill"
              :aria-pressed="boLocTrangThai === 'tat-ca'"
              @click="boLocTrangThai = 'tat-ca'"
            >
              Tất cả ({{ danhSachTonKho.length }})
            </button>
            <button
              type="button"
              class="admin-btn-pill"
              :aria-pressed="boLocTrangThai === 'sap-het'"
              @click="boLocTrangThai = 'sap-het'"
            >
              Sắp hết ({{ danhSachTonKho.filter((b) => b.soLuongTon > 0 && b.soLuongTon <= 10).length }})
            </button>
            <button
              type="button"
              class="admin-btn-pill"
              :aria-pressed="boLocTrangThai === 'het-hang'"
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
            <template v-for="bt in danhSachHienThi" :key="bt.id">
            <tr>
              <td>
                <span class="fw-semibold text-heading small px-2 py-1 rounded" style="background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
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
                  v-if="xacThucStore.coQuyen('TON_KHO_DIEU_CHINH')"
                  @click="moDialogDieuChinh(bt)"
                >
                  <Sliders :size="13" />
                  <span>Chỉnh kho</span>
                </button>
                <button type="button" class="admin-btn admin-btn-subtle admin-btn-sm"
                  :aria-label="'Lịch sử kho · ' + bt.sku"
                  :aria-expanded="bienTheXemLichSu?.id === bt.id"
                  :aria-controls="'lich-su-kho-' + bt.id" @click="dongMoLichSuKho(bt)">
                  <History :size="13" aria-hidden="true" />
                  <span>Lịch sử kho</span>
                </button>
              </td>
            </tr>
            <tr v-if="bienTheXemLichSu?.id === bt.id" :id="'lich-su-kho-' + bt.id">
              <td colspan="7" class="p-3">
                <h3 class="h6 mb-2">Biến động tồn kho · {{ bt.sku }}</h3>
                <p v-if="dangTaiLichSu" role="status" class="small mb-0">Đang tải lịch sử…</p>
                <p v-else-if="loiLichSu" role="alert" class="small text-danger mb-0">{{ loiLichSu }}</p>
                <p v-else-if="!lichSuKho?.content?.length" class="small text-muted mb-0">Chưa ghi nhận biến động cho biến thể này.</p>
                <template v-else>
                  <div class="table-responsive">
                    <table class="admin-table">
                      <thead><tr><th>Thời điểm</th><th>Lý do</th><th>Thay đổi</th><th>Tồn sau</th><th>Người thực hiện</th></tr></thead>
                      <tbody>
                        <tr v-for="muc in lichSuKho.content" :key="muc.id">
                          <td><time :datetime="muc.thoiDiem">{{ dinhDangThoiGianKho.format(new Date(muc.thoiDiem)) }}</time></td>
                          <td>
                            <span>{{ nhanBienDong[muc.loaiBienDong] || muc.loaiBienDong }}</span>
                            <small v-if="muc.lyDo" class="d-block text-muted">{{ muc.lyDo }}</small>
                          </td>
                          <td class="text-nowrap">{{ muc.soLuongThayDoi > 0 ? '+' : '' }}{{ muc.soLuongThayDoi }}</td>
                          <td>{{ muc.tonSau ?? '—' }}</td>
                          <td>{{ muc.actorHoTen || (muc.actorId ? '#' + muc.actorId : '—') }}</td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <nav v-if="lichSuKho.totalPages > 1" class="d-flex flex-wrap align-items-center gap-2 mt-2" aria-label="Trang lịch sử kho">
                    <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="lichSuKho.first"
                      @click="taiLichSuKho(lichSuKho.number - 1)">Trang trước</button>
                    <span class="small">{{ lichSuKho.number + 1 }} / {{ lichSuKho.totalPages }}</span>
                    <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="lichSuKho.last"
                      @click="taiLichSuKho(lichSuKho.number + 1)">Trang sau</button>
                  </nav>
                </template>
              </td>
            </tr>
            </template>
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
          <p v-if="loiDieuChinh" class="admin-notice admin-notice-error" role="alert">{{ loiDieuChinh }}</p>
          <div v-if="bienTheDuocChon" class="p-3 rounded-3 mb-3 small" style="background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
            <div><strong>Sản phẩm:</strong> {{ bienTheDuocChon.tenBienThe }} ({{ bienTheDuocChon.quyCach }})</div>
            <div><strong>SKU:</strong> <span>{{ bienTheDuocChon.sku }}</span></div>
            <div class="mt-1">
              <strong>Tồn hiện tại:</strong>
              <span class="fw-bold text-success fs-6 ms-1">{{ bienTheDuocChon.soLuongTon }}</span> gói
            </div>
          </div>

          <div class="mb-3">
            <label class="admin-label" for="kho-nghiep-vu">Loại biến động</label>
            <select id="kho-nghiep-vu" v-model="loaiBienDong" class="admin-select">
              <option value="NHAP_KHO_MOI">Nhập kho lô mới từ xưởng Đà Lạt</option>
              <option value="DIEU_CHINH_KIEM_KE">Điều chỉnh sau kiểm kê định kỳ</option>
              <option value="XUAT_HU_HONG">Xuất hủy hàng móp méo / cận hạn</option>
            </select>
          </div>

          <div class="mb-3">
            <label class="admin-label" for="kho-so-luong">
              Số lượng biến động (+ tăng thêm, - giảm bớt): <span class="text-danger">*</span>
            </label>
            <input
              id="kho-so-luong"
              v-model.number="soLuongThayDoi"
              type="number"
              class="admin-input fw-bold"
              placeholder="VD: 10 hoặc -5"
            />
            <div class="form-text extra-small text-muted mt-1">
              Số tồn mới sau ghi sổ:
              <strong>{{ (bienTheDuocChon?.soLuongTon || 0) + Number(soLuongThayDoi || 0) }}</strong> gói
            </div>
          </div>

          <div class="mb-2">
            <label class="admin-label" for="kho-ly-do">Lý do điều chỉnh <span class="text-danger">*</span></label>
            <textarea
              id="kho-ly-do"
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
