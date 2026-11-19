<script setup>
import { RouterView } from 'vue-router'
import DauTrang from '@/components/DauTrang.vue'
import ChanTrang from '@/components/ChanTrang.vue'
import HoTroChatWidget from '@/components/HoTroChatWidget.vue'
</script>

<template>
  <div class="d-flex flex-column min-vh-100">
    <DauTrang />
    <main class="flex-grow-1">
      <RouterView />
    </main>
    <ChanTrang />
    <HoTroChatWidget />
  </div>
</template>
