<script setup>
import { computed, nextTick, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { ArrowRight } from 'lucide-vue-next'
import { anhKeTheoNhom } from '@/utils/baoBi'

const props = defineProps({ danhMuc: { type: Array, required: true } })
const slugDangChon = ref('')
const nutDanhMuc = ref(null)
const anhLoi = ref(new Set())
const cacMucTrungBay = computed(() => props.danhMuc.filter(
  muc => anhKeTheoNhom[muc.slug]?.srcTachNen && !anhLoi.value.has(muc.slug),
))
const viTriDangChon = computed(() => Math.max(0,
  cacMucTrungBay.value.findIndex(muc => muc.slug === slugDangChon.value),
))
const mucDangChon = computed(() => cacMucTrungBay.value[viTriDangChon.value])

function viTri(chiSo) {
  const doLech = chiSo - viTriDangChon.value
  return { '--vi-tri': doLech, '--khoang-cach': Math.abs(doLech), zIndex: doLech === 0 ? 2 : 1 }
}

async function chonBangPhim(suKien, viTriNut) {
  const cuoi = cacMucTrungBay.value.length - 1
  const dich = {
    ArrowLeft: viTriNut > 0 ? viTriNut - 1 : cuoi,
    ArrowRight: viTriNut < cuoi ? viTriNut + 1 : 0,
    Home: 0,
    End: cuoi,
  }[suKien.key]
  if (dich === undefined) return
  suKien.preventDefault()
  slugDangChon.value = cacMucTrungBay.value[dich].slug
  await nextTick()
  nutDanhMuc.value?.querySelectorAll('button')[dich]?.focus()
}
</script>

<template>
  <div v-if="mucDangChon" class="ke-dac-san" aria-label="Khám phá theo danh mục">
    <div class="san-ke" aria-hidden="true">
      <span class="quang-sang"></span>
      <span class="mat-ke"></span>
      <div v-for="(muc, index) in cacMucTrungBay" :key="muc.slug" class="goi-dac-san"
        :data-nhom="muc.slug" :style="viTri(index)">
        <img v-if="Math.abs(index - viTriDangChon) <= 1" :src="anhKeTheoNhom[muc.slug].srcTachNen"
          alt="" width="1600" height="1600" decoding="async" @error="anhLoi.add(muc.slug)" />
      </div>
    </div>
    <div class="thong-tin-ke">
      <h2 aria-live="polite">{{ mucDangChon.ten }}</h2>
      <RouterLink :to="{ name: 'san-pham', query: { danhMuc: mucDangChon.slug } }" class="lien-ket-ke">
        Xem danh mục <ArrowRight :size="16" aria-hidden="true" />
      </RouterLink>
    </div>
    <div v-if="cacMucTrungBay.length > 1" ref="nutDanhMuc" class="chon-ke" role="group" aria-label="Chọn nhóm đặc sản">
      <button v-for="(muc, index) in cacMucTrungBay" :key="muc.slug" type="button"
        :aria-pressed="muc.slug === mucDangChon.slug"
        @click="slugDangChon = muc.slug" @keydown="chonBangPhim($event, index)">
        <img :src="anhKeTheoNhom[muc.slug].srcNho" alt="" width="28" height="28" />
        <span>{{ muc.ten }}</span>
      </button>
    </div>
    <p class="ghi-chu-anh">Ảnh minh họa AI</p>
  </div>
</template>

<style scoped>
.ke-dac-san {
  border: 1px solid var(--vien-cua-hang);
  border-radius: 1.5rem;
  background: var(--nen-the);
  box-shadow: var(--do-bong-the);
  min-width: 0;
}
.san-ke {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  height: clamp(222px, 25vw, 328px);
  border-radius: 1.45rem 1.45rem 0 0;
  background: linear-gradient(130deg, #dae5d7, #f6efda 62%, #ecd9bb);
  --buoc-ke: clamp(65px, 10vw, 120px);
  --rong-goi: clamp(110px, 15vw, 190px);
}
.quang-sang {
  position: absolute;
  inset: 9% 18% 12%;
  border: 1px solid #a9815255;
  border-radius: 50% 50% 8% 8% / 87% 87% 8% 8%;
  background: radial-gradient(ellipse at 50% 69%, #fff9e8 8%, transparent 70%);
}
.mat-ke {
  position: absolute;
  inset: auto 0 0;
  height: 25%;
  border-top: 1px solid #b2966650;
  background: linear-gradient(#dfc59d62, #f6e7cb);
}
.goi-dac-san {
  position: absolute;
  left: 50%;
  bottom: 13%;
  width: var(--rong-goi);
  height: 76%;
  transform-origin: 50% 100%;
  transform: translate(calc(-50% + var(--vi-tri) * var(--buoc-ke)), calc(var(--khoang-cach) * -7px))
    scale(calc(1.16 - var(--khoang-cach) * .22));
}
.goi-dac-san img { width: 100%; height: 100%; object-fit: contain; object-position: bottom; filter: drop-shadow(3px 9px 7px #49371859); }
.thong-tin-ke { display: flex; align-items: center; justify-content: space-between; gap: .55rem; padding: .72rem .95rem; }
.thong-tin-ke h2 { margin: 0; color: var(--chu-cua-hang); font: 540 clamp(1.23rem, 3vw, 2.45rem)/1.08 var(--font-chinh); letter-spacing: -.035em; }
.lien-ket-ke { display: inline-flex; flex: none; align-items: center; gap: .35rem; color: var(--chu-cua-hang); font-size: .77rem; text-underline-offset: 3px; min-height: 44px; }
.chon-ke { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: .4rem; padding: 0 .95rem .65rem; }
.chon-ke button {
  display: flex;
  flex-direction: column;
  min-height: 48px;
  align-items: center;
  justify-content: center;
  gap: .25rem;
  padding: .32rem .22rem;
  text-align: center;
  border: 1px solid var(--vien-cua-hang);
  border-radius: .55rem;
  color: var(--chu-cua-hang);
  background: var(--nen-the);
  font: 550 .75rem/1.1 var(--font-chinh);
}
.chon-ke button img { object-fit: cover; border-radius: .2rem; }
.ghi-chu-anh { margin: 0; padding: 0 .95rem .65rem; color: var(--chu-phu-cua-hang); font-size: .73rem; }
.chon-ke button:hover { border-color: var(--nhan-cua-hang); }
.chon-ke button[aria-pressed='true'] { background: var(--nen-phu); border-color: var(--nhan-cua-hang); }
.chon-ke button:focus-visible, .lien-ket-ke:focus-visible { outline: 2px solid var(--nhan-cua-hang); outline-offset: 2px; }
@media (prefers-reduced-motion: no-preference) {
  .goi-dac-san { transition: transform .48s cubic-bezier(.22,.7,.28,1); }
}
@media (max-width: 767px) {
  .san-ke { --buoc-ke: clamp(59px, 19vw, 95px); --rong-goi: clamp(104px, 30vw, 145px); height: clamp(192px, 55vw, 260px); }
}
@media (max-width: 575px) {
  .chon-ke { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
</style>
