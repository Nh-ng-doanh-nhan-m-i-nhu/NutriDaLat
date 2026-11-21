<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Lock,
  User,
  AlertCircle,
  ArrowRight,
  Eye,
  EyeOff,
  Sparkles,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'

const router = useRouter()
const xacThucStore = useXacThucStore()
const chuyenCanhStore = useChuyenCanhStore()

// Trạng thái kích hoạt hiệu ứng xuất hiện so le khi vào trang (Staggered Blur & Slide Animation)
const daTaiTrang = ref(false)

// Trạng thái kích hoạt hiệu ứng trượt mờ thoát khi xác thực thành công (Exit Slide & Blur Animation)
const dangThoat = ref(false)

// Dữ liệu Form Đăng Nhập (Nội dung cũ chuẩn nhận diện NutriDaLat)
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
    const dichDen = (vaiTros.includes('ADMIN') || vaiTros.includes('ROLE_ADMIN')) ? '/admin' : '/nv'

    // Bước 1: Kích hoạt hiệu ứng trượt mờ thoát so le cho các thành phần form
    dangThoat.value = true

    // Bước 2: Kích hoạt chuỗi chuyển cảnh quét nền điện ảnh và chuyển route tại điểm phủ kín
    await chuyenCanhStore.kichHoatChuyenCanh(dichDen)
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

onMounted(() => {
  setTimeout(() => {
    daTaiTrang.value = true
  }, 50)
})
</script>

<template>
  <main class="trang-dang-nhap-animation min-vh-100 d-flex align-items-center justify-content-center p-3">
    <!-- Hiệu ứng vầng sáng cao nguyên sương mù (Tông màu xanh thông & vàng Dã Quỳ) -->
    <div class="quang-sang-nen-1"></div>
    <div class="quang-sang-nen-2"></div>

    <!-- Khối Card Đăng Nhập với hiệu ứng của link: Viền Neon Glow, Mảng uốn lượn, Staggered Slide & Blur -->
    <div
      class="khung-dang-nhap-hieu-ung position-relative"
      :class="{ 'da-xuat-hien': daTaiTrang && !dangThoat, 'dang-thoat': dangThoat, 'rung-lac-loi': coLoi }"
    >
      <!-- Mảng hình uốn lượn phong cách animation theo màu nhận diện thương hiệu NutriDaLat -->
      <div class="curved-shape-thuong-hieu"></div>
      <div class="curved-shape-thuong-hieu-2"></div>

      <!-- Nội dung đăng nhập (Nội dung cũ chuẩn nhận diện NutriDaLat, không có đăng ký đại lý) -->
      <div class="noi-dung-dang-nhap position-relative z-3 p-4 p-md-5">
        <!-- Logo thương hiệu NutriDaLat nền trong suốt -->
        <div class="text-center mb-3 animation" style="--li: 0;">
          <img
            src="/logo-nutridalat.png"
            alt="NutriDaLat — Tinh hoa Đà Lạt trong từng món quà"
            class="logo-login-anh"
          />
        </div>

        <div class="text-center mb-4 animation" style="--li: 1;">
          <h1 class="tieu-de-dang-nhap mb-1">Đăng Nhập Quản Trị</h1>
          <p class="phu-de-dang-nhap mb-0">
            Chào mừng trở lại! Vui lòng đăng nhập để tiếp tục quản trị.
          </p>
        </div>

        <!-- Thông báo lỗi khi xác thực thất bại -->
        <Transition name="fade">
          <div
            v-if="thongBaoLoi"
            class="alert alert-danger d-flex align-items-center gap-2 py-2 px-3 mb-3 rounded-3 extra-small animation"
            style="--li: 2;"
            role="alert"
          >
            <AlertCircle :size="16" class="flex-shrink-0 text-danger" />
            <div>{{ thongBaoLoi }}</div>
          </div>
        </Transition>

        <!-- Form nhập thông tin -->
        <form @submit.prevent="xuLyDangNhap">
          <!-- Ô nhập Tên đăng nhập (Hiệu ứng underline & floating label) -->
          <div class="input-box animation" style="--li: 2;">
            <input
              id="tenDangNhap"
              v-model="tenDangNhap"
              type="text"
              placeholder=" "
              autocomplete="username"
              required
            />
            <label for="tenDangNhap">Tài khoản quản trị</label>
            <User :size="18" class="icon-input" />
          </div>

          <!-- Ô nhập Mật khẩu kèm nút con mắt ẩn/hiện -->
          <div class="input-box animation" style="--li: 3;">
            <input
              id="matKhau"
              v-model="matKhau"
              :type="hienMatKhau ? 'text' : 'password'"
              placeholder=" "
              autocomplete="current-password"
              required
            />
            <label for="matKhau">Mật khẩu</label>
            <button
              type="button"
              class="nut-icon-eye"
              :title="hienMatKhau ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
              @click="hienMatKhau = !hienMatKhau"
            >
              <EyeOff v-if="hienMatKhau" :size="18" />
              <Eye v-else :size="18" />
            </button>
          </div>

          <!-- Ghi nhớ phiên làm việc -->
          <div class="d-flex align-items-center justify-content-between mb-4 animation" style="--li: 4;">
            <label class="form-check-label extra-small text-white-50 d-inline-flex align-items-center gap-2 cursor-pointer">
              <input
                v-model="ghiNhoDangNhap"
                type="checkbox"
                class="form-check-input mt-0"
              />
              <span>Ghi nhớ phiên làm việc</span>
            </label>
            <span class="extra-small text-warning fw-semibold">Bảo mật JWT</span>
          </div>

          <!-- Nút Đăng nhập với hiệu ứng quét sáng (Scanlight) & Gradient Vàng Dã Quỳ -->
          <div class="animation" style="--li: 5;">
            <button
              type="submit"
              class="btn-submit-thuong-hieu w-100 d-flex align-items-center justify-content-center gap-2"
              :disabled="dangXuLy"
            >
              <span v-if="dangXuLy" class="spinner-border spinner-border-sm" role="status"></span>
              <span v-else class="d-flex align-items-center gap-2">
                <span>ĐĂNG NHẬP</span>
                <ArrowRight :size="18" />
              </span>
            </button>
          </div>

          <!-- Khối nút bấm nhanh tài khoản Demo (Hỗ trợ chấm đồ án & test nhanh) -->
          <div class="khung-demo-test mt-4 pt-3 border-top border-white border-opacity-10 text-center animation" style="--li: 6;">
            <div class="extra-small text-white-50 mb-2 text-uppercase fw-semibold" style="letter-spacing: 0.5px;">
              Tài khoản kiểm thử nhanh:
            </div>
            <div class="d-flex flex-wrap justify-content-center gap-2">
              <button
                type="button"
                class="btn-demo"
                :class="{ active: tenDangNhap === 'admin' }"
                @click="dienTaiKhoanMau('admin', 'Admin@123456')"
              >
                Admin
              </button>
              <button
                type="button"
                class="btn-demo"
                :class="{ active: tenDangNhap === 'nv_banhang' }"
                @click="dienTaiKhoanMau('nv_banhang', 'BanHang@123456')"
              >
                NV Bán hàng
              </button>
              <button
                type="button"
                class="btn-demo"
                :class="{ active: tenDangNhap === 'nv_kho' }"
                @click="dienTaiKhoanMau('nv_kho', 'KhoHang@123456')"
              >
                Thủ kho
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  </main>
</template>

