<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { ArrowUpRight, Pencil, Plus, RefreshCw, Upload, X } from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'
import { taoSlug } from '@/utils/danhMuc'
import { bannerMacDinh, duongDanNoiDung } from '@/utils/noiDungWebsite'

const GIOI_HAN_ANH_BYTES = 2 * 1024 * 1024
const LOAI_ANH_HOP_LE = new Set([
  'image/jpeg',
  'image/jpg',
  'image/pjpeg',
  'image/png',
  'image/x-png',
  'image/webp',
])
const DUOI_ANH_HOP_LE = /\.(jpe?g|png|webp)$/i

const xacThuc = useXacThucStore()
const cacMuc = [
  { ma: 'banner', ten: 'Banner', quyen: 'BANNER_QUAN_LY' },
  { ma: 'bai-viet', ten: 'Bài viết', quyen: 'BAI_VIET_QUAN_LY' },
  { ma: 'trang-chu', ten: 'Trang chủ', quyen: 'TRANG_CHU_QUAN_LY' },
].filter(muc => xacThuc.coQuyen(muc.quyen))
const mucChon = ref(cacMuc[0]?.ma)
const danhSach = ref([])
const bieuMau = ref(null)
const tieuDeBieuMau = ref(null)
const dangTai = ref(false)
const dangLuu = ref(false)
const dangTaiAnh = ref(false)
const loi = ref('')
const loiAnh = ref('')
const thongBaoAnh = ref('')
const loiXemTruoc = ref(false)
const anhTamUrl = ref('')
const inputFileAnh = ref(null)
const trang = ref(0)
const tongTrang = ref(0)
const ketQua = ref('')
let lanTai = 0

const laTrangChu = computed(() => mucChon.value === 'trang-chu')
const laBanner = computed(() => mucChon.value === 'banner')
const tenMuc = computed(() => laBanner.value ? 'banner' : 'bài viết')
const truongAnhHienTai = computed(() => laBanner.value ? 'imageKey' : 'anhDaiDienKey')
const url = computed(() => '/quan-tri/noi-dung/' + mucChon.value)
const urlXemTruoc = computed(() => {
  if (anhTamUrl.value) return anhTamUrl.value
  if (!bieuMau.value || laTrangChu.value) return ''
  return duongDanNoiDung(bieuMau.value[truongAnhHienTai.value])
})

function donDepAnhTam() {
  if (anhTamUrl.value) {
    URL.revokeObjectURL(anhTamUrl.value)
    anhTamUrl.value = ''
  }
  loiAnh.value = ''
  thongBaoAnh.value = ''
  loiXemTruoc.value = false
}

async function taiDuLieu(soTrang = trang.value) {
  const lanNay = ++lanTai
  dangTai.value = true
  loi.value = ''
  try {
    const res = await goiApi(laTrangChu.value ? '/cong-khai/trang-chu' : url.value + '?trang=' + soTrang)
    if (lanTai !== lanNay) return
    if (laTrangChu.value) {
      bieuMau.value = { ...bannerMacDinh, ...res.duLieu?.cauHinhGiaoDien?.bannerChinh }
    } else {
      danhSach.value = laBanner.value ? res.duLieu ?? [] : res.duLieu?.content ?? []
      trang.value = laBanner.value ? 0 : res.duLieu?.number ?? 0
      tongTrang.value = laBanner.value ? 0 : res.duLieu?.totalPages ?? 0
    }
  } catch (err) {
    if (lanTai === lanNay) loi.value = err.message
  } finally {
    if (lanTai === lanNay) dangTai.value = false
  }
}

function chonMuc(ma) {
  if (mucChon.value === ma) return
  mucChon.value = ma
}

watch(mucChon, () => {
  donDepAnhTam()
  bieuMau.value = null
  danhSach.value = []
  tongTrang.value = 0
  ketQua.value = ''
  taiDuLieu(0)
}, { immediate: true })

function moBieuMau(item) {
  loi.value = ''
  ketQua.value = ''
  donDepAnhTam()
  bieuMau.value = item ? { ...item } : laBanner.value
    ? { ten: '', imageKey: '', linkUrl: '', altText: '', thuTu: 0, dangHoatDong: true }
    : { tieuDe: '', slug: '', moTaNgan: '', noiDung: '', anhDaiDienKey: '', trangThai: 'BAN_NHAP' }
  nextTick(() => tieuDeBieuMau.value?.focus())
}

