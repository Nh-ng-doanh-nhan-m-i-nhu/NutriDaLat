<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import DangNhapAdmin from '@/views/DangNhapAdmin.vue'
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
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
const lienKetTaiKhoan = computed(() => {
  if (khach.daDangNhap) return '/tai-khoan'
  if (xacThucStore.duongDanNoiBo) return xacThucStore.duongDanNoiBo
  return null
})
const nhanTaiKhoan = computed(() => khach.daDangNhap ? 'Tài khoản' :
  xacThucStore.daDangNhap ? 'Khu vực làm việc' : 'Đăng nhập hoặc đăng ký')
const moMenuDiDong = ref(false)
const moDangNhap = ref(route.name === 'dang-nhap' || route.query.dangNhap === '1')
const nutTaiKhoan = ref(null)
const vungDiDong = ref(null)
const bangTaiKhoan = ref(null)
const mediaDiDong = window.matchMedia('(max-width: 767.98px)')
const laDiDong = ref(mediaDiDong.matches)
let nutMo = null
const dichDangNhap = computed(() => {
  if (route.name === 'dang-nhap') return typeof route.query.redirect === 'string' ? route.query.redirect : undefined
  if (['/gio-hang', '/thanh-toan'].includes(route.path) && !route.query.token) return route.path
  return undefined
})

watch(() => route.fullPath, () => {
  nutMo = null
  moDangNhap.value = route.name === 'dang-nhap' || route.query.dangNhap === '1'
})
watch(moDangNhap, (mo) => { if (mo) moMenuDiDong.value = false })

async function dongDangNhap(traTieuDiem = true) {
  const nutCanFocus = nutMo
  nutMo = null
  moDangNhap.value = false
  if (!traTieuDiem) return

  if (route.name === 'dang-nhap') {
    const duongDan = ['/gio-hang', '/thanh-toan'].includes(dichDangNhap.value) ? dichDangNhap.value : '/'
    await router.replace(duongDan)
  } else if (route.query.dangNhap === '1') {
    const { dangNhap, ...query } = route.query
    await router.replace({ path: route.path, query, hash: route.hash })
  }
  await nextTick()
  const nut = nutCanFocus?.isConnected ? nutCanFocus : nutTaiKhoan.value
  nut?.focus({ preventScroll: true })
}

function moBangDangNhap(nut) {
  nutMo = nut
  moDangNhap.value = true
}

function batTatDangNhap() {
  if (moDangNhap.value) dongDangNhap()
  else moBangDangNhap(nutTaiKhoan.value)
}

function dongKhiNhanBenNgoai(event) {
  if (!moDangNhap.value) return
  const duongDan = event.composedPath()
  if ([bangTaiKhoan.value, nutTaiKhoan.value, nutMo].some(nut => nut && duongDan.includes(nut))) return
  dongDangNhap()
}

function dongBangEscape(event) {
  if (moDangNhap.value && event.key === 'Escape' && !event.defaultPrevented) {
    event.preventDefault()
    dongDangNhap()
  }
}

function capNhatCheDo(event) {
  laDiDong.value = event.matches
}

onMounted(() => {
  mediaDiDong.addEventListener('change', capNhatCheDo)
  document.addEventListener('click', dongKhiNhanBenNgoai)
  document.addEventListener('keydown', dongBangEscape)
})
onUnmounted(() => {
  mediaDiDong.removeEventListener('change', capNhatCheDo)
  document.removeEventListener('click', dongKhiNhanBenNgoai)
  document.removeEventListener('keydown', dongBangEscape)
})
defineExpose({ moBangDangNhap })

const tuKhoaTimKiem = ref('')
function xuLyTimKiem() {
  const tuKhoa = tuKhoaTimKiem.value.trim()
  if (tuKhoa) {
    router.push({ path: '/san-pham', query: { tuKhoa } })
    moMenuDiDong.value = false
  }
}

const danhSachDieuHuong = computed(() => [
  { ten: 'Về chúng tôi', duongDan: '/gioi-thieu' },
  { ten: 'Sản phẩm', duongDan: '/san-pham' },
  { ten: 'Đại lý', duongDan: '/dai-ly' },
  { ten: 'Cẩm nang', duongDan: '/blog' },
  { ten: 'Liên hệ', duongDan: '/lien-he' },
  khach.daDangNhap ? { ten: 'Đơn hàng của tôi', duongDan: '/don-hang-cua-toi' }
    : { ten: 'Tra cứu đơn hàng', duongDan: '/tra-cuu-don-hang' },
])

function dangXuat() {
  xacThucStore.dangXuat()
  router.push('/')
}
</script>

