<script setup>
import { computed, provide, ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import DauTrang from '@/components/DauTrang.vue'
import ChanTrang from '@/components/ChanTrang.vue'
import HoTroChatWidget from '@/components/HoTroChatWidget.vue'

const route = useRoute()
const hienAnhDemo = import.meta.env.DEV && import.meta.env.MODE === 'development'
const dauTrang = ref(null)
provide('moBangDangNhap', nutMo => dauTrang.value?.moBangDangNhap(nutMo))
const tienDoCuon = ref(0)
let quanSatCuon = null

// Trang đăng nhập và các trang quản trị nội bộ không hiển thị header/footer của khách hàng
const anDauChanTrang = computed(() => {
  return Boolean(route.meta.noiBo || route.meta.chiCanDangNhap)
})

watch(anDauChanTrang, laNoiBo => {
  if (!laNoiBo) {
    document.documentElement.dataset.theme = 'light'
    document.body.classList.remove('che-do-toi')
  }
}, { immediate: true, flush: 'sync' })

function capNhatTienDoCuon() {
  if (typeof window === 'undefined') return
  const scrollTop = window.scrollY || document.documentElement.scrollTop || 0
  const docHeight = (document.documentElement.scrollHeight || document.body.scrollHeight) - window.innerHeight
  tienDoCuon.value = docHeight > 0 ? Math.min(100, Math.max(0, (scrollTop / docHeight) * 100)) : 0
}

function kichHoatQuanSatReveal() {
  if (typeof window === 'undefined' || typeof IntersectionObserver === 'undefined') return
  if (quanSatCuon) quanSatCuon.disconnect()

  quanSatCuon = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('in')
        }
      })
    },
    { threshold: 0.1, rootMargin: '0px 0px -40px 0px' }
  )

  const elements = document.querySelectorAll('.reveal, .reveal-left, .reveal-right, .reveal-zoom')
  elements.forEach((el) => quanSatCuon.observe(el))
}

watch(
  () => route.path,
  () => {
    nextTick(() => {
      capNhatTienDoCuon()
      setTimeout(kichHoatQuanSatReveal, 200)
    })
  }
)

onMounted(() => {
  capNhatTienDoCuon()
  window.addEventListener('scroll', capNhatTienDoCuon, { passive: true })
  nextTick(() => {
    setTimeout(kichHoatQuanSatReveal, 100)
  })
})

onUnmounted(() => {
  if (typeof window !== 'undefined') {
    window.removeEventListener('scroll', capNhatTienDoCuon)
  }
  if (quanSatCuon) quanSatCuon.disconnect()
})
</script>

<template>
  <div class="d-flex flex-column min-vh-100 position-relative" :class="{ 'cua-hang': !anDauChanTrang }">
    <!-- Thanh tiến trình cuộn trang siêu mượt đỉnh màn hình (Fitfood motion style) -->
    <div
      v-if="!anDauChanTrang"
      class="thanh-tien-do-trang"
      :style="{ width: `${tienDoCuon}%` }"
    ></div>

    <DauTrang v-if="!anDauChanTrang" ref="dauTrang" />
    <div v-if="!anDauChanTrang && hienAnhDemo" class="container text-muted small pt-2">
      Hình bao bì minh họa cho bản đồ án.
    </div>
    <div class="flex-grow-1" :role="route.path === '/nv' ? 'main' : undefined">
      <RouterView />
    </div>
    <ChanTrang v-if="!anDauChanTrang" />
    <HoTroChatWidget v-if="!anDauChanTrang" />
  </div>
</template>