function dongBieuMau() {
  donDepAnhTam()
  bieuMau.value = null
}

function xoaAnhHienTai(truongAnh) {
  donDepAnhTam()
  if (bieuMau.value) bieuMau.value[truongAnh] = ''
}

async function xuLyChonAnh(event) {
  const input = event.target
  const tep = input?.files?.[0]
  if (!tep || !bieuMau.value) return

  const truongAnh = truongAnhHienTai.value
  donDepAnhTam()
  const loai = (tep.type || '').split(';')[0].trim().toLowerCase()
  const hopLeLoai = LOAI_ANH_HOP_LE.has(loai) || DUOI_ANH_HOP_LE.test(tep.name || '')
  if (!hopLeLoai) {
    loiAnh.value = 'Chỉ hỗ trợ ảnh định dạng JPG, PNG hoặc WEBP.'
    input.value = ''
    return
  }
  if (tep.size > GIOI_HAN_ANH_BYTES) {
    loiAnh.value = 'Dung lượng ảnh không được vượt quá 2MB.'
    input.value = ''
    return
  }

  anhTamUrl.value = URL.createObjectURL(tep)
  dangTaiAnh.value = true

  try {
    const formData = new FormData()
    formData.append('file', tep)
    const res = await goiApi('/quan-tri/noi-dung/tai-anh', {
      method: 'POST',
      body: formData,
    })
    if (bieuMau.value && res?.duLieu?.duongDan) {
      bieuMau.value[truongAnh] = res.duLieu.duongDan
      thongBaoAnh.value = res.thongDiep || 'Đã tải ảnh lên thành công.'
    } else {
      throw new Error('Máy chủ không trả về đường dẫn ảnh sau khi tải lên.')
    }
  } catch (err) {
    donDepAnhTam()
    const maTrangThai = err?.maTrangThai ? ` (HTTP ${err.maTrangThai})` : ''
    const thongDiep = err?.message || 'Không thể tải ảnh lên máy chủ.'
    loiAnh.value = thongDiep.includes('HTTP ') ? thongDiep : `${thongDiep}${maTrangThai}`
  } finally {
    dangTaiAnh.value = false
    input.value = ''
  }
}

async function luu() {
  if (dangLuu.value || dangTaiAnh.value || !bieuMau.value) return
  const banLuu = { ...bieuMau.value }
  if (mucChon.value === 'bai-viet' && !banLuu.slug) banLuu.slug = taoSlug(banLuu.tieuDe)
  dangLuu.value = true
  loi.value = ''
  ketQua.value = ''
  try {
    await goiApi(url.value, { method: laTrangChu.value ? 'PUT' : 'POST', body: JSON.stringify(banLuu) })
    ketQua.value = laTrangChu.value ? 'Đã lưu nội dung trang chủ.' : 'Đã lưu ' + tenMuc.value + '.'
    if (!laTrangChu.value) {
      donDepAnhTam()
      bieuMau.value = null
    }
    await taiDuLieu(banLuu.id ? trang.value : 0)
  } catch (err) {
    loi.value = err.message
  } finally {
    dangLuu.value = false
  }
}

onBeforeUnmount(() => donDepAnhTam())

const trangThaiBaiViet = { BAN_NHAP: 'Bản nháp', XUAT_BAN: 'Đã xuất bản', AN: 'Đã ẩn' }
</script>

