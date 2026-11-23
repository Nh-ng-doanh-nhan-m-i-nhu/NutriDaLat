<script setup>
import { RouterLink } from 'vue-router'
import {
  MapPin,
  Phone,
  Mail,
  Clock,
  ExternalLink,
} from 'lucide-vue-next'
</script>

<template>
  <footer class="chan-trang mt-auto position-relative overflow-hidden">
    <!-- Dải cam kết thương hiệu chuẩn dacsandalat.com.vn & ui-ux-pro-max -->
    <div class="dai-cam-ket-chan border-bottom border-light border-opacity-10 py-3">
      <div class="container">
        <div class="row g-3 text-center text-md-start">
          <div class="col-6 col-md-3 d-flex align-items-center justify-content-center justify-content-md-start gap-2.5">
            <span class="ic-cam-ket">🌿</span>
            <div>
              <strong class="d-block text-white small">100% Đặc Sản Đà Lạt</strong>
              <span class="extra-small text-white-50">Nguồn gốc nông trại Cầu Đất</span>
            </div>
          </div>
          <div class="col-6 col-md-3 d-flex align-items-center justify-content-center justify-content-md-start gap-2.5">
            <span class="ic-cam-ket">📦</span>
            <div>
              <strong class="d-block text-white small">Đóng Gói Chuẩn Quà Tặng</strong>
              <span class="extra-small text-white-50">Hút chân không, tem niêm phong</span>
            </div>
          </div>
          <div class="col-6 col-md-3 d-flex align-items-center justify-content-center justify-content-md-start gap-2.5">
            <span class="ic-cam-ket">🚚</span>
            <div>
              <strong class="d-block text-white small">Giao Hàng COD Toàn Quốc</strong>
              <span class="extra-small text-white-50">Đồng kiểm hàng trước thanh toán</span>
            </div>
          </div>
          <div class="col-6 col-md-3 d-flex align-items-center justify-content-center justify-content-md-start gap-2.5">
            <span class="ic-cam-ket">🔄</span>
            <div>
              <strong class="d-block text-white small">Đổi Trả Trong 7 Ngày</strong>
              <span class="extra-small text-white-50">Hỗ trợ nhanh chóng tận tâm</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="container py-5">
      <div class="row g-4">
        <!-- Cột 1: THÔNG TIN CHUNG & LOGO -->
        <div class="col-12 col-md-6 col-lg-4">
          <div class="mb-3">
            <img
              src="/logo-nutridalat.png"
              alt="NutriDaLat — Quà tặng & Đặc sản Đà Lạt"
              class="logo-chan-trang-anh"
            />
            <p class="slogan-thuong-hieu font-serif mt-2 mb-0">
              Cao nguyên trong từng món quà
            </p>
          </div>

          <h3 class="tieu-de-cot-chan mt-3">
            Thông Tin Doanh Nghiệp
          </h3>

          <div class="d-flex flex-column gap-2 small mo-ta-chan">
            <div class="d-flex align-items-start gap-2">
              <MapPin :size="16" class="text-warning flex-shrink-0 mt-1" />
              <div>
                <strong>Địa chỉ:</strong> Số 118 đường Cát Bi, Phường Cát Bi, Quận Hải An, TP. Hải Phòng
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
          <h3 class="tieu-de-cot-chan">
            Thông Tin Hữu Ích
          </h3>
          <ul class="list-unstyled mb-0 d-flex flex-column gap-2 small">
            <li>
              <RouterLink to="/gioi-thieu" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Về chúng tôi (Câu chuyện NutriDaLat)
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/san-pham" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Danh mục đặc sản Đà Lạt
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/dai-ly" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Chính sách hợp tác đại lý
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/blog" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Cẩm nang & Bí quyết thưởng thức
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/lien-he" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Quy trình giao hàng & đồng kiểm COD
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/tra-cuu" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Tra cứu hành trình đơn hàng
              </RouterLink>
            </li>
          </ul>
        </div>

        <!-- Cột 3: THỜI GIAN LÀM VIỆC -->
        <div class="col-12 col-sm-6 col-md-6 col-lg-2">
          <h3 class="tieu-de-cot-chan">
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
              <span class="text-warning fw-semibold">* Ngoài khung giờ trên</span>, Quý khách vui lòng để lại tin nhắn hoặc gọi
              <a href="tel:0388880701" class="text-warning text-decoration-underline fw-bold">0388.880.701</a> để được hỗ trợ!
            </div>
          </div>
        </div>

        <!-- Cột 4: BẢN ĐỒ -->
        <div class="col-12 col-md-6 col-lg-3">
          <h3 class="tieu-de-cot-chan">
            Địa Chỉ Cửa Hàng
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

      <!-- Bản quyền dòng cuối căn giữa -->
      <div class="border-top border-light border-opacity-25 mt-4 pt-3 text-center small mo-ta-chan">
        <span>© 2026 NutriDaLat — Quà tặng & Đặc sản Đà Lạt chính gốc. Đồng kiểm khi nhận hàng COD.</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.chan-trang {
  background-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
}

.dai-cam-ket-chan {
  background: rgba(0, 0, 0, 0.15);
}

.ic-cam-ket {
  font-size: 1.4rem;
}

/* Logo chân trang theo quy chuẩn kích thước PDF (tối thiểu 200px - 280px) */
.logo-chan-trang-anh {
  height: 56px;
  width: auto;
  max-width: 250px;
  object-fit: contain;
  filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.2));
  transition: transform 0.25s ease;
}

.logo-chan-trang-anh:hover {
  transform: scale(1.02);
}

.slogan-thuong-hieu {
  font-size: 0.95rem;
  font-style: italic;
  color: var(--mau-vang-sang);
  letter-spacing: 0.02em;
}

/* Kích thước và kiểu chữ đồng nhất cho toàn bộ tiêu đề cột chân trang */
.tieu-de-cot-chan {
  font-size: 0.92rem;
  font-weight: 700;
  color: var(--mau-vang-sang);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-bottom: 1rem;
}

.mo-ta-chan {
  color: rgba(250, 245, 234, 0.88);
  line-height: 1.6;
}

.lien-ket-chan {
  color: rgba(250, 245, 234, 0.82);
  transition: color 0.2s, padding-left 0.2s;
}

.lien-ket-chan:hover {
  color: var(--mau-vang-sang);
  padding-left: 3px;
}

.khung-ban-do-chan {
  background-color: transparent;
}

.extra-small {
  font-size: 0.78rem;
}

:global([data-theme="dark"]) .chan-trang {
  background-color: #0E1A14 !important;
}
</style>
