<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ShieldCheck,
  Lock,
  User,
  AlertCircle,
  ArrowRight,
  Eye,
  EyeOff,
  Leaf,
  CheckCircle2,
  Sparkles,
  MapPin,
  KeyRound,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'

const router = useRouter()
const xacThucStore = useXacThucStore()

const tenDangNhap = ref('')
const matKhau = ref('')
const hienMatKhau = ref(false)
const ghiNhoDangNhap = ref(true)
const thongBaoLoi = ref('')
const dangXuLy = ref(false)
const coLoi = ref(false)

async function xuLyDangNhap() {
  thongBaoLoi.value = ''
  coLoi.value = false

  if (!tenDangNhap.value.trim() || !matKhau.value) {
    kichHoatBaoLoi('Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.')
    return
  }

  dangXuLy.value = true
  try {
    const res = await xacThucStore.dangNhap(tenDangNhap.value.trim(), matKhau.value)
    const vaiTros = res?.vaiTros || []
    if (vaiTros.includes('ADMIN') || vaiTros.includes('ROLE_ADMIN')) {
      router.push('/admin')
    } else {
      router.push('/nv')
    }
  } catch (err) {
    kichHoatBaoLoi(err.message || 'Tên đăng nhập hoặc mật khẩu không chính xác.')
  } finally {
    dangXuLy.value = false
  }
}

function kichHoatBaoLoi(thongDiep) {
  thongBaoLoi.value = thongDiep
  coLoi.value = true
  setTimeout(() => {
    coLoi.value = false
  }, 800)
}

function dienTaiKhoanMau(user, pass) {
  tenDangNhap.value = user
  matKhau.value = pass
}
</script>

