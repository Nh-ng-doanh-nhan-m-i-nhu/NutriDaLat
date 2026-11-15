<script setup>
import { ArrowRight, ArrowUpRight, Leaf, ShieldCheck, Truck, Award, Sparkles, Coffee } from 'lucide-vue-next'
import { danhSachDanhMuc, danhSachSanPham } from '../data/duLieuMau.js'
import TheSanPham from '../components/TheSanPham.vue'

// Lấy 4 sản phẩm nổi bật
const noiBat = danhSachSanPham.filter(sanPham => sanPham.noiBat).slice(0, 4)
</script>

<template>
  <!-- Hero Section — Khung cảnh cao nguyên sương mù -->
  <section class="hero">
    <div class="container hero-grid">
      <div class="hero-content">
        <div class="hero-badge">
          <Sparkles :size="13" />
          Nông sản nguyên bản từ độ cao 1.500m
        </div>
        
        <h1>Chút hương <em>Đà Lạt</em>, trọn vị an lành.</h1>
        
        <p>
          Lưu giữ trọn vẹn tinh tuý cao nguyên: Trà Oolong thơm hương hoa, Cà phê Cầu Đất chín mọng 1.650m, 
          Matcha thanh khiết, Trái cây sấy dẻo giữ trọn mật tự nhiên và Hạt dinh dưỡng bùi béo.
        </p>

        <div class="hero-actions">
          <RouterLink to="/san-pham" class="btn btn-brand">
            Khám phá bộ sưu tập <ArrowRight :size="18" />
          </RouterLink>
          <a href="#danh-muc" class="text-link">
            Xem 5 danh mục <ArrowUpRight :size="16" />
          </a>
        </div>

        <div class="hero-features">
          <span><Leaf :size="17" /> 100% Nông sản vùng sương</span>
          <span><Award :size="17" /> Đạt chứng nhận OCOP</span>
          <span><ShieldCheck :size="17" /> Minh bạch xuất xứ</span>
        </div>
      </div>

      <!-- Hero Visual Art — Minh họa đồi thông & bao bì nghệ thuật -->
      <div class="hero-art" role="img" aria-label="Minh họa đồi thông Đà Lạt, trà và cà phê Cầu Đất">
        <span class="hero-sun"></span>
        <span class="hill hill-1"></span>
        <span class="hill hill-2"></span>

        <!-- Bao bì nghệ thuật trà & cà phê bồng bềnh -->
        <div class="hero-art-content">
          <!-- Card Trà Đà Lạt -->
          <div class="hero-card-pack hero-card-tea">
            <div class="pack-visual">
              <svg width="100" height="110" viewBox="0 0 100 110" fill="none">
                <rect x="20" y="15" width="60" height="85" rx="8" fill="#F8F5EC" stroke="#244F38" stroke-width="2" />
                <rect x="26" y="24" width="48" height="67" rx="4" fill="#244F38" />
                <circle cx="50" cy="48" r="16" fill="#F8F5EC" fill-opacity="0.2" stroke="#E2C790" stroke-width="1.5" />
                <path d="M50 40c-4 5-6 10-6 14 0 4 3 6 6 6s6-2 6-6c0-4-2-9-6-14z" fill="#E2C790" />
                <rect x="34" y="74" width="32" height="4" rx="2" fill="#E2C790" />
              </svg>
            </div>
            <strong>Trà Oolong Thượng Hạng</strong>
            <small>Cầu Đất · 1.650m</small>
          </div>

          <!-- Card Cà Phê Cầu Đất -->
          <div class="hero-card-pack hero-card-coffee">
            <div class="pack-visual">
              <svg width="100" height="110" viewBox="0 0 100 110" fill="none">
                <path d="M22 25 L32 15 L68 15 L78 25 L74 95 L26 95 Z" fill="#EEDCC5" stroke="#A97A48" stroke-width="2" />
                <rect x="32" y="32" width="36" height="50" rx="3" fill="#FFFFFF" stroke="#D3B896" stroke-width="1" />
                <circle cx="50" cy="48" r="10" fill="#3D2314" />
                <path d="M48 42c3 4 1 8 4 12" stroke="#FFFFFF" stroke-width="1.5" stroke-linecap="round" />
                <rect x="38" y="66" width="24" height="4" rx="1.5" fill="#A97A48" />
              </svg>
            </div>
            <strong>Arabica Typica Mộc</strong>
            <small>Lên men yếm khí</small>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- Trust Band (4 Trụ cột giá trị bản sắc cao nguyên) -->
  <div class="trust-band">
    <div class="container trust-grid">
      <div class="trust-item">
        <div class="trust-icon">
          <Leaf :size="20" />
        </div>
        <div class="trust-text">
          <strong>Độ cao 1.500m — 1.650m</strong>
          <small>Sương mù & đất đỏ bazan màu mỡ</small>
        </div>
      </div>

      <div class="trust-item">
        <div class="trust-icon">
          <ShieldCheck :size="20" />
        </div>
        <div class="trust-text">
          <strong>100% Thuần mộc tự nhiên</strong>
          <small>Không hương liệu, không chất bảo quản</small>
        </div>
      </div>

      <div class="trust-item">
        <div class="trust-icon">
          <Award :size="20" />
        </div>
        <div class="trust-text">
          <strong>Nông sản OCOP Bản địa</strong>
          <small>Liên kết hợp tác xã nông dân Cầu Đất</small>
        </div>
      </div>

      <div class="trust-item">
        <div class="trust-icon">
          <Truck :size="20" />
        </div>
        <div class="trust-text">
          <strong>Giao COD kiểm hàng an tâm</strong>
          <small>Báo giá minh bạch, kiểm tra tận tay</small>
        </div>
      </div>
    </div>
  </div>

  <!-- Bộ sưu tập 5 Danh mục (Tuyệt đối không có Hộp quà) -->
  <section id="danh-muc" class="container section-space">
    <div class="section-head">
      <div>
        <span class="eyebrow">BỘ SƯU TẬP CAO NGUYÊN</span>
        <h2>Năm hương vị đặc trưng Đà Lạt</h2>
        <p>Khám phá các thức quà được chắt lọc từ nắng sớm, sương lành và bàn tay người nông dân bản địa.</p>
      </div>
      <RouterLink class="text-link" to="/san-pham">
        Xem tất cả sản phẩm <ArrowRight :size="18" />
      </RouterLink>
    </div>

    <div class="category-grid">
      <RouterLink
        v-for="danhMuc in danhSachDanhMuc"
        :key="danhMuc.ma"
        :to="{ path: '/san-pham', query: { danhMuc: danhMuc.ma } }"
        class="category-card"
        :class="'category-' + danhMuc.mau"
      >
        <span class="category-count">Đặc sản tuyển chọn</span>
        <strong>{{ danhMuc.ten }}</strong>
        <small>{{ danhMuc.moTa }}</small>
        
        <!-- Vector Art Bao bì danh mục nghệ nhân -->
        <div class="category-art-wrap">
          <!-- Trà Đà Lạt -->
          <svg v-if="danhMuc.ma === 'tra-da-lat'" width="76" height="76" viewBox="0 0 100 100" fill="none">
            <rect x="22" y="18" width="56" height="70" rx="8" fill="#FFFFFF" stroke="#244F38" stroke-width="2" />
            <rect x="28" y="26" width="44" height="54" rx="4" fill="#244F38" />
            <circle cx="50" cy="46" r="14" fill="#EAF2E6" />
            <path d="M50 38c-3 4-5 8-5 11 0 3 2 5 5 5s5-2 5-5c0-3-2-7-5-11z" fill="#244F38" />
            <rect x="36" y="66" width="28" height="4" rx="2" fill="#E2C790" />
          </svg>

          <!-- Cà phê Cầu Đất -->
          <svg v-else-if="danhMuc.ma === 'ca-phe-cau-dat'" width="76" height="76" viewBox="0 0 100 100" fill="none">
            <path d="M25 24 L35 14 L65 14 L75 24 L70 86 L30 86 Z" fill="#FFFFFF" stroke="#A97A48" stroke-width="2" />
            <rect x="33" y="32" width="34" height="42" rx="3" fill="#F7EFE6" stroke="#D3B896" stroke-width="1" />
            <circle cx="50" cy="46" r="9" fill="#3D2314" />
            <path d="M48 41c3 3 1 7 4 10" stroke="#FFFFFF" stroke-width="1.5" stroke-linecap="round" />
            <rect x="38" y="60" width="24" height="4" rx="1.5" fill="#A97A48" />
          </svg>

          <!-- Matcha -->
          <svg v-else-if="danhMuc.ma === 'matcha'" width="76" height="76" viewBox="0 0 100 100" fill="none">
            <rect x="28" y="32" width="44" height="54" rx="8" fill="#1C3826" stroke="#12251A" stroke-width="2" />
            <rect x="24" y="22" width="52" height="12" rx="3" fill="#D2E8C8" stroke="#37663A" stroke-width="1.5" />
            <rect x="34" y="44" width="32" height="30" rx="3" fill="#FFFFFF" />
            <circle cx="50" cy="56" r="7" fill="#4C8237" />
          </svg>

          <!-- Trái cây sấy -->
          <svg v-else-if="danhMuc.ma === 'trai-cay-say'" width="76" height="76" viewBox="0 0 100 100" fill="none">
            <rect x="24" y="18" width="52" height="70" rx="10" fill="#FAF4EB" stroke="#C96839" stroke-width="2" />
            <rect x="30" y="24" width="40" height="20" rx="4" fill="#C96839" />
            <circle cx="50" cy="62" r="14" fill="#FFFFFF" stroke="#E2AE93" stroke-width="1" />
            <circle cx="47" cy="60" r="5" fill="#D35400" />
            <circle cx="54" cy="64" r="5" fill="#E67E22" />
          </svg>

          <!-- Hạt dinh dưỡng -->
          <svg v-else width="76" height="76" viewBox="0 0 100 100" fill="none">
            <rect x="25" y="26" width="50" height="60" rx="7" fill="#F4EDE0" stroke="#8E6738" stroke-width="2" />
            <rect x="23" y="18" width="54" height="10" rx="3" fill="#C7A370" stroke="#8E6738" stroke-width="1.5" />
            <rect x="32" y="40" width="36" height="34" rx="3" fill="#FFFFFF" />
            <circle cx="50" cy="54" r="8" fill="#8E6738" />
            <circle cx="48" cy="53" r="5" fill="#C7A370" />
          </svg>
        </div>

        <span class="category-arrow" aria-hidden="true">
          <ArrowUpRight :size="16" />
        </span>
      </RouterLink>
    </div>
  </section>

  <!-- Sản phẩm nổi bật mùa sương -->
  <section class="featured-section section-space">
    <div class="container">
      <div class="section-head">
        <div>
          <span class="eyebrow">TUYỂN CHỌN ĐẶC BIỆT</span>
          <h2>Hương vị nổi bật mùa sương</h2>
          <p>Những thức quà được yêu thích nhất từ triền đồi Cầu Đất và thung lũng sương mù Đà Lạt.</p>
        </div>
        <RouterLink class="text-link" to="/san-pham">
          Tất cả sản phẩm <ArrowRight :size="18" />
        </RouterLink>
      </div>

      <div class="product-grid">
        <TheSanPham
          v-for="sanPham in noiBat"
          :key="sanPham.id"
          :san-pham="sanPham"
        />
      </div>

      <div class="text-center mt-4">
        <p class="demo-note">
          * Dữ liệu mô tả, hình ảnh minh họa vector và giá sản phẩm chỉ phục vụ phát triển giao diện đồ án NutriDaLat.
        </p>
      </div>
    </div>
  </section>

  <!-- Khối Câu chuyện NutriDaLat: Từ đồi thông đến bàn trà của bạn -->
  <section class="container section-space">
    <div class="story-wrapper">
      <div class="story-grid-inner">
        <div class="story-illustration" role="img" aria-label="Khung cảnh đồi thông cao nguyên và nương chè Đà Lạt">
          <!-- Vector phong cảnh đồi thông nghệ thuật -->
          <svg width="240" height="240" viewBox="0 0 240 240" fill="none">
            <circle cx="120" cy="120" r="100" fill="#204A33" stroke="#E2C790" stroke-width="2" stroke-dasharray="4 4" />
            <!-- Mặt trời mọc sau đỉnh núi LangBiang -->
            <circle cx="120" cy="90" r="26" fill="#F4DFAB" />
            <!-- Núi và đồi thông 3 lớp -->
            <path d="M40 180 L100 110 L160 180 Z" fill="#143422" fill-opacity="0.8" />
            <path d="M110 180 L160 120 L210 180 Z" fill="#173E28" />
            <!-- Cây thông vector -->
            <path d="M120 125 L110 145 H115 L106 165 H114 L103 185 H137 L126 165 H134 L125 145 H130 Z" fill="#EAF5E7" />
            <rect x="118" y="185" width="4" height="12" fill="#A97A48" />
            <!-- Búp chè uốn lượn -->
            <path d="M80 195 C100 180 140 180 160 195" stroke="#E2C790" stroke-width="2.5" stroke-linecap="round" />
          </svg>
        </div>

        <div class="story-copy">
          <span class="eyebrow">CÂU CHUYỆN NÔNG SẢN CAO NGUYÊN</span>
          <h2>Từ những triền đồi ngậm sương đến bàn trà của bạn.</h2>
          <p>
            NutriDaLat được hình thành với ước muốn giữ trọn vẹn sự thuần khiết của thiên nhiên Đà Lạt. 
            Mỗi búp trà, hạt cà phê, trái dâu tây hay lát hồng treo gió đều thấm đẫm cái lạnh tinh khiết 15°C 
            và ánh nắng trong veo của cao nguyên. Chúng tôi đồng hành cùng các hợp tác xã nông dân bản địa để 
            mang đến cho bạn sự an lành và minh bạch trong từng trải nghiệm.
          </p>
          <RouterLink to="/san-pham" class="btn btn-cream">
            Dạo quanh gian hàng đặc sản <ArrowRight :size="18" />
          </RouterLink>
        </div>
      </div>
    </div>
  </section>
</template>
