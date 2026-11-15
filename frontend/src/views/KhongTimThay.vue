<script setup>
import { ArrowLeft, Compass } from 'lucide-vue-next'
</script>

<template>
  <div class="container section-space empty-state" style="min-height: 520px;">
    <!-- Minh họa vector đồi thông sương mờ 404 -->
    <div style="margin-bottom: 24px;">
      <svg width="120" height="90" viewBox="0 0 120 90" fill="none">
        <!-- Đồi thông mờ sương -->
        <path d="M10 75 Q 35 45 60 75 T 110 75" fill="#E8F0E6" />
        <path d="M25 75 Q 60 30 95 75" fill="#D2E3CD" />
        <path d="M60 20 L50 40 H55 L46 58 H54 L44 75 H76 L66 58 H74 L65 40 H70 Z" fill="#244F38" />
      </svg>
    </div>

    <span class="not-found">404</span>
    
    <h2>Lạc bước giữa màn sương cao nguyên</h2>
    
    <p>
      Trang bạn đang tìm kiếm dường như không tồn tại hoặc đã được dời đến một triền đồi khác.
    </p>

    <div class="d-flex gap-3">
      <RouterLink class="btn btn-brand" to="/">
        <ArrowLeft :size="17" /> Về trang chủ NutriDaLat
      </RouterLink>
      <RouterLink class="btn btn-cream" to="/san-pham">
        <Compass :size="17" /> Xem bộ sưu tập đặc sản
      </RouterLink>
    </div>
  </div>
</template>
