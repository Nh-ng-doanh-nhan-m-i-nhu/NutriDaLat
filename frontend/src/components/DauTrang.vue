<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  Leaf,
  Menu,
  ShieldCheck,
  ShoppingBag,
  X,
  Search,
  LogOut,
  User,
} from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'
import { useXacThucStore } from '@/stores/xacThuc'

const gioHangStore = useGioHangStore()
const xacThucStore = useXacThucStore()
const router = useRouter()
const moMenuDiDong = ref(false)

// Tự động thích ứng chế độ Sáng / Tối theo thiết bị người dùng (System preference)
const cheDoToi = ref(false)
const tienDoCuon = ref(0)
const tuKhoaTimKiem = ref('')
let boLangNgheTheme = null

function capNhatTienDoCuon() {
  if (typeof window !== 'undefined' && typeof document !== 'undefined') {
    const tongChieuCao = document.documentElement.scrollHeight - window.innerHeight
    if (tongChieuCao > 0) {
      tienDoCuon.value = Math.min(100, Math.max(0, (window.scrollY / tongChieuCao) * 100))
    }
  }
}

function apDungTheme(laToi) {
  cheDoToi.value = laToi
  if (typeof document !== 'undefined') {
    if (laToi) {
      document.documentElement.setAttribute('data-theme', 'dark')
      document.body.classList.add('che-do-toi')
    } else {
      document.documentElement.setAttribute('data-theme', 'light')
      document.body.classList.remove('che-do-toi')
    }
  }
}

function khoiTaoAutoTheme() {
  if (typeof window === 'undefined') return
  const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
  apDungTheme(mediaQuery.matches)

  boLangNgheTheme = (e) => apDungTheme(e.matches)
  if (mediaQuery.addEventListener) {
    mediaQuery.addEventListener('change', boLangNgheTheme)
  } else if (mediaQuery.addListener) {
    mediaQuery.addListener(boLangNgheTheme)
  }
}

function xuLyTimKiem() {
  const tuKhoa = tuKhoaTimKiem.value.trim()
  if (tuKhoa) {
    router.push({ path: '/san-pham', query: { tuKhoa } })
    moMenuDiDong.value = false
  }
}

