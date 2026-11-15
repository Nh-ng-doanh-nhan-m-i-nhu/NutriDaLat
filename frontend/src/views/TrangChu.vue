<script setup>
import { ArrowDownRight, ArrowRight, ArrowUpRight, Compass, Leaf, MoveUpRight, ShieldCheck, Sparkles } from 'lucide-vue-next'
import { danhSachDanhMuc, danhSachSanPham } from '../data/duLieuMau.js'
import TheSanPham from '../components/TheSanPham.vue'
import MinhHoaSanPham from '../components/MinhHoaSanPham.vue'

const noiBat = danhSachSanPham.filter(sanPham => sanPham.noiBat).slice(0, 4)
const sanPhamChinh = danhSachSanPham.find(sanPham => sanPham.slug === 'tra-atiso-da-lat')
const sanPhamPhu = danhSachSanPham.find(sanPham => sanPham.slug === 'ca-phe-arabica-cau-dat')
const sanPhamDanhMuc = danhSachDanhMuc.map(danhMuc => ({
  ...danhMuc,
  sanPham: danhSachSanPham.find(sanPham => sanPham.danhMuc === danhMuc.ma)
}))
</script>

<template>
  <section class="nd-hero">
    <div class="container nd-hero-grid">
      <div class="nd-hero-copy">
        <span class="nd-overline"><span class="nd-overline-dot"></span> NUTRIDALAT / ĐẶC SẢN CAO NGUYÊN</span>
        <h1>Mang Đà Lạt <span>về gần hơn</span> <em>mỗi ngày.</em></h1>
        <p class="nd-lead">Một chút hương trà, một chút vị cà phê, và những món ngon bình dị từ miền sương. Chọn điều bạn yêu, theo cách thật an nhiên.</p>
        <div class="nd-hero-actions">
          <RouterLink to="/san-pham" class="nd-button nd-button-dark">Khám phá bộ sưu tập <ArrowUpRight :size="18" /></RouterLink>
          <a href="#danh-muc" class="nd-button-link">Dạo quanh gian hàng <ArrowRight :size="17" /></a>
        </div>
        <div class="nd-hero-signature">
          <div class="nd-line-art" aria-hidden="true"><Leaf :size="28" :stroke-width="1" /></div>
          <div><strong>05</strong><span>nhóm đặc sản<br />từ Đà Lạt</span></div>
          <span class="nd-hero-divider"></span>
          <div><strong>01</strong><span>tình yêu dành cho<br />hương vị cao nguyên</span></div>
        </div>
      </div>

      <div class="nd-hero-scene">
        <div class="nd-scene-topline"><span>THE HIGHLAND COLLECTION</span><span>01 — 05</span></div>
        <svg class="nd-scene-mountains" viewBox="0 0 680 570" aria-hidden="true" preserveAspectRatio="xMidYMid slice">
          <defs>
            <linearGradient id="nd-hill-one" x1="0" y1="0" x2="0" y2="1">
              <stop stop-color="#55785b" /><stop offset="1" stop-color="#224733" />
            </linearGradient>
          </defs>
          <circle cx="476" cy="135" r="84" fill="#d8bb86" opacity=".78" />
          <path d="M-70 395 Q90 185 241 344 Q375 198 514 324 Q628 235 770 377 V650 H-70Z" fill="#466e50" opacity=".55"/>
          <path d="M-70 440 Q138 265 323 404 Q460 294 770 449 V650 H-70Z" fill="url(#nd-hill-one)"/>
          <path d="M-70 516 Q215 390 390 485 Q573 396 770 486 V650 H-70Z" fill="#153b2b" opacity=".94"/>
          <g stroke="#aec49f" stroke-linecap="round" opacity=".33">
            <path d="M64 314v125m-36-74 36-48 36 48m-62 20 26-33 26 33m-54 17 28-30 28 30" fill="none" stroke-width="3"/>
            <path d="M593 297v145m-39-89 39-61 39 61m-75 22 36-44 36 44m-64 26 28-34 28 34" fill="none" stroke-width="3"/>
            <path d="M640 395v108m-28-61 28-43 28 43m-49 18 21-26 21 26" fill="none" stroke-width="2"/>
          </g>
        </svg>
        <span class="nd-scene-circle" aria-hidden="true"></span>
        <div class="nd-hero-product nd-hero-product-main"><MinhHoaSanPham :san-pham="sanPhamChinh" lon /></div>
        <div class="nd-hero-product nd-hero-product-side"><MinhHoaSanPham :san-pham="sanPhamPhu" lon /></div>
        <span class="nd-scene-stamp"><Sparkles :size="18" /> TINH HOA<br />ĐÀ LẠT</span>
        <span class="nd-scene-bottomline">TỰ NHIÊN / TINH TẾ / GẦN GŨI</span>
      </div>
    </div>
    <div class="nd-hero-bottom container"><span>SCROLL TO EXPLORE</span><a href="#danh-muc" aria-label="Xem danh mục"><ArrowDownRight :size="20" /></a></div>
  </section>

  <div class="nd-ribbon" aria-label="Giá trị thương hiệu">
    <div class="container nd-ribbon-inner">
      <span><Leaf :size="18" :stroke-width="1.4" /> CẢM HỨNG TỪ THIÊN NHIÊN</span>
      <span class="nd-ribbon-star">✳</span>
      <span><Compass :size="18" :stroke-width="1.4" /> KHÁM PHÁ VỊ CAO NGUYÊN</span>
      <span class="nd-ribbon-star">✳</span>
      <span><ShieldCheck :size="18" :stroke-width="1.4" /> MINH BẠCH THÔNG TIN</span>
    </div>
  </div>

  <section id="danh-muc" class="container nd-section nd-collection-section">
    <div class="nd-section-heading">
      <div>
        <span class="nd-overline">01 / KHÁM PHÁ DANH MỤC</span>
        <h2>Mỗi hương vị,<br /><em>một câu chuyện.</em></h2>
      </div>
      <div class="nd-section-aside"><p>Từ đồi trà đến những khu vườn trĩu quả — năm lựa chọn gói trọn cảm hứng Đà Lạt.</p><RouterLink to="/san-pham" class="nd-text-arrow">Xem tất cả <MoveUpRight :size="18" /></RouterLink></div>
    </div>
    <div class="nd-category-grid">
      <RouterLink
        v-for="(danhMuc, index) in sanPhamDanhMuc"
        :key="danhMuc.ma"
        :to="{ path: '/san-pham', query: { danhMuc: danhMuc.ma } }"
        class="nd-category-tile"
        :class="'nd-category-' + danhMuc.mau"
      >
        <div class="nd-category-top"><span>{{ String(index + 1).padStart(2, '0') }}</span><ArrowUpRight :size="19" /></div>
        <MinhHoaSanPham :san-pham="danhMuc.sanPham" />
        <div class="nd-category-meta"><strong>{{ danhMuc.ten }}</strong><small>{{ danhMuc.moTa }}</small></div>
      </RouterLink>
    </div>
  </section>

  <section class="nd-featured">
    <div class="container nd-section">
      <div class="nd-section-heading">
        <div><span class="nd-overline">02 / TUYỂN CHỌN</span><h2>Những món ngon<br /><em>đáng khám phá.</em></h2></div>
        <div class="nd-section-aside"><p>Những sản phẩm tiêu biểu để bạn bắt đầu hành trình khám phá cao nguyên.</p><RouterLink to="/san-pham" class="nd-text-arrow">Khám phá sản phẩm <ArrowUpRight :size="18" /></RouterLink></div>
      </div>
      <div class="product-grid nd-featured-grid">
        <TheSanPham v-for="sanPham in noiBat" :key="sanPham.id" :san-pham="sanPham" />
      </div>
      <p class="nd-demo-disclaimer">Hình minh họa bao bì và giá đang là dữ liệu mẫu phục vụ phát triển giao diện.</p>
    </div>
  </section>

  <section class="container nd-section nd-story-section">
    <div class="nd-story-visual">
      <span class="nd-story-rings" aria-hidden="true"></span>
      <span class="nd-story-botanical" aria-hidden="true"><Leaf :size="180" :stroke-width=".55" /></span>
      <span class="nd-story-caption">N U T R I D A L A T <span>✳</span> S I N C E 2 0 2 6</span>
      <span class="nd-story-wordmark">DALAT</span>
      <span class="nd-story-note">MỘT CHÚT CAO NGUYÊN TRONG TỪNG MÓN QUÀ</span>
    </div>
    <div class="nd-story-content">
      <span class="nd-overline">03 / CÂU CHUYỆN CỦA CHÚNG TÔI</span>
      <h2>Đôi khi, món quà đẹp nhất là <em>một cảm giác thân quen.</em></h2>
      <p>NutriDaLat bắt đầu từ tình yêu với những hương vị rất riêng của thành phố ngàn hoa. Chúng tôi mong mỗi lần ghé thăm gian hàng là một chuyến đi nhỏ về miền cao nguyên.</p>
      <RouterLink to="/san-pham" class="nd-button nd-button-outline">Khám phá gian hàng <ArrowUpRight :size="18" /></RouterLink>
      <span class="nd-story-signature">Tinh hoa Đà Lạt trong từng món quà</span>
    </div>
  </section>
</template>
