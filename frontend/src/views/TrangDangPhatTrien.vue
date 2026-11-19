<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

const route = useRoute()
const tenPhanHe = computed(() => route.meta?.tenPhanHe || 'Phân hệ đang xây dựng')
const giaiDoan = computed(() => route.meta?.giaiDoan || 'Theo lộ trình dự án')
</script>

<template>
  <section class="container py-5">
    <div class="the-noi-dung p-4 p-md-5 mx-auto" style="max-width: 720px">
      <span class="nhan-nhom">Khung xây dựng mới</span>
      <h1 class="h3 fw-bold mt-2 mb-3" style="color: var(--mau-xanh-dam)">
        {{ tenPhanHe }}
      </h1>
      <p class="chu-phu mb-4">
        Tuyến giao diện này đã được khai báo theo đúng quy ước URL kebab-case và sẽ được
        nối trực tiếp tới REST API Backend thật ở <strong>{{ giaiDoan }}</strong>, không sử dụng dữ liệu giả mạo API.
      </p>
      <RouterLink to="/" class="btn nut-chinh">Quay về trang chủ</RouterLink>
    </div>
  </section>
</template>
