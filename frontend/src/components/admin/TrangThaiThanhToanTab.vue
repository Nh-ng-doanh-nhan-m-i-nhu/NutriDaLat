<script setup>
import { computed, onMounted, ref } from 'vue'
import { goiApi } from '@/services/apiClient'

const cacCong = ref(null)
const loi = ref('')
const danhSach = computed(() => [
  { ma: 'COD', ten: 'Thanh toán khi nhận hàng', trangThai: 'Đang hoạt động', ghiChu: 'Nhân viên xử lý đơn và ghi nhận giao hàng.' },
  ...(cacCong.value || []).map(cong => ({
    ...cong,
    ten: cong.ma === 'VIETQR' ? 'VietQR' : 'ZaloPay',
    trangThai: { TAT: 'Chưa hoạt động', THU_NGHIEM: 'Thử nghiệm', THU_CONG: 'Đối soát thủ công', THAT: 'Kết nối thật' }[cong.cheDo],
  })),
])

async function taiTrangThai() {
  cacCong.value = null
  loi.value = ''
  try {
    const { duLieu } = await goiApi('/quan-tri/thanh-toan/cau-hinh')
    cacCong.value = duLieu
  } catch (error) {
    loi.value = error.message
  }
}
onMounted(taiTrangThai)
</script>

<template>
  <section class="admin-card p-3 p-md-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h2 class="h5 mb-0">Phương thức thanh toán</h2>
      <button type="button" class="admin-btn admin-btn-secondary" @click="taiTrangThai">Làm mới</button>
    </div>
    <p v-if="loi" class="alert alert-danger" role="alert">{{ loi }}</p>
    <p v-else-if="cacCong === null" role="status">Đang tải trạng thái…</p>
    <dl v-else class="mb-0">
      <div v-for="muc in danhSach" :key="muc.ma" class="py-3 border-top">
        <dt>{{ muc.ten }} · {{ muc.trangThai }}</dt>
        <dd class="text-muted mb-0">{{ muc.ghiChu }}</dd>
      </div>
    </dl>
  </section>
</template>
