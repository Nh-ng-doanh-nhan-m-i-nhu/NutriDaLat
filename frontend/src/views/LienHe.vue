<script setup>
import { ref } from 'vue'
import { MapPin, Phone, Mail, Clock, Send, CheckCircle2 } from 'lucide-vue-next'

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
      <div class="text-center mb-5">
        <h1 class="h2 fw-bold text-success mb-2">Liên hệ với NutriDaLat</h1>
        <p class="text-muted mx-auto" style="max-width: 600px;">
          Chúng tôi luôn sẵn sàng lắng nghe và giải đáp mọi thắc mắc của quý khách về các sản phẩm đặc sản Đà Lạt.
        </p>
      </div>

      <div class="row g-5">
        <div class="col-12 col-lg-5">
          <div class="card border-0 shadow-sm card-bo-goc p-4 bg-light h-100">
            <h2 class="h5 fw-bold mb-4 text-dark">Thông tin liên hệ trực tiếp</h2>

            <div class="d-flex align-items-start gap-3 mb-4">
              <div class="bieu-tuong-icon">
                <MapPin :size="20" />
              </div>
              <div>
                <strong class="d-block text-dark">Địa chỉ xưởng đóng gói:</strong>
                <span class="text-muted small">Phường 1, Thành phố Đà Lạt, Tỉnh Lâm Đồng</span>
              </div>
            </div>

            <div class="d-flex align-items-start gap-3 mb-4">
              <div class="bieu-tuong-icon">
                <Phone :size="20" />
              </div>
              <div>
                <strong class="d-block text-dark">Đường dây nóng (Hotline):</strong>
                <span class="text-muted small">0987 654 321 (Hỗ trợ 08:00 - 18:00)</span>
              </div>
            </div>

            <div class="d-flex align-items-start gap-3 mb-4">
              <div class="bieu-tuong-icon">
                <Mail :size="20" />
              </div>
              <div>
                <strong class="d-block text-dark">Hòm thư điện tử:</strong>
                <span class="text-muted small">hotro@nutridalat.vn</span>
              </div>
            </div>

            <div class="d-flex align-items-start gap-3">
              <div class="bieu-tuong-icon">
                <Clock :size="20" />
              </div>
              <div>
                <strong class="d-block text-dark">Thời gian phục vụ:</strong>
                <span class="text-muted small">Thứ 2 — Chủ Nhật (Kể cả ngày lễ tết)</span>
              </div>
            </div>
          </div>
        </div>

        <div class="col-12 col-lg-7">
          <div class="card border-0 shadow-sm card-bo-goc p-4">
            <h2 class="h5 fw-bold mb-3 text-dark">Gửi yêu cầu hoặc phản hồi</h2>

            <div v-if="daGui" class="alert alert-success d-flex align-items-center gap-2 card-bo-goc p-3">
              <CheckCircle2 :size="20" />
              <div>Cảm ơn bạn! Thông tin liên hệ đã được gửi đến bộ phận Chăm sóc khách hàng NutriDaLat.</div>
            </div>

            <form v-else @submit.prevent="guiLienHe">
              <div class="row g-3">
                <div class="col-12 col-md-6">
                  <label class="form-label small fw-bold text-muted">Họ và tên: *</label>
                  <input v-model="hoTen" type="text" class="form-control" placeholder="Nguyễn Văn A" required />
                </div>
                <div class="col-12 col-md-6">
                  <label class="form-label small fw-bold text-muted">Số điện thoại: *</label>
                  <input v-model="soDienThoai" type="tel" class="form-control" placeholder="0987654321" required />
                </div>
                <div class="col-12">
                  <label class="form-label small fw-bold text-muted">Địa chỉ email (Tùy chọn):</label>
                  <input v-model="email" type="email" class="form-control" placeholder="email@example.com" />
                </div>
                <div class="col-12">
                  <label class="form-label small fw-bold text-muted">Nội dung thắc mắc / góp ý: *</label>
                  <textarea v-model="noiDung" class="form-control" rows="4" placeholder="Nhập nội dung cần hỗ trợ..." required></textarea>
                </div>
                <div class="col-12">
                  <button type="submit" class="btn nut-chinh px-4 py-2 fw-bold d-inline-flex align-items-center gap-2">
                    <Send :size="16" />
                    <span>Gửi tin nhắn</span>
                  </button>
                </div>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.bieu-tuong-icon {
  width: 40px;
  height: 40px;
  background-color: var(--mau-kem-sang);
  color: var(--mau-xanh-thong);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--bo-goc-nho);
  flex-shrink: 0;
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
}

.nut-chinh:hover {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}
</style>
