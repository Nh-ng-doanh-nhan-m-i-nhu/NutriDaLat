<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Lock,
  User,
  AlertCircle,
  ArrowRight,
  Eye,
  EyeOff,
  Leaf,
  Sparkles,
  ShieldCheck,
  Building2,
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
  <main class="trang-dang-nhap-gon min-vh-100 d-flex align-items-center justify-content-center p-3">
    <!-- Hiệu ứng vầng sáng cao nguyên sương mù -->
    <div class="quang-sang-nen-1"></div>
    <div class="quang-sang-nen-2"></div>

    <!-- Khối Form Đăng Nhập Đơn Giản & Tinh Tế -->
    <div
      class="khung-dang-nhap shadow-2xl p-4 p-md-5 rounded-4 position-relative z-2"
      :class="{ 'rung-lac-loi': coLoi }"
    >
      <!-- Logo và Tên Thương Hiệu NutriDaLat phát triển từ bản demo (file PNG trong suốt) -->
      <div class="text-center mb-4">
        <div class="logo-hop-anh d-inline-block mb-2">
          <img
            src="/logo-nutridalat.png"
            alt="NutriDaLat — Tinh hoa Đà Lạt trong từng món quà"
            class="logo-login-anh"
          />
        </div>
        <p class="text-muted small mb-0 phu-de-dang-nhap">
          Chào mừng trở lại! Vui lòng đăng nhập để tiếp tục quản trị.
        </p>
      </div>

      <!-- Thông báo lỗi khi xác thực thất bại -->
      <Transition name="fade">
        <div
          v-if="thongBaoLoi"
          class="alert alert-danger d-flex align-items-center gap-2 p-3 mb-4 rounded-3 small"
          role="alert"
        >
          <AlertCircle :size="18" class="flex-shrink-0 text-danger" />
          <div>{{ thongBaoLoi }}</div>
        </div>
      </Transition>

      <!-- Form nhập thông tin -->
      <form @submit.prevent="xuLyDangNhap" class="d-flex flex-column gap-3">
        <!-- Ô nhập Tên đăng nhập -->
        <div>
          <label for="tenDangNhap" class="form-label small fw-semibold text-secondary">
            Tài khoản quản trị
          </label>
          <div class="input-group o-nhap-tinh-te">
            <span class="input-group-text bg-light border-end-0 text-muted ps-3">
              <User :size="18" />
            </span>
            <input
              id="tenDangNhap"
              v-model="tenDangNhap"
              type="text"
              class="form-control bg-light border-start-0 py-2 pe-3"
              placeholder="admin, nv_banhang, nv_kho..."
              autocomplete="username"
              required
            />
          </div>
        </div>

        <!-- Ô nhập Mật khẩu kèm nút con mắt ẩn/hiện -->
        <div>
          <label for="matKhau" class="form-label small fw-semibold text-secondary">
            Mật khẩu
          </label>
          <div class="input-group o-nhap-tinh-te">
            <span class="input-group-text bg-light border-end-0 text-muted ps-3">
              <Lock :size="18" />
            </span>
            <input
              id="matKhau"
              v-model="matKhau"
              :type="hienMatKhau ? 'text' : 'password'"
              class="form-control bg-light border-start-0 border-end-0 py-2"
              placeholder="••••••••••••"
              autocomplete="current-password"
              required
            />
            <button
              type="button"
              class="input-group-text bg-light border-start-0 text-muted pe-3 nut-an-hien"
              :title="hienMatKhau ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
              @click="hienMatKhau = !hienMatKhau"
            >
              <EyeOff v-if="hienMatKhau" :size="18" />
              <Eye v-else :size="18" />
            </button>
          </div>
        </div>

        <!-- Ghi nhớ phiên làm việc -->
        <div class="d-flex align-items-center justify-content-between pt-1">
          <div class="form-check">
            <input
              id="ghiNho"
              v-model="ghiNhoDangNhap"
              type="checkbox"
              class="form-check-input"
            />
            <label for="ghiNho" class="form-check-label small text-muted">
              Ghi nhớ phiên làm việc
            </label>
          </div>
        </div>

        <!-- Nút bấm Đăng nhập với hiệu ứng quét sáng (Scanlight) -->
        <button
          type="submit"
          class="btn nut-dang-nhap-quet-sang py-2 px-4 fw-bold text-white d-flex align-items-center justify-content-center gap-2 mt-2 shadow-sm"
          :disabled="dangXuLy"
        >
          <span v-if="dangXuLy" class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>
          <span v-else class="d-flex align-items-center gap-2">
            <span>ĐĂNG NHẬP</span>
            <ArrowRight :size="18" />
          </span>
        </button>
      </form>

      <!-- Khối nút bấm nhanh tài khoản Demo (Hỗ trợ chấm đồ án & test nhanh) -->
      <div class="mt-4 pt-3 border-top text-center">
        <div class="extra-small text-muted mb-2 text-uppercase fw-semibold" style="letter-spacing: 0.5px;">
          Tài khoản kiểm thử nhanh:
        </div>
        <div class="d-flex flex-wrap justify-content-center gap-2">
          <button
            type="button"
            class="btn btn-sm btn-outline-success py-1 px-2 extra-small"
            :class="{ active: tenDangNhap === 'admin' }"
            @click="dienTaiKhoanMau('admin', 'Admin@123456')"
          >
            Admin
          </button>
          <button
            type="button"
            class="btn btn-sm btn-outline-secondary py-1 px-2 extra-small"
            :class="{ active: tenDangNhap === 'nv_banhang' }"
            @click="dienTaiKhoanMau('nv_banhang', 'NhanVien@123456')"
          >
            NV Bán hàng
          </button>
          <button
            type="button"
            class="btn btn-sm btn-outline-secondary py-1 px-2 extra-small"
            :class="{ active: tenDangNhap === 'nv_kho' }"
            @click="dienTaiKhoanMau('nv_kho', 'NhanVien@123456')"
          >
            Thủ kho
          </button>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.trang-dang-nhap-gon {
  background: radial-gradient(circle at 50% 20%, #193B29 0%, #0F2318 100%);
  position: relative;
  overflow: hidden;
}

/* Vầng sáng nền Đà Lạt */
.quang-sang-nen-1 {
  position: absolute;
  top: -150px;
  right: -100px;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(169, 122, 72, 0.25) 0%, transparent 70%);
  filter: blur(50px);
  pointer-events: none;
}

