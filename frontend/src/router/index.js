import { createRouter, createWebHistory } from 'vue-router'
import TrangChu from '@/views/TrangChu.vue'
import TrangDangPhatTrien from '@/views/TrangDangPhatTrien.vue'

const routes = [
  {
    path: '/',
    name: 'trang-chu',
    component: TrangChu,
    meta: { tieuDe: 'Trang chủ — NutriDaLat' },
  },
  {
    path: '/san-pham',
    name: 'san-pham',
    component: TrangDangPhatTrien,
    meta: {
      tieuDe: 'Sản phẩm — NutriDaLat',
      tenPhanHe: 'Danh mục & Sản phẩm (FR-001 đến FR-007)',
      giaiDoan: 'Giai đoạn 4 & 6 (nối API PostgreSQL thật)',
    },
  },
  {
    path: '/gio-hang',
    name: 'gio-hang',
    component: TrangDangPhatTrien,
    meta: {
      tieuDe: 'Giỏ hàng & Đặt COD — NutriDaLat',
      tenPhanHe: 'Giỏ hàng, Đặt COD & Bill QR (FR-008 đến FR-017)',
      giaiDoan: 'Giai đoạn 5 & 6 (nối API Hybrid Geoapify & Quote Token)',
    },
  },
  {
    path: '/lien-he',
    name: 'lien-he',
    component: TrangDangPhatTrien,
    meta: {
      tieuDe: 'Liên hệ — NutriDaLat',
      tenPhanHe: 'Liên hệ & Hỗ trợ khách hàng (FR-018, FR-019)',
      giaiDoan: 'Giai đoạn 5 & 6',
    },
  },
  {
    path: '/quan-tri/dang-nhap',
    name: 'quan-tri-dang-nhap',
    component: TrangDangPhatTrien,
    meta: {
      tieuDe: 'Đăng nhập quản trị — NutriDaLat',
      tenPhanHe: 'Cổng quản trị nội bộ & RBAC (FR-023 đến FR-051)',
      giaiDoan: 'Giai đoạn 4 & 6 (xác thực Spring Security)',
    },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.afterEach((to) => {
  if (to.meta?.tieuDe) {
    document.title = to.meta.tieuDe
  }
})

export default router
