<script setup>
import { onMounted, ref } from 'vue'
import { goiApi } from '@/services/apiClient'

const danhSach = ref([])
const trang = ref(0)
const tongTrang = ref(0)
const dangXuLy = ref(false)
const loi = ref('')
const thongBao = ref('')
const lyDo = ref({})

async function taiDanhSach(soTrang = trang.value) {
  dangXuLy.value = true
  loi.value = ''
  try {
    const { duLieu } = await goiApi('/quan-tri/nhan-xet?trangThai=CHO_DUYET&size=10&page=' + soTrang)
    danhSach.value = duLieu.content
    trang.value = duLieu.number
    tongTrang.value = duLieu.totalPages
  } catch (error) {
    loi.value = error.message
  } finally {
    dangXuLy.value = false
  }
}

async function kiemDuyet(muc, trangThai) {
  const lyDoTuChoi = lyDo.value[muc.id]?.trim()
  if (trangThai === 'TU_CHOI' && !lyDoTuChoi) {
    loi.value = 'Hãy nhập lý do từ chối.'
    return
  }
  dangXuLy.value = true
  loi.value = ''
  thongBao.value = ''
  try {
    await goiApi('/quan-tri/nhan-xet/' + muc.id + '/kiem-duyet', {
      method: 'PUT',
      body: JSON.stringify({ trangThai, lyDoTuChoi: trangThai === 'TU_CHOI' ? lyDoTuChoi : null }),
    })
    delete lyDo.value[muc.id]
    thongBao.value = 'Đã lưu kết quả kiểm duyệt.'
    await taiDanhSach(danhSach.value.length === 1 ? Math.max(0, trang.value - 1) : trang.value)
  } catch (error) {
    loi.value = error.message
  } finally {
    dangXuLy.value = false
  }
}

onMounted(() => taiDanhSach())
</script>

<template>
  <section class="admin-card p-3 p-md-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h2 class="h5 mb-0">Nhận xét chờ duyệt</h2>
      <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangXuLy" @click="taiDanhSach()">Làm mới</button>
    </div>
    <p v-if="loi" role="alert" class="alert alert-danger">{{ loi }}</p>
    <p v-if="thongBao" role="status" class="alert alert-success">{{ thongBao }}</p>
    <p v-if="!dangXuLy && !loi && !danhSach.length" class="mb-0">Hiện chưa có nhận xét chờ duyệt.</p>
    <article v-for="muc in danhSach" :key="muc.id" class="border-top py-3">
      <p class="small text-muted">Dòng hàng {{ muc.chiTietDonHangId }} · {{ new Date(muc.createdAt).toLocaleString('vi-VN') }}</p>
      <p class="text-break">{{ muc.noiDung }}</p>
      <label :for="'ly-do-' + muc.id" class="form-label">Lý do nếu từ chối</label>
      <input :id="'ly-do-' + muc.id" v-model="lyDo[muc.id]" class="form-control mb-2" maxlength="2000">
      <div class="d-flex gap-2">
        <button type="button" class="admin-btn admin-btn-primary" :disabled="dangXuLy" @click="kiemDuyet(muc, 'DA_DUYET')">Duyệt</button>
        <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangXuLy" @click="kiemDuyet(muc, 'TU_CHOI')">Từ chối</button>
      </div>
    </article>
    <div v-if="tongTrang > 1" class="d-flex gap-2 align-items-center">
      <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangXuLy || trang === 0" @click="taiDanhSach(trang - 1)">Trước</button>
      <span>{{ trang + 1 }} / {{ tongTrang }}</span>
      <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangXuLy || trang + 1 >= tongTrang" @click="taiDanhSach(trang + 1)">Sau</button>
    </div>
  </section>
</template>
