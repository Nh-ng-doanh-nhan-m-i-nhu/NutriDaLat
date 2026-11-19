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
  Sun,
  Moon,
  Sparkles,
} from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'
import { useXacThucStore } from '@/stores/xacThuc'

const gioHangStore = useGioHangStore()
const xacThucStore = useXacThucStore()
const router = useRouter()
const moMenuDiDong = ref(false)

// Chế độ Giao diện Sáng / Tối (Theme Mode)
const cheDoToi = ref(false)
const tienDoCuon = ref(0)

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
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem('nutridalat_theme', laToi ? 'dark' : 'light')
    }
  }
}

function chuyenTheme() {
  apDungTheme(!cheDoToi.value)
}

onMounted(() => {
  if (typeof localStorage !== 'undefined') {
    const themeLuu = localStorage.getItem('nutridalat_theme')
    if (themeLuu === 'dark') {
      apDungTheme(true)
    } else {
      apDungTheme(false)
    }
  }
  window.addEventListener('scroll', capNhatTienDoCuon, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', capNhatTienDoCuon)
})

const danhSachDieuHuong = [
  { ten: 'Trang chủ', duongDan: '/' },
  { ten: 'Sản phẩm đặc sản', duongDan: '/san-pham' },
  { ten: 'Giới thiệu', duongDan: '/gioi-thieu' },
  { ten: 'Tra cứu đơn hàng', duongDan: '/tra-cuu-don-hang' },
  { ten: 'Liên hệ', duongDan: '/lien-he' },
]

function dangXuat() {
  xacThucStore.dangXuat()
  router.push('/')
}
</script>

<template>
  <!-- Thanh tiến trình cuộn trang trên cùng -->
  <div class="thanh-tien-do-trang" :style="{ width: tienDoCuon + '%' }"></div>

  <!-- Thanh thông điệp đỉnh trang mang phong vị Đà Lạt -->
  <aside class="thanh-thong-diep-dinh py-1 text-white small position-relative z-3">
    <div class="container d-flex align-items-center justify-content-between">
      <div class="d-none d-md-flex align-items-center gap-2">
        <span class="cham-sang-da-quy"></span>
        <span>Cao nguyên LangBiang 1.500m • Tinh hoa đặc sản đóng gói chính gốc</span>
      </div>
      <div class="mx-auto mx-md-0 d-flex align-items-center gap-3">
        <span>Giao COD toàn quốc • Kiểm tra Bill minh bạch</span>
        <RouterLink to="/tra-cuu-don-hang" class="lien-ket-vang fw-semibold">
          Tra cứu đơn hàng
        </RouterLink>
      </div>
    </div>
  </aside>

  <header class="dau-trang border-bottom sticky-top">
    <div class="container py-3">
      <div class="d-flex align-items-center justify-content-between gap-3">
        <RouterLink to="/" class="d-flex align-items-center gap-2 thuong-hieu text-decoration-none">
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

        <nav class="d-none d-lg-flex align-items-center gap-4" aria-label="Điều hướng chính">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="lien-ket-menu text-decoration-none"
          >
            {{ muc.ten }}
          </RouterLink>
        </nav>

        <div class="d-flex align-items-center gap-2">
          <!-- Nút chuyển đổi Giao diện Sáng / Tối -->
          <button
            type="button"
            class="btn nut-phu nut-chuyen-theme p-2 d-inline-flex align-items-center justify-content-center"
            :title="cheDoToi ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối (Đêm Đà Lạt)'"
            aria-label="Chuyển chế độ Sáng / Tối"
            @click="chuyenTheme"
          >
            <Sun v-if="cheDoToi" :size="18" class="text-warning" />
            <Moon v-else :size="18" class="text-secondary" />
          </button>

          <!-- Giỏ hàng -->
          <RouterLink
            to="/gio-hang"
            class="btn nut-phu d-inline-flex align-items-center gap-2 py-2 px-3 position-relative"
            aria-label="Giỏ hàng"
          >
            <ShoppingBag :size="18" />
            <span class="d-none d-sm-inline">Giỏ hàng</span>
            <span class="badge rounded-pill huy-hieu-gio">{{ gioHangStore.tongSoLuong }}</span>
          </RouterLink>

          <!-- VỚI KHÁCH HÀNG: TUYỆT ĐỐI KHÔNG HIỂN THỊ MỤC QUẢN TRỊ KHI CHƯA ĐĂNG NHẬP -->
          <!-- CHỈ KHI ĐÃ ĐĂNG NHẬP: Mới hiển thị cổng điều hướng theo đúng vai trò -->
          <div v-if="xacThucStore.daDangNhap" class="d-none d-md-flex align-items-center gap-2">
            <!-- Nếu là Admin: chuyển sang /admin -->
            <RouterLink
              v-if="xacThucStore.laAdmin"
              to="/admin"
              class="btn nut-chinh d-inline-flex align-items-center gap-2 py-2 px-3"
            >
              <ShieldCheck :size="18" />
              <span>Admin: {{ xacThucStore.nguoiDung?.hoTen || 'Quản trị' }}</span>
            </RouterLink>

            <!-- Nếu là Nhân viên: chuyển sang /nv -->
            <RouterLink
              v-else
              to="/nv"
              class="btn nut-chinh d-inline-flex align-items-center gap-2 py-2 px-3"
            >
              <User :size="18" />
              <span>NV: {{ xacThucStore.nguoiDung?.hoTen || 'Nhân viên' }}</span>
            </RouterLink>

            <button
              type="button"
              class="btn btn-outline-danger py-2 px-2"
              title="Đăng xuất"
              @click="dangXuat"
            >
              <LogOut :size="18" />
            </button>
          </div>

          <button
            type="button"
            class="btn nut-phu d-lg-none p-2"
            :aria-expanded="moMenuDiDong"
            aria-label="Mở menu điều hướng"
            @click="moMenuDiDong = !moMenuDiDong"
          >
            <X v-if="moMenuDiDong" :size="20" />
            <Menu v-else :size="20" />
          </button>
        </div>
      </div>

      <!-- Menu di động -->
      <nav
        v-if="moMenuDiDong"
        class="d-lg-none mt-3 pt-3 border-top d-flex flex-column gap-2"
        aria-label="Điều hướng di động"
      >
        <RouterLink
          v-for="muc in danhSachDieuHuong"
          :key="muc.duongDan"
          :to="muc.duongDan"
          class="py-2 lien-ket-menu text-decoration-none"
          @click="moMenuDiDong = false"
        >
          {{ muc.ten }}
        </RouterLink>

        <!-- Nếu đã đăng nhập: Hiển thị cổng tương ứng trong menu mobile -->
        <template v-if="xacThucStore.daDangNhap">
          <hr class="my-1" />
          <RouterLink
            :to="xacThucStore.laAdmin ? '/admin' : '/nv'"
            class="py-2 lien-ket-menu text-decoration-none fw-bold text-success"
            @click="moMenuDiDong = false"
          >
            {{ xacThucStore.laAdmin ? 'Cổng Quản trị Admin' : 'Cổng Nghiệp vụ Nhân viên' }}
          </RouterLink>
          <a
            href="#"
            class="py-2 text-danger text-decoration-none"
            @click.prevent="dangXuat(); moMenuDiDong = false"
          >
            Đăng xuất ({{ xacThucStore.nguoiDung?.hoTen }})
          </a>
        </template>
      </nav>
    </div>
  </header>
</template>

<style scoped>
.thanh-thong-diep-dinh {
  background: linear-gradient(90deg, #193b29 0%, #244f38 50%, #4b384c 100%);
  font-size: 0.8rem;
  letter-spacing: 0.3px;
}

.cham-sang-da-quy {
  width: 7px;
  height: 7px;
  background-color: var(--mau-vang-da-quy);
  border-radius: 50%;
  box-shadow: 0 0 8px var(--mau-vang-da-quy);
  display: inline-block;
}

.lien-ket-vang {
  color: var(--mau-vang-da-quy) !important;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.lien-ket-vang:hover {
  color: #ffd782 !important;
}

.dau-trang {
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.bieu-tuong-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: var(--bo-goc-nho);
  background-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
}

.ten-thuong-hieu {
  color: var(--mau-xanh-thong);
  font-size: 1.25rem;
  line-height: 1.2;
}

.slogan-nho {
  color: var(--mau-chu-phu);
  font-size: 0.75rem;
}

.lien-ket-menu {
  color: var(--mau-chu-chinh);
  font-weight: 500;
  transition: color 0.2s ease;
}

.lien-ket-menu:hover,
.router-link-active {
  color: var(--mau-xanh-thong);
}

.huy-hieu-gio {
  background-color: var(--mau-xanh-thong);
  color: var(--mau-trang);
  font-size: 0.75rem;
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
  font-weight: 500;
}

.nut-chinh:hover {
  background-color: var(--mau-xanh-dam);
  border-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

.nut-phu {
  background-color: var(--mau-kem-sang);
  border-color: var(--mau-vien);
  color: var(--mau-chu-chinh);
  font-weight: 500;
}

.nut-phu:hover {
  background-color: #ede7d8;
  color: var(--mau-chu-chinh);
}
</style>
