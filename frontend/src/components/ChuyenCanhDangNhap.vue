<script setup>
import { computed } from 'vue'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'

const chuyenCanhStore = useChuyenCanhStore()
const dangChuyenCanh = computed(() => chuyenCanhStore.dangChuyenCanh)
const giaiDoan = computed(() => chuyenCanhStore.giaiDoan)
</script>

<template>
  <div
    v-if="dangChuyenCanh"
    class="khung-chuyen-canh-toan-canh"
    :class="`trang-thai-${giaiDoan}`"
    aria-hidden="true"
  >
    <!-- Khung chữ nhật cố định toàn màn hình với viền Neon Gold Glow chuẩn bộ nhận diện NutriDaLat -->
    <div class="khung-vien-neon-toan-man"></div>

    <!-- Mảng nền Gradient NutriDaLat quét qua khung hình với góc xoay chéo điện ảnh -->
    <div class="mang-gradient-quet">
      <!-- Cạnh biên chéo phát sáng vàng Dã Quỳ dẫn đầu (quét vào) -->
      <div class="duong-bien-sang-dau"></div>

      <!-- Trung tâm thương hiệu xuất hiện khi mảng nền che kín 100% màn hình -->
      <div class="tam-thuong-hieu-chuyen-canh" :class="{ 'hien-ro': giaiDoan === 'phu-kin' }">
        <div class="vong-sang-logo">
          <img
            src="/logo-nutridalat.png"
            alt="NutriDaLat"
            class="logo-chuyen-canh-anh"
          />
        </div>
        <div class="nhan-chuyen-canh">
          <div class="nhan-xac-thuc">XÁC THỰC THÀNH CÔNG</div>
          <div class="nhan-chuyen-trang">Đang mở cổng làm việc quản trị...</div>
        </div>
      </div>

      <!-- Cạnh biên chéo phát sáng vàng Dã Quỳ phía sau (quét mở ra trang đích) -->
      <div class="duong-bien-sang-duoi"></div>
    </div>
  </div>
</template>

<style scoped>
/* ============================================================
   KHUNG CHUYỂN CẢNH TOÀN MÀN HÌNH (COVER 100VW x 100VH)
   Cố định sát 4 cạnh cửa sổ theo chuẩn yêu cầu
   ============================================================ */
.khung-chuyen-canh-toan-canh {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
  z-index: 9999999;
  pointer-events: none;
  overflow: hidden;
}

/* ============================================================
   VIỀN CHỮ NHẬT CỐ ĐỊNH PHÁT SÁNG NEON VÀNG DÃ QUỲ
   Giữ nguyên vị trí và kích thước trong suốt animation
   ============================================================ */
.khung-vien-neon-toan-man {
  position: absolute;
  inset: 0;
  border: 2.5px solid rgba(229, 169, 60, 0.85);
  box-shadow:
    inset 0 0 35px rgba(229, 169, 60, 0.35),
    inset 0 0 15px rgba(229, 169, 60, 0.25),
    0 0 25px rgba(229, 169, 60, 0.45);
  z-index: 20;
  pointer-events: none;
  animation: nhipThoVien 2s ease-in-out infinite alternate;
}

@keyframes nhipThoVien {
  0% {
    border-color: rgba(229, 169, 60, 0.7);
    box-shadow:
      inset 0 0 25px rgba(229, 169, 60, 0.25),
      0 0 18px rgba(229, 169, 60, 0.35);
  }
  100% {
    border-color: rgba(229, 169, 60, 0.95);
    box-shadow:
      inset 0 0 45px rgba(229, 169, 60, 0.45),
      0 0 32px rgba(229, 169, 60, 0.6);
  }
}

/* ============================================================
   MẢNG NỀN GRADIENT NUTRI-DALAT QUÉT CHÉO (TIKTOK PAUL CODES EFFECT)
   Tông Xanh Rừng Già (#10261A, #193B29), Xanh Thông (#244F38)
   phối Vàng Dã Quỳ (#E5A93C, #D48B28)
   ============================================================ */
