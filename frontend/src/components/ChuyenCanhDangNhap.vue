<script setup>
import { ref, watch, onMounted, nextTick } from 'vue'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'

const chuyenCanhStore = useChuyenCanhStore()
const elPlane = ref(null)

const covered = 'polygon(0% 0%, 100% 0%, 100% 100%, 0% 100%)'
const offLeft = 'polygon(-50% 0%, -8% 0%, -50% 100%, -50% 100%)'

function chayQuetMo() {
  nextTick(() => {
    if (!elPlane.value) return
    elPlane.value.animate([
      { clipPath: covered, offset: 0 },
      { clipPath: 'polygon(0% 0%, 100% 0%, 100% 75%, 0% 100%)', offset: 0.18 },
      { clipPath: 'polygon(0% 0%, 74% 0%, 26% 100%, 0% 100%)', offset: 0.55 },
      { clipPath: offLeft, offset: 1 }
    ], {
      duration: 1050,
      easing: 'linear',
      fill: 'forwards'
    })
  })
}

watch(() => chuyenCanhStore.dangChuyenCanh, (dangChay) => {
  if (dangChay) {
    chayQuetMo()
  }
})

onMounted(() => {
  if (chuyenCanhStore.dangChuyenCanh) {
    chayQuetMo()
  }
})
</script>

<template>
  <div
    v-if="chuyenCanhStore.dangChuyenCanh"
    class="khung-chuyen-canh-toan-man"
    aria-hidden="true"
  >
    <!-- Mảng nền gradient rút từ covered sang offLeft, mở ra trang đích -->
    <div ref="elPlane" class="nd-plane-chuyen-canh"></div>
  </div>
</template>

<style scoped>
.khung-chuyen-canh-toan-man {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
  z-index: 999999;
  pointer-events: none;
  overflow: hidden;
  border: 1px solid #e8ac40;
  box-shadow: inset 0 0 36px rgba(193, 139, 37, 0.08);
}

.nd-plane-chuyen-canh {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(119deg, #103c2b 10%, #426139 52%, #8d7b35 100%);
  clip-path: polygon(0% 0%, 100% 0%, 100% 100%, 0% 100%);
  will-change: clip-path;
}

.nd-plane-chuyen-canh::after {
  content: "";
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 95% 0, rgba(209, 173, 64, 0.2), transparent 65%);
}
</style>
