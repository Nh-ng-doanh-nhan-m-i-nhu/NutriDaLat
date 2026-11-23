<script setup>
import { computed } from 'vue'

const props = defineProps({
  bienThe: {
    type: String,
    default: 'day-du',
    validator: giaTri => ['dau-trang', 'chan-trang', 'day-du', 'bieu-tuong', 'chao', 'in'].includes(giaTri),
  },
  daoMau: Boolean,
  anMoTa: Boolean,
})

const thuMucLogo = '/thuong-hieu/'
const tenBoLogo = thuMucLogo + 'nutridalat-'
const hauToMau = computed(() => props.daoMau ? 'reverse' : 'color')
const moTa = computed(() => {
  if (props.anMoTa) return ''
  return props.bienThe === 'day-du'
    ? 'NutriDaLat – Quà tặng & Đặc sản Đà Lạt. Cao nguyên trong từng món quà.'
    : 'NutriDaLat'
})
</script>

<template>
  <picture v-if="bienThe === 'dau-trang'" class="dinh-dang-logo logo-dau-trang">
    <source media="(min-width: 1400px)" :srcset="tenBoLogo + 'horizontal-' + hauToMau + '.svg'" width="580" height="161" />
    <img :src="tenBoLogo + 'compact-' + hauToMau + '.svg'" :alt="moTa" width="420" height="100" />
  </picture>
  <span v-else-if="bienThe === 'day-du'" class="dinh-dang-logo logo-day-du">
    <img :src="tenBoLogo + 'stacked-color.svg'" :alt="moTa" width="480" height="312" class="logo-nen-sang" />
    <img :src="tenBoLogo + 'stacked-reverse.svg'" :alt="moTa" width="480" height="312" class="logo-nen-toi" />
  </span>
  <img v-else-if="bienThe === 'chan-trang'" class="dinh-dang-logo logo-chan"
    :src="tenBoLogo + 'compact-reverse.svg'" :alt="moTa" width="420" height="100" />
  <img v-else-if="bienThe === 'chao'" class="dinh-dang-logo logo-chao"
    :src="tenBoLogo + 'symbol-reverse.svg'" :alt="moTa" width="244" height="147" />
  <img v-else-if="bienThe === 'in'" class="dinh-dang-logo logo-ban-in"
    :src="tenBoLogo + 'compact-black.svg'" :alt="moTa" width="420" height="100" />
  <img v-else class="dinh-dang-logo logo-bieu-tuong"
    :src="thuMucLogo + 'favicon.svg'" :alt="moTa" width="128" height="128" />
</template>

<style scoped>
.dinh-dang-logo { display: block; max-width: 100%; height: auto; flex-shrink: 0; }
.dinh-dang-logo img { display: block; width: 100%; height: auto; }
.logo-dau-trang { width: 150px; }
.logo-chan { width: 186px; }
.logo-day-du { width: 360px; }
.logo-bieu-tuong { width: var(--rong-logo, 44px); }
.logo-chao { width: 88px; }
.logo-ban-in { width: 160px; }
.logo-day-du .logo-nen-toi,
:global([data-theme="dark"] .logo-day-du .logo-nen-sang) { display: none; }
:global([data-theme="dark"] .logo-day-du .logo-nen-toi) { display: block; }

@media (min-width: 1400px) {
  .logo-dau-trang { width: 280px; }
}
</style>