<template>
  <section aria-label="Biên tập nội dung website">
    <div class="admin-card admin-toolbar">
      <div class="admin-button-group" role="group" aria-label="Loại nội dung">
        <button v-for="muc in cacMuc" :key="muc.ma" type="button" class="admin-btn-pill"
          :aria-pressed="mucChon === muc.ma" :disabled="dangLuu || dangTaiAnh" @click="chonMuc(muc.ma)">{{ muc.ten }}</button>
      </div>
      <div class="admin-actions">
        <a :href="mucChon === 'bai-viet' ? '/blog' : '/'" target="_blank" rel="noopener" class="admin-btn admin-btn-secondary">Xem trang <ArrowUpRight :size="15" /></a>
        <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangTai || dangLuu || dangTaiAnh" @click="taiDuLieu()"><RefreshCw :size="15" /> Làm mới</button>
        <button v-if="!laTrangChu" type="button" class="admin-btn admin-btn-primary" :disabled="dangLuu || dangTaiAnh" @click="moBieuMau()"><Plus :size="16" /> Thêm {{ tenMuc }}</button>
      </div>
    </div>
    <p v-if="loi" class="admin-notice admin-notice-error" role="alert">{{ loi }}</p>
    <p v-if="ketQua" class="admin-notice" role="status">{{ ketQua }}</p>
    <form v-if="bieuMau" class="admin-card p-3 p-lg-4 mb-3" @submit.prevent="luu">
      <h2 ref="tieuDeBieuMau" tabindex="-1" class="h6 mb-3">{{ laTrangChu ? 'Nội dung banner chính' : (bieuMau.id ? 'Chỉnh sửa ' : 'Thêm ') + tenMuc }}</h2>
      <fieldset :disabled="dangLuu" class="admin-editor-grid">
        <template v-if="laTrangChu">
          <label>Dòng tiêu đề đầu <input v-model.trim="bieuMau.tieuDe" class="admin-input" maxlength="70" required /></label>
          <label>Dòng tiêu đề sau <input v-model.trim="bieuMau.tieuDePhu" class="admin-input" maxlength="80" required /></label>
          <label class="admin-editor-wide">Mô tả banner <textarea v-model.trim="bieuMau.moTa" class="admin-input" rows="3" maxlength="350" required></textarea></label>
        </template>
        <template v-else-if="laBanner">
          <label>Tên banner <input v-model.trim="bieuMau.ten" class="admin-input" maxlength="180" required /></label>
          <div class="admin-editor-wide">
            <label for="noi-dung-duong-dan-anh" class="admin-label mb-1">Đường dẫn ảnh</label>
            <div class="d-flex flex-wrap gap-2">
              <input id="noi-dung-duong-dan-anh" v-model.trim="bieuMau.imageKey" class="admin-input flex-grow-1" style="min-width: 220px;" placeholder="/images/… hoặc tải ảnh từ máy" maxlength="1500" required @input="donDepAnhTam()" />
              <input ref="inputFileAnh" type="file" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" class="d-none" @change="xuLyChonAnh" />
              <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangTaiAnh" @click="inputFileAnh?.click()">
                <Upload :size="15" /> {{ dangTaiAnh ? 'Đang tải…' : 'Chọn ảnh từ máy' }}
              </button>
              <button v-if="bieuMau.imageKey || anhTamUrl" type="button" class="admin-btn admin-btn-secondary" :disabled="dangTaiAnh" @click="xoaAnhHienTai('imageKey')" title="Xóa ảnh">
                <X :size="15" />
              </button>
            </div>
            <p class="text-muted small mt-1 mb-0">Hỗ trợ JPG, PNG, WEBP tối đa 2MB hoặc nhập đường dẫn nội bộ (/images/..., https://...).</p>
            <p v-if="loiAnh" class="text-danger small mt-1 mb-0" role="alert">{{ loiAnh }}</p>
            <p v-else-if="thongBaoAnh" class="text-success small mt-1 mb-0" role="status">{{ thongBaoAnh }}</p>
            <div v-if="urlXemTruoc" class="mt-2 p-2 border rounded bg-light d-inline-flex flex-column gap-1">
              <img v-if="!loiXemTruoc" :src="urlXemTruoc" alt="Xem trước ảnh banner" class="rounded" style="max-height: 150px; max-width: 100%; object-fit: contain;" @error="loiXemTruoc = true" />
              <span v-else class="text-muted small">Không tải được ảnh xem trước từ đường dẫn này.</span>
            </div>
          </div>
          <label>Mô tả ảnh <input v-model.trim="bieuMau.altText" class="admin-input" maxlength="250" /></label>
          <label>Liên kết khi bấm ảnh <input v-model.trim="bieuMau.linkUrl" class="admin-input" placeholder="/san-pham" maxlength="1500" /></label>
          <label>Thứ tự hiển thị <input v-model.number="bieuMau.thuTu" type="number" min="0" class="admin-input" required /></label>
          <label>Trạng thái <select v-model="bieuMau.dangHoatDong" class="admin-select"><option :value="true">Đang hiển thị</option><option :value="false">Đã ẩn</option></select></label>
        </template>
        <template v-else>
          <label>Tiêu đề bài viết <input v-model.trim="bieuMau.tieuDe" class="admin-input" maxlength="250" required /></label>
          <label>Đường dẫn <input :value="bieuMau.slug || taoSlug(bieuMau.tieuDe)" @input="bieuMau.slug = $event.target.value" class="admin-input" maxlength="280" pattern="[a-z0-9]+(-[a-z0-9]+)*" required /></label>
          <div class="admin-editor-wide">
            <label for="noi-dung-duong-dan-anh" class="admin-label mb-1">Đường dẫn ảnh bìa</label>
            <div class="d-flex flex-wrap gap-2">
              <input id="noi-dung-duong-dan-anh" v-model.trim="bieuMau.anhDaiDienKey" class="admin-input flex-grow-1" style="min-width: 220px;" placeholder="/images/… hoặc tải ảnh từ máy" maxlength="1500" @input="donDepAnhTam()" />
              <input ref="inputFileAnh" type="file" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" class="d-none" @change="xuLyChonAnh" />
              <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangTaiAnh" @click="inputFileAnh?.click()">
                <Upload :size="15" /> {{ dangTaiAnh ? 'Đang tải…' : 'Chọn ảnh từ máy' }}
              </button>
              <button v-if="bieuMau.anhDaiDienKey || anhTamUrl" type="button" class="admin-btn admin-btn-secondary" :disabled="dangTaiAnh" @click="xoaAnhHienTai('anhDaiDienKey')" title="Xóa ảnh">
                <X :size="15" />
              </button>
            </div>
            <p class="text-muted small mt-1 mb-0">Hỗ trợ JPG, PNG, WEBP tối đa 2MB hoặc nhập đường dẫn nội bộ (/images/..., https://...).</p>
            <p v-if="loiAnh" class="text-danger small mt-1 mb-0" role="alert">{{ loiAnh }}</p>
            <p v-else-if="thongBaoAnh" class="text-success small mt-1 mb-0" role="status">{{ thongBaoAnh }}</p>
            <div v-if="urlXemTruoc" class="mt-2 p-2 border rounded bg-light d-inline-flex flex-column gap-1">
              <img v-if="!loiXemTruoc" :src="urlXemTruoc" alt="Xem trước ảnh bìa bài viết" class="rounded" style="max-height: 150px; max-width: 100%; object-fit: contain;" @error="loiXemTruoc = true" />
              <span v-else class="text-muted small">Không tải được ảnh xem trước từ đường dẫn này.</span>
            </div>
          </div>
          <label>Trạng thái <select v-model="bieuMau.trangThai" class="admin-select"><option v-for="(ten, ma) in trangThaiBaiViet" :key="ma" :value="ma">{{ ten }}</option></select></label>
          <label class="admin-editor-wide">Tóm tắt <textarea v-model.trim="bieuMau.moTaNgan" class="admin-input" rows="2" maxlength="500"></textarea></label>
          <label class="admin-editor-wide">Nội dung <textarea v-model.trim="bieuMau.noiDung" class="admin-input" rows="7" maxlength="30000" required></textarea></label>
        </template>
      </fieldset>
      <div class="admin-actions mt-3">
        <button type="submit" class="admin-btn admin-btn-primary" :disabled="dangLuu || dangTaiAnh">Lưu nội dung</button>
        <button v-if="!laTrangChu" type="button" class="admin-btn admin-btn-secondary" :disabled="dangLuu || dangTaiAnh" @click="dongBieuMau">Hủy</button>
      </div>
    </form>

    <div v-if="!laTrangChu" class="admin-card p-0">
      <p v-if="dangTai" class="admin-compact-count mb-0" role="status">Đang tải…</p>
      <ul v-else-if="danhSach.length" class="list-unstyled mb-0">
        <li v-for="muc in danhSach" :key="muc.id" class="admin-item-row admin-toolbar">
          <div><strong>{{ laBanner ? muc.ten : muc.tieuDe }}</strong><span class="d-block text-muted small">{{ laBanner ? (muc.dangHoatDong ? 'Đang hiển thị' : 'Đã ẩn') : trangThaiBaiViet[muc.trangThai] }}</span></div>
          <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangLuu || dangTaiAnh" @click="moBieuMau(muc)"><Pencil :size="14" /> Chỉnh sửa</button>
        </li>
      </ul>
      <p v-else class="admin-compact-count mb-0">Chưa có {{ tenMuc }} được thêm.</p>
      <div v-if="tongTrang > 1" class="admin-actions p-3" role="group" aria-label="Trang bài viết">
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangTai || trang === 0" @click="taiDuLieu(trang - 1)">Trang trước</button>
        <span class="small">{{ trang + 1 }} / {{ tongTrang }}</span>
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" :disabled="dangTai || trang + 1 >= tongTrang" @click="taiDuLieu(trang + 1)">Trang sau</button>
      </div>
    </div>
  </section>
</template>
