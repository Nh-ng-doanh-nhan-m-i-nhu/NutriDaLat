<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowRight, TrendingUp } from 'lucide-vue-next'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'

const props = defineProps({ lanLamMoi: { type: Number, default: 0 } })
defineEmits(['mo-bao-cao'])

const baoCao = ref(null)
const dangTai = ref(false)
const loi = ref('')
const ngayDangChon = ref('')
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
const mucCaoNhat = computed(() => {
  const lonNhat = Math.max(0, ...duLieuNgay.value.map(item => item.giaTri))
  if (lonNhat === 0) return 3000
  const bac = 10 ** Math.floor(Math.log10(Math.max(3, lonNhat) / 3))
  return Math.ceil(lonNhat / (3 * bac)) * 3 * bac
})
const mocTruc = computed(() => [1, 2 / 3, 1 / 3, 0].map(muc => Math.round(muc * mucCaoNhat.value)))
const cotHienTai = computed(() => duLieuNgay.value.find(item => item.ngay === ngayDangChon.value) ?? duLieuNgay.value.at(-1))
const soTienRutGon = new Intl.NumberFormat('vi-VN', { notation: 'compact', maximumFractionDigits: 1 })
const banChay = computed(() => (baoCao.value?.topSanPham ?? []).slice(0, 5))
const soLuongCaoNhat = computed(() => Math.max(1, ...banChay.value.map(item => item.soLuongBan)))
</script>

<template>
  <div class="tong-quan-bao-cao">
    <section class="admin-card bao-cao-nhanh" aria-labelledby="tieu-de-nhip-ban">
      <div class="d-flex align-items-start justify-content-between gap-3 flex-wrap">
        <div>
          <h2 id="tieu-de-nhip-ban" class="tieu-de-bao-cao">Nhịp bán hàng trong tuần</h2>
          <p class="text-muted small mb-0">Giá trị đơn hàng theo ngày</p>
        </div>
        <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="$emit('mo-bao-cao')">
          Báo cáo <ArrowRight :size="14" />
        </button>
      </div>

      <p v-if="loi" class="text-danger small mt-4" role="alert">{{ loi }}</p>
      <p v-else-if="dangTai && !baoCao" class="text-muted small mt-4" role="status">Đang tải số liệu…</p>
      <template v-else>
        <div class="chi-so-bao-cao">
          <strong>{{ dinhDangTienVnd(baoCao?.tongDoanhThu) }}</strong>
          <span>Tổng 7 ngày</span>
        </div>
        <div class="khung-bieu-do-tuan" role="group" aria-label="Giá trị đơn theo ngày">
          <div class="moc-truc-tuan" aria-hidden="true">
            <span v-for="(so, i) in mocTruc" :key="i">{{ soTienRutGon.format(so) }}</span>
          </div>
          <ul class="bieu-do-tuan list-unstyled mb-0">
            <li v-for="(cot, i) in duLieuNgay" :key="cot.ngay">
              <button
                class="nut-cot"
                type="button"
                :aria-pressed="cot.ngay === cotHienTai.ngay"
                :aria-label="cot.ngay + ' · ' + dinhDangTienVnd(cot.giaTri)"
                @click="ngayDangChon = cot.ngay"
              >
                <span class="vung-cot">
                  <span v-if="cot.giaTri > 0" class="cot-doanh-thu"
                    :style="{ height: (cot.giaTri / mucCaoNhat * 100) + '%', '--vi-tri-cot': i }"></span>
                </span>
                <span class="nhan-ngay">{{ cot.ngay.slice(0, -5) }}</span>
              </button>
            </li>
          </ul>
        </div>
        <p class="gia-tri-ngay" aria-live="polite">
          <span>{{ cotHienTai.ngay }}</span><strong>{{ dinhDangTienVnd(cotHienTai.giaTri) }}</strong>
        </p>
      </template>
    </section>

    <section class="admin-card bao-cao-nhanh" aria-labelledby="tieu-de-ban-chay">
      <div class="d-flex align-items-start justify-content-between gap-2">
        <div>
          <h2 id="tieu-de-ban-chay" class="tieu-de-bao-cao">Đặc sản bán chạy</h2>
          <p class="text-muted small mb-0">Theo số lượng đặt trong tuần</p>
        </div>
        <TrendingUp :size="19" class="bieu-tuong-bao-cao" aria-hidden="true" />
      </div>

      <ul v-if="banChay.length" class="bang-ban-chay list-unstyled mb-0 mt-3">
        <li v-for="sp in banChay" :key="sp.sanPhamId + '-' + sp.quyCach">
          <div class="d-flex align-items-start justify-content-between gap-3 small mb-2">
            <span>{{ sp.tenSanPham }}</span>
            <strong class="text-nowrap">{{ sp.soLuongBan }} món</strong>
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
  grid-template-columns: minmax(0, 1.6fr) minmax(0, 1fr);
  gap: .9rem;
  margin-bottom: 1.5rem;
}

