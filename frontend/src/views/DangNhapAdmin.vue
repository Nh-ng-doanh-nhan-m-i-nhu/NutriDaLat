<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Lock,
  User,
  Mail,
  AlertCircle,
  CheckCircle2,
  ArrowRight,
  Eye,
  EyeOff,
  Sparkles,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'

const router = useRouter()
const xacThucStore = useXacThucStore()

// Trạng thái chuyển đổi Animation giữa Đăng Nhập (Login) và Đăng Ký (Register)
const laDangKy = ref(false)

// Dữ liệu Form Đăng Nhập
const tenDangNhap = ref('')
const matKhau = ref('')
const hienMatKhau = ref(false)
const ghiNhoDangNhap = ref(true)
const thongBaoLoi = ref('')
const dangXuLy = ref(false)
const coLoi = ref(false)

// Dữ liệu Form Đăng Ký Đại Lý / Đối Tác
const hoTenMoi = ref('')
const lienHeMoi = ref('')
const matKhauMoi = ref('')
const hienMatKhauMoi = ref(false)
const thongBaoDangKyThanhCong = ref(false)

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

function xuLyDangKy() {
  thongBaoLoi.value = ''
  if (!hoTenMoi.value.trim() || !lienHeMoi.value.trim() || !matKhauMoi.value) {
    kichHoatBaoLoi('Vui lòng điền đầy đủ họ tên, liên hệ và mật khẩu.')
    return
  }

  thongBaoDangKyThanhCong.value = true
  setTimeout(() => {
    thongBaoDangKyThanhCong.value = false
    laDangKy.value = false
    tenDangNhap.value = lienHeMoi.value.trim()
  }, 2200)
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
  <main class="trang-dang-nhap-animation min-vh-100 d-flex align-items-center justify-content-center p-3">
    <!-- Hiệu ứng vầng sáng cao nguyên sương mù đằng sau -->
    <div class="quang-sang-nen-1"></div>
    <div class="quang-sang-nen-2"></div>

    <!-- Khối Container Animation Trượt & Uốn Lượn Xoay Nền (Phong cách Paulcodes/Codehal) -->
    <div
      class="khung-chuyen-dong-chinh"
      :class="{ active: laDangKy, 'rung-lac-loi': coLoi }"
    >
      <!-- Hai mảng hình uốn lượn xoay nền tạo hiệu ứng quét màu điện ảnh -->
      <div class="curved-shape"></div>
      <div class="curved-shape2"></div>

      <!-- ================= 1. FORM ĐĂNG NHẬP (LOGIN) ================= -->
      <div class="form-box Login">
        <!-- Logo thương hiệu NutriDaLat nền trong suốt -->
        <div class="text-center mb-2 animation" style="--li: 0;">
          <img
            src="/logo-nutridalat.png"
            alt="NutriDaLat"
            class="logo-animation-anh"
          />
        </div>

        <h2 class="tieu-de-form animation" style="--li: 1;">
          Đăng Nhập
        </h2>

        <!-- Thông báo lỗi khi đăng nhập sai -->
        <Transition name="fade">
          <div
            v-if="thongBaoLoi && !laDangKy"
            class="alert alert-danger d-flex align-items-center gap-2 py-2 px-3 mb-3 rounded-3 extra-small animation"
            style="--li: 2;"
            role="alert"
          >
            <AlertCircle :size="16" class="flex-shrink-0 text-danger" />
            <span>{{ thongBaoLoi }}</span>
          </div>
        </Transition>

        <form @submit.prevent="xuLyDangNhap">
          <!-- Ô nhập tài khoản -->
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

          <!-- Ô nhập mật khẩu -->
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
          <div class="d-flex align-items-center justify-content-between mb-3 animation" style="--li: 4;">
            <label class="form-check-label extra-small text-white-50 d-inline-flex align-items-center gap-2 cursor-pointer">
              <input
                v-model="ghiNhoDangNhap"
                type="checkbox"
                class="form-check-input mt-0"
              />
              <span>Ghi nhớ phiên</span>
            </label>
            <span class="extra-small text-warning">Bảo mật JWT</span>
          </div>

          <!-- Nút Đăng nhập -->
          <div class="animation" style="--li: 5;">
            <button
              type="submit"
              class="btn-submit-chinh w-100 d-flex align-items-center justify-content-center gap-2"
              :disabled="dangXuLy"
            >
              <span v-if="dangXuLy" class="spinner-border spinner-border-sm" role="status"></span>
              <span v-else class="d-flex align-items-center gap-2">
                <span>ĐĂNG NHẬP</span>
                <ArrowRight :size="16" />
              </span>
            </button>
          </div>

          <!-- Nút bấm chọn nhanh tài khoản Demo hỗ trợ kiểm thử -->
          <div class="khung-demo-test mt-3 pt-2 border-top border-white border-opacity-10 text-center animation" style="--li: 6;">
            <div class="extra-small text-white-50 mb-1">Tài khoản demo:</div>
            <div class="d-flex justify-content-center gap-1 flex-wrap">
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
                @click="dienTaiKhoanMau('nv_banhang', 'NhanVien@123456')"
              >
                NV Bán hàng
              </button>
              <button
                type="button"
                class="btn-demo"
                :class="{ active: tenDangNhap === 'nv_kho' }"
                @click="dienTaiKhoanMau('nv_kho', 'NhanVien@123456')"
              >
                Thủ kho
              </button>
            </div>
          </div>

          <!-- Link chuyển sang Đăng ký -->
          <div class="link-chuyen-doi animation" style="--li: 7;">
            <span>Chưa có tài khoản?</span>
            <button type="button" class="nut-chuyen-tab ms-1" @click="laDangKy = true">
              Đăng ký Đại lý & CTV
            </button>
          </div>
        </form>
      </div>

      <!-- ================= 2. BẢNG THÔNG ĐIEP CHÀO MỪNG (LOGIN SIDE) ================= -->
      <div class="info-content Login">
        <h2 class="tieu-de-chao animation" style="--li: 0;">
          WELCOME<br />BACK!
        </h2>
        <p class="mo-ta-chao animation" style="--li: 1;">
          NutriDaLat — Tinh hoa đặc sản Đà Lạt trong từng món quà. Hệ thống quản trị và điều phối đơn hàng COD toàn quốc.
        </p>
        <div class="animation" style="--li: 2;">
          <button type="button" class="nut-vien-trang" @click="laDangKy = true">
            <span>ĐĂNG KÝ ĐẠI LÝ</span>
            <ArrowRight :size="16" />
          </button>
        </div>
      </div>

      <!-- ================= 3. FORM ĐĂNG KÝ (REGISTER) ================= -->
      <div class="form-box Register">
        <!-- Logo thương hiệu NutriDaLat nền trong suốt -->
        <div class="text-center mb-2 animation" style="--li: 0;">
          <img
            src="/logo-nutridalat.png"
            alt="NutriDaLat"
            class="logo-animation-anh"
          />
        </div>

        <h2 class="tieu-de-form animation" style="--li: 1;">
          Đăng Ký
        </h2>

        <!-- Thông báo đăng ký thành công -->
        <Transition name="fade">
          <div
            v-if="thongBaoDangKyThanhCong"
            class="alert alert-success d-flex align-items-center gap-2 py-2 px-3 mb-3 rounded-3 extra-small"
          >
            <CheckCircle2 :size="16" class="text-success flex-shrink-0" />
            <span>Đăng ký thành công! Đang chuyển về đăng nhập...</span>
          </div>
        </Transition>

        <!-- Thông báo lỗi khi đăng ký thiếu -->
        <Transition name="fade">
          <div
            v-if="thongBaoLoi && laDangKy"
            class="alert alert-danger d-flex align-items-center gap-2 py-2 px-3 mb-3 rounded-3 extra-small"
            role="alert"
          >
            <AlertCircle :size="16" class="flex-shrink-0 text-danger" />
            <span>{{ thongBaoLoi }}</span>
          </div>
        </Transition>

        <form @submit.prevent="xuLyDangKy">
          <!-- Họ và tên -->
          <div class="input-box animation" style="--li: 2;">
            <input
              id="hoTenMoi"
              v-model="hoTenMoi"
              type="text"
              placeholder=" "
              autocomplete="name"
              required
            />
            <label for="hoTenMoi">Họ và tên đối tác</label>
            <User :size="18" class="icon-input" />
          </div>

          <!-- Email hoặc Số điện thoại -->
          <div class="input-box animation" style="--li: 3;">
            <input
              id="lienHeMoi"
              v-model="lienHeMoi"
              type="text"
              placeholder=" "
              autocomplete="email"
              required
            />
            <label for="lienHeMoi">Số điện thoại hoặc Email</label>
            <Mail :size="18" class="icon-input" />
          </div>

          <!-- Mật khẩu mong muốn -->
          <div class="input-box animation" style="--li: 4;">
            <input
              id="matKhauMoi"
              v-model="matKhauMoi"
              :type="hienMatKhauMoi ? 'text' : 'password'"
              placeholder=" "
              autocomplete="new-password"
              required
            />
            <label for="matKhauMoi">Mật khẩu mong muốn</label>
            <button
              type="button"
              class="nut-icon-eye"
              :title="hienMatKhauMoi ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
              @click="hienMatKhauMoi = !hienMatKhauMoi"
            >
              <EyeOff v-if="hienMatKhauMoi" :size="18" />
              <Eye v-else :size="18" />
            </button>
          </div>

          <!-- Nút Gửi đăng ký -->
          <div class="animation mt-3" style="--li: 5;">
            <button
              type="submit"
              class="btn-submit-chinh w-100 d-flex align-items-center justify-content-center gap-2"
            >
              <span>GỬI ĐĂNG KÝ HỢP TÁC</span>
              <Sparkles :size="16" />
            </button>
          </div>

          <!-- Link chuyển lại sang Đăng nhập -->
          <div class="link-chuyen-doi animation mt-3" style="--li: 6;">
            <span>Đã có tài khoản?</span>
            <button type="button" class="nut-chuyen-tab ms-1" @click="laDangKy = false">
              Đăng nhập ngay
            </button>
          </div>
        </form>
      </div>

      <!-- ================= 4. BẢNG THÔNG ĐIỆP CHÀO MỪNG (REGISTER SIDE) ================= -->
      <div class="info-content Register">
        <h2 class="tieu-de-chao animation" style="--li: 0;">
          WELCOME!
        </h2>
        <p class="mo-ta-chao animation" style="--li: 1;">
          Cùng NutriDaLat phát triển thị trường nông sản OCOP và đặc sản cao nguyên Đà Lạt với chiết khấu hấp dẫn lên tới 35% và chính sách Dropship hỗ trợ vốn.
        </p>
        <div class="animation" style="--li: 2;">
          <button type="button" class="nut-vien-trang" @click="laDangKy = false">
            <span>ĐÃ CÓ TÀI KHOẢN</span>
            <ArrowRight :size="16" />
          </button>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
/* Nền trang đăng nhập toàn màn hình */
.trang-dang-nhap-animation {
  background: radial-gradient(circle at 50% 20%, #15241b 0%, #0a130e 100%);
  position: relative;
  overflow: hidden;
}

/* Hiệu ứng vầng sáng cao nguyên sương mù đằng sau */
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
   KHỐI CONTAINER CHÍNH — KHUNG VIỀN NEON GLOW VÀNG DÃ QUỲ
   ============================================================ */
.khung-chuyen-dong-chinh {
  position: relative;
  width: 860px;
  min-height: 550px;
  background: #132018;
  border: 2px solid #e5a93c;
  box-shadow: 0 0 35px rgba(229, 169, 60, 0.45), inset 0 0 15px rgba(229, 169, 60, 0.15);
  border-radius: 24px;
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

/* ============================================================
   HAI MẢNG NỀN UỐN LƯỢN XOAY (CURVED SHAPES) THEO VIDEO
   ============================================================ */
.curved-shape {
  position: absolute;
  right: 0;
  top: -5px;
  width: 860px;
  height: 620px;
  background: linear-gradient(135deg, #e5a93c 0%, #c84b31 100%);
  transform: rotate(10deg) skewY(40deg);
  transform-origin: bottom right;
  transition: 1.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  transition-delay: 1.0s;
  z-index: 1;
  pointer-events: none;
}

.khung-chuyen-dong-chinh.active .curved-shape {
  transform: rotate(0deg) skewY(0deg);
  transition-delay: 0.3s;
}

.curved-shape2 {
  position: absolute;
  left: 260px;
  top: 100%;
  width: 860px;
  height: 720px;
  background: #132018;
  border-top: 3px solid #e5a93c;
  transform: rotate(0deg) skewY(0deg);
  transform-origin: bottom left;
  transition: 1.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  transition-delay: 0.3s;
  z-index: 2;
  pointer-events: none;
}

.khung-chuyen-dong-chinh.active .curved-shape2 {
  transform: rotate(-11deg) skewY(-41deg);
  transition-delay: 1.0s;
}

/* ============================================================
   CỘT FORM (LOGIN & REGISTER)
   ============================================================ */
.form-box {
  position: absolute;
  top: 0;
  width: 50%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 24px 44px;
  z-index: 3;
}

.form-box.Login {
  left: 0;
  pointer-events: auto;
}

.khung-chuyen-dong-chinh.active .form-box.Login {
  pointer-events: none;
}

.form-box.Register {
  right: 0;
  pointer-events: none;
}

.khung-chuyen-dong-chinh.active .form-box.Register {
  pointer-events: auto;
}

.logo-animation-anh {
  height: 48px;
  max-width: 170px;
  object-fit: contain;
  transition: transform 0.25s ease;
}

.logo-animation-anh:hover {
  transform: scale(1.03);
}

.tieu-de-form {
  font-size: 26px;
  color: #ffffff;
  text-align: center;
  margin-bottom: 20px;
  font-weight: 700;
  letter-spacing: -0.3px;
}

/* Ô nhập liệu phong cách underline tinh tế */
.input-box {
  position: relative;
  width: 100%;
  height: 46px;
  margin-bottom: 18px;
}

.input-box input {
  width: 100%;
  height: 100%;
  background: transparent;
  border: none;
  outline: none;
  border-bottom: 2px solid rgba(255, 255, 255, 0.3);
  font-size: 14.5px;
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
  font-size: 14px;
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

/* Nút Submit kiểu dã quỳ gradient */
.btn-submit-chinh {
  height: 44px;
  background: linear-gradient(135deg, #e5a93c 0%, #c84b31 100%);
  border: none;
  outline: none;
  border-radius: 40px;
  box-shadow: 0 4px 16px rgba(229, 169, 60, 0.35);
  cursor: pointer;
  font-size: 14px;
  color: #ffffff;
  font-weight: 700;
  letter-spacing: 0.5px;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.btn-submit-chinh:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 22px rgba(229, 169, 60, 0.55);
}

.btn-submit-chinh:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* Các nút bấm tài khoản demo */
.btn-demo {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: rgba(255, 255, 255, 0.85);
  font-size: 0.74rem;
  padding: 2px 8px;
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

/* Link chuyển đổi */
.link-chuyen-doi {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  text-align: center;
  margin-top: 14px;
}

.nut-chuyen-tab {
  background: transparent;
  border: none;
  color: #e5a93c;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
  text-decoration: underline;
  text-underline-offset: 3px;
  transition: color 0.2s ease;
}

.nut-chuyen-tab:hover {
  color: #ffd884;
}

/* ============================================================
   BẢNG THÔNG ĐIỆP CHÀO MỪNG (INFO CONTENT)
   ============================================================ */
.info-content {
  position: absolute;
  top: 0;
  width: 50%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 44px;
  color: #ffffff;
  z-index: 3;
}

.info-content.Login {
  right: 0;
  text-align: right;
  pointer-events: auto;
}

.khung-chuyen-dong-chinh.active .info-content.Login {
  pointer-events: none;
}

.info-content.Register {
  left: 0;
  text-align: left;
  pointer-events: none;
}

.khung-chuyen-dong-chinh.active .info-content.Register {
  pointer-events: auto;
}

.tieu-de-chao {
  font-size: 32px;
  font-weight: 900;
  line-height: 1.15;
  text-transform: uppercase;
  margin-bottom: 14px;
  letter-spacing: -0.5px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
}

.mo-ta-chao {
  font-size: 13.5px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.92);
  margin-bottom: 22px;
  max-width: 320px;
}

.info-content.Login .mo-ta-chao {
  margin-left: auto;
}

.nut-vien-trang {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 9px 24px;
  background: transparent;
  border: 2px solid #ffffff;
  border-radius: 40px;
  color: #ffffff;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.5px;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.nut-vien-trang:hover {
  background: #ffffff;
  color: #132018;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 255, 255, 0.3);
}

/* ============================================================
   HIỆU ỨNG TRƯỢT VÀ LÀM MỜ SO LE (STAGGERED SLIDE & BLUR)
   THEO ĐÚNG MÃ NGUỒN CỦA PAULCODES / CODEHAL
   ============================================================ */
.form-box.Login .animation {
  transform: translateX(0);
  opacity: 1;
  filter: blur(0);
  transition: 0.7s cubic-bezier(0.25, 1, 0.5, 1);
  transition-delay: calc(0.08s * var(--li, 0));
}

.khung-chuyen-dong-chinh.active .form-box.Login .animation {
  transform: translateX(-120%);
  opacity: 0;
  filter: blur(10px);
  transition-delay: calc(0.06s * var(--li, 0));
}

.info-content.Login .animation {
  transform: translateX(0);
  opacity: 1;
  filter: blur(0);
  transition: 0.7s cubic-bezier(0.25, 1, 0.5, 1);
  transition-delay: calc(0.08s * var(--li, 0));
}

.khung-chuyen-dong-chinh.active .info-content.Login .animation {
  transform: translateX(120%);
  opacity: 0;
  filter: blur(10px);
  transition-delay: calc(0.06s * var(--li, 0));
}

.form-box.Register .animation {
  transform: translateX(120%);
  opacity: 0;
  filter: blur(10px);
  transition: 0.7s cubic-bezier(0.25, 1, 0.5, 1);
  transition-delay: calc(0.06s * var(--li, 0));
}

.khung-chuyen-dong-chinh.active .form-box.Register .animation {
  transform: translateX(0);
  opacity: 1;
  filter: blur(0);
  transition-delay: calc(0.08s * var(--li, 0));
}

.info-content.Register .animation {
  transform: translateX(-120%);
  opacity: 0;
  filter: blur(10px);
  transition: 0.7s cubic-bezier(0.25, 1, 0.5, 1);
  transition-delay: calc(0.06s * var(--li, 0));
}

.khung-chuyen-dong-chinh.active .info-content.Register .animation {
  transform: translateX(0);
  opacity: 1;
  filter: blur(0);
  transition-delay: calc(0.08s * var(--li, 0));
}

/* Rung lắc khi có lỗi */
.rung-lac-loi {
  animation: rung-lac 0.6s cubic-bezier(0.36, 0.07, 0.19, 0.97) both;
}

@keyframes rung-lac {
  10%, 90% { transform: translate3d(-1px, 0, 0); }
  20%, 80% { transform: translate3d(2px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-4px, 0, 0); }
  40%, 60% { transform: translate3d(4px, 0, 0); }
}

.extra-small {
  font-size: 0.78rem;
}

.cursor-pointer {
  cursor: pointer;
}

/* ============================================================
   RESPONSIVE CHO MÀN HÌNH NHỎ & THIẾT BỊ DI ĐỘNG (< 860px)
   ============================================================ */
@media (max-width: 859px) {
  .khung-chuyen-dong-chinh {
    width: 95vw;
    max-width: 440px;
    min-height: 520px;
    padding: 20px;
  }

  .form-box {
    width: 100%;
    padding: 15px;
  }

  .info-content {
    display: none;
  }

  .curved-shape,
  .curved-shape2 {
    display: none;
  }

  .form-box.Login {
    display: flex;
  }

  .khung-chuyen-dong-chinh.active .form-box.Login {
    display: none;
  }

  .form-box.Register {
    display: none;
  }

  .khung-chuyen-dong-chinh.active .form-box.Register {
    display: flex;
    left: 0;
    right: 0;
  }
}
</style>
