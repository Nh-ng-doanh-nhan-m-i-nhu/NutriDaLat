<script setup>
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import DauTrang from '@/components/DauTrang.vue'
import ChanTrang from '@/components/ChanTrang.vue'
import HoTroChatWidget from '@/components/HoTroChatWidget.vue'
import ChuyenCanhDangNhap from '@/components/ChuyenCanhDangNhap.vue'

const route = useRoute()

// Trang đăng nhập và các trang quản trị nội bộ không hiển thị header/footer của khách hàng
const anDauChanTrang = computed(() => {
  const p = route.path || ''
  return p === '/login' || p.startsWith('/admin') || p.startsWith('/nv') || p.startsWith('/quan-tri')
})
</script>

<template>
  <div class="d-flex flex-column min-vh-100 position-relative">
    <!-- Hiệu ứng chuyển cảnh điện ảnh toàn màn hình sau khi đăng nhập thành công -->
    <ChuyenCanhDangNhap />

    <DauTrang v-if="!anDauChanTrang" />
    <main class="flex-grow-1">
      <RouterView />
    </main>
    <ChanTrang v-if="!anDauChanTrang" />
    <HoTroChatWidget v-if="!anDauChanTrang" />
  </div>
</template>
