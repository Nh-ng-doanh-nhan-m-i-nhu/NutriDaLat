<script setup>
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { Leaf, Menu, ShieldCheck, ShoppingBag, X } from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'

const gioHangStore = useGioHangStore()
const moMenuDiDong = ref(false)

const danhSachDieuHuong = [
  { ten: 'Trang chủ', duongDan: '/' },
  { ten: 'Sản phẩm', duongDan: '/san-pham' },
  { ten: 'Liên hệ', duongDan: '/lien-he' },
]
</script>

<template>
  <header class="dau-trang border-bottom">
    <div class="container py-3">
      <div class="d-flex align-items-center justify-content-between gap-3">
        <RouterLink to="/" class="d-flex align-items-center gap-2 thuong-hieu">
          <span class="bieu-tuong-logo" aria-hidden="true">
            <Leaf :size="20" />
          </span>
          <span>
            <strong class="d-block ten-thuong-hieu">NutriDaLat</strong>
            <small class="d-none d-sm-block slogan-nho">
              Tinh hoa Đà Lạt trong từng món quà
            </small>
          </span>
        </RouterLink>

        <nav class="d-none d-md-flex align-items-center gap-4" aria-label="Điều hướng chính">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="lien-ket-menu"
          >
            {{ muc.ten }}
          </RouterLink>
        </nav>

        <div class="d-flex align-items-center gap-2">
          <RouterLink
            to="/gio-hang"
            class="btn nut-phu d-inline-flex align-items-center gap-2 py-2 px-3"
            aria-label="Giỏ hàng"
          >
            <ShoppingBag :size="18" />
            <span class="d-none d-sm-inline">Giỏ hàng</span>
            <span class="badge rounded-pill huy-hieu-gio">{{ gioHangStore.tongSoLuong }}</span>
          </RouterLink>

          <RouterLink
            to="/quan-tri/dang-nhap"
            class="btn nut-chinh d-none d-md-inline-flex align-items-center gap-2 py-2 px-3"
          >
            <ShieldCheck :size="18" />
            <span>Quản trị</span>
          </RouterLink>

          <button
            type="button"
            class="btn nut-phu d-md-none p-2"
            :aria-expanded="moMenuDiDong"
            aria-label="Mở menu điều hướng"
            @click="moMenuDiDong = !moMenuDiDong"
          >
            <X v-if="moMenuDiDong" :size="20" />
            <Menu v-else :size="20" />
          </button>
        </div>
      </div>

      <nav
        v-if="moMenuDiDong"
        class="d-md-none mt-3 pt-3 border-top d-flex flex-column gap-2"
        aria-label="Điều hướng di động"
      >
        <RouterLink
          v-for="muc in danhSachDieuHuong"
          :key="muc.duongDan"
          :to="muc.duongDan"
          class="py-2 lien-ket-menu"
          @click="moMenuDiDong = false"
        >
          {{ muc.ten }}
        </RouterLink>
        <RouterLink
          to="/quan-tri/dang-nhap"
          class="py-2 lien-ket-menu"
          @click="moMenuDiDong = false"
        >
          Đăng nhập quản trị
        </RouterLink>
      </nav>
    </div>
  </header>
</template>

<style scoped>
.dau-trang {
  background-color: var(--mau-trang);
  border-color: var(--mau-vien) !important;
  position: sticky;
  top: 0;
  z-index: 1020;
}

.bieu-tuong-logo {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.ten-thuong-hieu {
  font-size: 1.15rem;
  color: var(--mau-xanh-dam);
  line-height: 1.2;
}

.slogan-nho {
  font-size: 0.78rem;
  color: var(--mau-chu-phu);
}

.lien-ket-menu {
  font-weight: 500;
  color: var(--mau-chu-chinh);
}

.lien-ket-menu.router-link-active {
  color: var(--mau-xanh-thong);
  font-weight: 700;
}

.huy-hieu-gio {
  background-color: var(--mau-nau-tra);
  color: var(--mau-trang);
}
</style>
