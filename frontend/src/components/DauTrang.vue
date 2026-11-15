<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Menu, Search, ShoppingBag, X } from 'lucide-vue-next'
import { useGioHangStore } from '../stores/gioHang.js'
const router=useRouter()
const gioHangStore=useGioHangStore()
const moMenu=ref(false)
const tuKhoa=ref('')
function timKiem() {
 router.push({path:'/san-pham',query:tuKhoa.value.trim()?{tim:tuKhoa.value.trim()}: {}})
 moMenu.value=false
}
</script>
<template>
<div class="topbar">Tinh hoa Đà Lạt trong từng món quà <span>✦</span> Giao diện đang phát triển</div>
<header class="site-header"><div class="container header-inner">
 <RouterLink to="/" class="brand" @click="moMenu=false"><span class="brand-mark">✳</span><span><strong>NutriDaLat</strong><small>Đặc sản cao nguyên</small></span></RouterLink>
 <nav class="nav-desktop" aria-label="Điều hướng"><RouterLink to="/">Trang chủ</RouterLink><RouterLink to="/san-pham">Sản phẩm</RouterLink><RouterLink to="/tra-cuu-don-hang">Tra cứu đơn hàng</RouterLink></nav>
 <form class="search-bar" role="search" @submit.prevent="timKiem"><label class="visually-hidden" for="tim-header">Tìm kiếm</label><Search :size="18"/><input id="tim-header" type="search" v-model="tuKhoa" placeholder="Tìm đặc sản Đà Lạt..."/><button type="submit" aria-label="Tìm"><ArrowRight :size="18"/></button></form>
 <RouterLink to="/gio-hang" class="cart-button" aria-label="Giỏ hàng"><ShoppingBag :size="23"/><span v-if="gioHangStore.soLuongGioHang" class="cart-count">{{gioHangStore.soLuongGioHang}}</span></RouterLink>
 <button type="button" class="menu-toggle" :aria-expanded="moMenu" aria-label="Mở menu" @click="moMenu=!moMenu"><X v-if="moMenu" :size="23"/><Menu v-else :size="23"/></button>
</div>
<nav v-if="moMenu" class="mobile-menu" aria-label="Điều hướng mobile"><RouterLink to="/" @click="moMenu=false">Trang chủ</RouterLink><RouterLink to="/san-pham" @click="moMenu=false">Sản phẩm</RouterLink><RouterLink to="/tra-cuu-don-hang" @click="moMenu=false">Tra cứu đơn</RouterLink><form @submit.prevent="timKiem"><input v-model="tuKhoa" type="search" class="form-control" placeholder="Tìm sản phẩm..."/><button type="submit" class="btn btn-brand">Tìm</button></form></nav>
</header>
</template>
