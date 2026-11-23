<script setup>
import { ref } from 'vue'
import {
  MapPin,
  Phone,
  Mail,
  Clock,
  Send,
  CheckCircle2,
  ExternalLink,
  Navigation,
  Sparkles,
  ShieldCheck,
} from 'lucide-vue-next'

const hoTen = ref('')
const email = ref('')
const soDienThoai = ref('')
const noiDung = ref('')
const daGui = ref(false)

function guiLienHe() {
  if (!hoTen.value || !soDienThoai.value || !noiDung.value) return
  daGui.value = true
}
</script>

<template>
  <main class="lien-he py-5">
    <div class="container">
      <!-- Tiêu đề trang -->
      <div class="text-center mb-5">
        <span class="badge badge-dac-san px-3 py-2 fw-bold mb-2">
          HỆ THỐNG TRỰC TIẾP & TRỰC TUYẾN
        </span>
        <h1 class="display-5 fw-bold text-xanh-thong tieu-de-serif mb-2">Liên Hệ & Showroom NutriDaLat</h1>
        <p class="text-muted mx-auto" style="max-width: 650px; line-height: 1.6;">
          NutriDaLat sẵn sàng tư vấn đặc sản cao nguyên, chính sách phân phối quà biếu doanh nghiệp và hỗ trợ đơn hàng COD toàn quốc.
        </p>
      </div>

      <!-- 2 Cột: Thông tin liên hệ & Form gửi tin nhắn -->
      <div class="row g-4 mb-5">
        <!-- Cột trái: Thông tin Showroom & Xưởng -->
        <div class="col-12 col-lg-5">
          <div class="card border-0 shadow-sm card-bo-goc p-4 bg-white h-100 d-flex flex-column justify-content-between">
            <div>
              <h2 class="h5 fw-bold mb-3 text-dark d-flex align-items-center gap-2">
                <MapPin :size="20" class="text-success" />
                <span>Địa Chỉ Showroom & Xưởng Sản Xuất</span>
              </h2>

              <!-- Showroom Hải Phòng (Trọng tâm theo yêu cầu người dùng) -->
              <div class="dia-diem-card p-3 rounded-3 mb-3 border border-success-subtle bg-success-subtle bg-opacity-25">
                <div class="d-flex align-items-center justify-content-between mb-1">
                  <span class="badge bg-success text-white">SHOWROOM TRƯNG BÀY MIỀN BẮC</span>
                  <span class="extra-small text-muted font-monospace">Hải Phòng</span>
                </div>
                <strong class="d-block text-dark fs-6 mb-1">NutriDaLat — Địa chỉ Hải Phòng</strong>
                <p class="mb-2 text-dark small">
                  <strong>Địa chỉ:</strong> Số 118 đường Cát Bi, Phường Cát Bi, Quận Hải An, TP. Hải Phòng
                </p>
                <a
                  href="https://maps.google.com/?q=118+C%C3%A1t+Bi,+H%E1%BA%A3i+An,+H%E1%BA%A3i+Ph%C3%B2ng"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1 extra-small fw-semibold"
                >
                  <Navigation :size="13" />
                  <span>Chỉ đường trên Google Maps</span>
                  <ExternalLink :size="12" />
                </a>
              </div>

              <!-- Xưởng Đà Lạt -->
              <div class="dia-diem-card p-3 rounded-3 mb-4 bg-light border">
                <div class="d-flex align-items-center justify-content-between mb-1">
                  <span class="badge bg-secondary text-white">XƯỞNG ĐÓNG GÓI & KHO TRUNG TÂM</span>
                  <span class="extra-small text-muted font-monospace">Đà Lạt</span>
                </div>
                <strong class="d-block text-dark fs-6 mb-1">NutriDaLat — Xưởng Cao Nguyên</strong>
                <p class="mb-0 text-muted small">
                  <strong>Địa chỉ:</strong> Phường 10, Thành phố Đà Lạt, Tỉnh Lâm Đồng (Khu vực Đồi chè Cầu Đất & Trại Mát)
                </p>
              </div>

              <!-- Đường dây nóng & Email -->
              <div class="d-flex align-items-start gap-3 mb-3">
                <div class="bieu-tuong-icon">
                  <Phone :size="18" />
                </div>
                <div>
                  <strong class="d-block text-dark small">Hotline tư vấn & Đặt hàng COD:</strong>
                  <span class="text-success fw-bold">1900 6868</span> • <span class="text-muted small">0987 654 321</span>
                </div>
              </div>

              <div class="d-flex align-items-start gap-3 mb-3">
                <div class="bieu-tuong-icon">
                  <Mail :size="18" />
                </div>
                <div>
                  <strong class="d-block text-dark small">Hòm thư điện tử:</strong>
                  <span class="text-muted small">hotro@nutridalat.vn • kinhdoanh@nutridalat.vn</span>
                </div>
              </div>

              <div class="d-flex align-items-start gap-3">
                <div class="bieu-tuong-icon">
                  <Clock :size="18" />
                </div>
                <div>
                  <strong class="d-block text-dark small">Thời gian phục vụ khách hàng:</strong>
                  <span class="text-muted small">08:00 — 21:00 hàng ngày (Kể cả Thứ 7, Chủ Nhật & Lễ Tết)</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Cột phải: Form gửi liên hệ -->
        <div class="col-12 col-lg-7">
          <div class="card border-0 shadow-sm card-bo-goc p-4 bg-white h-100">
            <h2 class="h5 fw-bold mb-2 text-dark">Gửi Tin Nhắn Tư Vấn Hoặc Phản Hồi</h2>
            <p class="text-muted small mb-4">
              Quý khách có nhu cầu mua đặc sản làm quà, đặt số lượng lớn cho hội nghị hoặc cần hỗ trợ về đơn hàng, vui lòng để lại lời nhắn.
            </p>

            <div v-if="daGui" class="alert alert-success d-flex align-items-center gap-2 card-bo-goc p-4">
              <CheckCircle2 :size="24" class="text-success flex-shrink-0" />
              <div>
                <strong class="d-block mb-1">Gửi liên hệ thành công!</strong>
                <p class="mb-0 small">
                  Chuyên viên tư vấn NutriDaLat sẽ liên hệ lại qua số điện thoại <strong>{{ soDienThoai }}</strong> trong vòng 15-30 phút. Xin cảm ơn quý khách!
                </p>
              </div>
            </div>

            <form v-else @submit.prevent="guiLienHe">
              <div class="row g-3">
                <div class="col-12 col-md-6">
                  <label class="form-label small fw-bold text-dark">Họ và tên của bạn: *</label>
                  <input v-model="hoTen" type="text" class="form-control" placeholder="Nguyễn Văn A" required />
                </div>
                <div class="col-12 col-md-6">
                  <label class="form-label small fw-bold text-dark">Số điện thoại nhận tư vấn: *</label>
                  <input v-model="soDienThoai" type="tel" class="form-control" placeholder="0987 654 321" required />
                </div>
                <div class="col-12">
                  <label class="form-label small fw-bold text-dark">Địa chỉ email (Tùy chọn):</label>
                  <input v-model="email" type="email" class="form-control" placeholder="email@example.com" />
                </div>
                <div class="col-12">
                  <label class="form-label small fw-bold text-dark">Nội dung cần hỗ trợ / Sản phẩm quan tâm: *</label>
                  <textarea
                    v-model="noiDung"
                    class="form-control"
                    rows="4"
                    placeholder="VD: Tôi muốn tư vấn 10 gói Hồng treo gió và 5 hộp Cà phê Cầu Đất giao tận nơi tại Hải Phòng..."
                    required
                  ></textarea>
                </div>
                <div class="col-12">
                  <button type="submit" class="btn nut-vang-nang-shine px-4 py-3 fw-bold d-inline-flex align-items-center gap-2 shadow btn-shine">
                    <Send :size="16" />
                    <span>Gửi tin nhắn yêu cầu</span>
                  </button>
                </div>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- Bản đồ Google Map tương tác (Số 118 đường Cát Bi, Hải An, Hải Phòng) -->
      <div class="card border-0 shadow-sm card-bo-goc p-3 p-md-4 bg-white overflow-hidden">
        <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
          <div>
            <h3 class="h5 fw-bold mb-1 text-success d-flex align-items-center gap-2">
              <MapPin :size="20" />
              <span>Vị Trí Showroom NutriDaLat Trên Bản Đồ Google Maps</span>
            </h3>
            <p class="text-muted small mb-0">
              Địa chỉ: <strong>Số 118 đường Cát Bi, Phường Cát Bi, Quận Hải An, Thành phố Hải Phòng</strong>
            </p>
          </div>

          <a
            href="https://maps.google.com/?q=118+C%C3%A1t+Bi,+H%E1%BA%A3i+An,+H%E1%BA%A3i+Ph%C3%B2ng"
            target="_blank"
            rel="noopener noreferrer"
            class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1 shadow-sm"
          >
            <Navigation :size="14" />
            <span>Mở chỉ đường trên ứng dụng Google Maps</span>
            <ExternalLink :size="13" />
          </a>
        </div>

        <!-- Khung iframe Google Maps nhúng chuẩn tọa độ 118 Cát Bi -->
        <div class="khung-ban-do rounded-3 overflow-hidden border shadow-inner position-relative">
          <iframe
            title="Bản đồ Google Maps NutriDaLat Hải Phòng"
            src="https://www.google.com/maps?q=118+C%C3%A1t+Bi,+H%E1%BA%A3i+An,+H%E1%BA%A3i+Ph%C3%B2ng&hl=vi&z=16&output=embed"
            width="100%"
            height="420"
            style="border:0;"
            allowfullscreen=""
            loading="lazy"
            referrerpolicy="no-referrer-when-downgrade"
          ></iframe>
        </div>

        <div class="mt-3 d-flex align-items-center justify-content-between flex-wrap gap-2 small text-muted">
          <span>🚗 Có bãi đỗ ô tô và xe máy thuận tiện • Gần Sân bay Quốc tế Cát Bi Hải Phòng</span>
          <span>Hỗ trợ đón khách tham quan & thử nếm trà, cà phê Cầu Đất miễn phí</span>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.text-xanh-thong {
  color: var(--mau-xanh-thong);
}

.dia-diem-card {
  transition: all 0.25s ease;
}

.dia-diem-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.bieu-tuong-icon {
  width: 36px;
  height: 36px;
  background-color: var(--mau-kem-sang);
  color: var(--mau-xanh-thong);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  flex-shrink: 0;
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: #ffffff;
}

.nut-chinh:hover {
  background-color: var(--mau-xanh-dam);
  color: #ffffff;
}

.khung-ban-do {
  min-height: 400px;
  background-color: #f8f9fa;
}

.extra-small {
  font-size: 0.75rem;
}
</style>