<style scoped>
/* Nền trang đăng nhập toàn màn hình (Màu Xanh Rừng Già LangBiang nhận diện) */
.trang-dang-nhap-animation {
  background: radial-gradient(circle at 50% 25%, #193B29 0%, #0F2318 100%);
  position: relative;
  overflow: hidden;
}

/* Hiệu ứng vầng sáng cao nguyên sương mù (Tông xanh thông & vàng Dã Quỳ) */
.quang-sang-nen-1 {
  position: absolute;
  top: -150px;
  right: -100px;
  width: 550px;
  height: 550px;
  background: radial-gradient(circle, rgba(229, 169, 60, 0.22) 0%, transparent 70%);
  filter: blur(60px);
  pointer-events: none;
}

.quang-sang-nen-2 {
  position: absolute;
  bottom: -150px;
  left: -100px;
  width: 550px;
  height: 550px;
  background: radial-gradient(circle, rgba(36, 79, 56, 0.45) 0%, transparent 70%);
  filter: blur(60px);
  pointer-events: none;
}

/* ============================================================
   KHỐI CARD ĐĂNG NHẬP VỚI HIỆU ỨNG CỦA LINK
   - Viền Neon phát sáng Vàng Dã Quỳ
   - Nền Xanh Thông Đêm cao cấp
   ============================================================ */
.khung-dang-nhap-hieu-ung {
  width: 100%;
  max-width: 480px;
  background: #14241b;
  border: 2px solid #e5a93c;
  box-shadow: 0 0 35px rgba(229, 169, 60, 0.45), inset 0 0 15px rgba(229, 169, 60, 0.15);
  border-radius: 24px;
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

/* ============================================================
   MẢNG NỀN UỐN LƯỢN (CURVED SHAPE) CHUẨN MÀU BỘ NHẬN DIỆN
   ============================================================ */
.curved-shape-thuong-hieu {
  position: absolute;
  right: -100px;
  top: -60px;
  width: 380px;
  height: 380px;
  background: linear-gradient(135deg, rgba(36, 79, 56, 0.75) 0%, rgba(229, 169, 60, 0.2) 100%);
  transform: rotate(25deg);
  border-radius: 60px;
  pointer-events: none;
  filter: blur(2px);
  z-index: 1;
}

.curved-shape-thuong-hieu-2 {
  position: absolute;
  left: -120px;
  bottom: -80px;
  width: 320px;
  height: 320px;
  background: linear-gradient(135deg, rgba(25, 59, 41, 0.9) 0%, rgba(36, 79, 56, 0.5) 100%);
  transform: rotate(-20deg);
  border-radius: 50px;
  pointer-events: none;
  border-top: 1.5px solid rgba(229, 169, 60, 0.3);
  z-index: 2;
}

/* Logo hình ảnh từ bản demo (file PNG trong suốt) */
.logo-login-anh {
  height: 76px;
  max-width: 220px;
  object-fit: contain;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.5)) brightness(1.3) contrast(1.1);
  transition: transform 0.25s ease;
}