.mang-gradient-quet {
  position: absolute;
  width: 240vw;
  height: 240vh;
  top: -70vh;
  left: -70vw;
  background: linear-gradient(
    135deg,
    #0d1d14 0%,
    #193b29 35%,
    #244f38 65%,
    #c48325 90%,
    #e5a93c 100%
  );
  transform-origin: 50% 50%;
  z-index: 10;
  /* Mặc định nằm ở bên phải ngoài khung hình với góc nghiêng chéo chạy từ trên xuống dưới bên phải */
  transform: translate3d(180vw, 0, 0) rotate(16deg) skewY(26deg);
  will-change: transform;
}

/* GIAI ĐOẠN 1: QUÉT PHỦ KÍN MÀN HÌNH (0 -> 750ms) */
.trang-thai-quet-phu .mang-gradient-quet {
  transform: translate3d(0, 0, 0) rotate(0deg) skewY(0deg);
  transition: transform 0.75s cubic-bezier(0.65, 0, 0.35, 1);
}

/* GIAI ĐOẠN 2: PHỦ KÍN 100% MÀN HÌNH (750 -> 850ms) - Thực hiện đổi route ngầm */
.trang-thai-phu-kin .mang-gradient-quet {
  transform: translate3d(0, 0, 0) rotate(0deg) skewY(0deg);
}

/* GIAI ĐOẠN 3: QUÉT MỞ RA TRANG ĐÍCH (850 -> 1650ms) */
/* Cạnh biên nghiêng sang hướng ngược lại (-16deg, -26deg) và rút dần khỏi màn hình về bên trái */
.trang-thai-quet-mo .mang-gradient-quet {
  transform: translate3d(-180vw, 0, 0) rotate(-16deg) skewY(-26deg);
  transition: transform 0.8s cubic-bezier(0.65, 0, 0.35, 1);
}

/* ============================================================
   ĐƯỜNG BIÊN SÁNG NEON VÀNG DÃ QUỲ DỌC CẠNH CHÉO
   ============================================================ */
.duong-bien-sang-dau {
  position: absolute;
  top: 0;
  left: 0;
  width: 5px;
  height: 100%;
  background: linear-gradient(
    180deg,
    transparent 5%,
    rgba(255, 255, 255, 0.9) 25%,
    #e5a93c 50%,
    rgba(255, 255, 255, 0.9) 75%,
    transparent 95%
  );
  box-shadow:
    -6px 0 35px 8px rgba(229, 169, 60, 0.9),
    -12px 0 60px 15px rgba(255, 220, 100, 0.6);
  pointer-events: none;
}

.duong-bien-sang-duoi {
  position: absolute;
  top: 0;
  right: 0;
  width: 5px;
  height: 100%;
  background: linear-gradient(
    180deg,
    transparent 5%,
    rgba(255, 255, 255, 0.9) 25%,
    #e5a93c 50%,
    rgba(255, 255, 255, 0.9) 75%,
    transparent 95%
  );
  box-shadow:
    6px 0 35px 8px rgba(229, 169, 60, 0.9),
    12px 0 60px 15px rgba(255, 220, 100, 0.6);
  pointer-events: none;
}

/* ============================================================
   TRUNG TÂM THƯƠNG HIỆU (HIỆN KHI MÀN HÌNH ĐƯỢC PHỦ KÍN 100%)
   ============================================================ */
.tam-thuong-hieu-chuyen-canh {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) scale(0.9);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  opacity: 0;
  filter: blur(10px);
  transition: all 0.25s ease-out;
  pointer-events: none;
}

.tam-thuong-hieu-chuyen-canh.hien-ro {
  opacity: 1;
  filter: blur(0);
  transform: translate(-50%, -50%) scale(1);
}

.vong-sang-logo {
  padding: 18px 28px;
  background: rgba(16, 38, 26, 0.85);
  border: 1.5px solid rgba(229, 169, 60, 0.6);
  border-radius: 24px;
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.5),
    0 0 30px rgba(229, 169, 60, 0.35);
}

.logo-chuyen-canh-anh {
  height: 72px;
  max-width: 210px;
  object-fit: contain;
  filter: drop-shadow(0 4px 10px rgba(0, 0, 0, 0.6)) brightness(1.25);
}

.nhan-chuyen-canh {
  text-align: center;
  color: #ffffff;
}

.nhan-xac-thuc {
  font-size: 0.95rem;
  font-weight: 800;
  letter-spacing: 2px;
  color: #e5a93c;
  text-shadow: 0 0 12px rgba(229, 169, 60, 0.6);
}

.nhan-chuyen-trang {
  font-size: 0.82rem;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 4px;
}
</style>