onMounted(() => {
  khoiTaoAutoTheme()
  window.addEventListener('scroll', capNhatTienDoCuon, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', capNhatTienDoCuon)
  if (typeof window !== 'undefined' && boLangNgheTheme) {
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    if (mediaQuery.removeEventListener) {
      mediaQuery.removeEventListener('change', boLangNgheTheme)
    } else if (mediaQuery.removeListener) {
      mediaQuery.removeListener(boLangNgheTheme)
    }
  }
})

// Menu điều hướng theo đúng yêu cầu: Về chúng tôi, Sản phẩm, Đại lý, Blog, Liên hệ
const danhSachDieuHuong = [
  { ten: 'Về chúng tôi', duongDan: '/gioi-thieu' },
  { ten: 'Sản phẩm', duongDan: '/san-pham' },
  { ten: 'Đại lý', duongDan: '/dai-ly' },
  { ten: 'Blog', duongDan: '/blog' },
  { ten: 'Liên hệ', duongDan: '/lien-he' },
]

function dangXuat() {
  xacThucStore.dangXuat()
  router.push('/')
}
</script>

<template>
  <!-- Thanh tiến trình cuộn trang với hình ảnh Emoji Shipper ôm thùng hàng chạy theo -->
  <div class="thanh-cuon-chua-shipper">
    <div class="thanh-tien-do-trang" :style="{ width: tienDoCuon + '%' }"></div>
    <div
      class="shipper-chay-theo"
      :style="{ left: `calc(${tienDoCuon}% - 14px)` }"
      title="NutriDaLat Giao Hàng Toàn Quốc 🛵📦"
    >
      <span class="emoji-shipper">🏃‍♂️📦</span>
    </div>
  </div>

  <header class="dau-trang border-bottom sticky-top">
    <div class="container py-2 py-lg-3">
      <div class="d-flex align-items-center justify-content-between gap-3">
        <!-- Logo thương hiệu (chỉ để lại logo và tên NutriDaLat) -->
        <RouterLink to="/" class="d-flex align-items-center gap-2 thuong-hieu text-decoration-none flex-shrink-0">
          <span class="bieu-tuong-logo d-flex align-items-center justify-content-center" aria-hidden="true">
            <Leaf :size="22" />
          </span>
          <strong class="ten-thuong-hieu fs-4">NutriDaLat</strong>
        </RouterLink>

        <!-- Menu Điều Hướng Desktop -->
        <nav class="d-none d-lg-flex align-items-center gap-4" aria-label="Điều hướng chính">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="lien-ket-menu text-decoration-none fw-medium"
          >
            {{ muc.ten }}
          </RouterLink>
        </nav>

        <!-- Khối Tìm kiếm & Giỏ hàng & Điều khiển -->
        <div class="d-flex align-items-center gap-2 flex-shrink-0">
          <!-- Thanh tìm kiếm (Tìm sản phẩm) trên Desktop -->
          <form @submit.prevent="xuLyTimKiem" class="d-none d-md-flex align-items-center khung-tim-kiem">
            <div class="input-group input-group-sm">
              <input
                v-model="tuKhoaTimKiem"
                type="text"
                class="form-control o-nhap-tim-kiem"
                placeholder="Tìm sản phẩm..."
                aria-label="Tìm sản phẩm"
              />
              <button class="btn nut-tim-kiem" type="submit" aria-label="Tìm kiếm">
                <Search :size="16" />
              </button>
            </div>
          </form>

          <!-- Giỏ hàng -->
          <RouterLink
            to="/gio-hang"
            class="btn nut-gio-hang d-inline-flex align-items-center gap-2 py-2 px-3 position-relative"
            aria-label="Giỏ hàng"
          >
            <ShoppingBag :size="18" />
            <span class="d-none d-xl-inline">Giỏ hàng</span>
            <span class="badge rounded-pill huy-hieu-gio">{{ gioHangStore.tongSoLuong }}</span>
          </RouterLink>

          <!-- Nút điều hướng nội bộ nếu người dùng đã đăng nhập (ẩn hoàn toàn với khách bình thường) -->
          <div v-if="xacThucStore.daDangNhap" class="d-none d-lg-flex align-items-center gap-2">
            <RouterLink
              v-if="xacThucStore.laAdmin"
              to="/admin"
              class="btn nut-quan-tri d-inline-flex align-items-center gap-1 py-1 px-2 small"
            >
              <ShieldCheck :size="16" />
              <span>Admin</span>
            </RouterLink>
            <RouterLink
              v-else
              to="/nv"
              class="btn nut-quan-tri d-inline-flex align-items-center gap-1 py-1 px-2 small"
            >
              <User :size="16" />
              <span>Nhân viên</span>
            </RouterLink>
            <button
              type="button"
              class="btn btn-sm btn-outline-danger p-1"
              title="Đăng xuất"
              @click="dangXuat"
            >
              <LogOut :size="16" />
            </button>
          </div>

          <!-- Nút mở menu Mobile -->
          <button
            type="button"
            class="btn nut-menu-mobile d-lg-none p-2"
            :aria-expanded="moMenuDiDong"
            aria-label="Mở menu điều hướng"
            @click="moMenuDiDong = !moMenuDiDong"
          >
            <X v-if="moMenuDiDong" :size="22" />
            <Menu v-else :size="22" />
          </button>
        </div>
      </div>

      <!-- Menu Mobile -->
      <div v-if="moMenuDiDong" class="d-lg-none pt-3 pb-2 border-top mt-2">
        <!-- Ô tìm kiếm trên Mobile -->
        <form @submit.prevent="xuLyTimKiem" class="mb-3">
          <div class="input-group">
            <input
              v-model="tuKhoaTimKiem"
              type="text"
              class="form-control"
              placeholder="Tìm sản phẩm..."
            />
            <button class="btn btn-success" type="submit">
              <Search :size="18" />
            </button>
          </div>
        </form>

        <nav class="d-flex flex-column gap-2" aria-label="Menu di động">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="lien-ket-menu-mobile py-2 px-3 rounded text-decoration-none"
            @click="moMenuDiDong = false"
          >
            {{ muc.ten }}
          </RouterLink>

          <!-- Nút Admin cho Mobile nếu đã đăng nhập -->
          <div v-if="xacThucStore.daDangNhap" class="pt-2 border-top d-flex align-items-center justify-content-between px-2">
            <RouterLink
              :to="xacThucStore.laAdmin ? '/admin' : '/nv'"
              class="btn btn-sm btn-success"
              @click="moMenuDiDong = false"
            >
              Quản trị: {{ xacThucStore.nguoiDung?.hoTen || 'Nội bộ' }}
            </RouterLink>
            <button class="btn btn-sm btn-outline-danger" @click="dangXuat">
              Đăng xuất
            </button>
          </div>
        </nav>
      </div>
    </div>
  </header>
</template>

<style scoped>
/* Thanh cuộn có Shipper chạy theo trên đỉnh trang */
.thanh-cuon-chua-shipper {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: rgba(0, 0, 0, 0.05);
  z-index: 1050;
  pointer-events: none;
}

.thanh-tien-do-trang {
  height: 100%;
  background: linear-gradient(90deg, #A97A48 0%, #E5A93C 50%, #244F38 100%);
  transition: width 0.1s ease-out;
}

.shipper-chay-theo {
  position: absolute;
  top: -10px;
  width: 28px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: left 0.1s ease-out;
}

.emoji-shipper {
  font-size: 1.15rem;
  display: inline-block;
  animation: chayNhay 0.5s infinite alternate ease-in-out;
  filter: drop-shadow(0 2px 3px rgba(0, 0, 0, 0.25));
}

@keyframes chayNhay {
  0% { transform: translateY(0) rotate(-3deg); }
  100% { transform: translateY(-4px) rotate(4deg); }
}

/* Header */
.dau-trang {
  background-color: var(--mau-kem-sang);
  backdrop-filter: blur(8px);
  z-index: 1020;
  transition: background-color 0.3s ease, border-color 0.3s ease;
}

/* Logo */
.bieu-tuong-logo {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
  box-shadow: 0 2px 6px rgba(36, 79, 56, 0.2);
}

.ten-thuong-hieu {
  color: var(--mau-xanh-dam);
  font-family: inherit;
  letter-spacing: -0.5px;
}

/* Menu links */
.lien-ket-menu {
  color: var(--mau-chu-chinh);
  padding: 0.5rem 0.25rem;
  position: relative;
  transition: color 0.2s ease;
}

.lien-ket-menu:hover,
.lien-ket-menu.router-link-active {
  color: var(--mau-xanh-thong);
}

.lien-ket-menu::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background-color: var(--mau-nau-tra);
  transition: width 0.25s ease;
}

.lien-ket-menu:hover::after,
.lien-ket-menu.router-link-active::after {
  width: 100%;
}

/* Thanh tìm kiếm */
.khung-tim-kiem {
  width: 200px;
  transition: width 0.3s ease;
}

.khung-tim-kiem:focus-within {
  width: 240px;
}

.o-nhap-tim-kiem {
  border-radius: 20px 0 0 20px !important;
  border-color: #d1d5db;
  padding-left: 0.85rem;
  background-color: rgba(255, 255, 255, 0.8);
}

.o-nhap-tim-kiem:focus {
  border-color: var(--mau-xanh-thong);
  box-shadow: none;
  background-color: #ffffff;
}

.nut-tim-kiem {
  border-radius: 0 20px 20px 0 !important;
  background-color: var(--mau-xanh-thong);
  color: #ffffff;
  border: 1px solid var(--mau-xanh-thong);
  padding-right: 0.75rem;
}

.nut-tim-kiem:hover {
  background-color: var(--mau-xanh-dam);
  color: #ffffff;
}

/* Nút giỏ hàng */
.nut-gio-hang {
  background-color: transparent;
  color: var(--mau-chu-chinh);
  border: 1px solid rgba(36, 79, 56, 0.2);
  border-radius: 20px;
  transition: all 0.2s ease;
}

.nut-gio-hang:hover {
  background-color: var(--mau-xanh-thong);
  color: #ffffff;
  border-color: var(--mau-xanh-thong);
}

.huy-hieu-gio {
  background-color: #d9534f;
  color: #ffffff;
  font-size: 0.72rem;
  padding: 0.2em 0.55em;
}

/* Nút quản trị nội bộ */
.nut-quan-tri {
  background-color: #e2e8f0;
  color: #334155;
  border-radius: 6px;
  font-weight: 500;
}

.nut-quan-tri:hover {
  background-color: #cbd5e1;
}

/* Menu Mobile */
.nut-menu-mobile {
  border: 1px solid #d1d5db;
  color: var(--mau-chu-chinh);
  border-radius: 8px;
}

.lien-ket-menu-mobile {
  color: var(--mau-chu-chinh);
  font-weight: 500;
  transition: background-color 0.2s;
}

.lien-ket-menu-mobile:hover,
.lien-ket-menu-mobile.router-link-active {
  background-color: rgba(36, 79, 56, 0.1);
  color: var(--mau-xanh-thong);
}

/* Hỗ trợ chế độ tối Dark Mode tự động */
:global([data-theme="dark"]) .dau-trang {
  background-color: #17211b !important;
  border-bottom-color: #27372d !important;
}

:global([data-theme="dark"]) .ten-thuong-hieu {
  color: #f8f5ec !important;
}

:global([data-theme="dark"]) .lien-ket-menu {
  color: #e2e8f0 !important;
}

:global([data-theme="dark"]) .lien-ket-menu:hover,
:global([data-theme="dark"]) .lien-ket-menu.router-link-active {
  color: #e5a93c !important;
}

:global([data-theme="dark"]) .o-nhap-tim-kiem {
  background-color: #223027 !important;
  color: #f8f5ec !important;
  border-color: #384b3e !important;
}

:global([data-theme="dark"]) .nut-gio-hang {
  color: #f8f5ec !important;
  border-color: #384b3e !important;
}
</style>
