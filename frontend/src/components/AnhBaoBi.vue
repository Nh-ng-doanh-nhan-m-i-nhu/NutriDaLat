<script setup>
import { ref } from 'vue'

defineProps({
  src: { type: String, required: true },
  ten: { type: String, required: true },
})
defineEmits(['loi'])
const khung = ref(null)
let chamX = null
function nghieng(x, y) {
  if (!khung.value || matchMedia('(prefers-reduced-motion: reduce)').matches) return
  khung.value.style.setProperty('--xoay-y', Math.max(-5, Math.min(5, x)) + 'deg')
  khung.value.style.setProperty('--xoay-x', Math.max(-3, Math.min(3, y)) + 'deg')
}
function datLai() {
  chamX = null
  khung.value?.style.removeProperty('--xoay-y')
  khung.value?.style.removeProperty('--xoay-x')
}
function diChuyen(e) {
  if (e.pointerType !== 'mouse' && chamX === null) return
  const khungAnh = e.currentTarget.getBoundingClientRect()
  const x = e.pointerType === 'mouse' ? ((e.clientX - khungAnh.left) / khungAnh.width - .5) * 10 : (e.clientX - chamX) / 12
  const y = (.5 - (e.clientY - khungAnh.top) / khungAnh.height) * 6
  nghieng(x, y)
}
</script>

<template>
  <figure ref="khung" tabindex="0" class="anh-bao-tuong-tac" :aria-label="ten" aria-describedby="huong-dan-xem-anh"
    @pointerdown="chamX = $event.clientX" @pointermove="diChuyen" @pointerleave="datLai" @pointerup="datLai" @pointercancel="datLai"
    @keydown.left.prevent="nghieng(-5, 0)" @keydown.right.prevent="nghieng(5, 0)" @keydown.esc="datLai" @blur="datLai">
    <img :src="src" :srcset="src.replace('.webp', '-180.webp') + ' 180w, ' + src + ' 330w'" sizes="(max-width: 575px) 160px, 320px" fetchpriority="high" :alt="ten" width="330" height="500" @error="$emit('loi')" />
    <figcaption>Bao bì đại diện cho danh mục</figcaption>
    <span id="huong-dan-xem-anh" class="visually-hidden">Kéo ngang hoặc nhấn phím trái, phải để nghiêng ảnh. Nhấn Escape để đặt lại.</span>
  </figure>
</template>

<style scoped>
.anh-bao-tuong-tac { position: relative; display: grid; place-items: center; aspect-ratio: 1.2; overflow: hidden; margin: 0 0 1rem; border: 1px solid var(--vien-cua-hang); border-radius: 18px; background: radial-gradient(ellipse at 50% 30%, #faf5e5, #e9e7d4); touch-action: pan-y pinch-zoom; }
.anh-bao-tuong-tac img { position: absolute; width: 70%; height: 78%; object-fit: contain; filter: drop-shadow(2px .5rem .4rem #4e412e34); }
figcaption { position: absolute; bottom: .65rem; left: 1rem; font-size: .76rem; color: #465747; }
.anh-bao-tuong-tac:focus-visible { outline: 3px solid var(--nhan-cua-hang); outline-offset: 3px; }
@media (prefers-reduced-motion: no-preference) {
  .anh-bao-tuong-tac img { transform: perspective(680px) rotateY(var(--xoay-y, 0deg)) rotateX(var(--xoay-x, 0deg)); transition: transform .12s ease-out; }
}
@media (max-width: 575px) { .anh-bao-tuong-tac { max-height: 285px; } }
</style>
