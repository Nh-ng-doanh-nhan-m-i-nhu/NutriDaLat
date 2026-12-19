<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { ChevronLeft, ChevronRight, Pencil, Plus, RefreshCw, Search, Trash2, X } from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'
import { taoSlug } from '@/utils/danhMuc'

const props = defineProps({ laSanPham: Boolean })
const xacThuc = useXacThucStore()
const phanHe = props.laSanPham ? 'san-pham' : 'danh-muc'
const tenPhanHe = props.laSanPham ? 'sản phẩm' : 'danh mục'
const tienToQuyen = props.laSanPham ? 'SAN_PHAM' : 'DANH_MUC'
const danhMuc = ref([])
const sanPham = ref([])
const tuKhoa = ref('')
const locDanhMuc = ref('')
const trang = ref(0)
const tongTrang = ref(0)
const tongSo = ref(0)
const dangTai = ref(false)
const dangLuu = ref(false)
const loi = ref('')
const ketQua = ref('')
const bieuMau = ref(null)
const tieuDeBieuMau = ref(null)
const dangXacNhan = ref(false)
const bienThe = ref([])
const dangTaiBienThe = ref(false)
const bieuMauBienThe = ref(null)
let yeuCauBienThe = 0

const danhSach = computed(() => props.laSanPham ? sanPham.value : danhMuc.value.filter(muc =>
  muc.ten.toLocaleLowerCase('vi').includes(tuKhoa.value.trim().toLocaleLowerCase('vi'))
))

async function taiDuLieu(soTrang = trang.value) {
  if (dangTai.value) return
  dangTai.value = true
  loi.value = ''
  try {
    const loc = new URLSearchParams({ trang: soTrang })
    if (tuKhoa.value.trim()) loc.set('tuKhoa', tuKhoa.value.trim())
    if (locDanhMuc.value) loc.set('danhMucId', locDanhMuc.value)
    const [cacDanhMuc, cacSanPham] = await Promise.all([
      goiApi('/quan-tri/danh-muc'),
      props.laSanPham ? goiApi('/quan-tri/san-pham?' + loc) : null,
    ])
    danhMuc.value = cacDanhMuc.duLieu ?? []
    if (cacSanPham) {
      sanPham.value = cacSanPham.duLieu.content
      trang.value = cacSanPham.duLieu.number
      tongTrang.value = cacSanPham.duLieu.totalPages
      tongSo.value = cacSanPham.duLieu.totalElements
    }
  } catch (err) {
    loi.value = err.message
  } finally {
    dangTai.value = false
  }
}

function moBieuMau(muc) {
  const formMoi = props.laSanPham
    ? { ten: '', slug: '', danhMucId: danhMuc.value[0]?.id ?? '', moTaNgan: '', moTa: '', trangThai: 'CONG_KHAI' }
    : { ten: '', slug: '', moTa: '', thuTu: 0, dangHoatDong: true }
  bieuMau.value = muc ? { ...muc } : formMoi
  ketQua.value = ''
  loi.value = ''
  dangXacNhan.value = false
  bieuMauBienThe.value = null
  bienThe.value = []
  yeuCauBienThe++
  dangTaiBienThe.value = false
  if (props.laSanPham && muc?.id) taiBienThe(muc.id)
  nextTick(() => tieuDeBieuMau.value?.focus())
}

async function taiBienThe(id) {
  const yeuCau = ++yeuCauBienThe
  dangTaiBienThe.value = true
  try {
    const res = await goiApi('/quan-tri/san-pham/' + id + '/bien-the')
    if (yeuCau === yeuCauBienThe) bienThe.value = res.duLieu ?? []
  } catch (err) {
    if (yeuCau === yeuCauBienThe) loi.value = err.message
  } finally {
    if (yeuCau === yeuCauBienThe) dangTaiBienThe.value = false
  }
}

async function luuMuc(xoa = false) {
  if (dangLuu.value || !bieuMau.value) return
  dangLuu.value = true
  loi.value = ''
  ketQua.value = ''
  const duLieu = { ...bieuMau.value, slug: bieuMau.value.slug || taoSlug(bieuMau.value.ten) }
  const url = '/quan-tri/' + phanHe + (duLieu.id ? '/' + duLieu.id : '')
  try {
    await goiApi(url, {
      method: xoa ? 'DELETE' : duLieu.id ? 'PUT' : 'POST',
      body: xoa ? undefined : JSON.stringify(duLieu),
    })
    bieuMau.value = null
    dangXacNhan.value = false
    ketQua.value = xoa ? 'Đã ngừng kinh doanh sản phẩm.' : 'Đã lưu ' + tenPhanHe + '.'
    await taiDuLieu(xoa && sanPham.value.length === 1 ? Math.max(0, trang.value - 1) : duLieu.id ? trang.value : 0)
  } catch (err) {
    loi.value = err.message
  } finally {
    dangLuu.value = false
  }
}

function moBieuMauBienThe() {
  bieuMauBienThe.value = { sku: '', tenBienThe: '', quyCach: '', giaBan: null, soLuongTon: 0 }
}

