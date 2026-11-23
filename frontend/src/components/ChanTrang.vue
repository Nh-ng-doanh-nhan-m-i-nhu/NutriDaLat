<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { ref, onMounted, onUnmounted } from 'vue'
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

const phanTramCuon = ref(0)

function capNhatCuon() {
  if (typeof window === 'undefined') return
  const scrollTop = window.scrollY || document.documentElement.scrollTop || 0
  const docHeight = (document.documentElement.scrollHeight || document.body.scrollHeight) - window.innerHeight
  phanTramCuon.value = docHeight > 0 ? Math.min(100, Math.max(0, (scrollTop / docHeight) * 100)) : 0
}

onMounted(() => {
  capNhatCuon()
  window.addEventListener('scroll', capNhatCuon, { passive: true })
})

onUnmounted(() => {
  if (typeof window !== 'undefined') {
    window.removeEventListener('scroll', capNhatCuon)
  }
})
</script>

<template>
  <footer class="chan-trang mt-auto position-relative overflow-hidden">
    <!-- Dải Ticker Footer chạy theo cuộn trang (Độc lập tại cuối trang, không phủ tràn màn hình) -->
    <div class="dai-ticker-footer position-relative overflow-hidden py-1 border-bottom border-light border-opacity-10">
      <div class="container position-relative" style="height: 28px;">
        <div class="duong-chay-footer position-absolute w-100 start-0 top-50 translate-middle-y">
          <div
            class="con-chay-shipper position-absolute"
            :style="{ left: `calc(${phanTramCuon}% * 0.90)` }"
          >
            <span class="emoji-shipper-chay" title="NutriDaLat Giao Hàng Siêu Tốc COD">🏃‍♂️📦</span>
            <span class="chu-chay-footer d-none d-sm-inline-block ms-1">NutriDaLat giao nhanh COD • Đồng kiểm trước thanh toán</span>
          </div>
        </div>
      </div>
    </div>

    <div class="container py-5">
      <div class="row g-4">
        <!-- Cột 1: THÔNG TIN CHUNG -->
        <div class="col-12 col-md-6 col-lg-4">
          <div class="thuong-hieu-chan mb-3">
            <RouterLink to="/" aria-label="NutriDaLat – Trang chủ" class="logo-chan-trang">
              <LogoNutriDaLat bien-the="chan-trang" an-mo-ta />
            </RouterLink>
            <p class="slogan-thuong-hieu small mb-0">Cao nguyên trong từng món quà</p>
          </div>

          <h3 class="tieu-de-cot-chan">
            Thông Tin Chung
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
                <span class="text-warning me-1">›</span> Về chúng tôi
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/san-pham" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Sản phẩm đặc sản
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/tra-cuu-don-hang" class="lien-ket-chan text-decoration-none">
                <span class="text-warning me-1">›</span> Tra cứu đơn hàng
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
              <span class="text-warning fw-semibold">* Ngoài khung giờ trên</span>, Quý khách vui lòng liên hệ trước qua số điện thoại
              <a href="tel:0388880701" class="text-warning text-decoration-underline fw-bold">0388.880.701</a> để được hỗ trợ!
            </div>
          </div>
        </div>

        <!-- Cột 4: BẢN ĐỒ -->
        <div class="col-12 col-md-6 col-lg-3">
          <h3 class="tieu-de-cot-chan">
            Bản Đồ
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
        <span>© 2026 NutriDaLat — Đồ án tốt nghiệp thương mại điện tử đặc sản Đà Lạt.</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.chan-trang {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

/* Dải Ticker Footer chạy theo cuộn trang */
.dai-ticker-footer {
  background: rgba(0, 0, 0, 0.2);
  border-bottom: 1px dashed rgba(229, 169, 60, 0.25);
  font-size: 0.78rem;
}

.duong-chay-footer {
  height: 100%;
}

.con-chay-shipper {
  top: 50%;
  transform: translateY(-50%);
  white-space: nowrap;
  display: inline-flex;
  align-items: center;
  z-index: 2;
  transition: left 0.1s linear;
}

.emoji-shipper-chay {
  font-size: 1.25rem;
  display: inline-block;
  animation: chayNhayFooter 0.5s infinite alternate ease-in-out;
}

@keyframes chayNhayFooter {
  0% { transform: translateY(0) scale(1); }
  100% { transform: translateY(-3px) scale(1.05); }
}

.chu-chay-footer {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--mau-vang-da-quy);
  background: rgba(0, 0, 0, 0.4);
  padding: 2px 8px;
  border-radius: 12px;
  border: 1px solid rgba(229, 169, 60, 0.3);
}


/* Kích thước và kiểu chữ đồng nhất cho toàn bộ tiêu đề cột chân trang */
.tieu-de-cot-chan {
  font-size: 0.95rem;
  font-weight: 700;
  color: var(--mau-vang-da-quy);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 1rem;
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
  background-color: transparent;
}

.extra-small {
  font-size: 0.78rem;
}

:global([data-theme="dark"]) .chan-trang {
  background-color: #121c16 !important;
}

.logo-chan-trang { display: inline-block; padding: 11px; margin-left: -11px; }
.thuong-hieu-chan .slogan-thuong-hieu { color: #faf5ea; }
</style>
