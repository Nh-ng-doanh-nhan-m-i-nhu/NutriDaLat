<script setup>
import {ArrowLeft} from 'lucide-vue-next'
</script>
<template><div class="container section-space empty-state"><span class="not-found">404</span><h1>Trang không tồn tại</h1><p>Đường dẫn có thể đã thay đổi.</p><RouterLink class="btn btn-brand" to="/"><ArrowLeft :size="17"/> Về trang chủ</RouterLink></div></template>
