<script setup>
import { ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowRight, Menu, Search, ShoppingBag, X, ArrowUpRight } from 'lucide-vue-next'
import { useGioHangStore } from '../stores/gioHang.js'

const router = useRouter()
const route = useRoute()
const gioHangStore = useGioHangStore()
const moMenu = ref(false)
const tuKhoa = ref('')

watch(() => route.fullPath, () => { moMenu.value = false })
function timKiem() {
  const tim = tuKhoa.value.trim()
  router.push({ path: '/san-pham', query: tim ? { tim } : {} })
  moMenu.value = false
}
</script>
<template>
  <div class="nd-announcement">
    <div class="container nd-announcement-inner">
      <span>✳ &nbsp; Tinh hoa Đà Lạt trong từng món quà</span>
      <span class="nd-announcement-right">BẢN XEM TRƯỚC · CHƯA NHẬN ĐƠN THẬT</span>
    </div>
  </div>
  <header class="site-header nd-header">
    <div class="container header-inner">
      <RouterLink to="/" class="brand nd-brand" aria-label="NutriDaLat - Trang chủ">
        <span class="nd-brand-symbol" aria-hidden="true">
          <svg viewBox="0 0 46 46" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="23" cy="23" r="21" stroke="currentColor" stroke-width="1"/>
            <path d="M23 9v29M23 12L11 25h7l-6 7h22l-6-7h7L23 12Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
            <path d="M18 35h10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
        </span>
        <span><strong>NutriDaLat</strong><small>HIGHLAND SPECIALTIES</small></span>
      </RouterLink>
      <nav class="nav-desktop" aria-label="Điều hướng chính">
        <RouterLink to="/">Trang chủ</RouterLink>
        <RouterLink to="/san-pham">Bộ sưu tập</RouterLink>
        <RouterLink to="/tra-cuu-don-hang">Tra cứu đơn</RouterLink>
      </nav>
      <form class="search-bar nd-search" role="search" @submit.prevent="timKiem">
        <label class="visually-hidden" for="tim-header">Tìm kiếm đặc sản</label>
        <Search :size="17" :stroke-width="1.7"/>
        <input id="tim-header" type="search" v-model="tuKhoa" placeholder="Tìm hương vị yêu thích..." />
        <button type="submit" aria-label="Tìm kiếm"><ArrowRight :size="17" /></button>
      </form>
      <RouterLink to="/gio-hang" class="cart-button nd-cart" aria-label="Mở giỏ hàng">
        <ShoppingBag :size="23" :stroke-width="1.65" />
        <span v-if="gioHangStore.soLuongGioHang" class="cart-count">{{ gioHangStore.soLuongGioHang }}</span>
      </RouterLink>
      <button type="button" class="menu-toggle nd-mobile-toggle" :aria-expanded="moMenu" aria-controls="nd-menu-mobile" :aria-label="moMenu ? 'Đóng menu' : 'Mở menu'" @click="moMenu=!moMenu">
        <X v-if="moMenu" :size="23" />
        <Menu v-else :size="23" />
      </button>
    </div>
    <nav id="nd-menu-mobile" v-if="moMenu" class="mobile-menu nd-mobile-menu" aria-label="Điều hướng di động">
      <RouterLink to="/" @click="moMenu=false">Trang chủ <ArrowUpRight :size="17" /></RouterLink>
      <RouterLink to="/san-pham" @click="moMenu=false">Bộ sưu tập <ArrowUpRight :size="17" /></RouterLink>
      <RouterLink to="/tra-cuu-don-hang" @click="moMenu=false">Tra cứu đơn <ArrowUpRight :size="17" /></RouterLink>
      <form @submit.prevent="timKiem">
        <label for="tim-mobile" class="visually-hidden">Tìm sản phẩm</label>
        <input id="tim-mobile" v-model="tuKhoa" type="search" class="form-control" placeholder="Tìm đặc sản Đà Lạt..." />
        <button type="submit" class="btn btn-brand">Tìm</button>
      </form>
    </nav>
  </header>
</template>
