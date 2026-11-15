<script setup>
import { Leaf, ShieldCheck, MapPin } from 'lucide-vue-next'
</script>
<template><footer class="footer"><div class="container footer-grid">
 <div><div class="brand footer-brand"><span class="brand-mark">✳</span><span><strong>NutriDaLat</strong><small>Tinh hoa Đà Lạt trong từng món quà</small></span></div><p>Mang những hương vị đặc sản cao nguyên đến gần hơn với mọi nhà.</p><small>Dữ liệu và giá chỉ nhằm thử nghiệm giao diện; chưa tiếp nhận đơn hàng thật.</small></div>
 <div><h3>Khám phá</h3><RouterLink to="/">Trang chủ</RouterLink><RouterLink to="/san-pham">Tất cả sản phẩm</RouterLink><RouterLink to="/gio-hang">Giỏ hàng</RouterLink></div>
 <div><h3>Hỗ trợ</h3><RouterLink to="/tra-cuu-don-hang">Tra cứu đơn hàng</RouterLink><RouterLink to="/thanh-toan">Thanh toán COD</RouterLink><span>Liên hệ: đang cập nhật</span></div>
 <div><h3>Giá trị của chúng tôi</h3><span><Leaf :size="16"/> Hương vị cao nguyên</span><span><ShieldCheck :size="16"/> Minh bạch thông tin</span><span><MapPin :size="16"/> Dấu ấn Đà Lạt</span></div>
 </div><div class="container footer-bottom">© NutriDaLat — Đồ án tốt nghiệp · Giao diện phát triển</div></footer></template>
