<script setup>
import { ref } from 'vue'
import { ArrowUpRight, ShoppingBag, Check } from 'lucide-vue-next'
import { dinhDangTien } from '../utils/dinhDang.js'
import { layDanhMucTheoMa } from '../data/duLieuMau.js'
import { useGioHangStore } from '../stores/gioHang.js'
import MinhHoaSanPham from './MinhHoaSanPham.vue'

const props = defineProps({ sanPham: { type: Object, required: true } })
const danhMuc = layDanhMucTheoMa(props.sanPham.danhMuc)
const gioHangStore = useGioHangStore()
const daThem = ref(false)

function themSanPham() {
  daThem.value = gioHangStore.themVaoGio(props.sanPham.bienThe[0].id)
}
</script>

<template>
  <article class="product-card nd-product-card">
    <RouterLink :to="'/san-pham/' + sanPham.slug" class="card-media" :aria-label="'Xem ' + sanPham.ten">
      <MinhHoaSanPham :san-pham="sanPham" />
      <span v-if="sanPham.noiBat" class="featured-tag">NUTRIDALAT CHỌN</span>
      <span class="nd-product-view">Khám phá <ArrowUpRight :size="16"/></span>
    </RouterLink>
    <div class="card-body">
      <span class="eyebrow nd-product-category">{{ danhMuc?.ten }}</span>
      <RouterLink :to="'/san-pham/' + sanPham.slug" class="card-title">{{ sanPham.ten }} <ArrowUpRight :size="16" /></RouterLink>
      <p>{{ sanPham.moTa }}</p>
      <div class="card-bottom">
        <div><small>GIÁ MINH HỌA TỪ</small><strong>{{ dinhDangTien(sanPham.bienThe[0].gia) }}</strong></div>
        <button type="button" :aria-label="'Thêm ' + sanPham.ten + ' vào giỏ hàng mẫu'" @click="themSanPham">
          <Check v-if="daThem" :size="19"/><ShoppingBag v-else :size="19" />
        </button>
      </div>
      <p v-if="daThem" class="nd-add-status" role="status">Đã thêm vào giỏ mẫu.</p>
    </div>
  </article>
</template>
