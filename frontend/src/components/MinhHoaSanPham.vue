<script setup>
import { computed } from 'vue'
import { Leaf, Coffee, Sprout, Cherry, Nut } from 'lucide-vue-next'
import { layDanhMucTheoMa } from '../data/duLieuMau.js'

const props = defineProps({
  sanPham: { type: Object, required: true },
  lon: { type: Boolean, default: false }
})

const danhMuc = computed(() => layDanhMucTheoMa(props.sanPham.danhMuc))
const bieuTuong = computed(() => ({
  'tra-da-lat': Leaf,
  'ca-phe-cau-dat': Coffee,
  matcha: Sprout,
  'trai-cay-say': Cherry,
  'hat-dinh-duong': Nut
})[props.sanPham.danhMuc] || Leaf)
const tenNgan = computed(() => ({
  'tra-da-lat': 'TRÀ CAO NGUYÊN',
  'ca-phe-cau-dat': 'CÀ PHÊ',
  matcha: 'MATCHA',
  'trai-cay-say': 'TRÁI CÂY',
  'hat-dinh-duong': 'HẠT DINH DƯỠNG'
})[props.sanPham.danhMuc] || 'ĐẶC SẢN')
</script>

<template>
  <div
    class="product-art nd-art"
    :class="['art-' + (danhMuc?.mau || 'tra'), { 'art-large': lon }]"
    role="img"
    :aria-label="'Minh họa bao bì tự thiết kế cho ' + sanPham.ten"
  >
    <span class="nd-art-halo" aria-hidden="true"></span>
    <span class="nd-art-orbit" aria-hidden="true"></span>
    <span class="nd-art-sprig nd-art-sprig-left" aria-hidden="true"></span>
    <span class="nd-art-sprig nd-art-sprig-right" aria-hidden="true"></span>
    <div class="nd-pack" aria-hidden="true">
      <span class="nd-pack-fold"></span>
      <span class="nd-pack-seal">N<span>✦</span>D</span>
      <span class="nd-pack-kicker">NUTRI·DALAT / SELECT</span>
      <component :is="bieuTuong" class="nd-pack-icon" :size="44" :stroke-width="1.15" />
      <strong class="nd-pack-name">{{ tenNgan }}</strong>
      <span class="nd-pack-rule"></span>
      <span class="nd-pack-origin">FROM THE HIGHLANDS</span>
      <span class="nd-pack-base"></span>
    </div>
    <span class="nd-art-caption">ĐÀ LẠT · VIỆT NAM</span>
  </div>
</template>
