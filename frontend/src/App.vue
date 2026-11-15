<script setup>
import DauTrang from './components/DauTrang.vue'
import ChanTrang from './components/ChanTrang.vue'
</script>
<template>
<a class="skip-link" href="#noi-dung-chinh">Bỏ qua điều hướng</a>
<DauTrang />
<main id="noi-dung-chinh"><RouterView /></main>
<ChanTrang />
</template>
