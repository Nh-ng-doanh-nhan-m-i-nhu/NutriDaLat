<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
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
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'

const gioHangStore = useGioHangStore()
const xacThucStore = useXacThucStore()
const router = useRouter()
const route = useRoute()
const khach = useTaiKhoanKhachStore()
const lienKetTaiKhoan = computed(() => ({ name: 'tai-khoan-khach-hang', query:
  !khach.daDangNhap && route.name !== 'tai-khoan-khach-hang' ? { redirect: route.query.token ? route.path : route.fullPath } : {},
}))

onMounted(() => {
  if (khach.token && !khach.daDangNhap && route.name !== 'tai-khoan-khach-hang') khach.taiHoSo().catch(() => {})
})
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
        <nav class="d-none d-xl-flex align-items-center gap-2 gap-xxl-3" aria-label="Điều hướng chính">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="lien-ket-menu text-decoration-none fw-medium"
          >
            {{ muc.ten }}
          </RouterLink>
        </nav>

        <div class="d-flex align-items-center gap-2">
          <!-- Nút điều hướng nội bộ nếu người dùng đã đăng nhập (ẩn hoàn toàn với khách bình thường) -->
          <div v-if="xacThucStore.daDangNhap" class="d-none d-xl-flex align-items-center gap-2">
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
            class="btn nut-menu-mobile d-xl-none p-2"
            :aria-expanded="moMenuDiDong"
            :aria-label="moMenuDiDong ? 'Đóng menu điều hướng' : 'Mở menu điều hướng'"
            @click="moMenuDiDong = !moMenuDiDong"
          >
            <X v-if="moMenuDiDong" :size="22" />
            <Menu v-else :size="22" />
          </button>
        </div>
      </div>
      <div class="tien-ich-cua-hang" aria-label="Tiện ích cửa hàng">
        <form @submit.prevent="xuLyTimKiem" class="d-flex align-items-center khung-tim-kiem">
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

        <div class="lien-ket-khach">
        <RouterLink :to="lienKetTaiKhoan" class="btn tien-ich-khach">
            <User :size="17" aria-hidden="true" />
            <span>{{ khach.daDangNhap ? 'Tài khoản' : 'Đăng nhập / Đăng ký' }}</span>
        </RouterLink>
        <RouterLink :to="khach.daDangNhap ? '/don-hang-cua-toi' : '/tra-cuu-don-hang'" class="btn tien-ich-khach">
            {{ khach.daDangNhap ? 'Lịch sử mua' : 'Tra cứu đơn hàng' }}
        </RouterLink>
        </div>
        <!-- Giỏ hàng -->
        <RouterLink
            to="/gio-hang"
            class="btn nut-gio-hang d-inline-flex align-items-center gap-2 py-2 px-3 position-relative"
            :aria-label="gioHangStore.tongSoLuong ? 'Giỏ hàng, ' + gioHangStore.tongSoLuong + ' sản phẩm' : 'Giỏ hàng'"
          >
            <ShoppingBag :size="18" />
            <span class="d-none d-sm-inline">Giỏ hàng</span>
            <span v-if="gioHangStore.tongSoLuong" class="badge rounded-pill huy-hieu-gio">{{ gioHangStore.tongSoLuong }}</span>
        </RouterLink>

      </div>

      <!-- Menu Mobile -->
      <div v-if="moMenuDiDong" class="d-xl-none pt-3 pb-2 border-top mt-2">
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

@media (min-width: 1200px) { .khung-tim-kiem { max-width: 136px; } }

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
.tien-ich-cua-hang { display: flex; flex-wrap: wrap; align-items: center; justify-content: center; gap: .35rem .75rem; padding-top: .48rem; }
.tien-ich-cua-hang .khung-tim-kiem { max-width: 15rem; flex: 1 1 13rem; }
.lien-ket-khach { display: flex; align-items: center; gap: .25rem; }
.tien-ich-khach { display: inline-flex; align-items: center; gap: .34rem; color: var(--mau-xanh-dam); font-size: .84rem; border-radius: 999px; padding: .48rem .62rem; }
.tien-ich-khach:hover, .tien-ich-khach.router-link-exact-active { background: var(--nen-the); color: var(--bs-emphasis-color); }
.tien-ich-khach:focus-visible { outline: 2px solid #b89154; outline-offset: 2px; }
@media (max-width: 575.98px) { .tien-ich-cua-hang { gap: .3rem .35rem; } .tien-ich-cua-hang .khung-tim-kiem { flex-basis: 100%; max-width: none; } }
</style>
