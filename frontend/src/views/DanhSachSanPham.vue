<script setup>
import {computed,ref,watch} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {Search,SlidersHorizontal,X} from 'lucide-vue-next'
import {danhSachDanhMuc,danhSachSanPham} from '../data/duLieuMau.js'
import {boDauTiengViet} from '../utils/dinhDang.js'
import TheSanPham from '../components/TheSanPham.vue'
const route=useRoute(),router=useRouter()
const tuKhoa=ref(typeof route.query.tim==='string'?route.query.tim:'')
const danhMucDangChon=ref(typeof route.query.danhMuc==='string'?route.query.danhMuc:'')
const sapXep=ref('mac-dinh'),trang=ref(1),moiTrang=8
watch(()=>route.query,q=>{tuKhoa.value=typeof q.tim==='string'?q.tim:'';danhMucDangChon.value=typeof q.danhMuc==='string'?q.danhMuc:'';trang.value=1})
const danhSachLoc=computed(()=>{
 const tu=boDauTiengViet(tuKhoa.value)
 const kq=danhSachSanPham.filter(sp=>(!danhMucDangChon.value||sp.danhMuc===danhMucDangChon.value)&&(!tu||boDauTiengViet(sp.ten+' '+sp.moTa+' '+(danhSachDanhMuc.find(dm=>dm.ma===sp.danhMuc)?.ten||'')).includes(tu)))
 if(sapXep.value==='gia-tang')return [...kq].sort((a,b)=>a.bienThe[0].gia-b.bienThe[0].gia)
 if(sapXep.value==='gia-giam')return [...kq].sort((a,b)=>b.bienThe[0].gia-a.bienThe[0].gia)
 if(sapXep.value==='ten')return [...kq].sort((a,b)=>a.ten.localeCompare(b.ten,'vi'))
 return kq
})
const tongTrang=computed(()=>Math.max(1,Math.ceil(danhSachLoc.value.length/moiTrang)))
const hienThi=computed(()=>danhSachLoc.value.slice((trang.value-1)*moiTrang,trang.value*moiTrang))
function apDung(){trang.value=1;router.replace({path:'/san-pham',query:{...(tuKhoa.value.trim()?{tim:tuKhoa.value.trim()}:{}),...(danhMucDangChon.value?{danhMuc:danhMucDangChon.value}:{})}})}
function xoaLoc(){tuKhoa.value='';danhMucDangChon.value='';sapXep.value='mac-dinh';apDung()}
</script>
<template><section class="page-intro"><div class="container"><span class="eyebrow">KHÁM PHÁ</span><h1>Đặc sản tinh tuyển</h1><p>Năm nhóm sản phẩm mang dấu ấn Đà Lạt.</p></div></section><div class="container section-space catalog">
<aside class="filter-panel"><h2><SlidersHorizontal :size="20"/> Lọc sản phẩm</h2><form @submit.prevent="apDung"><label for="tim-danh-sach">Tìm kiếm</label><div class="filter-search"><Search :size="17"/><input id="tim-danh-sach" v-model="tuKhoa" type="search" placeholder="Tên sản phẩm..."/></div><label for="chon-danh-muc">Danh mục</label><select id="chon-danh-muc" v-model="danhMucDangChon" class="form-select" @change="apDung"><option value="">Tất cả danh mục</option><option v-for="dm in danhSachDanhMuc" :value="dm.ma" :key="dm.ma">{{dm.ten}}</option></select><button type="submit" class="btn btn-brand w-100">Áp dụng</button><button type="button" class="clear-filter" @click="xoaLoc"><X :size="16"/> Xóa bộ lọc</button></form><p class="demo-note">Giá và tồn kho chưa đồng bộ API.</p></aside>
<div><div class="results-head"><span><strong>{{danhSachLoc.length}}</strong> sản phẩm mẫu</span><label>Sắp xếp <select v-model="sapXep" class="form-select" @change="trang=1"><option value="mac-dinh">Mặc định</option><option value="gia-tang">Giá tăng dần</option><option value="gia-giam">Giá giảm dần</option><option value="ten">Tên A–Z</option></select></label></div><div v-if="hienThi.length" class="product-grid results-grid"><TheSanPham v-for="sp in hienThi" :key="sp.id" :san-pham="sp"/></div><div v-else class="empty-state"><Search :size="45"/><h2>Chưa tìm thấy sản phẩm</h2><p>Hãy thay đổi từ khóa hoặc bộ lọc.</p><button type="button" class="btn btn-brand" @click="xoaLoc">Xóa bộ lọc</button></div><nav v-if="tongTrang>1" class="pages" aria-label="Phân trang"><button v-for="so in tongTrang" :key="so" type="button" :aria-current="so===trang?'page':undefined" :class="{active:so===trang}" @click="trang=so">{{so}}</button></nav></div></div></template>
