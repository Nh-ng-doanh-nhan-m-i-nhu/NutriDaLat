<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { Search, Truck } from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'
import QuanLyHangVanChuyenPanel from '@/components/admin/QuanLyHangVanChuyenPanel.vue'

const xacThuc = useXacThucStore()
const coQuyenXemHang = computed(() => xacThuc.coQuyen('DON_HANG_XEM') || xacThuc.coQuyen('DON_HANG_CAP_NHAT_TRANG_THAI'))
const coQuyenXemBieuPhi = computed(() => xacThuc.coQuyen('PHI_VAN_CHUYEN_XEM') || xacThuc.coQuyen('PHI_VAN_CHUYEN_CAU_HINH'))
const danhSach = ref([])
const cacTinh = ref([])
const cacXa = ref([])
const tinh = ref('')
const xa = ref('')
const phi = ref(null)
const min = ref(1)
const max = ref(3)
const dangLuu = ref(false)
const dangTaiXa = ref(false)
const loi = ref('')
const ketQua = ref('')

const tenPhamVi = { PHUONG_XA: 'Phường / xã', TINH: 'Tỉnh / thành phố', VUNG: 'Vùng' }
const tuKhoa = ref('')
const dangTai = ref(true)
const bieuPhiHienThi = computed(() => {
  const chuoi = boDau(tuKhoa.value.trim())
  return danhSach.value.filter(m => boDau(m.diaBan).includes(chuoi))
})
const mucPhiHienTai = computed(() => {
  const tenTinh = cacTinh.value.find(m => m.id === tinh.value)?.ten
  if (!tenTinh) return null
  const tenXa = cacXa.value.find(m => m.id === xa.value)?.ten
  const diaBan = tenXa ? tenXa + ', ' + tenTinh : tenTinh
  const phamVi = tenXa ? 'PHUONG_XA' : 'TINH'
  return danhSach.value.find(m => m.phamVi === phamVi && m.diaBan === diaBan)
})

function boDau(s) {
  return s.toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '').replace(/đ/g, 'd')
}

async function docBieuPhi() {
  danhSach.value = (await goiApi('/quan-tri/phi-van-chuyen')).duLieu ?? []
}

onMounted(async () => {
  try {
    const tacVu = [goiApi('/cong-khai/van-chuyen/tinh-thanh')]
    if (coQuyenXemBieuPhi.value) tacVu.push(docBieuPhi())
    const [diaGioi] = await Promise.all(tacVu)
    cacTinh.value = diaGioi.duLieu
  } catch (e) { loi.value = e.message }
  finally { dangTai.value = false }
})

watch(tinh, async (id, _, onCleanup) => {
  let conHieuLuc = true
  onCleanup(() => { conHieuLuc = false })
  xa.value = ''
  cacXa.value = []
  loi.value = ''
  ketQua.value = ''
  dangTaiXa.value = Boolean(id)
  if (!id) return
  try {
    const res = await goiApi('/cong-khai/van-chuyen/phuong-xa?tinhThanhId=' + id)
    if (conHieuLuc) cacXa.value = res.duLieu
  } catch (e) {
    if (conHieuLuc) loi.value = e.message
  } finally {
    if (conHieuLuc) dangTaiXa.value = false
  }
})

async function luu() {
  loi.value = ''
  ketQua.value = ''
  dangLuu.value = true
  try {
    await goiApi('/quan-tri/phi-van-chuyen', {
      method: 'PUT', body: JSON.stringify({ tinhThanhId: tinh.value, phuongXaId: xa.value || null,
        phi: phi.value, soNgayMin: min.value, soNgayMax: max.value })
    })
    await docBieuPhi()
    ketQua.value = 'Đã áp dụng biểu phí cho địa bàn đã chọn.'
  } catch (e) { loi.value = e.message }
  finally { dangLuu.value = false }
}
</script>