<template>
  <main class="dang-nhap-admin min-vh-100 d-flex align-items-center justify-content-center p-3 p-md-4">
    <!-- Hiệu ứng vầng sáng nền Đà Lạt -->
    <div class="quang-sang-1"></div>
    <div class="quang-sang-2"></div>

    <div
      class="khung-dang-nhap-card shadow-2xl overflow-hidden animate__animated animate__fadeInUp"
      :class="{ 'rung-lac-loi': coLoi }"
    >
      <div class="row g-0">
        <!-- Cột trái: Nhận diện thương hiệu & Bảo mật (Lấy cảm hứng từ cổng quản trị chuyên nghiệp) -->
        <div class="col-12 col-lg-5 cot-thuong-hieu p-4 p-md-5 text-white d-flex flex-column justify-content-between position-relative">
          <div class="lop-phu-hoa-tiet"></div>

          <div class="position-relative z-2">
            <!-- Logo & Huy hiệu thương hiệu -->
            <div class="d-flex align-items-center gap-2 mb-4">
              <div class="bieu-tuong-la d-flex align-items-center justify-content-center rounded-circle">
                <Leaf :size="24" class="text-warning" />
              </div>
              <div>
                <div class="fw-bold fs-4 ten-brand">NutriDaLat</div>
                <div class="slogan-phu extra-small">Tinh hoa Đà Lạt trong từng món quà</div>
              </div>
            </div>

            <div class="mb-4">
              <span class="badge bg-warning text-dark px-3 py-1 rounded-pill mb-2 fw-bold font-monospace">
                PORTAL V2.1 • SECURE
              </span>
              <h2 class="h3 fw-bold mb-3 text-white">Hệ Thống Quản Trị & Nghiệp Vụ Đặc Sản</h2>
              <p class="text-white-50 small mb-0">
                Khu vực vận hành nội bộ dành cho Quản trị viên, Nhân viên kinh doanh và Thủ kho điều phối đơn hàng COD.
              </p>
            </div>

            <!-- Cam kết an toàn thông tin -->
            <div class="d-flex flex-column gap-3 mb-4">
              <div class="d-flex align-items-start gap-2">
                <div class="cham-tich mt-1"><CheckCircle2 :size="16" class="text-warning" /></div>
                <div class="small">
                  <strong>Phân quyền RBAC nghiêm ngặt:</strong> Admin, Nhân viên bán hàng, Thủ kho.
                </div>
              </div>
              <div class="d-flex align-items-start gap-2">
                <div class="cham-tich mt-1"><CheckCircle2 :size="16" class="text-warning" /></div>
                <div class="small">
                  <strong>Bảo mật mật khẩu:</strong> Thuật toán mã hóa chuẩn BCrypt & xác thực Stateless JWT.
                </div>
              </div>
              <div class="d-flex align-items-start gap-2">
                <div class="cham-tich mt-1"><CheckCircle2 :size="16" class="text-warning" /></div>
                <div class="small">
                  <strong>Nhật ký kiểm toán:</strong> Mọi thao tác đổi trạng thái đơn và tồn kho đều được lưu vết.
                </div>
              </div>
            </div>
          </div>

          <!-- Thông tin showroom Hải Phòng & Xưởng Đà Lạt -->
          <div class="position-relative z-2 pt-3 border-top border-light border-opacity-25 extra-small text-white-50">
            <div class="d-flex align-items-center gap-1 mb-1">
              <MapPin :size="13" class="text-warning" />
              <span>Showroom: Số 118 đường Cát Bi, Q. Hải An, Hải Phòng</span>
            </div>
            <div>Xưởng đóng gói: Phường 10, TP. Đà Lạt, Tỉnh Lâm Đồng</div>
          </div>
        </div>

        <!-- Cột phải: Form nhập liệu đăng nhập -->
        <div class="col-12 col-lg-7 cot-form p-4 p-md-5 bg-white d-flex flex-column justify-content-between">
          <div>
            <div class="d-flex align-items-center justify-content-between mb-4">
              <div>
                <h1 class="h4 fw-bold text-success mb-1">Đăng Nhập Hệ Thống</h1>
                <p class="small text-muted mb-0">Vui lòng cung cấp thông tin tài khoản được cấp quyền</p>
              </div>
              <div class="bieu-tuong-khoa bg-success-subtle text-success p-3 rounded-circle d-flex align-items-center justify-content-center">
                <KeyRound :size="24" />
              </div>
            </div>

            <!-- Toast thông báo lỗi kèm animation -->
            <div
              v-if="thongBaoLoi"
              class="alert alert-danger small d-flex align-items-center gap-2 mb-4 rounded-3 shadow-sm"
              role="alert"
            >
              <AlertCircle :size="18" class="flex-shrink-0 text-danger" />
              <div class="fw-semibold">{{ thongBaoLoi }}</div>
            </div>

            <form @submit.prevent="xuLyDangNhap">
              <!-- Ô Tên đăng nhập -->
              <div class="mb-3">
                <label class="form-label small fw-bold text-dark mb-1">Tên đăng nhập hoặc Mã nhân viên:</label>
                <div class="input-group o-nhap-lieu">
                  <span class="input-group-text bg-light text-muted border-end-0">
                    <User :size="18" />
                  </span>
                  <input
                    v-model="tenDangNhap"
                    type="text"
                    class="form-control form-control-lg fs-6 border-start-0 ps-0"
                    placeholder="VD: admin hoặc nv_banhang"
                    required
                    autocomplete="username"
                  />
                </div>
              </div>

              <!-- Ô Mật khẩu có nút ẩn/hiện -->
              <div class="mb-3">
                <div class="d-flex justify-content-between align-items-center mb-1">
                  <label class="form-label small fw-bold text-dark mb-0">Mật khẩu:</label>
                  <span class="extra-small text-muted">Tối thiểu 6 ký tự</span>
                </div>
                <div class="input-group o-nhap-lieu">
                  <span class="input-group-text bg-light text-muted border-end-0">
                    <Lock :size="18" />
                  </span>
                  <input
                    v-model="matKhau"
                    :type="hienMatKhau ? 'text' : 'password'"
                    class="form-control form-control-lg fs-6 border-start-0 border-end-0 ps-0"
                    placeholder="Nhập mật khẩu an toàn..."
                    required
                    autocomplete="current-password"
                  />
                  <button
                    type="button"
                    class="input-group-text bg-light text-muted border-start-0 nut-an-hien"
                    @click="hienMatKhau = !hienMatKhau"
                    tabindex="-1"
                  >
                    <EyeOff v-if="hienMatKhau" :size="18" />
                    <Eye v-else :size="18" />
                  </button>
                </div>
              </div>

              <!-- Ghi nhớ đăng nhập & Ghi chú -->
              <div class="d-flex align-items-center justify-content-between mb-4">
                <div class="form-check">
                  <input
                    v-model="ghiNhoDangNhap"
                    class="form-check-input"
                    type="checkbox"
                    id="checkGhiNho"
                  />
                  <label class="form-check-label small text-muted user-select-none" for="checkGhiNho">
                    Ghi nhớ phiên làm việc trên thiết bị này
                  </label>
                </div>
                <span class="badge bg-light text-muted extra-small border">Bảo mật SSL 256-bit</span>
              </div>

              <!-- Nút đăng nhập chính có animation sóng sáng -->
              <button
                type="submit"
                class="btn nut-dang-nhap w-100 py-3 fw-bold d-inline-flex align-items-center justify-content-center gap-2 shadow-sm position-relative overflow-hidden"
                :disabled="dangXuLy"
              >
                <span v-if="dangXuLy" class="spinner-border spinner-border-sm me-1"></span>
                <span v-else>XÁC THỰC & ĐĂNG NHẬP</span>
                <ArrowRight v-if="!dangXuLy" :size="18" class="icon-mui-ten" />
                <span class="hieu-ung-anh-sang"></span>
              </button>
            </form>
          </div>

          <!-- Tài khoản mẫu hỗ trợ giảng viên & hội đồng bảo vệ đồ án -->
          <div class="mt-4 pt-3 border-top bg-light p-3 rounded-3">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="extra-small text-muted fw-bold text-uppercase d-flex align-items-center gap-1">
                <Sparkles :size="13" class="text-warning" />
                <span>Chọn nhanh tài khoản mẫu (Kiểm thử):</span>
              </span>
            </div>
            <div class="d-flex flex-wrap gap-2">
              <button
                type="button"
                class="btn btn-sm btn-outline-success font-monospace extra-small py-1 px-2"
                @click="dienTaiKhoanMau('admin', 'Admin@123456')"
              >
                <strong>admin</strong> (Quản trị viên)
              </button>
              <button
                type="button"
                class="btn btn-sm btn-outline-primary font-monospace extra-small py-1 px-2"
                @click="dienTaiKhoanMau('nv_banhang', 'BanHang@123456')"
              >
                <strong>nv_banhang</strong> (Nhân viên bán hàng)
              </button>
              <button
                type="button"
                class="btn btn-sm btn-outline-secondary font-monospace extra-small py-1 px-2"
                @click="dienTaiKhoanMau('nv_kho', 'KhoHang@123456')"
              >
                <strong>nv_kho</strong> (Thủ kho)
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.dang-nhap-admin {
  background: radial-gradient(circle at 10% 20%, #152d20 0%, #0d1e15 90%);
  position: relative;
  overflow: hidden;
  font-family: inherit;
}

/* Ánh hào quang nền */
.quang-sang-1 {
  position: absolute;
  top: -150px;
  right: -150px;
  width: 450px;
  height: 450px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(229, 169, 60, 0.15) 0%, rgba(36, 79, 56, 0) 70%);
  pointer-events: none;
}

