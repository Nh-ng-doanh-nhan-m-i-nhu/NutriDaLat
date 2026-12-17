<script setup>
import { onMounted, ref } from 'vue'
import { goiApi } from '@/services/apiClient'

const cacHang = ref([])
const hangDaAnhXa = ref(new Set())
const loi = ref('')
const dangTai = ref(false)

async function tai() {
  dangTai.value = true
  loi.value = ''
  try {
    const [hang, diaGioi] = await Promise.all([
      goiApi('/quan-tri/van-chuyen/hang'), goiApi('/quan-tri/van-chuyen/anh-xa-dia-gioi'),
    ])
    cacHang.value = hang.duLieu
    hangDaAnhXa.value = new Set(diaGioi.duLieu.map(muc => muc.maHang))
  } catch (err) {
    loi.value = err.message
  } finally {
    dangTai.value = false
  }
}
onMounted(tai)

function trangThai(hang) {
  if (hang.maHang === 'NOI_BO') return hang.dangBat ? 'Xử lý thủ công' : 'Thủ công đã tắt'
  if (!hang.dangBat) return 'Đang tắt'
  if (!hang.daCauHinh) return 'Thiếu cấu hình máy chủ'
  if (hang.cheDoSandbox) return 'Chỉ thử nghiệm'
  if (!hangDaAnhXa.value.has(hang.maHang)) return 'Cần kiểm tra ánh xạ địa giới'
  return 'Đã cấu hình · kiểm tra theo tuyến'
}
</script>

<template>
  <section class="admin-card p-3 p-md-4 mb-3">
    <div class="d-flex align-items-center justify-content-between gap-3">
      <h2 class="h5 m-0">Trạng thái vận chuyển</h2>
      <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangTai" @click="tai">Làm mới</button>
    </div>
    <p v-if="loi" role="alert" class="alert alert-danger mt-3">{{ loi }}</p>
    <p v-else-if="dangTai" role="status" class="mt-3">Đang tải…</p>
    <dl v-else class="mb-0 mt-3">
      <div v-for="hang in cacHang" :key="hang.maHang" class="border-top py-3">
        <dt>{{ hang.tenHang }} · {{ trangThai(hang) }}</dt>
        <dd v-if="hang.maHang === 'NOI_BO'" class="text-muted mb-0">Cửa hàng bàn giao thủ công. Phí dự kiến áp dụng theo biểu phí sẵn có của địa bàn.</dd>
        <dd v-else class="text-muted mb-0">Xuất hiện khi kết nối thật trả về báo giá hợp lệ cho địa chỉ và kiện hàng.</dd>
      </div>
    </dl>
  </section>
</template>
