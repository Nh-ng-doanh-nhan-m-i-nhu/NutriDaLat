<script setup>
import {computed,ref,watch} from 'vue'
import {useRoute} from 'vue-router'
import {ArrowLeft,CheckCircle2,Minus,Plus,ShoppingBag,Truck} from 'lucide-vue-next'
import {laySanPhamTheoSlug,layDanhMucTheoMa} from '../data/duLieuMau.js'
import {dinhDangTien} from '../utils/dinhDang.js'
import {useGioHangStore} from '../stores/gioHang.js'
import MinhHoaSanPham from '../components/MinhHoaSanPham.vue'
const route=useRoute(),gioHangStore=useGioHangStore()
const sanPham=computed(()=>laySanPhamTheoSlug(route.params.slug))
const bienTheId=ref(sanPham.value?.bienThe[0]?.id||0),soLuong=ref(1),daThem=ref(false)
watch(sanPham,sp=>{bienTheId.value=sp?.bienThe[0]?.id||0;soLuong.value=1;daThem.value=false})
const bienTheDangChon=computed(()=>sanPham.value?.bienThe.find(item=>item.id===bienTheId.value))
const danhMuc=computed(()=>layDanhMucTheoMa(sanPham.value?.danhMuc))
function themGio(){if(gioHangStore.themVaoGio(bienTheId.value,soLuong.value))daThem.value=true}
</script>
<template><div v-if="sanPham" class="container section-space"><nav class="breadcrumbs"><RouterLink to="/">Trang chủ</RouterLink> / <RouterLink to="/san-pham">Sản phẩm</RouterLink> / {{sanPham.ten}}</nav><div class="detail-grid"><MinhHoaSanPham :san-pham="sanPham" lon/><div class="detail-info"><span class="eyebrow">{{danhMuc?.ten}}</span><h1>{{sanPham.ten}}</h1><p>{{sanPham.moTa}} — Hương vị cao nguyên trong từng trải nghiệm.</p><div class="detail-price">{{bienTheDangChon?dinhDangTien(bienTheDangChon.gia):'—'}}</div><p class="demo-note">Giá minh họa, Backend chưa xác nhận tồn kho.</p><hr/><fieldset class="variants"><legend>Quy cách đóng gói</legend><div class="variant-options"><label v-for="bt in sanPham.bienThe" :key="bt.id" :class="{active:bienTheId===bt.id}"><input v-model="bienTheId" type="radio" name="bien-the" :value="bt.id"/><strong>{{bt.ten}}</strong><small>{{dinhDangTien(bt.gia)}}</small></label></div></fieldset><div class="detail-actions"><div class="quantity"><button type="button" :disabled="soLuong<=1" aria-label="Giảm số lượng" @click="soLuong--"><Minus :size="17"/></button><output>{{soLuong}}</output><button type="button" :disabled="soLuong>=20" aria-label="Tăng số lượng" @click="soLuong++"><Plus :size="17"/></button></div><button type="button" class="btn btn-brand" @click="themGio"><ShoppingBag :size="18"/> Thêm vào giỏ</button></div><p v-if="daThem" class="added-msg" role="status"><CheckCircle2 :size="17"/> Đã thêm vào giỏ mẫu. <RouterLink to="/gio-hang">Xem giỏ</RouterLink></p><div class="detail-footnote"><Truck :size="18"/> Phí vận chuyển chỉ được xác định khi Backend hỗ trợ báo giá.</div></div></div><section class="detail-description"><h2>Về sản phẩm</h2><p>Đây là mô tả minh họa trong giai đoạn xây dựng giao diện. Thành phần, nguồn gốc, điều kiện bảo quản và tồn kho sẽ được lấy từ API sau khi kiểm duyệt.</p></section></div>
<div v-else class="container empty-state section-space"><h1>Không tìm thấy sản phẩm</h1><RouterLink class="btn btn-brand" to="/san-pham"><ArrowLeft :size="18"/> Xem sản phẩm</RouterLink></div></template>