.quang-sang-2 {
  position: absolute;
  bottom: -150px;
  left: -150px;
  width: 500px;
  height: 500px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(46, 204, 113, 0.1) 0%, rgba(25, 59, 41, 0) 70%);
  pointer-events: none;
}

/* Khung card đăng nhập split 2 cột */
.khung-dang-nhap-card {
  width: 1000px;
  max-width: 100%;
  border-radius: 20px;
  background-color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.4);
  position: relative;
  z-index: 5;
}

.cot-thuong-hieu {
  background: linear-gradient(145deg, #193b29 0%, #244f38 100%);
}

.lop-phu-hoa-tiet {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.08) 1px, transparent 1px);
  background-size: 20px 20px;
  opacity: 0.6;
}

.bieu-tuong-la {
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(229, 169, 60, 0.4);
}

.ten-brand {
  letter-spacing: -0.5px;
}

.slogan-phu {
  color: rgba(255, 255, 255, 0.7);
}

.cot-form {
  min-height: 520px;
}

.bieu-tuong-khoa {
  width: 50px;
  height: 50px;
}

/* Ô nhập liệu hiện đại */
.o-nhap-lieu {
  transition: all 0.25s ease;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid #ced4da;
}

.o-nhap-lieu:focus-within {
  border-color: #244f38;
  box-shadow: 0 0 0 4px rgba(36, 79, 56, 0.15);
}

.nut-an-hien {
  cursor: pointer;
}

.nut-an-hien:hover {
  color: #244f38 !important;
}

/* Nút Đăng nhập chuyển động */
.nut-dang-nhap {
  background: linear-gradient(135deg, #244f38 0%, #193b29 100%);
  color: #ffffff;
  border: none;
  border-radius: 10px;
  font-size: 0.95rem;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
}

.nut-dang-nhap:hover:not(:disabled) {
  background: linear-gradient(135deg, #2d6146 0%, #1c422e 100%);
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(25, 59, 41, 0.35);
}

.icon-mui-ten {
  transition: transform 0.25s ease;
}

.nut-dang-nhap:hover .icon-mui-ten {
  transform: translateX(4px);
}

/* Hiệu ứng tia sáng chạy qua nút */
.hieu-ung-anh-sang {
  position: absolute;
  top: 0;
  left: -100%;
  width: 60%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transform: skewX(-25deg);
  transition: left 0.75s ease;
}

.nut-dang-nhap:hover .hieu-ung-anh-sang {
  left: 150%;
}

/* Animation rung lắc khi có lỗi */
.rung-lac-loi {
  animation: shake 0.6s cubic-bezier(0.36, 0.07, 0.19, 0.97) both;
}

@keyframes shake {
  10%, 90% {
    transform: translate3d(-2px, 0, 0);
  }
  20%, 80% {
    transform: translate3d(4px, 0, 0);
  }
  30%, 50%, 70% {
    transform: translate3d(-6px, 0, 0);
  }
  40%, 60% {
    transform: translate3d(6px, 0, 0);
  }
}

.extra-small {
  font-size: 0.75rem;
}
</style>
