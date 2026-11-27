<script setup>
import { ref } from 'vue'
import { goiApi } from '@/services/apiClient'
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
const thongTinLienHe = ref('')
const chuDe = ref('')
const noiDung = ref('')
const daGui = ref(false)
const dangGui = ref(false)
const loiGui = ref('')

async function guiLienHe() {
  if (dangGui.value) return
  loiGui.value = ''

  const duLieu = {
    hoTen: hoTen.value.trim(),
    thongTinLienHe: thongTinLienHe.value.trim(),
    chuDe: chuDe.value.trim(),
    noiDung: noiDung.value.trim(),
  }
  if (!duLieu.hoTen || !duLieu.thongTinLienHe || !duLieu.chuDe || !duLieu.noiDung) {
    loiGui.value = 'Vui lòng điền đầy đủ thông tin liên hệ.'
    return
  }

  dangGui.value = true
  try {
    await goiApi('/cong-khai/lien-he', { method: 'POST', body: JSON.stringify(duLieu) })
    daGui.value = true
  } catch (err) {
    loiGui.value = err.message || 'Gửi liên hệ chưa thành công. Vui lòng thử lại.'
  } finally {
    dangGui.value = false
  }
}
</script>

<template>
  <main class="lien-he py-5">
    <div class="container">
      <!-- Tiêu đề trang -->
      <div class="dau-trang-noi-dung">
        <span class="badge bg-success-subtle text-success px-3 py-2 rounded-pill fw-bold mb-2">
          HỆ THỐNG TRỰC TIẾP & TRỰC TUYẾN
        </span>
        <h1 class="tieu-de-cua-hang mb-2">Liên hệ NutriDaLat</h1>
        <p class="mo-ta-cua-hang">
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
                  <span class="extra-small text-muted">Hải Phòng</span>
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
                  <span class="extra-small text-muted">Đà Lạt</span>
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
                  <label for="lien-he-ho-ten" class="form-label small fw-bold text-dark">Họ và tên của bạn *</label>
                  <input id="lien-he-ho-ten" v-model="hoTen" type="text" class="form-control" placeholder="Nguyễn Văn A" maxlength="180" autocomplete="name" required />
                </div>
                <div class="col-12 col-md-6">
                  <label for="lien-he-lien-lac" class="form-label small fw-bold text-dark">Số điện thoại hoặc email *</label>
                  <input id="lien-he-lien-lac" v-model="thongTinLienHe" type="text" class="form-control" maxlength="254" required />
                </div>
                <div class="col-12">
                  <label for="lien-he-chu-de" class="form-label small fw-bold text-dark">Chủ đề *</label>
                  <input id="lien-he-chu-de" v-model="chuDe" type="text" class="form-control" maxlength="200" required />
                </div>
                <div class="col-12">
                  <label for="lien-he-noi-dung" class="form-label small fw-bold text-dark">Nội dung cần hỗ trợ *</label>
                  <textarea
                    id="lien-he-noi-dung"
                    v-model="noiDung"
                    maxlength="5000"
                    class="form-control"
                    rows="4"
                    placeholder="VD: Tôi muốn tư vấn 10 gói Hồng treo gió và 5 hộp Cà phê Cầu Đất giao tận nơi tại Hải Phòng..."
                    required
                  ></textarea>
                </div>
                <div class="col-12">
                  <p v-if="loiGui" class="alert alert-danger" role="alert">{{ loiGui }}</p>
                  <button type="submit" :disabled="dangGui" class="btn nut-chinh px-4 py-2 fw-bold d-inline-flex align-items-center gap-2 shadow-sm">
                    <Send :size="16" />
                    <span>{{ dangGui ? 'Đang gửi…' : 'Gửi tin nhắn yêu cầu' }}</span>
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
