<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import TheThanhToanVietQr from '@/components/TheThanhToanVietQr.vue'

const route = useRoute()
const token = computed(() => typeof route.query.token === 'string' ? route.query.token : '')
</script>

<template>
  <main class="tra-cuu-bill py-5">
    <div class="container" style="max-width: 760px;">
      <div class="dau-trang-noi-dung">
        <h1 class="tieu-de-cua-hang">Thanh toán VietQR</h1>
      </div>
      <section class="card card-bo-goc p-4 p-md-5 shadow-sm">
        <TheThanhToanVietQr :token="token" />
      </section>
    </div>
  </main>
</template>
