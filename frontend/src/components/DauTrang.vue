<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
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

const tuKhoaTimKiem = ref('')
function xuLyTimKiem() {
  const tuKhoa = tuKhoaTimKiem.value.trim()
  if (tuKhoa) {
    router.push({ path: '/san-pham', query: { tuKhoa } })
    moMenuDiDong.value = false
  }
}

const danhSachDieuHuong = [
  { ten: 'Về chúng tôi', duongDan: '/gioi-thieu' },
  { ten: 'Sản phẩm', duongDan: '/san-pham' },
  { ten: 'Đại lý', duongDan: '/dai-ly' },
  { ten: 'Cẩm nang', duongDan: '/blog' },
  { ten: 'Liên hệ', duongDan: '/lien-he' },
]

function dangXuat() {
  xacThucStore.dangXuat()
  router.push('/')
}
</script>

<template>
  <header class="dau-trang border-bottom sticky-top">
    <div class="container py-2 py-lg-3">
      <div class="d-flex align-items-center justify-content-between gap-3">
        <RouterLink to="/" class="thuong-hieu thuong-hieu-chuan text-decoration-none flex-shrink-0" aria-label="NutriDaLat – Trang chủ">
          <LogoNutriDaLat bien-the="dau-trang" an-mo-ta />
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
            :aria-label="gioHangStore.tongSoLuong ? 'Giỏ hàng, ' + gioHangStore.tongSoLuong + ' sản phẩm' : 'Giỏ hàng'"
          >
            <ShoppingBag :size="18" />
            <span class="d-none d-xl-inline">Giỏ hàng</span>
            <span v-if="gioHangStore.tongSoLuong" class="badge rounded-pill huy-hieu-gio">{{ gioHangStore.tongSoLuong }}</span>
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
            <RouterLink to="/ho-so-ca-nhan" class="btn btn-sm btn-outline-success py-1 px-2">Hồ sơ</RouterLink>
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
            :aria-label="moMenuDiDong ? 'Đóng menu điều hướng' : 'Mở menu điều hướng'"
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
              aria-label="Tìm sản phẩm"
            />
            <button class="btn btn-success" type="submit" aria-label="Tìm kiếm">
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
            <RouterLink to="/ho-so-ca-nhan" class="btn btn-sm btn-outline-success" @click="moMenuDiDong = false">Hồ sơ</RouterLink>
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
/* Header */
.dau-trang {
  background-color: var(--mau-kem-sang);
  backdrop-filter: blur(8px);
  z-index: 1020;
  transition: background-color 0.3s ease, border-color 0.3s ease;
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

.huy-hieu-gio {
  background-color: var(--nen-phu);
  color: var(--nhan-cua-hang);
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

@media (min-width: 992px) and (max-width: 1199px) { .dau-trang nav { gap:.65rem !important; } .khung-tim-kiem { max-width:115px; } }

.thuong-hieu-chuan { display: block; padding: 9px; }
@media (min-width: 1400px) { .thuong-hieu-chuan { padding: 19.5px; } }
@media (min-width: 576px) and (max-width: 1199px) {
  .dau-trang .khung-tim-kiem { max-width: 132px; }
  .dau-trang nav { gap: .7rem !important; }
}
@media (max-width: 375px) {
  .dau-trang .container > div { gap: .5rem !important; }
  .thuong-hieu-chuan { padding-inline: 5px; }
}
</style>