.quang-sang-nen-2 {
  position: absolute;
  bottom: -150px;
  left: -100px;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(36, 79, 56, 0.45) 0%, transparent 70%);
  filter: blur(60px);
  pointer-events: none;
}

/* Card form trung tâm */
.khung-dang-nhap {
  width: 100%;
  max-width: 440px;
  background-color: #ffffff;
  border: 1px solid rgba(229, 169, 60, 0.25);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.35);
  transition: transform 0.3s ease;
}

/* Logo hình ảnh từ bản demo (file PNG trong suốt) */
.logo-login-anh {
  height: 96px;
  max-width: 260px;
  object-fit: contain;
  transition: transform 0.25s ease;
}

.logo-login-anh:hover {
  transform: scale(1.02);
}

.phu-de-dang-nhap {
  color: #6c757d;
  line-height: 1.4;
}

/* Input group */
.o-nhap-tinh-te input {
  font-size: 0.95rem;
  border-color: #dee2e6;
}

.o-nhap-tinh-te input:focus {
  background-color: #ffffff !important;
  border-color: #244F38;
  box-shadow: 0 0 0 0.25rem rgba(36, 79, 56, 0.12);
}

.nut-an-hien {
  cursor: pointer;
  transition: color 0.2s;
}

.nut-an-hien:hover {
  color: #244F38 !important;
}

/* Nút đăng nhập quét sáng (Scanlight Animation) */
.nut-dang-nhap-quet-sang {
  position: relative;
  background: linear-gradient(135deg, #244F38 0%, #193B29 100%);
  border: none;
  border-radius: 8px;
  letter-spacing: 0.5px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.nut-dang-nhap-quet-sang::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -60%;
  width: 40%;
  height: 200%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.35) 50%,
    transparent 100%
  );
  transform: rotate(25deg);
  animation: hieu-ung-quet-sang 3.2s infinite;
}

@keyframes hieu-ung-quet-sang {
  0% {
    left: -60%;
  }
  30% {
    left: 120%;
  }
  100% {
    left: 120%;
  }
}

.nut-dang-nhap-quet-sang:hover {
  background: linear-gradient(135deg, #193B29 0%, #0F2318 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(25, 59, 41, 0.3);
}

/* Hiệu ứng rung lắc khi có lỗi */
.rung-lac-loi {
  animation: rung-lac 0.6s cubic-bezier(0.36, 0.07, 0.19, 0.97) both;
}

@keyframes rung-lac {
  10%, 90% { transform: translate3d(-2px, 0, 0); }
  20%, 80% { transform: translate3d(3px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-5px, 0, 0); }
  40%, 60% { transform: translate3d(5px, 0, 0); }
}

.extra-small {
  font-size: 0.8rem;
}

/* Chế độ tối tự thích ứng */
:global([data-theme="dark"]) .khung-dang-nhap {
  background-color: #1e2621 !important;
  border-color: rgba(229, 169, 60, 0.3);
}

:global([data-theme="dark"]) .ten-thuong-hieu {
  color: #f8f5ec !important;
}

:global([data-theme="dark"]) .o-nhap-tinh-te input,
:global([data-theme="dark"]) .o-nhap-tinh-te .input-group-text {
  background-color: #27332b !important;
  color: #f8f5ec !important;
  border-color: #384b3e !important;
}
</style>
