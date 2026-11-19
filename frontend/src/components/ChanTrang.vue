<script setup>
import { MapPin, Phone, Mail, Navigation, ExternalLink, Leaf } from 'lucide-vue-next'

const danhSachNhomSanPham = [
  'Trà Đà Lạt',
  'Cà phê Cầu Đất & các dòng cà phê',
  'Bột Matcha & sản phẩm liên quan',
  'Trái cây sấy, hồng treo gió & mứt',
  'Hạt dinh dưỡng',
]
</script>

<template>
  <footer class="chan-trang mt-auto">
    <div class="container py-5">
      <div class="row g-4">
        <!-- Cột 1: Thông tin thương hiệu & Địa chỉ showroom -->
        <div class="col-12 col-md-5">
          <div class="d-flex align-items-center gap-2 mb-2">
            <span class="badge bg-success p-2 rounded-circle">
              <Leaf :size="18" class="text-warning" />
            </span>
            <h2 class="h5 fw-bold mb-0 text-white">NutriDaLat</h2>
          </div>
          <p class="mb-3 mo-ta-chan small">
            Tinh hoa Đà Lạt trong từng món quà. Hệ thống kinh doanh đặc sản Đà Lạt đóng gói cao cấp, giao hàng COD toàn quốc không cần đăng ký tài khoản.
          </p>

          <div class="d-flex flex-column gap-2 small mo-ta-chan mb-3">
            <div class="d-flex align-items-start gap-2">
              <MapPin :size="16" class="text-warning flex-shrink-0 mt-1" />
              <div>
                <strong>Showroom Hải Phòng:</strong> Số 118 đường Cát Bi, Phường Cát Bi, Quận Hải An, TP. Hải Phòng
                <a
                  href="https://maps.google.com/?q=118+C%C3%A1t+Bi,+H%E1%BA%A3i+An,+H%E1%BA%A3i+Ph%C3%B2ng"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="d-inline-flex align-items-center gap-1 text-warning text-decoration-none ms-1 font-monospace"
                  style="font-size: 0.75rem;"
                >
                  [Google Maps <ExternalLink :size="10" />]
                </a>
              </div>
            </div>

            <div class="d-flex align-items-start gap-2">
              <MapPin :size="16" class="text-warning flex-shrink-0 mt-1" />
              <div>
                <strong>Xưởng chế biến:</strong> Phường 10, TP. Đà Lạt, Tỉnh Lâm Đồng (Khu vực Đồi chè Cầu Đất)
              </div>
            </div>

            <div class="d-flex align-items-center gap-2">
              <Phone :size="16" class="text-warning flex-shrink-0" />
              <div>
                <strong>Hotline:</strong> 1900 6868 • 0987 654 321 (08:00 - 21:00)
              </div>
            </div>
          </div>
        </div>

        <!-- Cột 2: 5 Nhóm đặc sản -->
        <div class="col-12 col-sm-6 col-md-4">
          <h3 class="h6 fw-semibold mb-3 text-warning text-uppercase" style="letter-spacing: 0.5px;">5 nhóm đặc sản chính</h3>
          <ul class="list-unstyled mb-0 d-flex flex-column gap-2">
            <li v-for="nhom in danhSachNhomSanPham" :key="nhom" class="muc-chan">
              <span class="text-warning me-1">•</span> {{ nhom }}
            </li>
          </ul>
        </div>

        <!-- Cột 3: Cam kết vận hành -->
        <div class="col-12 col-sm-6 col-md-3">
          <h3 class="h6 fw-semibold mb-3 text-warning text-uppercase" style="letter-spacing: 0.5px;">Cam kết vận hành</h3>
          <ul class="list-unstyled mb-0 d-flex flex-column gap-2 muc-chan">
            <li><span class="text-warning me-1">✓</span> Thanh toán COD & VNPay an toàn</li>
            <li><span class="text-warning me-1">✓</span> Kiểm tra Bill minh bạch qua mã đơn</li>
            <li><span class="text-warning me-1">✓</span> Đánh giá xác thực trong 24h</li>
            <li><span class="text-warning me-1">✓</span> Bảo vệ dữ liệu cá nhân khách hàng</li>
          </ul>
        </div>
      </div>

      <div class="border-top border-light border-opacity-25 mt-4 pt-3 d-flex flex-wrap justify-content-between gap-2 small mo-ta-chan">
        <span>© 2026 NutriDaLat — Đồ án tốt nghiệp thương mại điện tử đặc sản Đà Lạt.</span>
        <span>Showroom: 118 Cát Bi, Hải An, Hải Phòng · Xưởng đóng gói: Đà Lạt, Lâm Đồng</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.chan-trang {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

.mo-ta-chan,
.muc-chan {
  color: rgba(248, 245, 236, 0.88);
  font-size: 0.9rem;
}
</style>
