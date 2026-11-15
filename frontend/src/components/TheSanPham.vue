<script setup>
import { ArrowUpRight, ShoppingBag } from 'lucide-vue-next'
import { dinhDangTien } from '../utils/dinhDang.js'
import { layDanhMucTheoMa } from '../data/duLieuMau.js'
import { useGioHangStore } from '../stores/gioHang.js'
import MinhHoaSanPham from './MinhHoaSanPham.vue'
const props=defineProps({sanPham:{type:Object,required:true}})
const danhMuc=layDanhMucTheoMa(props.sanPham.danhMuc)
const gioHangStore=useGioHangStore()
</script>
<template><article class="product-card">
 <RouterLink :to="'/san-pham/'+sanPham.slug" class="card-media" :aria-label="'Xem '+sanPham.ten"><MinhHoaSanPham :san-pham="sanPham"/><span v-if="sanPham.noiBat" class="featured-tag">Gợi ý</span></RouterLink>
 <div class="card-body"><span class="eyebrow">{{danhMuc?.ten}}</span><RouterLink :to="'/san-pham/'+sanPham.slug" class="card-title">{{sanPham.ten}} <ArrowUpRight :size="15"/></RouterLink><p>{{sanPham.moTa}}</p>
 <div class="card-bottom"><strong>{{dinhDangTien(sanPham.bienThe[0].gia)}}</strong><button type="button" :aria-label="'Thêm '+sanPham.ten+' vào giỏ hàng mẫu'" @click="gioHangStore.themVaoGio(sanPham.bienThe[0].id)"><ShoppingBag :size="19"/></button></div></div>
 </article></template>
