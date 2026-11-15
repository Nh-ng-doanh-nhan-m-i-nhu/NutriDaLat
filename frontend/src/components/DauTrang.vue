<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Menu, Search, ShoppingBag, X, Sparkles } from 'lucide-vue-next'
import { useGioHangStore } from '../stores/gioHang.js'

const router = useRouter()
const gioHangStore = useGioHangStore()
const moMenu = ref(false)
const tuKhoa = ref('')

function timKiem() {
  router.push({
    path: '/san-pham',
    query: tuKhoa.value.trim() ? { tim: tuKhoa.value.trim() } : {}
  })
  moMenu.value = false
}
</script>

<template>
  <!-- Topbar thông báo bản sắc cao nguyên -->
  <div class="topbar">
    <Sparkles :size="13" class="d-inline" style="margin-right: 4px;" />
    Tinh hoa nông sản Đà Lạt từ độ cao 1.500m
    <span>✦</span>
    Giao diện đang phát triển
    <span class="topbar-highlight">Preview</span>
  </div>

  <header class="site-header">
    <div class="container header-inner">
      <!-- Logo biểu tượng hoa Atisô / Ngọn thông cao nguyên -->
      <RouterLink to="/" class="brand" @click="moMenu = false">
        <span class="brand-mark" aria-hidden="true">
          <svg class="brand-mark-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <!-- Đồi thông & búp trà / atisô -->
            <path d="M12 2L4 12h5l-3 6h6v4h2v-4h6l-3-6h5L12 2z" fill="#244F38" fill-opacity="0.15" />
            <circle cx="12" cy="7" r="1.5" fill="#A97A48" stroke="none" />
          </svg>
        </span>
        <span class="brand-text">
          <strong>NutriDaLat</strong>
          <small>Đặc sản cao nguyên 1.500m</small>
        </span>
      </RouterLink>

      <!-- Menu Điều hướng Desktop -->
      <nav class="nav-desktop" aria-label="Điều hướng chính">
        <RouterLink to="/" class="nav-link">Trang chủ</RouterLink>
        <RouterLink to="/san-pham" class="nav-link">Bộ sưu tập đặc sản</RouterLink>
        <RouterLink to="/tra-cuu-don-hang" class="nav-link">Tra cứu đơn hàng</RouterLink>
      </nav>

      <!-- Khung tìm kiếm sản phẩm -->
      <form class="search-bar" role="search" @submit.prevent="timKiem">
        <label class="visually-hidden" for="tim-header">Tìm kiếm đặc sản Đà Lạt</label>
        <Search :size="17" aria-hidden="true" />
        <input
          id="tim-header"
          type="search"
          v-model="tuKhoa"
          placeholder="Tìm trà, cà phê, matcha, sấy..."
          autocomplete="off"
        />
        <button type="submit" aria-label="Thực hiện tìm kiếm">
          <ArrowRight :size="16" />
        </button>
      </form>

      <!-- Nút Giỏ hàng -->
      <RouterLink to="/gio-hang" class="cart-button" aria-label="Giỏ hàng">
        <ShoppingBag :size="22" />
        <span v-if="gioHangStore.soLuongGioHang" class="cart-count">
          {{ gioHangStore.soLuongGioHang }}
        </span>
      </RouterLink>

      <!-- Nút đóng mở menu Mobile -->
      <button
        type="button"
        class="menu-toggle"
        :aria-expanded="moMenu"
        aria-label="Mở menu di động"
        @click="moMenu = !moMenu"
      >
        <X v-if="moMenu" :size="22" />
        <Menu v-else :size="22" />
      </button>
    </div>

    <!-- Menu Mobile Offcanvas -->
    <nav v-if="moMenu" class="mobile-menu" aria-label="Điều hướng mobile">
      <RouterLink to="/" @click="moMenu = false">Trang chủ</RouterLink>
      <RouterLink to="/san-pham" @click="moMenu = false">Bộ sưu tập đặc sản</RouterLink>
      <RouterLink to="/tra-cuu-don-hang" @click="moMenu = false">Tra cứu đơn hàng</RouterLink>
      <form @submit.prevent="timKiem">
        <input
          v-model="tuKhoa"
          type="search"
          class="form-control"
          placeholder="Tìm sản phẩm..."
        />
        <button type="submit" class="btn btn-brand">Tìm</button>
      </form>
    </nav>
  </header>
</template>
