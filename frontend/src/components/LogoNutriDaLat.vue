<script setup>
defineProps({
  rutGon: Boolean,
  anMoTa: Boolean,
})
</script>

<template>
  <span class="logo-nutridalat" :class="{ 'logo-rut-gon': rutGon }">
    <img
      src="/images/logo-nutridalat-goc.jpg"
      :alt="anMoTa ? '' : rutGon ? 'NutriDaLat' : 'NutriDaLat — Tinh hoa Đà Lạt trong từng món quà'"
      width="1448"
      height="1086"
    />
  </span>
</template>

<style scoped>
.logo-nutridalat {
  display: inline-block;
  position: relative;
  vertical-align: middle;
  flex-shrink: 0;
  width: var(--rong-logo, 180px);
  max-width: 100%;
  aspect-ratio: 1.6;
  overflow: hidden;
  border-radius: var(--bo-logo, 6px);
  background: #faf7ed;
}

.logo-nutridalat img {
  position: absolute;
  top: -22%;
  left: -12%;
  width: 124%;
  max-width: none;
  height: auto;
}

.logo-rut-gon {
  width: var(--rong-logo, 48px);
  aspect-ratio: 1.76;
}

.logo-rut-gon img {
  top: -43%;
  left: -51%;
  width: 193%;
}
</style>
