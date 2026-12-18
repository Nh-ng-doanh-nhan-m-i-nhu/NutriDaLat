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
    path: '/login',
    alias: ['/quan-tri/dang-nhap'],
    name: 'dang-nhap',
    component: TrangChu,
    meta: { tieuDe: 'Đăng nhập — NutriDaLat' },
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

router.beforeEach(async (to) => {
  const nv = useXacThucStore()
  const khach = useTaiKhoanKhachStore()
  const dangNhap = { name: 'dang-nhap', query: to.meta.canKhachDangNhap ? { redirect: to.path } : {} }
  const oTrangDangNhap = to.name === 'dang-nhap'
  const canNoiBo = to.meta.noiBo || to.meta.chiCanDangNhap

  // Không dùng vai trò lưu ở trình duyệt. Khi mạng lỗi, giữ token để thử lại.
  try {
    if (nv.token && !nv.daDangNhap) await nv.layThongTinHienTai()
    if (khach.token && !khach.daDangNhap) await khach.taiHoSo()
  } catch (error) {
    if (error.maTrangThai !== 401 && !oTrangDangNhap && (canNoiBo || to.meta.canKhachDangNhap)) {
      return dangNhap
    }
  }

  if (nv.nguoiDung?.doiMatKhauLanDau) return to.meta.chiCanDangNhap || '/doi-mat-khau'
  if (canNoiBo) {
    if (!nv.duongDanNoiBo) return khach.daDangNhap ? '/tai-khoan' : dangNhap
    return to.meta.noiBo === nv.duongDanNoiBo || nv.duongDanNoiBo
  }
  if (to.meta.canKhachDangNhap && !khach.daDangNhap) return nv.duongDanNoiBo || dangNhap
  if (oTrangDangNhap) {
    if (nv.duongDanNoiBo) return nv.duongDanNoiBo
    if (khach.daDangNhap) return dichDenKhach(to.query.redirect)
  }
  return true
})

export function dichDenKhach(redirect) {
  return ['/thanh-toan', '/gio-hang', '/don-hang-cua-toi', '/tai-khoan'].includes(redirect)
    ? redirect : '/tai-khoan'
}

window.addEventListener('nutri:het-phien', ({ detail }) => {
  const store = detail.laLuongKhach ? useTaiKhoanKhachStore() : useXacThucStore()
  if (store.token !== detail.token) return
  store.xoaPhien()
  const { meta, path } = router.currentRoute.value
  if (detail.laLuongKhach ? meta.canKhachDangNhap : meta.noiBo || meta.chiCanDangNhap) {
    router.replace({ name: 'dang-nhap', query: detail.laLuongKhach ? { redirect: path } : {} })
  }
})

router.afterEach((to) => {
  if (to.meta?.tieuDe) {
    document.title = to.meta.tieuDe
  }
})

export default router