.logo-login-anh:hover {
  transform: scale(1.03);
}

.tieu-de-dang-nhap {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: -0.3px;
}

.phu-de-dang-nhap {
  color: rgba(248, 245, 236, 0.75);
  font-size: 0.88rem;
  line-height: 1.4;
}

/* ============================================================
   HIỆU ỨNG TRƯỢT & LÀM MỜ SO LE (STAGGERED SLIDE & BLUR) TỪ LINK
   ============================================================ */
.animation {
  transform: translateY(22px);
  opacity: 0;
  filter: blur(8px);
  transition: all 0.7s cubic-bezier(0.25, 1, 0.5, 1);
  transition-delay: calc(0.08s * var(--li, 0));
}

.da-xuat-hien .animation {
  transform: translateY(0);
  opacity: 1;
  filter: blur(0);
}

/* Hiệu ứng trượt ngang sang trái và mờ dần so le khi xác thực thành công */
.dang-thoat .animation {
  transform: translateX(-120px) !important;
  opacity: 0 !important;
  filter: blur(12px) !important;
  transition: all 0.45s cubic-bezier(0.4, 0, 0.2, 1) !important;
  transition-delay: calc(0.04s * var(--li, 0)) !important;
}

/* ============================================================
   Ô NHẬP LIỆU PHONG CÁCH UNDERLINE & FLOATING LABEL TỪ LINK
   ============================================================ */
.input-box {
  position: relative;
  width: 100%;
  height: 48px;
  margin-bottom: 20px;
}

.input-box input {
  width: 100%;
  height: 100%;
  background: transparent;
  border: none;
  outline: none;
  border-bottom: 2px solid rgba(255, 255, 255, 0.3);
  font-size: 15px;
  color: #ffffff;
  font-weight: 500;
  padding-right: 32px;
  transition: border-color 0.3s ease;
}

.input-box input:focus {
  border-bottom-color: #e5a93c;
}

.input-box label {
  position: absolute;
  top: 50%;
  left: 0;
  transform: translateY(-50%);
  font-size: 14.5px;
  color: rgba(255, 255, 255, 0.65);
  pointer-events: none;
  transition: 0.3s ease;
}

.input-box input:focus ~ label,
.input-box input:not(:placeholder-shown) ~ label {
  top: -6px;
  font-size: 11.5px;
  color: #e5a93c;
  font-weight: 600;
}

.icon-input {
  position: absolute;
  top: 50%;
  right: 0;
  transform: translateY(-50%);
  color: rgba(255, 255, 255, 0.5);
  pointer-events: none;
}

.nut-icon-eye {
  position: absolute;
  top: 50%;
  right: 0;
  transform: translateY(-50%);
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  padding: 0;
  display: flex;
  align-items: center;
  transition: color 0.2s ease;
}

.nut-icon-eye:hover {
  color: #e5a93c;
}

/* ============================================================
   NÚT SUBMIT GRADIENT NHẬN DIỆN THƯƠNG HIỆU & SCANLIGHT BEAM
   ============================================================ */
.btn-submit-thuong-hieu {
  height: 46px;
  background: linear-gradient(135deg, #e5a93c 0%, #d48b28 100%);
  border: none;
  outline: none;
  border-radius: 40px;
  box-shadow: 0 4px 18px rgba(229, 169, 60, 0.4);
  cursor: pointer;
  font-size: 14.5px;
  color: #142119;
  font-weight: 800;
  letter-spacing: 0.5px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.btn-submit-thuong-hieu::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -60%;
  width: 40%;
  height: 200%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.45) 50%,
    transparent 100%
  );
  transform: rotate(25deg);
  animation: quetSangNut 3.2s infinite;
}

@keyframes quetSangNut {
  0% { left: -60%; }
  30% { left: 120%; }
  100% { left: 120%; }
}

.btn-submit-thuong-hieu:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(229, 169, 60, 0.6);
  color: #0b130e;
}

.btn-submit-thuong-hieu:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* ============================================================
   CÁC NÚT TÀI KHOẢN DEMO KIỂM THỬ NHANH
   ============================================================ */
.btn-demo {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: rgba(255, 255, 255, 0.85);
  font-size: 0.76rem;
  padding: 3px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-demo:hover,
.btn-demo.active {
  background: rgba(229, 169, 60, 0.25);
  border-color: #e5a93c;
  color: #e5a93c;
}

/* Rung lắc khi có lỗi */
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
  font-size: 0.78rem;
}

.cursor-pointer {
  cursor: pointer;
}
</style>