async function luuBienThe() {
  const id = bieuMau.value?.id
  if (!id || dangLuu.value) return
  dangLuu.value = true
  loi.value = ''
  try {
    await goiApi('/quan-tri/bien-the', {
      method: 'POST',
      body: JSON.stringify({ ...bieuMauBienThe.value, sanPhamId: id }),
    })
    bieuMauBienThe.value = null
    await taiBienThe(id)
  } catch (err) {
    loi.value = err.message
  } finally {
    dangLuu.value = false
  }
}

onMounted(() => taiDuLieu())
</script>

<template>
  <section :aria-label="'Danh sách ' + tenPhanHe">
    <div class="admin-card admin-toolbar">
      <form class="admin-toolbar" role="search" @submit.prevent="taiDuLieu(0)">
        <input v-model="tuKhoa" class="admin-input" type="search" :aria-label="'Tìm ' + tenPhanHe" :placeholder="'Tìm ' + tenPhanHe + '…'" />
        <select v-if="laSanPham" v-model="locDanhMuc" class="admin-select" aria-label="Lọc theo danh mục" @change="taiDuLieu(0)">
          <option value="">Tất cả danh mục</option>
          <option v-for="muc in danhMuc" :key="muc.id" :value="muc.id">{{ muc.ten }}</option>
        </select>
        <button v-if="laSanPham" type="submit" class="admin-btn admin-btn-secondary" :disabled="dangTai"><Search :size="15" /> Tìm</button>
      </form>
      <div class="admin-actions">
        <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangTai" @click="taiDuLieu()"><RefreshCw :size="15" /> Làm mới</button>
        <button v-if="xacThuc.coQuyen(tienToQuyen + '_TAO')" type="button" class="admin-btn admin-btn-primary" :disabled="dangLuu" @click="moBieuMau()">
          <Plus :size="16" /> Thêm {{ tenPhanHe }}
        </button>
      </div>
    </div>

    <p v-if="loi" class="admin-notice admin-notice-error" role="alert">{{ loi }}</p>
    <p v-if="ketQua" class="admin-notice" role="status">{{ ketQua }}</p>

    <section v-if="bieuMau" class="admin-card p-3 p-lg-4 mb-3" aria-labelledby="tieu-de-bieu-mau-danh-muc">
      <div class="admin-toolbar mb-3">
        <h2 ref="tieuDeBieuMau" tabindex="-1" id="tieu-de-bieu-mau-danh-muc" class="h6 mb-0">{{ bieuMau.id ? 'Chi tiết' : 'Thêm' }} {{ tenPhanHe }}</h2>
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangLuu" @click="bieuMau = null"><X :size="15" /> Đóng</button>
      </div>
      <form @submit.prevent="luuMuc()">
        <fieldset :disabled="dangLuu || (bieuMau.id && !xacThuc.coQuyen(tienToQuyen + '_SUA'))" class="admin-editor-grid">
          <label>Tên {{ tenPhanHe }} <input v-model.trim="bieuMau.ten" class="admin-input" required :maxlength="laSanPham ? 250 : 150" /></label>
          <label>Đường dẫn <input :value="bieuMau.slug || taoSlug(bieuMau.ten)" @input="bieuMau.slug = $event.target.value" class="admin-input" required pattern="[a-z0-9]+(-[a-z0-9]+)*" /></label>
          <template v-if="laSanPham">
            <label>Danh mục <select v-model="bieuMau.danhMucId" class="admin-select" required>
              <option disabled value="">Chọn danh mục</option>
              <option v-for="muc in danhMuc" :key="muc.id" :value="muc.id">{{ muc.ten }}</option>
            </select></label>
            <label>Hiển thị <select v-model="bieuMau.trangThai" class="admin-select"><option value="CONG_KHAI">Công khai</option><option value="AN_NOI_BO">Ẩn</option></select></label>
            <label class="admin-editor-wide">Mô tả ngắn <input v-model.trim="bieuMau.moTaNgan" class="admin-input" maxlength="500" /></label>
          </template>
          <template v-else>
            <label>Thứ tự hiển thị <input v-model.number="bieuMau.thuTu" type="number" min="0" class="admin-input" required /></label>
            <label>Trạng thái <select v-model="bieuMau.dangHoatDong" class="admin-select"><option :value="true">Đang hiển thị</option><option :value="false">Đã ẩn</option></select></label>
          </template>
          <label class="admin-editor-wide">Mô tả <textarea v-model.trim="bieuMau.moTa" class="admin-input" rows="3"></textarea></label>
        </fieldset>
        <div class="admin-actions mt-3">
          <button v-if="!bieuMau.id || xacThuc.coQuyen(tienToQuyen + '_SUA')" type="submit" class="admin-btn admin-btn-primary" :disabled="dangLuu">Lưu {{ tenPhanHe }}</button>
          <button v-if="laSanPham && bieuMau.id && xacThuc.coQuyen('SAN_PHAM_XOA_MEM')" type="button"
            class="admin-btn admin-btn-danger-subtle" :disabled="dangLuu" @click="dangXacNhan = true"><Trash2 :size="15" /> Ngừng kinh doanh</button>
        </div>
      </form>
      <div v-if="dangXacNhan" class="admin-notice admin-notice-error admin-toolbar mt-3">
        <span>Ngừng kinh doanh {{ bieuMau.ten }}?</span>
        <div class="admin-actions">
          <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangLuu" @click="dangXacNhan = false">Hủy</button>
          <button type="button" class="admin-btn admin-btn-danger-subtle" :disabled="dangLuu" @click="luuMuc(true)">Xác nhận</button>
        </div>
      </div>
      <section v-if="laSanPham && bieuMau.id" class="mt-4" aria-label="Biến thể sản phẩm">
        <div class="admin-toolbar mb-2">
          <h3 class="h6 mb-0">Biến thể</h3>
          <button v-if="xacThuc.coQuyen('BIEN_THE_QUAN_LY') && !bieuMauBienThe" type="button"
            class="admin-btn admin-btn-secondary admin-btn-sm" @click="moBieuMauBienThe"><Plus :size="15" /> Thêm biến thể</button>
        </div>
        <p v-if="dangTaiBienThe" class="text-muted small">Đang tải biến thể…</p>
        <ul v-else-if="bienThe.length" class="list-unstyled mb-0">
          <li v-for="bt in bienThe" :key="bt.id" class="admin-item-row"><strong>{{ bt.sku }}</strong> {{ bt.tenBienThe }} · {{ dinhDangTienVnd(bt.giaBan) }}</li>
        </ul>
        <p v-else class="text-muted small">Sản phẩm chưa có biến thể.</p>
        <form v-if="bieuMauBienThe" class="admin-editor-grid mt-3" @submit.prevent="luuBienThe">
          <label>SKU <input v-model.trim="bieuMauBienThe.sku" class="admin-input" required maxlength="80" /></label>
          <label>Tên biến thể <input v-model.trim="bieuMauBienThe.tenBienThe" class="admin-input" required maxlength="180" /></label>
          <label>Quy cách <input v-model.trim="bieuMauBienThe.quyCach" class="admin-input" /></label>
          <label>Giá bán (đ) <input v-model.number="bieuMauBienThe.giaBan" type="number" min="0" class="admin-input" required /></label>
          <label>Tồn ban đầu <input v-model.number="bieuMauBienThe.soLuongTon" type="number" min="0" class="admin-input" required /></label>
          <div class="admin-actions admin-editor-wide">
            <button type="submit" class="admin-btn admin-btn-primary" :disabled="dangLuu">Lưu biến thể</button>
            <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangLuu" @click="bieuMauBienThe = null">Hủy</button>
          </div>
        </form>
      </section>
    </section>

    <div class="admin-card p-0">
      <div class="admin-compact-count" role="status">{{ dangTai ? 'Đang tải…' : (laSanPham ? tongSo : danhSach.length) + ' ' + tenPhanHe }}</div>
      <div class="overflow-auto">
        <table class="admin-table w-100">
          <thead><tr><th>Tên {{ tenPhanHe }}</th><th>{{ laSanPham ? 'Danh mục' : 'Thứ tự' }}</th><th>Hiển thị</th><th class="text-end">Thao tác</th></tr></thead>
          <tbody>
            <tr v-for="muc in danhSach" :key="muc.id">
              <td><strong class="d-block">{{ muc.ten }}</strong><span v-if="laSanPham" class="text-muted small">{{ muc.slug }}</span></td>
              <td>{{ laSanPham ? danhMuc.find(dm => dm.id === muc.danhMucId)?.ten || '—' : muc.thuTu }}</td>
              <td><span class="admin-badge" :class="(laSanPham ? muc.trangThai === 'CONG_KHAI' : muc.dangHoatDong) ? 'admin-badge-success' : 'admin-badge-neutral'">{{ (laSanPham ? muc.trangThai === 'CONG_KHAI' : muc.dangHoatDong) ? 'Công khai' : 'Đã ẩn' }}</span></td>
              <td class="text-end"><button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangLuu" @click="moBieuMau(muc)"><Pencil :size="14" /> Chi tiết</button></td>
            </tr>
            <tr v-if="!danhSach.length && !dangTai"><td colspan="4" class="text-center text-muted py-4">Chưa có {{ tenPhanHe }} phù hợp.</td></tr>
          </tbody>
        </table>
      </div>
      <div v-if="tongTrang > 1" class="admin-actions justify-content-center p-3" role="group" aria-label="Trang sản phẩm">
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangTai || trang === 0" @click="taiDuLieu(trang - 1)"><ChevronLeft :size="15" /> Trang trước</button>
        <span class="small">{{ trang + 1 }} / {{ tongTrang }}</span>
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangTai || trang + 1 === tongTrang" @click="taiDuLieu(trang + 1)">Trang sau <ChevronRight :size="15" /></button>
      </div>
    </div>
  </section>
</template>