<template>
  <header class="dau-trang border-bottom sticky-top">
    <div class="container py-2 py-lg-3">
      <div class="hang-dau-trang">
        <RouterLink to="/" class="thuong-hieu thuong-hieu-chuan text-decoration-none flex-shrink-0" aria-label="NutriDaLat – Trang chủ">
          <LogoNutriDaLat bien-the="dau-trang" an-mo-ta />
        </RouterLink>

        <!-- Menu Điều Hướng Desktop -->
        <nav class="d-none d-xl-flex align-items-center dieu-huong-desktop" aria-label="Điều hướng chính">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="lien-ket-menu text-decoration-none fw-medium"
          >
            {{ muc.ten }}
          </RouterLink>
        </nav>

        <div class="tien-ich-cua-hang" aria-label="Tiện ích cửa hàng">
          <form class="khung-tim-kiem" role="search" @submit.prevent="xuLyTimKiem">
            <div class="input-group input-group-sm">
              <input v-model="tuKhoaTimKiem" type="search" class="form-control o-nhap-tim-kiem"
                placeholder="Tìm sản phẩm…" aria-label="Tìm sản phẩm" />
              <button class="btn nut-tim-kiem" type="submit" aria-label="Tìm kiếm"><Search :size="16" /></button>
            </div>
          </form>
          <div class="neo-tai-khoan">
            <RouterLink v-if="lienKetTaiKhoan" :to="lienKetTaiKhoan" class="btn nut-tai-khoan"
              :aria-label="nhanTaiKhoan" :title="nhanTaiKhoan">
              <User :size="19" aria-hidden="true" />
            </RouterLink>
            <button v-else ref="nutTaiKhoan" type="button" class="btn nut-tai-khoan" :aria-label="nhanTaiKhoan"
              :title="nhanTaiKhoan" :aria-expanded="moDangNhap" aria-controls="bang-dang-nhap" @click="batTatDangNhap">
              <User :size="19" aria-hidden="true" />
            </button>
            <Teleport v-if="moDangNhap && !lienKetTaiKhoan && (!laDiDong || vungDiDong)"
              :to="vungDiDong" :disabled="!laDiDong">
              <div ref="bangTaiKhoan" class="vung-dang-nhap">
                <DangNhapAdmin :redirect="dichDangNhap" @dong="dongDangNhap" />
              </div>
            </Teleport>
          </div>
          <RouterLink to="/gio-hang" class="btn nut-gio-hang"
            :aria-label="gioHangStore.tongSoLuong ? 'Giỏ hàng, ' + gioHangStore.tongSoLuong + ' sản phẩm' : 'Giỏ hàng'">
            <ShoppingBag :size="18" aria-hidden="true" />
            <span class="d-none d-xxl-inline">Giỏ hàng</span>
            <span v-if="gioHangStore.tongSoLuong" class="badge rounded-pill huy-hieu-gio">{{ gioHangStore.tongSoLuong }}</span>
          </RouterLink>
          <!-- Nút điều hướng nội bộ nếu người dùng đã đăng nhập (ẩn hoàn toàn với khách bình thường) -->
          <div v-if="xacThucStore.daDangNhap" class="d-none d-xxl-flex align-items-center gap-2">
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
            :class="{ 'd-xl-none': !xacThucStore.daDangNhap }" class="btn nut-menu-mobile d-xxl-none p-2"
            :aria-expanded="moMenuDiDong"
            :aria-label="moMenuDiDong ? 'Đóng menu điều hướng' : 'Mở menu điều hướng'"
            @click="moMenuDiDong = !moMenuDiDong"
          >
            <X v-if="moMenuDiDong" :size="22" />
            <Menu v-else :size="22" />
          </button>
        </div>
      </div>

      <div ref="vungDiDong" class="vung-tai-khoan-di-dong"></div>

      <!-- Menu Mobile -->
      <div v-if="moMenuDiDong" class="d-xxl-none pt-3 pb-2 border-top mt-2">
        <nav class="d-flex flex-column gap-2" aria-label="Menu thu gọn">
          <RouterLink
            v-for="muc in danhSachDieuHuong"
            :key="muc.duongDan"
            :to="muc.duongDan"
            class="d-xl-none lien-ket-menu-mobile py-2 px-3 rounded text-decoration-none"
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
.neo-tai-khoan { position: relative; flex: 0 0 auto; }
.vung-dang-nhap {
  position: absolute;
  inset-block-start: calc(100% + .5rem);
  inset-inline-end: 0;
  width: min(350px, calc(100vw - 1.5rem));
  z-index: 1;
}
@media (max-width: 767.98px) {
  .vung-tai-khoan-di-dong .vung-dang-nhap {
    position: static;
    width: 100%;
    margin-block-start: .75rem;
  }
}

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

.hang-dau-trang { display: flex; align-items: center; justify-content: space-between; gap: clamp(.25rem, 1.1vw, 1rem); }
.dieu-huong-desktop { gap: clamp(.28rem, .65vw, .8rem); white-space: nowrap; font-size: .9rem; }
.thuong-hieu-chuan { display: block; }
.thuong-hieu-chuan :deep(.logo-dau-trang) { width: clamp(88px, 12vw, 175px); }
.tien-ich-cua-hang { display: flex; flex: 0 1 auto; min-width: 0; align-items: center; gap: clamp(.25rem, .65vw, .65rem); }
.khung-tim-kiem { width: clamp(78px, 14vw, 208px); min-width: 0; flex-shrink: 1; }
.nut-tai-khoan, .nut-gio-hang { display: inline-flex; align-items: center; justify-content: center; gap: .4rem; flex: 0 0 auto; min-height: 36px; min-width: 36px; padding: .35rem .5rem; }
.nut-tai-khoan { color: var(--mau-chu-chinh); border: 1px solid rgba(36, 79, 56, .2); border-radius: 50%; }
.nut-tai-khoan:hover, .nut-tai-khoan.router-link-exact-active { background: var(--nen-the); color: var(--bs-emphasis-color); }
.nut-tai-khoan:focus-visible, .nut-gio-hang:focus-visible { outline: 2px solid #b89154; outline-offset: 2px; }
.nut-menu-mobile { flex-shrink: 0; }
@media (max-width: 575.98px) {
  .tien-ich-cua-hang { flex: 1 1 auto; justify-content: flex-end; }
  .khung-tim-kiem { flex: 1 1 auto; width: auto; max-width: 9rem; }
  .o-nhap-tim-kiem { padding-inline: .45rem; }
  .nut-tim-kiem { padding-inline: .38rem; }
  .huy-hieu-gio { position: absolute; top: -5px; right: -6px; }
}
</style>
