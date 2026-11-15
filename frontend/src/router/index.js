import { createRouter, createWebHistory } from 'vue-router'
const routes = [
 { path: '/', component: () => import('../views/TrangChu.vue'), meta: {title:'Trang chủ'} },
 { path: '/san-pham', component: () => import('../views/DanhSachSanPham.vue'), meta: {title:'Sản phẩm'} },
 { path: '/san-pham/:slug', component: () => import('../views/ChiTietSanPham.vue'), meta: {title:'Chi tiết sản phẩm'} },
 { path: '/gio-hang', component: () => import('../views/GioHang.vue'), meta: {title:'Giỏ hàng'} },
 { path: '/thanh-toan', component: () => import('../views/ThanhToan.vue'), meta: {title:'Thanh toán COD'} },
 { path: '/tra-cuu-don-hang', component: () => import('../views/TraCuuDonHang.vue'), meta: {title:'Tra cứu đơn hàng'} },
 { path: '/:pathMatch(.*)*', component: () => import('../views/KhongTimThay.vue'), meta: {title:'Không tìm thấy'} }
]
const router = createRouter({history:createWebHistory(),routes,scrollBehavior:()=>({top:0})})
router.afterEach(to => { document.title = (to.meta.title || 'NutriDaLat') + ' | NutriDaLat' })
export default router
