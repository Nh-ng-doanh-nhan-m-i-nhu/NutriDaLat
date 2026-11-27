import { createRouter, createWebHistory } from 'vue-router'
import TrangChu from '@/views/TrangChu.vue'
import DanhSachSanPham from '@/views/DanhSachSanPham.vue'
import ChiTietSanPham from '@/views/ChiTietSanPham.vue'
import GioHang from '@/views/GioHang.vue'
import ThanhToan from '@/views/ThanhToan.vue'
import KetQuaDatHang from '@/views/KetQuaDatHang.vue'
import GioiThieu from '@/views/GioiThieu.vue'
import LienHe from '@/views/LienHe.vue'
import DaiLy from '@/views/DaiLy.vue'
import BlogDacSan from '@/views/BlogDacSan.vue'
import DangNhapAdmin from '@/views/DangNhapAdmin.vue'
import QuanTriDonHang from '@/views/QuanTriDonHang.vue'
import DoiMatKhauBatBuoc from '@/views/DoiMatKhauBatBuoc.vue'
import HoSoCaNhan from '@/views/HoSoCaNhan.vue'
import { useXacThucStore } from '@/stores/xacThuc'

const routes = [
  {
    path: '/',
    name: 'trang-chu',
    component: TrangChu,
    meta: { tieuDe: 'NutriDaLat – Quà tặng & Đặc sản Đà Lạt' },
  },
  {
    path: '/san-pham',
    name: 'san-pham',
    component: DanhSachSanPham,
    meta: { tieuDe: 'Đặc sản Đà Lạt — NutriDaLat' },
  },
  {
    path: '/san-pham/:slug',
    name: 'chi-tiet-san-pham',
    component: ChiTietSanPham,
    meta: { tieuDe: 'Chi tiết sản phẩm — NutriDaLat' },
  },
  {
    path: '/gio-hang',
    name: 'gio-hang',
    component: GioHang,
    meta: { tieuDe: 'Giỏ hàng — NutriDaLat' },
  },
  {
    path: '/thanh-toan',
    name: 'thanh-toan',
    component: ThanhToan,
    meta: { tieuDe: 'Đặt hàng COD — NutriDaLat' },
  },
  {
    path: '/tra-cuu-don-hang',
    name: 'tra-cuu-don-hang',
    component: KetQuaDatHang,
    meta: { tieuDe: 'Tra cứu phiếu giao hàng (Bill) — NutriDaLat' },
  },
  {
    path: '/gioi-thieu',
    name: 'gioi-thieu',
    component: GioiThieu,
    meta: { tieuDe: 'Giới thiệu thương hiệu — NutriDaLat' },
  },
  {
    path: '/dai-ly',
    name: 'dai-ly',
    component: DaiLy,
    meta: { tieuDe: 'Chính sách Đại lý & Nhà phân phối — NutriDaLat' },
  },
  {
    path: '/blog',
    alias: ['/bai-viet', '/cam-nang'],
    name: 'blog',
    component: BlogDacSan,
    meta: { tieuDe: 'Cẩm nang đặc sản Đà Lạt — NutriDaLat' },
  },
  {
    path: '/lien-he',
    name: 'lien-he',
    component: LienHe,
    meta: { tieuDe: 'Liên hệ & CSKH — NutriDaLat' },
  },
  {
    path: '/login',
    alias: ['/quan-tri/dang-nhap'],
    name: 'dang-nhap',
    component: DangNhapAdmin,
    meta: { tieuDe: 'Đăng nhập hệ thống — NutriDaLat' },
  },
  {
    path: '/doi-mat-khau',
    name: 'doi-mat-khau-bat-buoc',
    component: DoiMatKhauBatBuoc,
    meta: { tieuDe: 'Đổi mật khẩu — NutriDaLat', chiCanDangNhap: true },
  },
  {
    path: '/ho-so-ca-nhan',
    name: 'ho-so-ca-nhan',
    component: HoSoCaNhan,
    meta: { tieuDe: 'Hồ sơ cá nhân — NutriDaLat', chiCanDangNhap: true },
  },
  {
    path: '/admin',
    alias: ['/admin/don-hang', '/quan-tri/don-hang'],
    name: 'quan-tri-admin',
    component: QuanTriDonHang,
    meta: { tieuDe: 'Cổng Quản Trị Hệ Thống — NutriDaLat', vaiTro: 'ADMIN' },
  },
  {
    path: '/nv',
    alias: ['/nv/don-hang'],
    name: 'quan-tri-nhan-vien',
    component: QuanTriDonHang,
    meta: { tieuDe: 'Cổng Nghiệp Vụ Nhân Viên — NutriDaLat' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach((to) => {
  const xacThuc = useXacThucStore()
  if (to.name === 'doi-mat-khau-bat-buoc') {
    if (!xacThuc.daDangNhap) return { name: 'dang-nhap' }
    return true
  }
  if (xacThuc.daDangNhap && xacThuc.nguoiDung?.doiMatKhauLanDau) {
    return { name: 'doi-mat-khau-bat-buoc' }
  }
  if (to.meta.chiCanDangNhap && !xacThuc.daDangNhap) return { name: 'dang-nhap' }
  return true
})

router.afterEach((to) => {
  if (to.meta?.tieuDe) {
    document.title = to.meta.tieuDe
  }
})

export default router
