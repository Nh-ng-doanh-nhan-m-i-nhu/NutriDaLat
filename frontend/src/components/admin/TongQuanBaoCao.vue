<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowRight, TrendingUp } from 'lucide-vue-next'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'

const props = defineProps({ lanLamMoi: { type: Number, default: 0 } })
defineEmits(['mo-bao-cao'])

const baoCao = ref(null)
const dangTai = ref(false)
const loi = ref('')
const dinhDangNgay = new Intl.DateTimeFormat('vi-VN', {
  timeZone: 'Asia/Ho_Chi_Minh',
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
})
const ngayBaoCao = Array.from({ length: 7 }, (_, i) =>
  dinhDangNgay.format(new Date(Date.now() - (6 - i) * 86_400_000)),
)

function ngayChoApi(ngay) {
  return ngay.split('/').reverse().join('-')
}

watch(() => props.lanLamMoi, async (_, __, onCleanup) => {
  const controller = new AbortController()
  onCleanup(() => controller.abort())
  dangTai.value = true
  loi.value = ''
  try {
    const thamSo = new URLSearchParams({
      ky: 'khoang-ngay',
      tuNgay: ngayChoApi(ngayBaoCao[0]),
      denNgay: ngayChoApi(ngayBaoCao.at(-1)),
    })
    const res = await goiApi('/quan-tri/thong-ke?' + thamSo, { signal: controller.signal })
    if (!controller.signal.aborted) baoCao.value = res?.duLieu
  } catch (err) {
    if (!controller.signal.aborted) loi.value = err.message || 'Chưa tải được báo cáo.'
  } finally {
    if (!controller.signal.aborted) dangTai.value = false
  }
}, { immediate: true })

const duLieuNgay = computed(() => {
  const giaTriTheoNgay = new Map(baoCao.value?.bieuDoDoanhThu?.map(item => [item.ngay, Number(item.doanhThu)]) ?? [])
  return ngayBaoCao.map(ngay => ({ ngay, giaTri: giaTriTheoNgay.get(ngay) ?? 0 }))
})
const mucCaoNhat = computed(() => Math.max(1, ...duLieuNgay.value.map(item => item.giaTri)))
const banChay = computed(() => (baoCao.value?.topSanPham ?? []).slice(0, 5))
const soLuongCaoNhat = computed(() => Math.max(1, ...banChay.value.map(item => item.soLuongBan)))
</script>

<template>
  <div class="tong-quan-bao-cao">
    <section class="admin-card bao-cao-nhanh" aria-labelledby="tieu-de-nhip-ban">
      <div class="d-flex align-items-start justify-content-between gap-3 flex-wrap">
        <div>
          <h2 id="tieu-de-nhip-ban" class="h6 fw-semibold mb-1">Nhịp bán hàng trong tuần</h2>
          <p class="text-muted small mb-0">Giá trị đơn hàng theo ngày</p>
        </div>
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="$emit('mo-bao-cao')">
          Báo cáo <ArrowRight :size="14" />
        </button>
      </div>

      <p v-if="loi" class="text-danger small mt-4" role="alert">{{ loi }}</p>
      <p v-else-if="dangTai && !baoCao" class="text-muted small mt-4" role="status">Đang tải số liệu…</p>
      <template v-else>
        <p class="tong-gia-tri text-heading fs-4 fw-semibold mb-2 mt-3">
          {{ dinhDangTienVnd(baoCao?.tongDoanhThu) }}
        </p>
        <ul class="bieu-do-tuan list-unstyled mb-0">
          <li
            v-for="(cot, i) in duLieuNgay"
            :key="cot.ngay"
            :aria-label="cot.ngay + ' · ' + dinhDangTienVnd(cot.giaTri)"
            :title="cot.ngay + ' · ' + dinhDangTienVnd(cot.giaTri)"
          >
            <div class="vung-cot">
              <span
                class="cot-doanh-thu"
                :style="{ height: (cot.giaTri / mucCaoNhat * 100) + '%', '--vi-tri-cot': i }"
              ></span>
            </div>
            <span class="nhan-ngay">{{ cot.ngay.slice(0, -5) }}</span>
          </li>
        </ul>
      </template>
    </section>

    <section class="admin-card bao-cao-nhanh" aria-labelledby="tieu-de-ban-chay">
      <div class="d-flex align-items-start justify-content-between gap-2">
        <div>
          <h2 id="tieu-de-ban-chay" class="h6 fw-semibold mb-1">Đặc sản bán chạy</h2>
          <p class="text-muted small mb-0">Theo số lượng đặt trong tuần</p>
        </div>
        <TrendingUp :size="19" class="bieu-tuong-bao-cao" aria-hidden="true" />
      </div>

      <ul v-if="banChay.length" class="list-unstyled d-grid gap-3 mb-0 mt-4">
        <li v-for="sp in banChay" :key="sp.sanPhamId + '-' + sp.quyCach">
          <div class="d-flex justify-content-between gap-3 small mb-1">
            <span>{{ sp.tenSanPham }}</span>
            <strong>{{ sp.soLuongBan }}</strong>
          </div>
          <div class="thanh-so-luong" aria-hidden="true">
            <span :style="{ width: (sp.soLuongBan / soLuongCaoNhat * 100) + '%' }"></span>
          </div>
        </li>
      </ul>
      <p v-else-if="!dangTai && !loi" class="text-muted small mt-4 mb-0">Chưa có sản phẩm trong kỳ.</p>
    </section>
  </div>
</template>

<style scoped>
.tong-quan-bao-cao {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(0, 1fr);
  gap: 1.25rem;
  margin-bottom: 1.5rem;
}

.bao-cao-nhanh { padding: clamp(1rem, 2vw, 1.5rem); min-width: 0; }
.bieu-tuong-bao-cao { flex: none; color: var(--ad-text-muted); }

.bieu-do-tuan {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: clamp(.35rem, 1.1vw, 1rem);
  background: repeating-linear-gradient(to top, transparent 0 27px, var(--ad-border-subtle) 27px 28px) top / 100% 112px no-repeat;
}

.bieu-do-tuan li { display: grid; grid-template-rows: 112px auto; min-width: 0; }
.vung-cot {
  display: flex;
  justify-content: center;
  align-items: end;
  border-bottom: 1px solid var(--ad-border);
}

.cot-doanh-thu { width: min(58%, 34px); border-radius: 5px 5px 0 0; background: #608868; }
.nhan-ngay { text-align: center; color: var(--ad-text-muted); font-size: .71rem; padding-top: .6rem; }

.thanh-so-luong { height: 5px; overflow: hidden; border-radius: 9px; background: var(--ad-surface-subtle); }
.thanh-so-luong span { display: block; height: 100%; border-radius: inherit; background: #608868; }

@media (max-width: 1199px) {
  .tong-quan-bao-cao { gap: 1rem; }
}

@media (max-width: 767px) {
  .tong-quan-bao-cao { grid-template-columns: minmax(0, 1fr); }
}

@media (prefers-reduced-motion: no-preference) {
  .cot-doanh-thu { transform-origin: bottom; animation: cot-hien-ra .5s cubic-bezier(.2,.7,.3,1) both; animation-delay: calc(var(--vi-tri-cot) * 35ms); }
  .thanh-so-luong span { transform-origin: left; animation: thanh-hien-ra .5s ease-out both; }
}

@keyframes cot-hien-ra { from { transform: scaleY(0); } to { transform: scaleY(1); } }
@keyframes thanh-hien-ra { from { transform: scaleX(0); } to { transform: scaleX(1); } }
</style>