.bao-cao-nhanh { padding: clamp(1rem, 2vw, 1.5rem); min-width: 0; }
.bieu-tuong-bao-cao { flex: none; color: var(--ad-text-muted); }


.tieu-de-bao-cao { font-size: 1rem; font-weight: 650; margin-bottom: .22rem; color: var(--ad-text-heading); }
.bieu-tuong-bao-cao { color: var(--ad-text-heading); }
.chi-so-bao-cao { display: flex; flex-wrap: wrap; align-items: baseline; gap: .5rem; margin-block: 1rem; }
.chi-so-bao-cao strong { font-size: clamp(1.3rem,2vw,1.8rem); color: var(--ad-text-heading); letter-spacing: -.035em; }
.chi-so-bao-cao span { font-size: .76rem; color: var(--ad-text-muted); }
.khung-bieu-do-tuan { --chieu-cao-bieu-do: 132px; display: grid; grid-template-columns: auto minmax(0,1fr); gap: .55rem; }
.moc-truc-tuan { display: flex; flex-direction: column; justify-content: space-between; height: var(--chieu-cao-bieu-do); font-size: .67rem; color: var(--ad-text-muted); }
.bieu-do-tuan {
  display: grid;
  grid-template-columns: repeat(7,minmax(0,1fr));
  gap: clamp(.2rem, 1vw, .85rem);
  background: repeating-linear-gradient(to top, transparent 0 43px, var(--ad-border) 43px 44px) top / 100% var(--chieu-cao-bieu-do) no-repeat;
}
.nut-cot { position: relative; width: 100%; display: grid; gap: .35rem; border: 0; padding: 0; background: transparent; color: var(--ad-text-muted); border-radius: 6px; }
.nut-cot:hover, .nut-cot[aria-pressed="true"] { background: var(--ad-primary-subtle); color: var(--ad-text-heading); }
.vung-cot { display: flex; justify-content: center; align-items: end; height: var(--chieu-cao-bieu-do); border-bottom: 1px solid var(--ad-border); }
.cot-doanh-thu { width: min(58%, 31px); border-radius: 6px 6px 0 0; background: linear-gradient(180deg, #78a27a,#3d7153); }
.nhan-ngay { font-size: clamp(.6rem,1vw,.73rem); padding-bottom: .25rem; }
.gia-tri-ngay { display: flex; gap: .55rem; align-items: center; margin: .7rem 0 0; font-size: .76rem; color: var(--ad-text-muted); }
.gia-tri-ngay strong { color: var(--ad-text-heading); }
.bang-ban-chay li { padding: .62rem 0; }
.bang-ban-chay li + li { border-top: 1px solid var(--ad-border-subtle); }
.bang-ban-chay strong { color: var(--ad-text-heading); font-size: .75rem; }
.thanh-so-luong { height: 5px; overflow: hidden; border-radius: 9px; background: var(--ad-surface-subtle); }
.thanh-so-luong span { display: block; height: 100%; border-radius: inherit; background: #608868; }

@media (max-width: 1199px) {
  .tong-quan-bao-cao { gap: 1rem; }
}

@media (max-width: 767px) {
  .tong-quan-bao-cao { grid-template-columns: minmax(0, 1fr); }
}

@media (prefers-reduced-motion: no-preference) {
  .nut-cot { transition: background .18s ease; }
  .cot-doanh-thu { transform-origin: bottom; animation: cot-hien-ra .5s cubic-bezier(.2,.7,.3,1) both; animation-delay: calc(var(--vi-tri-cot) * 35ms); }
  .thanh-so-luong span { transform-origin: left; animation: thanh-hien-ra .5s ease-out both; }
}

@keyframes cot-hien-ra { from { transform: scaleY(0); } to { transform: scaleY(1); } }
@keyframes thanh-hien-ra { from { transform: scaleX(0); } to { transform: scaleX(1); } }
</style>
