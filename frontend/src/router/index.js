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
import QuanTriDonHang from '@/views/QuanTriDonHang.vue'
import DoiMatKhauBatBuoc from '@/views/DoiMatKhauBatBuoc.vue'
import DangNhapAdmin from '@/views/DangNhapAdmin.vue'
import { quyetDinhTrangDangNhap } from './phienDangNhap'
export { dichDenKhach, dichDenNoiBo } from './phienDangNhap'
import { useXacThucStore } from '@/stores/xacThuc'
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'
import TaiKhoanKhachHang from '@/views/TaiKhoanKhachHang.vue'
import DonHangCuaToi from '@/views/DonHangCuaToi.vue'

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
    beforeEnter: to => to.query.thanhToan !== 'vietqr' || {
      name: 'tra-cuu-don-hang', query: { token: typeof to.query.token === 'string' ? to.query.token : undefined },
    },
    meta: { tieuDe: 'Thanh toán — NutriDaLat' },
  },
  {
    path: '/thanh-toan/vietqr',
    name: 'thanh-toan-vietqr',
    redirect: to => ({ name: 'tra-cuu-don-hang', query: { token: typeof to.query.token === 'string' ? to.query.token : undefined } }),
    meta: { tieuDe: 'Thanh toán VietQR — NutriDaLat' },
  },
  {
    path: '/tra-cuu-don-hang',
    name: 'tra-cuu-don-hang',
    component: KetQuaDatHang,
    meta: { tieuDe: 'Tra cứu đơn hàng — NutriDaLat' },
  },
  {
    path: '/tai-khoan',
    name: 'tai-khoan-khach-hang',
    component: TaiKhoanKhachHang,
    meta: { tieuDe: 'Tài khoản khách hàng — NutriDaLat', canKhachDangNhap: true },
  },
  {
    path: '/don-hang-cua-toi',
    name: 'don-hang-cua-toi',
    component: DonHangCuaToi,
    meta: { tieuDe: 'Đơn hàng của tôi — NutriDaLat', canKhachDangNhap: true },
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
    path: '/khach-hang/dang-nhap',
    name: 'dang-nhap',
    component: TrangChu,
    meta: { tieuDe: 'Đăng nhập khách hàng — NutriDaLat' },
  },
  {
    path: '/login',
    alias: ['/quan-tri/dang-nhap', '/admin/login', '/nv/login'],
    name: 'dang-nhap-noi-bo',
    component: DangNhapAdmin,
    meta: { tieuDe: 'Đăng nhập quản trị — NutriDaLat', dangNhapNoiBo: true },
  },
  {
    path: '/doi-mat-khau',
    name: 'doi-mat-khau-bat-buoc',
    component: DoiMatKhauBatBuoc,
    meta: { tieuDe: 'Đổi mật khẩu — NutriDaLat', chiCanDangNhap: true },
  },
  {
    path: '/admin',
    alias: ['/admin/don-hang', '/quan-tri/don-hang'],
    name: 'quan-tri-admin',
    component: QuanTriDonHang,
    meta: { tieuDe: 'Cổng Quản Trị Hệ Thống — NutriDaLat', noiBo: '/admin' },
  },
  {
    path: '/nv',
    alias: ['/nv/don-hang'],
    name: 'quan-tri-nhan-vien',
    component: QuanTriDonHang,
    meta: { tieuDe: 'Cổng Nghiệp Vụ Nhân Viên — NutriDaLat', noiBo: '/nv' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.path === from.path) return false
    return { top: 0 }
  },
})

router.beforeEach(to => quyetDinhTrangDangNhap(to, useXacThucStore(), useTaiKhoanKhachStore()))

window.addEventListener('nutri:het-phien', ({ detail }) => {
  const store = detail.laLuongKhach ? useTaiKhoanKhachStore() : useXacThucStore()
  if (store.token !== detail.token) return
  store.xoaPhien()
  const { meta, path } = router.currentRoute.value
  if (detail.laLuongKhach ? meta.canKhachDangNhap : meta.noiBo || meta.chiCanDangNhap) {
    router.replace({ name: detail.laLuongKhach ? 'dang-nhap' : 'dang-nhap-noi-bo', query: { redirect: path } })
  }
})

router.afterEach((to) => {
  if (to.meta?.tieuDe) {
    document.title = to.meta.tieuDe
  }
})

export default router
