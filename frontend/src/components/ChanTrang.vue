<script setup>
import { ArrowUpRight, Leaf, MapPin, ShieldCheck } from 'lucide-vue-next'
</script>
<template>
  <footer class="footer nd-footer">
    <div class="container nd-footer-head">
      <div><span class="nd-overline">NUTRIDALAT / CAO NGUYÊN</span><h2>Để chút Đà Lạt<br /><em>ở lại cùng bạn.</em></h2></div>
      <RouterLink to="/san-pham" class="nd-footer-explore">Khám phá sản phẩm <ArrowUpRight :size="24"/></RouterLink>
    </div>
    <div class="container footer-grid">
      <div>
        <RouterLink class="nd-footer-brand" to="/"><span class="nd-footer-mark">✳</span><strong>NutriDaLat</strong></RouterLink>
        <p>Tinh hoa Đà Lạt trong từng món quà. Nơi những hương vị cao nguyên gặp gỡ nhịp sống hiện đại.</p>
        <small>Bản xem trước kỹ thuật. Giá và sản phẩm chỉ mang tính minh họa; chưa nhận đặt hàng thật.</small>
      </div>
      <div><h3>KHÁM PHÁ</h3><RouterLink to="/">Trang chủ</RouterLink><RouterLink to="/san-pham">Tất cả sản phẩm</RouterLink><RouterLink to="/gio-hang">Giỏ hàng</RouterLink></div>
      <div><h3>HỖ TRỢ</h3><RouterLink to="/tra-cuu-don-hang">Tra cứu đơn hàng</RouterLink><RouterLink to="/thanh-toan">Thanh toán COD</RouterLink><span>Thông tin liên hệ: đang cập nhật</span></div>
      <div><h3>GIÁ TRỊ CỦA CHÚNG TÔI</h3><span><Leaf :size="16"/> Cảm hứng thiên nhiên</span><span><ShieldCheck :size="16"/> Minh bạch thông tin</span><span><MapPin :size="16"/> Dấu ấn Đà Lạt</span></div>
    </div>
    <div class="container footer-bottom nd-footer-bottom"><span>© NutriDaLat · Đồ án tốt nghiệp</span><span>MADE WITH INSPIRATION FROM ĐÀ LẠT</span></div>
  </footer>
</template>
