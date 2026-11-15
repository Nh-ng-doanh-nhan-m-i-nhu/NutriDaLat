<script setup>
import { Leaf, ShieldCheck, MapPin, Truck, Sparkles, Award } from 'lucide-vue-next'
import { danhSachDanhMuc } from '../data/duLieuMau.js'
</script>

<template>
  <footer class="footer">
    <div class="container footer-grid">
      <!-- Cột 1: Thương hiệu & Triết lý -->
      <div>
        <div class="brand footer-brand">
          <span class="brand-mark" aria-hidden="true">
            <svg class="brand-mark-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2L4 12h5l-3 6h6v4h2v-4h6l-3-6h5L12 2z" fill="#FFFFFF" fill-opacity="0.2" />
              <circle cx="12" cy="7" r="1.5" fill="#E2C790" stroke="none" />
            </svg>
          </span>
          <span class="brand-text">
            <strong>NutriDaLat</strong>
            <small>Đặc sản cao nguyên 1.500m</small>
          </span>
        </div>
        <p>
          Lưu giữ trọn vẹn hương vị mộc mạc và thanh lành từ những triền đồi ngậm sương của xứ sở ngàn hoa Đà Lạt, Cầu Đất và Lạc Dương.
        </p>
        <small class="d-block" style="color: #92AA95;">
          * Dự án đồ án tốt nghiệp — Dữ liệu và giá sản phẩm chỉ nhằm mục đích thử nghiệm giao diện; hệ thống chưa tiếp nhận đơn hàng thật.
        </small>
      </div>

      <!-- Cột 2: Bộ sưu tập 5 danh mục đặc sản -->
      <div>
        <h3>Đặc sản tuyển chọn</h3>
        <RouterLink
          v-for="dm in danhSachDanhMuc"
          :key="dm.ma"
          :to="{ path: '/san-pham', query: { danhMuc: dm.ma } }"
        >
          {{ dm.ten }}
        </RouterLink>
      </div>

      <!-- Cột 3: Hỗ trợ & Khám phá -->
      <div>
        <h3>Hỗ trợ mua sắm</h3>
        <RouterLink to="/san-pham">Tất cả sản phẩm</RouterLink>
        <RouterLink to="/gio-hang">Giỏ hàng</RouterLink>
        <RouterLink to="/thanh-toan">Thanh toán COD</RouterLink>
        <RouterLink to="/tra-cuu-don-hang">Tra cứu đơn hàng</RouterLink>
        <span>Hỗ trợ kỹ thuật: nutridalat.project@edu.vn</span>
      </div>

      <!-- Cột 4: Trụ cột giá trị bản sắc cao nguyên -->
      <div>
        <h3>Bản sắc cao nguyên</h3>
        <div class="footer-pillar">
          <Leaf :size="16" aria-hidden="true" />
          <span>Thổ nhưỡng 1.500m — 1.650m</span>
        </div>
        <div class="footer-pillar">
          <Award :size="16" aria-hidden="true" />
          <span>Tiêu chuẩn nông sản OCOP</span>
        </div>
        <div class="footer-pillar">
          <ShieldCheck :size="16" aria-hidden="true" />
          <span>100% Thuần mộc, không phẩm màu</span>
        </div>
        <div class="footer-pillar">
          <Truck :size="16" aria-hidden="true" />
          <span>Giao COD kiểm hàng an tâm</span>
        </div>
      </div>
    </div>

    <!-- Dòng thông tin cuối trang -->
    <div class="container footer-bottom">
      <div>
        © 2026 NutriDaLat — Đồ án tốt nghiệp Thương mại điện tử đặc sản Đà Lạt.
      </div>
      <div>
        <span>Thiết kế UI/UX theo Design System NutriDaLat V2.1</span>
      </div>
    </div>
  </footer>
</template>
