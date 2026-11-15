<script setup>
import { ArrowUpRight, ShoppingBag, Sparkles, Check } from 'lucide-vue-next'
import { ref } from 'vue'
import { dinhDangTien } from '../utils/dinhDang.js'
import { layDanhMucTheoMa } from '../data/duLieuMau.js'
import { useGioHangStore } from '../stores/gioHang.js'
import MinhHoaSanPham from './MinhHoaSanPham.vue'

const props = defineProps({
  sanPham: {
    type: Object,
    required: true
  }
})

const danhMuc = layDanhMucTheoMa(props.sanPham.danhMuc)
const gioHangStore = useGioHangStore()
const daThem = ref(false)

function themVaoGioNhanh() {
  if (gioHangStore.themVaoGio(props.sanPham.bienThe[0].id)) {
    daThem.value = true
    setTimeout(() => {
      daThem.value = false
    }, 1200)
  }
}
</script>

<template>
  <article class="product-card">
    <RouterLink
      :to="'/san-pham/' + sanPham.slug"
      class="card-media"
      :aria-label="'Xem chi tiết ' + sanPham.ten"
    >
      <MinhHoaSanPham :san-pham="sanPham" />
      
      <!-- Tag huy hiệu đặc sản / OCOP -->
      <span v-if="sanPham.huyHieu" class="featured-tag">
        <Sparkles :size="12" />
        {{ sanPham.huyHieu }}
      </span>
      <span v-else-if="sanPham.noiBat" class="featured-tag">
        <Sparkles :size="12" />
        Tuyển chọn
      </span>

      <!-- Tag độ cao vùng trồng -->
      <span v-if="sanPham.doCao" class="featured-altitude">
        {{ sanPham.doCao }}
      </span>
    </RouterLink>

    <div class="card-body">
      <div class="card-meta">
        <span class="eyebrow eyebrow-pine">{{ danhMuc?.ten }}</span>
        <small v-if="sanPham.xuatXu" class="text-muted" style="font-size: 11px;">
          {{ sanPham.xuatXu }}
        </small>
      </div>

      <RouterLink :to="'/san-pham/' + sanPham.slug" class="card-title">
        <span>{{ sanPham.ten }}</span>
        <ArrowUpRight :size="16" aria-hidden="true" />
      </RouterLink>

      <p>{{ sanPham.moTa }}</p>

      <!-- Gợi ý hương vị (Tasting notes) -->
      <div v-if="sanPham.huongVi && sanPham.huongVi.length" class="card-tasting-notes">
        <span
          v-for="(vi, idx) in sanPham.huongVi.slice(0, 2)"
          :key="idx"
          class="note-chip"
        >
          ✦ {{ vi }}
        </span>
      </div>

      <div class="card-bottom">
        <div class="card-price-group">
          <span class="card-price-label">Giá từ</span>
          <strong>{{ dinhDangTien(sanPham.bienThe[0].gia) }}</strong>
        </div>

        <button
          type="button"
          :aria-label="'Thêm ' + sanPham.ten + ' vào giỏ hàng'"
          :title="'Thêm vào giỏ hàng'"
          @click="themVaoGioNhanh"
        >
          <Check v-if="daThem" :size="18" />
          <ShoppingBag v-else :size="18" />
        </button>
      </div>
    </div>
  </article>
</template>
