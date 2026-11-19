<script setup>
import { RouterLink } from 'vue-router'
import {
  MapPin,
  Phone,
  Mail,
  Clock,
  ExternalLink,
  Leaf,
  ShieldCheck,
  Truck,
  HeartHandshake,
} from 'lucide-vue-next'
</script>

<template>
  <footer class="chan-trang mt-auto position-relative overflow-hidden">
    <!-- Dải Shipper Chạy Ở Cuối Trang (Footer Delivery Marquee) -->
    <div class="dai-shipper-cuoi-trang py-2 px-3 text-white small d-flex align-items-center justify-content-between">
      <div class="d-flex align-items-center gap-2">
        <span class="emoji-shipper-chan">🏃‍♂️📦</span>
        <span class="fw-semibold">NutriDaLat Giao Hàng Siêu Tốc:</span>
        <span class="text-white-50 d-none d-md-inline">
          Đóng thùng xốp vô trùng • Giao COD toàn quốc • Đồng kiểm trước thanh toán
        </span>
      </div>
      <div class="d-flex align-items-center gap-1 font-monospace extra-small text-warning">
        <span>Hotline: 0388.880.701</span>
      </div>
    </div>

    <div class="container py-5">
      <div class="row g-4">
        <!-- Cột 1: THÔNG TIN CHUNG -->
        <div class="col-12 col-md-6 col-lg-4">
          <div class="d-flex align-items-center gap-2 mb-3">
            <span class="badge bg-success p-2 rounded-circle">
              <Leaf :size="20" class="text-warning" />
            </span>
            <h2 class="h5 fw-bold mb-0 text-white">NutriDaLat</h2>
          </div>

          <h3 class="h6 fw-bold text-warning text-uppercase mb-3" style="letter-spacing: 0.5px;">
            Thông Tin Chung
          </h3>

          <div class="d-flex flex-column gap-2 small mo-ta-chan">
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
                  [Chỉ đường <ExternalLink :size="10" />]
                </a>
              </div>
            </div>

            <div class="d-flex align-items-start gap-2">
              <MapPin :size="16" class="text-warning flex-shrink-0 mt-1" />
              <div>
                <strong>Xưởng đóng gói:</strong> Phường 10, TP. Đà Lạt, Tỉnh Lâm Đồng
              </div>
            </div>

            <div class="d-flex align-items-center gap-2">
              <Phone :size="16" class="text-warning flex-shrink-0" />
              <div>
                <strong>Hotline CSKH:</strong>
                <a href="tel:0388880701" class="text-warning text-decoration-none ms-1 fw-bold">
                  0388.880.701
                </a>
              </div>
            </div>

            <div class="d-flex align-items-center gap-2">
              <Mail :size="16" class="text-warning flex-shrink-0" />
              <div>
                <strong>Email:</strong> contact@nutridalat.vn
              </div>
            </div>
          </div>
        </div>

        <!-- Cột 2: THÔNG TIN HỮU ÍCH -->
        <div class="col-12 col-sm-6 col-md-6 col-lg-3">
          <h3 class="h6 fw-bold text-warning text-uppercase mb-3" style="letter-spacing: 0.5px;">
            Thông Tin Hữu Ích
          </h3>
          <ul class="list-unstyled mb-0 d-flex flex-column gap-2 small">
            <li>
              <RouterLink to="/gioi-thieu" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Về chúng tôi
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/san-pham" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Sản phẩm đặc sản
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/dai-ly" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Chính sách Đại lý & CTV
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/blog" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Cẩm nang đặc sản Đà Lạt
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/lien-he" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Chính sách kiểm tra hàng COD
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/lien-he" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Đổi trả & hoàn tiền 7 ngày
              </RouterLink>
            </li>
          </ul>
        </div>

        <!-- Cột 3: THỜI GIAN LÀM VIỆC -->
        <div class="col-12 col-sm-6 col-md-6 col-lg-2">
          <h3 class="h6 fw-bold text-warning text-uppercase mb-3" style="letter-spacing: 0.5px;">
            Thời Gian Làm Việc
          </h3>
          <div class="d-flex flex-column gap-2 small mo-ta-chan">
            <div class="d-flex align-items-start gap-2">
              <Clock :size="16" class="text-warning flex-shrink-0 mt-1" />
              <div>
                <div class="fw-bold text-white">07:30 - 21:00</div>
                <div class="text-white-50">(Thứ 2 - Thứ 7)</div>
              </div>
            </div>

            <div class="d-flex align-items-start gap-2">
              <Clock :size="16" class="text-warning flex-shrink-0 mt-1" />
              <div>
                <div class="fw-bold text-white">07:30 - 17:30</div>
                <div class="text-white-50">(Chủ Nhật)</div>
              </div>
            </div>

            <div class="p-2 rounded bg-black bg-opacity-25 mt-1 border border-warning border-opacity-25" style="font-size: 0.78rem;">
              <span class="text-warning fw-semibold">* Ngoài khung giờ trên</span>, Quý khách vui lòng liên hệ trước qua số điện thoại
              <a href="tel:0388880701" class="text-warning text-decoration-underline fw-bold">0388.880.701</a> để được hỗ trợ!
            </div>
          </div>
        </div>

        <!-- Cột 4: BẢN ĐỒ GOOGLE MAPS SHOWROOM HẢI PHÒNG -->
        <div class="col-12 col-md-6 col-lg-3">
          <h3 class="h6 fw-bold text-warning text-uppercase mb-3" style="letter-spacing: 0.5px;">
            Bản Đồ Showroom
          </h3>
          <div class="khung-ban-do-chan rounded overflow-hidden shadow-sm border border-light border-opacity-25">
            <iframe
              title="Google Maps NutriDaLat Hải Phòng"
              src="https://www.google.com/maps?q=118+C%C3%A1t+Bi,+H%E1%BA%A3i+An,+H%E1%BA%A3i+Ph%C3%B2ng&hl=vi&z=15&output=embed"
              width="100%"
              height="160"
              style="border:0; display: block;"
              allowfullscreen=""
              loading="lazy"
              referrerpolicy="no-referrer-when-downgrade"
            ></iframe>
          </div>
          <div class="text-end mt-1">
            <a
              href="https://maps.google.com/?q=118+C%C3%A1t+Bi,+H%E1%BA%A3i+An,+H%E1%BA%A3i+Ph%C3%B2ng"
              target="_blank"
              rel="noopener noreferrer"
              class="extra-small text-warning text-decoration-none d-inline-flex align-items-center gap-1"
            >
              <span>Mở ứng dụng bản đồ lớn</span>
              <ExternalLink :size="11" />
            </a>
          </div>
        </div>
      </div>

      <!-- Bản quyền dòng cuối -->
      <div class="border-top border-light border-opacity-25 mt-4 pt-3 d-flex flex-wrap justify-content-between align-items-center gap-2 small mo-ta-chan">
        <span>© 2026 NutriDaLat — Đồ án tốt nghiệp thương mại điện tử đặc sản Đà Lạt.</span>
        <span class="text-white-50 extra-small">
          Showroom 118 Cát Bi, Hải An, Hải Phòng • Hotline 0388.880.701
        </span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.chan-trang {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

/* Dải Shipper Chạy Ở Cuối Trang */
.dai-shipper-cuoi-trang {
  background: linear-gradient(90deg, #102419 0%, #193B29 50%, #244F38 100%);
  border-bottom: 1px solid rgba(229, 169, 60, 0.25);
}

.emoji-shipper-chan {
  font-size: 1.3rem;
  display: inline-block;
  animation: chayNhayShipper 0.6s infinite alternate ease-in-out;
}

@keyframes chayNhayShipper {
  0% { transform: translateY(0) scaleX(1); }
  100% { transform: translateY(-3px) scaleX(1.05); }
}

.mo-ta-chan {
  color: rgba(248, 245, 236, 0.88);
  line-height: 1.6;
}

.lien-ket-chan {
  color: rgba(248, 245, 236, 0.82);
  transition: color 0.2s, padding-left 0.2s;
}

.lien-ket-chan:hover {
  color: #e5a93c;
  padding-left: 3px;
}

.khung-ban-do-chan {
  background-color: #ffffff;
}

.extra-small {
  font-size: 0.78rem;
}

:global([data-theme="dark"]) .chan-trang {
  background-color: #0d1712 !important;
}
</style>