<template>
  <QuanLyHangVanChuyenPanel v-if="coQuyenXemHang" :cac-tinh="cacTinh" />
  <div v-if="coQuyenXemBieuPhi" class="khu-vuc-bieu-phi">
    <section class="admin-card danh-sach-bieu-phi" aria-labelledby="tieu-de-bieu-phi">
      <div class="dau-bieu-phi">
        <div>
          <h2 id="tieu-de-bieu-phi" class="h6 fw-semibold mb-1">Biểu phí đang áp dụng</h2>
          <p class="small text-muted mb-0">Phường/xã được ưu tiên trước tỉnh, thành phố và vùng.</p>
        </div>
        <label class="tim-dia-ban">
          <Search :size="16" />
          <input v-model="tuKhoa" type="search" class="admin-input" aria-label="Tìm địa bàn" placeholder="Tìm địa bàn" />
        </label>
      </div>
      <div class="table-responsive">
        <table class="admin-table">
          <thead><tr><th>Địa bàn</th><th class="text-end">Phí giao</th><th class="text-end">Ngày giao</th></tr></thead>
          <tbody>
            <tr v-for="m in bieuPhiHienThi" :key="m.phamVi + m.diaBan">
              <td><strong class="ten-dia-ban">{{ m.diaBan }}</strong><small>{{ tenPhamVi[m.phamVi] || m.phamVi }}</small></td>
              <td class="fw-semibold text-end text-nowrap">{{ dinhDangTienVnd(m.phi) }}</td>
              <td class="text-end text-nowrap">{{ m.soNgayMin }}–{{ m.soNgayMax }}</td>
            </tr>
            <tr v-if="!bieuPhiHienThi.length">
              <td colspan="3" class="text-muted text-center py-4">{{ dangTai ? 'Đang tải biểu phí…' : 'Không tìm thấy biểu phí.' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
    <form v-if="xacThuc.coQuyen('PHI_VAN_CHUYEN_CAU_HINH')" class="admin-card form-bieu-phi" @submit.prevent="luu">
      <div class="dau-form-bieu-phi">
        <span class="icon-bieu-phi" aria-hidden="true"><Truck :size="19" /></span>
        <div>
          <h2 class="h6 fw-semibold mb-1">Điều chỉnh phí theo địa bàn</h2>
          <p class="small text-muted mb-0">Chọn nơi áp dụng và thời gian giao dự kiến.</p>
        </div>
      </div>
      <fieldset :disabled="dangLuu" class="noi-dung-bieu-phi">
        <label>Tỉnh / thành phố
          <select required class="admin-select" v-model="tinh" :disabled="dangTai">
            <option value="">Chọn tỉnh / thành phố</option>
            <option v-for="t in cacTinh" :key="t.id" :value="t.id">{{ t.ten }}</option>
          </select>
        </label>
        <label>Phường / xã
          <select class="admin-select" v-model="xa" :disabled="!tinh || dangTaiXa">
            <option value="">{{ dangTaiXa ? 'Đang tải phường / xã…' : 'Áp dụng cho toàn tỉnh' }}</option>
            <option v-for="p in cacXa" :key="p.id" :value="p.id">{{ p.ten }}</option>
          </select>
        </label>
        <p v-if="mucPhiHienTai" class="phi-hien-tai mb-0">
          Mức đang áp dụng <strong>{{ dinhDangTienVnd(mucPhiHienTai.phi) }}</strong>
        </p>
        <label>Phí giao hàng (₫)
          <input class="admin-input" type="number" min="0" max="99999999999999" step="1" required v-model.number="phi" />
        </label>
        <div class="so-ngay-giao">
          <label>Số ngày tối thiểu
            <input class="admin-input" type="number" min="0" max="32767" required v-model.number="min" />
          </label>
          <label>Số ngày tối đa
            <input class="admin-input" type="number" :min="min" max="32767" required v-model.number="max" />
          </label>
        </div>
        <p v-if="loi" role="alert" class="text-danger small mb-0">{{ loi }}</p>
        <p v-if="ketQua" role="status" class="text-success small mb-0">{{ ketQua }}</p>
        <button class="admin-btn admin-btn-primary" type="submit" :disabled="!tinh || dangTaiXa">
          {{ dangLuu ? 'Đang lưu…' : 'Lưu biểu phí' }}
        </button>
      </fieldset>
    </form>
    <p v-else-if="loi" role="alert" class="text-danger small">{{ loi }}</p>
  </div>
</template>

<style scoped>
.khu-vuc-bieu-phi { display: grid; gap: 1rem; align-items: start; }
@media (min-width: 1200px) { .khu-vuc-bieu-phi:has(.form-bieu-phi) { grid-template-columns: minmax(0,1.35fr) minmax(300px,1fr); } }
.danh-sach-bieu-phi { min-width: 0; overflow: hidden; }
.dau-bieu-phi { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 1rem; padding: 1.1rem; }
.tim-dia-ban { position: relative; max-width: 100%; }
.tim-dia-ban svg { position: absolute; inset: 50% auto auto .75rem; transform: translateY(-50%); color: var(--ad-text-muted); pointer-events: none; }
.tim-dia-ban input { padding-left: 2.15rem; }
.ten-dia-ban { display: block; color: var(--ad-text-heading); font-weight: 600; }
.danh-sach-bieu-phi small { color: var(--ad-text-muted); }
.form-bieu-phi { overflow: hidden; }
.dau-form-bieu-phi { display: flex; align-items: flex-start; gap: .75rem; padding: 1.1rem; border-bottom: 1px solid var(--ad-border); }
.icon-bieu-phi { flex: none; display: grid; place-items: center; width: 38px; height: 38px; background: var(--ad-primary-subtle); color: var(--ad-text-heading); border-radius: 10px; }
.noi-dung-bieu-phi { min-width: 0; display: grid; gap: .9rem; padding: 1.1rem; }
.noi-dung-bieu-phi label { min-width: 0; display: grid; gap: .4rem; font-size: .78rem; font-weight: 600; }
.so-ngay-giao { display: grid; grid-template-columns: repeat(2,minmax(0,1fr)); gap: .65rem; }
.phi-hien-tai { display: flex; justify-content: space-between; gap: .6rem; padding: .6rem .7rem; font-size: .78rem; border-radius: 7px; background: var(--ad-primary-subtle); }
.noi-dung-bieu-phi .admin-btn { justify-content: center; }
</style>
