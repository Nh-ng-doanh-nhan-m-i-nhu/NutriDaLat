<script setup>
import { onMounted, ref, watch } from 'vue'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThuc = useXacThucStore()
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

async function docBieuPhi() {
  danhSach.value = (await goiApi('/quan-tri/phi-van-chuyen')).duLieu
}

onMounted(async () => {
  try {
    const [diaGioi] = await Promise.all([goiApi('/cong-khai/van-chuyen/tinh-thanh'), docBieuPhi()])
    cacTinh.value = diaGioi.duLieu
  } catch (e) { loi.value = e.message }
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
  <div class="row g-4 align-items-start">
    <section v-if="xacThuc.coQuyen('PHI_VAN_CHUYEN_CAU_HINH')" class="col-12 col-xl-5">
      <form class="admin-card p-4" @submit.prevent="luu">
        <h2 class="h5 mb-3">Điều chỉnh phí theo địa bàn</h2>
        <p class="small text-muted">Khi tính theo địa giới, phí riêng của phường/xã được ưu tiên trước phí tỉnh, sau đó đến phí vùng.</p>
        <fieldset :disabled="dangLuu" class="d-grid gap-3">
          <label>Tỉnh/thành phố<select required class="form-select mt-1" v-model="tinh">
            <option value="">Chọn tỉnh/thành phố</option><option v-for="t in cacTinh" :key="t.id" :value="t.id">{{ t.ten }}</option>
          </select></label>
          <label>Phường/xã<select class="form-select mt-1" v-model="xa" :disabled="!tinh || dangTaiXa">
            <option value="">Áp dụng cho toàn tỉnh</option><option v-for="p in cacXa" :key="p.id" :value="p.id">{{ p.ten }}</option>
          </select></label>
          <label>Phí giao hàng (₫)<input class="form-control mt-1" type="number" min="0" step="1" required v-model.number="phi"></label>
          <div class="row g-2"><label class="col">Từ (ngày)<input class="form-control" type="number" min="0" max="32767" required v-model.number="min"></label>
          <label class="col">Đến (ngày)<input class="form-control" type="number" :min="min" max="32767" required v-model.number="max"></label></div>
          <button class="admin-btn admin-btn-primary" :disabled="dangTaiXa">{{ dangLuu ? 'Đang lưu…' : 'Lưu biểu phí' }}</button>
        </fieldset>
      </form>
    </section>
    <section class="col"><div class="admin-card p-4">
      <h2 class="h5 mb-3">Biểu phí đang áp dụng</h2>
      <div class="table-responsive"><table class="admin-table"><thead><tr><th>Địa bàn</th><th>Phí giao</th><th>Số ngày</th></tr></thead>
      <tbody><tr v-for="m in danhSach" :key="m.phamVi + m.diaBan"><td>{{ m.diaBan }}</td><td>{{ dinhDangTienVnd(m.phi) }}</td><td>{{ m.soNgayMin }}–{{ m.soNgayMax }}</td></tr></tbody></table></div>
    </div></section>
    <p v-if="loi" role="alert" class="text-danger">{{ loi }}</p><p v-if="ketQua" role="status" class="text-success">{{ ketQua }}</p>
  </div>
</template>