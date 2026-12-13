<script setup>
import { computed, ref, watch } from 'vue'
import { baoBiTheoNhom, laAnhMinhHoaAi } from '@/utils/baoBi'

const props = defineProps({
  nhom: { type: String, required: true },
  anh: { type: String, default: '' },
})
const baoBi = computed(() => baoBiTheoNhom[props.nhom])
const src = computed(() => props.anh || baoBi.value?.src)
const anhLoi = ref(false)
watch(src, () => { anhLoi.value = false })

const canh = computed(() => props.nhom === 'ca-phe-cau-dat'
  ? [
      { ten: 'Vùng trồng Cầu Đất', nhan: 'Vùng nguyên liệu' },
      { ten: 'Quả cà phê trên cành', nhan: 'Thu hái' },
      { ten: 'Hạt sau sơ chế', nhan: 'Sơ chế' },
      { ten: 'Mẻ rang', nhan: 'Thành phẩm' },
    ]
  : [
      { ten: 'Vùng nguyên liệu trà', nhan: 'Cao nguyên Đà Lạt' },
      { ten: 'Nguyên liệu lúc thu hái', nhan: 'Thu hái' },
      { ten: 'Từ lá đến trà khô', nhan: 'Sơ chế' },
      { ten: 'Trà trước khi đóng gói', nhan: 'Thành phẩm' },
    ])
</script>

<template>
  <section v-if="baoBi" class="chuyen-nguon-goc" aria-labelledby="ten-chuyen">
    <header>
      <h2 id="ten-chuyen">Câu chuyện nguồn gốc</h2>
      <p>{{ baoBi.ten }} · {{ laAnhMinhHoaAi(src) ? 'Đồ họa và ảnh bao bì minh họa AI' : 'Minh họa bằng đồ họa và bao bì đại diện' }}</p>
    </header>
    <ol>
      <li v-for="muc in canh" :key="muc.ten" class="canh">
        <svg class="doi" viewBox="0 0 640 410" preserveAspectRatio="xMidYMax slice" aria-hidden="true">
          <circle cx="443" cy="126" r="73" class="mat-troi" />
          <path d="M0 293C102 236 175 277 246 240C324 199 413 173 519 218C563 237 610 227 640 213V410H0Z" class="doi-xa" />
          <path d="M0 319C105 295 154 326 241 295C352 256 433 235 534 275C579 293 610 293 640 282V410H0Z" class="doi-gan" />
          <path d="M0 371C136 326 265 363 376 322C461 289 561 325 640 309V410H0Z" class="doi-truoc" />
        </svg>
        <svg class="la" viewBox="0 0 220 270" aria-hidden="true">
          <path d="M43 259c47-66 84-140 119-218M74 206c18-35 52-61 90-68M103 151c-14-28-25-48-53-66" fill="none" stroke="currentColor" stroke-width="2" />
          <path d="M125 116c2-55 36-91 78-105-3 48-30 91-78 105ZM101 149C54 139 29 104 26 63c42 10 65 37 75 86ZM102 180c28-34 67-44 110-35-27 36-63 50-110 35ZM69 216c-36-7-55-27-64-62 32 2 58 28 64 62Z" fill="currentColor" />
        </svg>
        <div class="chu-canh">
          <p>{{ muc.nhan }}</p>
          <h3>{{ muc.ten }}</h3>
        </div>
        <img v-if="!anhLoi" :src="src" alt="" class="bao-canh"
          width="340" height="490" loading="lazy" decoding="async" @error="anhLoi = true" />
      </li>
    </ol>
  </section>
</template>

<style scoped>
.chuyen-nguon-goc { margin-block: clamp(2.3rem, 6vw, 5rem); }
header { border-top: 1px solid var(--vien-cua-hang); padding-top: 1.5rem; }
h2 { margin: 0; font-size: clamp(1.55rem, 3.2vw, 2.85rem); letter-spacing: -.04em; }
header p { color: var(--chu-phu-cua-hang); margin: .5rem 0 1.2rem; }
ol { padding: 0; margin: 0; display: grid; gap: clamp(.75rem, 1.8vw, 1.35rem); list-style: none; }
.canh {
  --diem-sang: 78% 25%;
  --le-canh: clamp(1.15rem, 4.3vw, 3.6rem);
  position: relative;
  isolation: isolate;
  display: grid;
  align-items: end;
  grid-template-columns: minmax(0, 1fr) minmax(0, .78fr);
  min-height: clamp(260px, 38vw, 470px);
  gap: 1rem;
  overflow: hidden;
  padding: var(--le-canh);
  border-radius: clamp(.85rem, 2vw, 1.6rem);
  background: radial-gradient(ellipse at var(--diem-sang), var(--mau-xanh-matcha), transparent 58%),
    linear-gradient(132deg, var(--mau-xanh-dam), #102b1e 72%);
  color: var(--mau-kem-sang);
}
.canh:nth-child(2) { --diem-sang: 95% 45%; }
.canh:nth-child(3) { --diem-sang: 58% 20%; }
.canh:nth-child(4) { --diem-sang: 73% 55%; }
.doi { position: absolute; z-index: -2; inset: 0 0 0 auto; width: 76%; height: 100%; }
.mat-troi { fill: var(--mau-vang-da-quy); opacity: .3; }
.doi-xa { fill: var(--mau-xanh-matcha); opacity: .85; }
.doi-gan { fill: var(--mau-xanh-thong); }
.doi-truoc { fill: var(--mau-xanh-dam); }
.la {
  position: absolute;
  z-index: -1;
  inset: auto 0 -5% auto;
  width: min(27%, 250px);
  color: #a9bf91;
  opacity: .35;
}
.canh:nth-child(even) .la { transform: scaleX(-1); right: 27%; }
.chu-canh { z-index: 1; }
.chu-canh p { color: #e6d4a8; font-weight: 600; font-size: .8rem; margin: 0 0 .45rem; }
h3 { max-width: 11ch; margin: 0; font: 500 clamp(1.8rem, 5.2vw, 4.8rem)/.99 Georgia, 'Times New Roman', serif; text-wrap: balance; }
.bao-canh {
  width: 100%;
  height: clamp(112px, 25vw, 310px);
  align-self: center;
  object-fit: contain;
  filter: drop-shadow(0 9px 12px #0b2319b3);
}
@media (max-width: 575px) {
  .canh { grid-template-columns: minmax(0, 1fr) minmax(0, .62fr); gap: .6rem; }
  .doi { width: 100%; }
}
@supports (animation-timeline: view()) and (position: sticky) {
  @media (prefers-reduced-motion: no-preference) and (min-height: 620px) {
    .canh { position: sticky; top: 6rem; }
    .chu-canh {
      animation: noi-canh linear both;
      animation-timeline: view();
      animation-range: entry 0% entry 85%;
    }
    @keyframes noi-canh { from { transform: translateY(10px); } to { transform: none; } }
  }
}
</style>
