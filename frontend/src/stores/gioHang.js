import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'
import { layBienTheTheoId } from '../data/duLieuMau.js'
const KHOA='nutridalat-gio-hang-v1'
function docDuLieu() {
 try {
   const duLieu = JSON.parse(window.localStorage.getItem(KHOA)||'[]')
   return Array.isArray(duLieu) ? duLieu.filter(item => Number.isInteger(item.bienTheId) && layBienTheTheoId(item.bienTheId) && Number.isInteger(item.soLuong) && item.soLuong>0 && item.soLuong<=20) : []
 } catch { return [] }
}
export const useGioHangStore = defineStore('gioHang',()=>{
 const danhSachDong=ref(typeof window==='undefined'?[]:docDuLieu())
 watch(danhSachDong,dong=>{try{window.localStorage.setItem(KHOA,JSON.stringify(dong))}catch{}},{deep:true})
 const danhSachChiTiet=computed(()=>danhSachDong.value.flatMap(dong=>{
   const thongTin=layBienTheTheoId(dong.bienTheId)
   return thongTin ? [{...dong,...thongTin,thanhTien:dong.soLuong*thongTin.bienThe.gia}] : []
 }))
 const soLuongGioHang=computed(()=>danhSachDong.value.reduce((tong,dong)=>tong+dong.soLuong,0))
 const tongTienTamTinh=computed(()=>danhSachChiTiet.value.reduce((tong,dong)=>tong+dong.thanhTien,0))
 function themVaoGio(bienTheId,soLuong=1) {
   if(!layBienTheTheoId(bienTheId)||!Number.isInteger(soLuong)||soLuong<1)return false
   const dong=danhSachDong.value.find(item=>item.bienTheId===bienTheId)
   if(dong) dong.soLuong=Math.min(20,dong.soLuong+soLuong)
   else danhSachDong.value.push({bienTheId,soLuong:Math.min(20,soLuong)})
   return true
 }
 function capNhatSoLuong(bienTheId,soLuong) {
   if(!Number.isInteger(soLuong))return
   if(soLuong<=0)return xoaDong(bienTheId)
   const dong=danhSachDong.value.find(item=>item.bienTheId===bienTheId)
   if(dong)dong.soLuong=Math.min(20,soLuong)
 }
 function xoaDong(bienTheId){danhSachDong.value=danhSachDong.value.filter(item=>item.bienTheId!==bienTheId)}
 return {danhSachDong,danhSachChiTiet,soLuongGioHang,tongTienTamTinh,themVaoGio,capNhatSoLuong,xoaDong}
})
