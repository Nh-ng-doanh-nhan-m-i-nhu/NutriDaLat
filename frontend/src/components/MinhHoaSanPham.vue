<script setup>
import { computed } from 'vue'
import { layDanhMucTheoMa } from '../data/duLieuMau.js'
const props=defineProps({sanPham:{type:Object,required:true},lon:{type:Boolean,default:false}})
const danhMuc=computed(()=>layDanhMucTheoMa(props.sanPham.danhMuc))
</script>
<template><div class="product-art" :class="['art-'+(danhMuc?.mau||'tra'),{'art-large':lon}]" role="img" :aria-label="'Minh họa '+sanPham.ten"><span class="art-circle"></span><span class="art-emoji">{{sanPham.bieuTuong}}</span><span class="art-label">NUTRI·DALAT</span></div></template>
